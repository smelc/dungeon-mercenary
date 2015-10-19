package com.hgames.gdx;

import java.util.LinkedList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;
import squidpony.squidmath.Coord;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.gdx.panel.ConcreteTextPanel;
import com.hgames.gdx.panel.ForwardingGDXPanel;
import com.hgames.gdx.panel.StatusPanel;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.mouse.IMouseListener;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.scheduling.IEvent;

/**
 * The GDX implementation of {@link Game}.
 *
 * @author Clément Hurlin
 */
public class GDXGame extends Game<GDXColor> {

	protected Stage stage;

	protected @Nullable SquidPanel mapBGPanel;

	protected @Nullable SquidPanel mapFGPanel;

	protected @Nullable SquidPanel mapLightsPanel;

	protected @Nullable SquidPanel mapFowPanel;

	protected @Nullable SquidPanel infoPanel;

	protected @Nullable StatusPanel<GDXColor> statusPanel;

	protected RenderingNeeds rNeeds = new RenderingNeeds();

	protected int nextLayerIndex;

	protected final LinkedList<Actor> extraPanels = new LinkedList<Actor>();

	protected InputProcessor inputProcessor;

	public GDXGame(GDXGameInput gi) {
		this(gi, new Global());
	}

	private GDXGame(GDXGameInput gi, Global g) {
		super(new GameInput<GDXColor>(gi.title, g, gi.screenSize, gi.desiredMapCellSize,
				new GDXColorCenter(), new AMALevelGenerator(g), gi.players));

		this.stage = buildStage();

		this.inputProcessor = new GDXInputProcessor(this, new GDXKeysInterpretation());
	}

	public void go() {
		initScheduler();

		putMaps(true);

		initLayout();
	}

	public void render() {
		if (rNeeds.pendingResize) {
			/* Repaint everything in black */
			Gdx.gl.glClearColor(0, 0, 0, 1);
			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			rNeeds.pendingResize = false;

			rNeeds.global = true;
			rNeeds.margin = true;
		}

		// not sure if this is always needed...
		// Gdx.gl.glEnable(GL20.GL_BLEND);

		boolean drawStage = false;

		if (rNeeds.global) {
			drawStage = true;
			rNeeds.global = false;
		}

		if (rNeeds.margin) {
			if (0 < sizeManager.botMargin)
				drawMargin(Coord.get(0, 0), sizeManager.screenWidth, sizeManager.botMargin);
			if (0 < sizeManager.statusPanelMapMarginHeight)
				drawMargin(
						Coord.get(0, sizeManager.getMapBottomLeft().y
								- sizeManager.statusPanelMapMarginHeight), sizeManager.screenWidth,
						sizeManager.statusPanelMapMarginHeight);
			if (0 < sizeManager.topMargin)
				drawMargin(Coord.get(0, sizeManager.getTotalHeight() + sizeManager.botMargin),
						sizeManager.screenWidth, sizeManager.topMargin);
			if (0 < sizeManager.leftMargin)
				drawMargin(Coord.get(0, 0), sizeManager.leftMargin, sizeManager.screenHeight);
			if (0 < sizeManager.rightMargin)
				drawMargin(Coord.get(sizeManager.leftMargin + sizeManager.getTotalWidth(), 0),
						sizeManager.rightMargin, sizeManager.screenHeight);
			rNeeds.margin = false;
		}

		if (rNeeds.inventory) {
			assert isInventoryOpen();
			final Batch batch = stage.getBatch();
			batch.begin();
			getInventory().draw(batch, 0);
			batch.end();
			rNeeds.inventory = false;
		}

		if (drawStage)
			stage.draw();
	}

	public InputProcessor getInputProcessor() {
		return inputProcessor;
	}

	public RenderingNeeds getRenderingNeeds() {
		return rNeeds;
	}

	@Override
	public void openInventory(IAnimateElement player) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			/* Nothing to do */
			return;

		final List<InventoryItemDisplay<GDXColor>> content = InventoryItemDisplay.transform(colorCenter,
				inventory.present(global.messages));

