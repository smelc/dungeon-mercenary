package com.hgames.gdx;

import java.util.List;
import java.util.Properties;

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
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.input.HInputListener;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.gdx.panel.AddRunicPanel;
import com.hgames.gdx.panel.InventoryPanel;
import com.hgames.gdx.panel.SquidPanelBuilder;
import com.hgames.gdx.panel.StatusPanel;
import com.hgames.gdx.screen.AbstractScreen;
import com.hgames.gdx.screen.ResumeSaveQuitScreen;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.panel.AbstractInfoPanel;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.scheduling.IEvent;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * The GDX implementation of {@link Game}.
 *
 * @author Clément Hurlin
 */
public final class GDXGame extends Game<Color> {

	/** The containing screen */
	protected final AbstractScreen<Color> gameScreen;

	protected Stage stage = buildStage();

	@Nullable
	SquidPanel mapBGPanel;

	@Nullable
	SquidPanel mapFGPanel;

	protected @Nullable SquidPanel mapLightsPanel;

	@Nullable
	SquidPanel mapFowPanel;

	/** The panel backing {@link #infoPanel}. */
	protected @Nullable SquidPanel infoPanelBacker;

	protected @Nullable StatusPanel<Color> statusPanel;

	public final RenderingNeeds rNeeds = new RenderingNeeds();

	protected int nextLayerIndex;

	/**
	 * The extra being displayed now, if any. For the moment, it can be an
	 * {@link InventoryPanel} or a {@link AddRunicPanel}. If a new type is
	 * added, then every place marked "(ExtraPanelExtend)" should be checked.
	 */
	protected Actor extraPanel = null;

	protected InputProcessor inputProcessor;

	/** The resume/save/quit screen, if being shown */
	protected ResumeSaveQuitScreen rsqs;

	public GDXGame(AbstractScreen<Color> gameScreen, GDXGameInput gi) {
		super(new GameInput<Color>(gi.title, gi.stable, gi.global, gi.screenSize, gi.desiredMapCellSize,
				gi.colorCenter, new AMALevelGenerator(gi.stable, gi.global), gi.players));

		this.gameScreen = gameScreen;

		this.inputProcessor = new GDXInputProcessor(this, new GDXKeysInterpretation());
	}

	public void go() {
		for (IAnimateElement player : players)
			scheduler.schedule(buildPlayerTurnEvent(player));

		putMaps(true);

		initLayout();
	}

	@Override
	public void putMaps(boolean fow) {
		super.putMaps(fow);
		rNeeds.global = true;
	}

