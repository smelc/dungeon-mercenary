package com.hgames.gdx;

import java.util.LinkedList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.gdx.panel.ConcreteTextPanel;
import com.hgames.gdx.panel.SquidPanelBuilder;
import com.hgames.gdx.panel.StatusPanel;
import com.hgames.gdx.screen.AbstractScreen;
import com.hgames.gdx.screen.AbstractScreen.ScreenInput;
import com.hgames.gdx.screen.ResumeSaveQuitScreen;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.scheduling.IEvent;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * The GDX implementation of {@link Game}.
 *
 * @author Clément Hurlin
 */
public class GDXGame extends Game<Color> {

	/** The containing screen */
	protected final AbstractScreen<?> gameScreen;

	protected Stage stage = buildStage();

	protected @Nullable SquidPanel mapBGPanel;

	protected @Nullable SquidPanel mapFGPanel;

	protected @Nullable SquidPanel mapLightsPanel;

	protected @Nullable SquidPanel mapFowPanel;

	protected @Nullable SquidPanel infoPanel;

	protected @Nullable StatusPanel<Color> statusPanel;

	protected RenderingNeeds rNeeds = new RenderingNeeds();

	protected int nextLayerIndex;

	protected final LinkedList<Actor> extraPanels = new LinkedList<Actor>();

	protected InputProcessor inputProcessor;

	/** The resume/save/quit screen, if being shown */
	protected ResumeSaveQuitScreen rsqs;

	public GDXGame(AbstractScreen<?> gameScreen, GDXGameInput gi) {
		super(new GameInput<Color>(gi.title, gi.global, gi.screenSize, gi.desiredMapCellSize, gi.colorCenter,
				new AMALevelGenerator(gi.global), gi.players));

		this.gameScreen = gameScreen;

		this.inputProcessor = new GDXInputProcessor(this, new GDXKeysInterpretation());
	}

	public void go() {
		initScheduler();

		putMaps(true);

		initLayout();
	}