		/* -1 to always be able to put a margin */
		final int maxWidth = sizeManager.getVisibleHorizontalCellsOfMap() - 1;
		final int maxHeight = sizeManager.getVisibleVerticallCellsOfMap() - 1;

		/* Push the new panels */
		final ConcreteTextPanel<InventoryItemDisplay<GDXColor>> inventoryPanel = new ConcreteTextPanel<InventoryItemDisplay<GDXColor>>(
				this, maxWidth, maxHeight, content, true);
		final Coord mapBottomLeft = sizeManager.getMapBottomLeft();

		final Coord marginLessCellSize = inventoryPanel.getMarginLessSizeInCells();
		final int xpos;
		final int ypos;
		if (marginLessCellSize.x < maxWidth && marginLessCellSize.y < maxHeight) {
			/*
			 * We want the inventory to be aligned in the map's top left corner
			 * (margins included)
			 */
			final int ydiff = maxHeight - marginLessCellSize.y;
			final int margin = sizeManager.cellHeight / 2;
			final int yup = ydiff * sizeManager.cellHeight;
			inventoryPanel.setBorderSize(margin);
			xpos = mapBottomLeft.x + sizeManager.cellWidth;
			ypos = mapBottomLeft.y + yup;
		} else {
			/* Should not happen */
			xpos = mapBottomLeft.x;
			ypos = mapBottomLeft.y;
		}

		/* The position set does not account for margins */
		inventoryPanel.setPosition(xpos, ypos);

		inventoryPanel.draw(colorCenter, sizeManager);

		final GDXColor insideBG = colorCenter.get(50, 50, 50, 217);

		/* Color the background, must be done after draw() */
		inventoryPanel.fillBG(insideBG);