	/**
	 * @param delta
	 *            The time in seconds since the last render.
	 */
	public void render(float delta) {
		/* Special cases */
		if (!pendingAnimations.isEmpty()) {
			/* Do animations */
			new AnimationsPerformer(this, pendingAnimations).doIt();
			pendingAnimations.clear();
			return;
		}

		if (hasActiveAnimations()) {
			stage.act();
			rNeeds.global = true;
		}

		if (rsqs != null) {
			if (rsqs.isActing())
				rsqs.render(delta);
			return;
		}

		/* Now the usual cases */

		if (rNeeds.pendingResize) {
			/* Repaint everything in black */
			Gdx.gl.glClearColor(0, 0, 0, 1);
			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			rNeeds.pendingResize = false;

			rNeeds.global = true;
			rNeeds.margin = true;
			rNeeds.statusPanel = true;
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

		if (rNeeds.extraPanel && extraPanel != null) {
			final Actor sub;

			if (extraPanel instanceof InventoryPanel)
				sub = ((InventoryPanel) extraPanel).getSubPanel();
			else
				sub = null;

			final Batch batch = stage.getBatch();
			batch.begin();
			if (sub == null)
				extraPanel.draw(batch, 0);
			else
				/* Draw only sub one */
				sub.draw(batch, 0);
			batch.end();
			rNeeds.extraPanel = false;
		}

		if (rNeeds.statusPanel) {
			statusPanel.putPlayerPart();
			rNeeds.statusPanel = false;
		}

		if (drawStage) {
			stage.draw();

			if (isRunicsMenuOpen())
				/* Because they just got erased */
				((AddRunicPanel) extraPanel).putButtonsMarginsAndBorder();
		}
	}

	public void pause() {
		if (rsqs != null)
			rsqs.dispose();

		clearExtraPanel();
	}

	public void resume() {
		rNeeds.pendingResize = true;
		render(0L);
	}

	@Override
	public void handleLoosing() {
		if (rNeeds.hasSomething()) {
			/* Flush */
			render(0L);
		}

		final float duration = 1.5f;

		final int hcells = sizeManager.getVisibleHorizontalCellsOfMap();
		final int vcells = sizeManager.getVisibleVerticallCellsOfMap();
		for (int x = 0; x < hcells; x++) {
			for (int y = 0; y < vcells; y++)
				mapLightsPanel.fade(x, y, colorCenter.getBlack(), duration);
		}

		mapBGPanel.addAction(Actions.delay(duration, Actions.run(new Runnable() {
			@Override
			public void run() {
				GDXGame.this.quit();
			}
		})));
	}

	/**
	 * Method to call to quit this game, without saving or anything.
	 */
	public void quit() {
		gameScreen.dispose();
	}

	public InputProcessor getInputProcessor() {
		return inputProcessor;
	}

	public RenderingNeeds getRenderingNeeds() {
		return rNeeds;
	}

	public Stage getStage() {
		return stage;
	}

	@Override
	public void openInventory(IAnimateElement player) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			/* Nothing to do */
			return;

		clearExtraPanel();

		final List<InventoryItemDisplay<Color>> content = InventoryItemDisplay.transform(colorCenter,
				inventory.present(colorCenter, global.messages));

		/* -1 to always be able to put a margin */
		final int maxWidth = sizeManager.getVisibleHorizontalCellsOfMap() - 1;
		final int maxHeight = sizeManager.getVisibleVerticallCellsOfMap() - 1;

		/* Push the new panels */
		final InventoryPanel inventoryPanel = new InventoryPanel(this, maxWidth, maxHeight, content);
		final Coord mapBottomLeft = sizeManager.getMapBottomLeft();

		final Coord marginLessCellSize = inventoryPanel.getMarginLessSizeInCells();
		final int xpos;
		final int ypos;
		/*
		 * We want the inventory to be aligned in the map's top left corner
		 * (margins included) We do not check the y coordinate, as we scroll if
		 * the inventory is too high.
		 */
		int ydiff = maxHeight - marginLessCellSize.y;
		if (ydiff < 0)
			ydiff = 0;
		final int yup = ydiff * sizeManager.cellHeight;
		inventoryPanel.setBorderSize(sizeManager.cellWidth / 2);
		xpos = mapBottomLeft.x + sizeManager.cellWidth;
		ypos = mapBottomLeft.y + yup;

		/* The position set does not account for margins */
		inventoryPanel.setPosition(xpos, ypos);

		inventoryPanel.draw(colorCenter, sizeManager);

		/* Color the background, must be done after draw() */
		inventoryPanel.fillBG(colorCenter.getInventoryBackgroundColor());

		stage.addActor(inventoryPanel);
		extraPanel = inventoryPanel;
		stage.setKeyboardFocus(extraPanel);
	}

	@Override
	public void openRunicsMenu(IAnimateElement player, IRunic toPut, Coord where) {
		if (extraPanel != null)
			/* Weird */
			return;

		final AddRunicPanel arp = new AddRunicPanel(this, player, toPut, where);
		extraPanel = arp;
		stage.setKeyboardFocus(extraPanel);
		arp.borderMargin = sizeManager.cellWidth / 4;

		/*
		 * Do not put margins yet, because 'bp' position isn't set (see call to
		 * setPosition below)
		 */
		arp.putAll(true, false);
		rNeeds.extraPanel = true;

		final Coord mapBottomLeft = sizeManager.getMapBottomLeft();

		/*
		 * Align to top-left of map (with a 1-cell offset), like the inventory
		 */
		final int xpos = mapBottomLeft.x + sizeManager.cellWidth;
		final int yup = (sizeManager.getVisibleVerticallCellsOfMap() - 1 - arp.getVCells())
				* sizeManager.cellHeight;
		final int ypos = mapBottomLeft.y + yup;
		extraPanel.setPosition(xpos, ypos);

		arp.putButtonsMarginsAndBorder();

		stage.addActor(extraPanel);
	}