	public void render(float delta) {
		if (rsqs != null) {
			if (rsqs.isActing())
				rsqs.render(delta);
			return;
		}

		if (rNeeds.pendingResize) {
			/* Repaint everything in black */
			Gdx.gl.glClearColor(0, 0, 0, 1);
			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			rNeeds.pendingResize = false;

			rNeeds.global = true;
			rNeeds.margin = true;
		}

		boolean drawStage = false;

		if (rNeeds.global) {
			drawStage = true;
			rNeeds.global = false;
		}

		if (rNeeds.margin) {
			putMargins();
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

	public void pause() {
		if (rsqs != null)
			rsqs.dispose();

		clearExtraPanels();
	}

	public void resume() {
		rNeeds.pendingResize = true;
		render(0L);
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

		final List<InventoryItemDisplay<Color>> content = InventoryItemDisplay.transform(colorCenter,
				inventory.present(global.messages));

		/* -1 to always be able to put a margin */
		final int maxWidth = sizeManager.getVisibleHorizontalCellsOfMap() - 1;
		final int maxHeight = sizeManager.getVisibleVerticallCellsOfMap() - 1;

		/* Push the new panels */
		final ConcreteTextPanel<InventoryItemDisplay<Color>> inventoryPanel = new ConcreteTextPanel<InventoryItemDisplay<Color>>(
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

		final Color insideBG = colorCenter.get(50, 50, 50, 217);

		/* Color the background, must be done after draw() */
		inventoryPanel.fillBG(insideBG);

		stage.addActor(inventoryPanel);
		extraPanels.addLast(inventoryPanel);
	}

	@Override
	public void openResumeSaveQuitMenu(final Direction d) {
		if (rsqs != null)
			/* Nothing to do */
			return;

		final Coord screenSize = Coord.get(sizeManager.screenWidth, sizeManager.screenHeight);
		rsqs = new ResumeSaveQuitScreen(
				new ScreenInput<Color>(screenSize, sizeManager.cellHeight, colorCenter), stage, this) {
			@Override
			protected Direction getSlidingDirection() {
				return d;
			}

			@Override
			protected void selectedButton(int i) {
				if (i == 0) {
					/* Resume */
					/* Delete this panel */
					rsqs.dispose();
					GDXGame.this.rsqs = null;
					/* Redraw screen */
					GDXGame.this.putAll(true);
				} else if (i == 2) {
					/* Quit without saving */
					gameScreen.dispose();
				}
			}
		};
	}

	/**
	 * Pops the player's turn, that must be the next event.
	 */
	public void popPlayerTurn() {
		scheduler.popAndReschedulePlayerTurn();
	}

	@Override
	public boolean isPlayerTurn() {
		return scheduler.isPlayerTurnNext();
	}

	@Override
	public boolean isInventoryOpen() {
		for (Actor a : extraPanels) {
			if (a instanceof ConcreteTextPanel && ((ConcreteTextPanel<?>) a).isInventory())
				return true;
		}
		return false;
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
	 * Method that should only be called when the next event is a player turn.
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
	public void writeInInfoPanel(String s, @Nullable Color color) {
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
	public final boolean hasFontForCellOfSize(int cellSize) {
		return SquidPanelBuilder.hasFontOfSize(cellSize);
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
	}

	@Override
	protected ISquidPanel<Color> buildMapPanel(MapPanels.Kind kind, int width, int height) {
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
		return sp;
	}

	@Override
	protected InfoPanel<Color> buildInfoPanel(int width, int height) {
		infoPanel = buildSquidPanel(width, height);
		return new InfoPanel<Color>(colorCenter, infoPanel) {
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
				sRender.rect(bottomLeft.x, bottomLeft.y,
						sizeManager.getInfoPanelCellsWidth() * sizeManager.cellWidth,
						sizeManager.getInfoPanelCellsHeight() * sizeManager.cellHeight);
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
	protected IEvent buildPlayerTurnEvent(IAnimateElement player) {
		return new GDXPlayerTurnEvent(this, player);
	}

	@Override
	protected Color[][] buildFreshColorArray(int width, int height) {
		return new Color[width][height];
	}

	@Override
	protected void putMargins() {
		final ShapeRenderer renderer = new ShapeRenderer();
		renderer.begin(ShapeType.Filled);
		renderer.setColor(colorCenter.get(30, 30, 30));
		if (0 < sizeManager.botMargin)
			renderer.rect(0, 0, sizeManager.screenWidth, sizeManager.botMargin);
		if (0 < sizeManager.statusPanelMapMarginHeight)
			renderer.rect(0, sizeManager.getMapBottomLeft().y - sizeManager.statusPanelMapMarginHeight,
					sizeManager.screenWidth, sizeManager.statusPanelMapMarginHeight);
		if (0 < sizeManager.topMargin)
			renderer.rect(0, sizeManager.getTotalHeight() + sizeManager.botMargin, sizeManager.screenWidth,
					sizeManager.topMargin + 1);
		if (0 < sizeManager.leftMargin)
			renderer.rect(0, 0, sizeManager.leftMargin, sizeManager.screenHeight);
		if (0 < sizeManager.rightMargin)
			renderer.rect(sizeManager.leftMargin + sizeManager.getTotalWidth(), 0, sizeManager.rightMargin,
					sizeManager.screenHeight);
		renderer.end();
		renderer.dispose();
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

	protected final int fontSizeForCellSize(int cellSize) {
		return SquidPanelBuilder.fontSizeForCellSize(cellSize);
	}

	protected final boolean hasFontOfSize(int sz) {
		return SquidPanelBuilder.hasFontOfSize(sz);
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

	private static Stage buildStage() {
		return new Stage(new ScreenViewport());
	}

	/**
	 * @param panelWidth
	 *            The panel width, in number of cells.
	 * @param panelHeight
	 *            The panel height, in number of cells.
	 * @return A freshly brewed panel.
	 */
	public SquidPanel buildSquidPanel(int panelWidth, int panelHeight) {
		return SquidPanelBuilder.buildByCells(panelWidth, panelHeight, sizeManager.cellWidth,
				sizeManager.cellHeight);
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
		public final Global global;
		public final Coord screenSize;
		public final int desiredMapCellSize;
		public final List<IPlayerInput> players;

		public final HColorCenter<Color> colorCenter;

		public GDXGameInput(String title, Global global, Coord screenSize, int desiredMapCellSize,
				List<IPlayerInput> players, HColorCenter<Color> colorCenter) {
			this.screenSize = screenSize;
			this.global = global;
			this.title = title;
			this.desiredMapCellSize = desiredMapCellSize;
			this.players = players;
			this.colorCenter = colorCenter;
		}

	}
}