		stage.addActor(inventoryPanel);
		extraPanels.addLast(inventoryPanel);
	}

	/**
	 * Pops the player's turn, that must be the next event.
	 */
	public void popPlayerTurn() {
		scheduler.popAndReschedulePlayerTurn();
	}

	boolean isPlayerTurn() {
		return scheduler.isPlayerTurnNext();
	}

	void playUntilPlayerTurn() {
		clearExtraPanels();

		scheduler.playBeforePlayerTurn();

		if (scheduler.isPlayerTurnNext())
			prePlayerTurn(scheduler.getPlayerWhoseTurnIsNext());
	}

	/**
	 * Method that should be called when the next event is a player turn. This
	 * method pops the scheduler if required.
	 * 
	 * @param d
	 */
	void tryMove(Direction d) {
		clearExtraPanels();

		final IAnimateElement e = scheduler.getPlayerWhoseTurnIsNext();
		final boolean consume = super.tryMove(e, d);
		if (consume && !e.isDead()) {
			scheduler.popAndReschedulePlayerTurn();
		}
	}

	/**
	 * Method that should be called when the next event is a player turn.
	 */
	void openInventory() {
		if (isInventoryOpen())
			return;

		final IAnimateElement e = scheduler.getPlayerWhoseTurnIsNext();
		openInventory(e);
		rNeeds.inventory = true;
	}

	Stage getStage() {
		return stage;
	}

	@Override
	public void putMaps(boolean fow) {
		super.putMaps(fow);
		rNeeds.global = true;
	}

	@Override
	public void writeInInfoPanel(String s, @Nullable GDXColor color) {
		/* This call writes to our structure, but does not redraw the screen */
		final boolean written = super.infoPanel.write(s, color);
		if (written) {
			/* Now draw */
			super.infoPanel.reput();
			/* Imprecise but we don't care for now */
			rNeeds.global = true;
		}
	}

	@Override
	public boolean hasFontForCellOfSize(int cellSize) {
		return hasFontOfSize(fontSizeForCellSize(cellSize));
	}

	public boolean acceptsCellSizeOffset(boolean plus) {
		return sizeManager.acceptsCellSizeOffset(this, plus);
	}

	public void handleCellSizeOffset(Boolean offset) {
		/* To repaint everything black */
		rNeeds.pendingResize = true;
		rNeeds.global = true;
		rNeeds.margin = true;

		/* Cleanup existing state */
		stage.dispose();

		extraPanels.clear();

		/* Change size */
		sizeManager = sizeManager.clone(offset);

		/* Build new state */
		stage = buildStage();

		super.handleSizeManagerChange();

		initLayout();

		putMaps(true);

		render();
	}

	@Override
	protected ISquidPanel<GDXColor> buildMapPanel(MapPanels.Kind kind, int width, int height) {
		final SquidPanel sp = buildSquidPanel(width, height);
		switch (kind) {
		case BG:
			mapBGPanel = sp;
			break;
		case FG:
			mapFGPanel = sp;
			break;
		case LIGHTS:
			mapLightsPanel = sp;
			break;
		case FOW:
			mapFowPanel = sp;
			break;
		}
		return new ForwardingGDXPanel(sp, colorCenter);
	}

	@Override
	protected InfoPanel<GDXColor> buildInfoPanel(int width, int height) {
		infoPanel = buildSquidPanel(width, height);
		return new InfoPanel<GDXColor>(colorCenter, new ForwardingGDXPanel(infoPanel, colorCenter)) {
			@Override
			public void clearAll() {
				/*
				 * Without that, the info panel isn't cleared.
				 * InfoPanel#squidClear() does not suffice.
				 */
				final ShapeRenderer sRender = new ShapeRenderer();
				sRender.begin(ShapeType.Filled);
				sRender.setColor(colorCenter.get(0, 0, 0));
				final Coord bottomLeft = sizeManager.getInfoPanelBottomLeft();
				sRender.rect(bottomLeft.x, bottomLeft.y, sizeManager.getInfoPanelCellsWidth()
						* sizeManager.cellWidth, sizeManager.getInfoPanelCellsHeight()
						* sizeManager.cellHeight);
				sRender.end();
				sRender.dispose();
			}
		};
	}

	@Override
	protected IStatusPanel buildStatusPanel(int width, int height) {
		statusPanel = new StatusPanel.Concrete(this, getPlayers(false).get(0));
		return statusPanel;
	}

	protected void clearExtraPanels() {
		while (!extraPanels.isEmpty()) {
			/* Remove them in the reverse order they were created */
			final Actor last = extraPanels.removeLast();
			final boolean rmed = stage.getActors().removeValue(last, true);
			assert rmed;
		}
	}

	@Override
	protected Object pushMouseListener0(IMouseListener iml) {
		return null;
	}

	@Override
	protected void popMouseListener0(Object concrete) {

	}

	@Override
	protected IEvent buildPlayerTurnEvent(IAnimateElement player) {
		return new GDXPlayerTurnEvent(this, player);
	}

	@Override
	protected void drawMargin(Coord bottomLeft, int width, int height) {
		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(ShapeType.Filled);
		sRender.setColor(colorCenter.get(30, 30, 30));
		sRender.rect(bottomLeft.x, bottomLeft.y, width, height);
		sRender.end();
		sRender.dispose();
	}

	@Override
	protected GDXColor[][] buildFreshColorArray(int width, int height) {
		return new GDXColor[width][height];
	}

	@Override
	protected void putInfoPanel() {
		super.infoPanel.reput();
	}

	@Override
	protected void putStatusPanel(boolean playerPart, boolean monstersPart) {
		if (playerPart || monstersPart)
			rNeeds.global = true;

		if (playerPart)
			statusPanel.putPlayerPart();
		if (monstersPart)
			putMonstersPartInStatusPanel();
	}

	protected int fontSizeForCellSize(int cellSize) {
		return cellSize - 4;
	}

	protected boolean hasFontOfSize(int sz) {
		return Utils.isEven(sz) && 6 <= sz && sz <= 50;
	}

	private boolean isInventoryOpen() {
		for (Actor a : extraPanels) {
			if (a instanceof ConcreteTextPanel && ((ConcreteTextPanel<?>) a).isInventory())
				return true;
		}
		return false;
	}

	private @Nullable Actor getInventory() {
		for (Actor a : extraPanels) {
			if (a instanceof ConcreteTextPanel && ((ConcreteTextPanel<?>) a).isInventory())
				return a;
		}
		return null;
	}

	private void initLayout() {
		{
			final Group mapGroup = new Group();

			/* At the bottom left */
			final Coord mapBottomLeft = sizeManager.getMapBottomLeft();
			mapGroup.setPosition(mapBottomLeft.x, mapBottomLeft.y);

			mapGroup.addActorAt(0, mapBGPanel);
			mapGroup.addActorAt(1, mapFGPanel);
			mapGroup.addActorAt(2, mapLightsPanel);
			mapGroup.addActorAt(3, mapFowPanel);

			mapGroup.addListener(MapInputListener.create(this));

			stage.addActor(mapGroup);
		}

		{
			/* Yep a group, otherwise setPosition does not work */
			final Group g = new Group();
			Coord infoPanelBottomLeft = sizeManager.getInfoPanelBottomLeft();
			g.setPosition(infoPanelBottomLeft.x, infoPanelBottomLeft.y);
			g.addActorAt(4, infoPanel);

			stage.addActor(g);
		}

		{
			/* Same remark as above ? */
			final Group g = new Group();
			final Coord statusPanelBottomLeft = sizeManager.getStatusPanelBottomLeft();
			g.setPosition(statusPanelBottomLeft.x, statusPanelBottomLeft.y);
			g.addActorAt(5, statusPanel);

			stage.addActor(g);
		}

		nextLayerIndex = 6;

		rNeeds.global = true;
		rNeeds.margin = true;
	}

	private Stage buildStage() {
		return new Stage(new ScreenViewport());
	}

	public SquidPanel buildSquidPanel(int panelWidth, int panelHeight) {
		TextCellFactory tcf = new TextCellFactory();

		final int cellWidth = sizeManager.cellWidth;
		final int cellHeight = sizeManager.cellHeight;

		/* Must be coherent with #hasFontOfSize() */
		if (cellWidth == cellHeight) {
			final int fontSize = fontSizeForCellSize(cellWidth);
			if (!hasFontOfSize(fontSize))
				throw new IllegalStateException(String.format("Not font of size %d", fontSize));

			final String fontFile = String.format("font-%d.fnt", fontSize);

			if (Global.DEBUG)
				System.out.println("Using font file: " + fontFile);

			tcf = tcf.font(fontFile);
			for (TextureRegion region : tcf.font().getRegions())
				region.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
			tcf = tcf.initByFont();
			tcf = tcf.width(cellWidth).height(cellHeight);
			return new SquidPanel(panelWidth, panelHeight, tcf);
		} else
			throw new IllegalStateException("Non square cells aren't supported");
	}

	static final class RenderingNeeds {

		boolean pendingResize;
		boolean global;
		boolean margin = true;
		boolean inventory;

		void needEverything() {
			this.global = true;
			this.margin = true;
			this.inventory = true;
		}
	}

	/**
	 * A dumb container. See doc in {@link com.hgames.shared.Game.GameInput}
	 * too.
	 * 
	 * @author Clément Hurlin
	 */
	public static class GDXGameInput {

		public final String title;
		public final Coord screenSize;
		public final Coord widthAndHeight;
		public final int desiredMapCellSize;
		public final List<IPlayerInput> players;
		/* FIXME CH DELETE ME ? */
		public final SpriteBatch spriteBatch;

		public GDXGameInput(String title, Coord screenSize, Coord widthAndHeight, int desiredMapCellSize,
				List<IPlayerInput> players, SpriteBatch spriteBatch) {
			this.screenSize = screenSize;
			this.title = title;
			this.widthAndHeight = widthAndHeight;
			this.desiredMapCellSize = desiredMapCellSize;
			this.players = players;
			this.spriteBatch = spriteBatch;
		}

	}
}