	@Override
	public void openResumeSaveQuitMenu(final Direction d) {
		if (rsqs != null)
			/* Nothing to do */
			return;

		rsqs = new ResumeSaveQuitScreen(gameScreen.toScreenInput(), stage, this) {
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
					GDXGame.this.quit();
				}
			}
		};
	}

	@Override
	public boolean tryMove(IAnimateElement e, Direction d) {
		final boolean player = e.isPlayer();

		if (player)
			clearExtraPanel();
		/*
		 * else, it is the monster turns; but the player's last move triggered
		 * opening a menu that he'll have to dispatch in its next turn (for
		 * example the 'add runics' menu).
		 */

		final boolean consume = super.tryMove(e, d);

		if (player && consume && !e.isDead())
			scheduler.popAndReschedulePlayerTurn();
		/*
		 * else if it's not a monster, the scheduler is affected differently by
		 * the caller
		 */

		return consume;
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
	public IAnimateElement getPlayerWhoseTurnIsNext() {
		return scheduler.getPlayerWhoseTurnIsNext();
	}

	@Override
	public boolean isInventoryOpen() {
		return extraPanel instanceof InventoryPanel;
	}

	@Override
	public boolean isRunicsMenuOpen() {
		return extraPanel instanceof AddRunicPanel;
	}

	public void closeInventory() {
		clearExtraPanel();
	}

	public void closeRunicsMenu() {
		clearExtraPanel();
	}

	/**
	 * Take {@code rn} into account for the next call to {@link #render(float)}.
	 * 
	 * @param rn
	 */
	public void apply(RedrawNeeds rn) {
		rNeeds.extraPanel |= rn.infoPanel;
		rNeeds.global |= rn.map;
		if (rn.infoPanel)
			putInfoPanel();
		rNeeds.statusPanel |= rn.statusPanel;
	}

	/**
	 * Method that plays until the turn of a player.
	 */
	void playUntilPlayerTurn() {
		if (!isRunicsMenuOpen())
			clearExtraPanel();
		/*
		 * else the runics menu is opened, because the player stepped on a runic
		 * during its last run. This triggered opening of the menu, but it is
		 * the monster's turn now, and the player will dispatch the menu at its
		 * turn. Hence not dispatching now.
		 */

		while (!isLost()) {
			scheduler.playBeforePlayerTurn();
			if (scheduler.isPlayerTurnNext()) {
				prePlayerTurn(scheduler.getPlayerWhoseTurnIsNext());
				return;
			}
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
		rNeeds.extraPanel = true;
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
	public void writeInInfoPanel(IColoredString<Color> cs) {
		if (cs.length() == 0)
			return;
		/* FIXME CH Yeah imprecise... */
		final Color c = cs.colorAt(0);
		writeInInfoPanel(cs.toString(), c);
	}

	@Override
	public final boolean hasFontForCellOfSize(int cellSize) {
		return SquidPanelBuilder.hasFontForCellOfSize(cellSize);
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

		/* It got disposed by 'stage.dispose()' */
		extraPanel = null;
		stage.setKeyboardFocus(null);

		/* Change size */
		sizeManager = sizeManager.clone(offset);

		gameScreen.setCellSize(sizeManager.cellHeight);

		{
			@Nullable
			Properties preferences = gameScreen.ipd.getPreferences();
			if (preferences == null)
				/* No preferences yet */
				preferences = new Properties();
			preferences.setProperty(IPlatformDependent.Impl.DESIRED_CELL_SIZE,
					String.valueOf(sizeManager.cellHeight));
			/* Write them */
			gameScreen.ipd.writePreferences(preferences);
		}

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
	protected AbstractInfoPanel<Color> buildInfoPanel(int width, int height) {
		infoPanelBacker = buildSquidPanel(width, height);
		return new InfoPanel(this, infoPanelBacker);
	}

	@Override
	protected IStatusPanel buildStatusPanel(int width, int height) {
		statusPanel = new StatusPanel.Concrete(this, getPlayers(false).get(0));
		return statusPanel;
	}

	protected void clearExtraPanel() {
		if (extraPanel == null)
			/* Nothing to do */
			return;

		final Array<Actor> actors = stage.getActors();

		if (extraPanel instanceof InventoryPanel) {
			/* Specific stuff */
			final Actor subPanel = ((InventoryPanel) extraPanel).getSubPanel();
			if (subPanel != null)
				/* Yes, MUST be done like this. Don't change it you fool */
				actors.removeValue(subPanel, true);
		}

		/* Generic stuff */
		actors.removeValue(extraPanel, true);
		extraPanel = null;
		stage.setKeyboardFocus(null);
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

	private boolean hasActiveAnimations() {
		return mapBGPanel.hasActiveAnimations() || mapFGPanel.hasActiveAnimations()
				|| mapFowPanel.hasActiveAnimations() || mapLightsPanel.hasActiveAnimations();
	}

	private void initLayout() {
		final HInputListener hip;
		{
			final Group mapGroup = new Group();

			/* At the bottom left */
			final Coord mapBottomLeft = sizeManager.getMapBottomLeft();
			mapGroup.setPosition(mapBottomLeft.x, mapBottomLeft.y);

			mapGroup.addActorAt(0, mapBGPanel);
			mapGroup.addActorAt(1, mapFGPanel);
			mapGroup.addActorAt(2, mapLightsPanel);
			mapGroup.addActorAt(3, mapFowPanel);

			hip = MapInputListener.create(this);
			mapGroup.addListener(MapInputListener.create(this));

			stage.addActor(mapGroup);
		}

		{
			/* Yep a group, otherwise setPosition does not work */
			final Group g = new Group();
			Coord infoPanelBottomLeft = sizeManager.getInfoPanelBottomLeft();
			g.setPosition(infoPanelBottomLeft.x, infoPanelBottomLeft.y);
			g.addActorAt(4, infoPanelBacker);

			((InfoPanel) infoPanel).setMapListener(hip.getDelegate());

			stage.addActor(g);
		}

		{
			/* Same remark as above ? */
			final Group g = new Group();
			final Coord statusPanelBottomLeft = sizeManager.getStatusPanelBottomLeft();
			g.setPosition(statusPanelBottomLeft.x, statusPanelBottomLeft.y);
			g.addActorAt(5, statusPanel);

			statusPanel.setMapListener(hip.getDelegate());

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
		return new SquidPanelBuilder(colorCenter).buildByCells(panelWidth, panelHeight, sizeManager.cellWidth,
				sizeManager.cellHeight);
	}

	/**
	 * @author Clément Hurlin
	 */
	public static final class RenderingNeeds {

		public boolean pendingResize;
		public boolean global;
		public boolean margin = true;
		public boolean extraPanel;
		public boolean statusPanel;

		void needEverything() {
			this.global = true;
			this.margin = true;
			this.extraPanel = true;
			this.statusPanel = true;
		}

		boolean hasSomething() {
			return pendingResize || global || margin || extraPanel || statusPanel;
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
		public final RNG stable;
		public final Global global;
		public final Coord screenSize;
		public final int desiredMapCellSize;
		public final List<IPlayerInput> players;

		public final HColorCenter<Color> colorCenter;

		public GDXGameInput(String title, RNG stable, Global global, Coord screenSize, int desiredMapCellSize,
				List<IPlayerInput> players, HColorCenter<Color> colorCenter) {
			this.screenSize = screenSize;
			this.stable = stable;
			this.global = global;
			this.title = title;
			this.desiredMapCellSize = desiredMapCellSize;
			this.players = players;
			this.colorCenter = colorCenter;
		}

	}
}
