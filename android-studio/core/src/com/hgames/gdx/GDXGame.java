package com.hgames.gdx;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.input.GestureDetector.GestureListener;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.input.GameGestureListener;
import com.hgames.gdx.input.HInputListener;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.gdx.panel.StatusPanel;
import com.hgames.gdx.screen.AbstractMenuScreen;
import com.hgames.gdx.screen.GameScreen;
import com.hgames.gdx.screen.GameScreen.ScreenKind;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.KeysInterpretation;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.DrawOptions;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.panel.AbstractInfoPanel;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.Save;
import com.hgames.shared.scheduling.IEvent;

import squidpony.IFilter;
import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ActorPanel;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;
import squidpony.squidgrid.gui.gdx.Filters;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;
import squidpony.squidgrid.gui.gdx.TextPanel;
import squidpony.squidmath.Coord;

/**
 * The GDX implementation of {@link Game}.
 *
 * @author smelC
 */
public final class GDXGame extends Game<Color> {

	/** The containing screen */
	public final GameScreen gameScreen;

	protected Stage stage = buildStage();

	/* @Nullable */
	SquidPanel mapBGPanel;

	/* @Nullable */
	SquidPanel mapFGPanel;

	protected/* @Nullable */SquidPanel mapLightsPanelUnderFow;

	protected/* @Nullable */SquidPanel mapLightsPanel;

	/* @Nullable */
	SquidPanel mapFowPanel;

	protected Group mapGroup;

	/** The panel backing the info area */
	protected/* @Nullable */ActorPanel<Color> infoAP;

	@SuppressWarnings("hiding")
	protected/* @Nullable */StatusPanel<Color> statusPanel;

	public final RenderingNeeds rNeeds = new RenderingNeeds(false, true, true, true);

	protected InputProcessor inputProcessor;

	protected final MenusManager menus;

	protected double perlinCounter = 0d;

	public GDXGame(GameScreen gameScreen, GameInput<Color> gi, /* @Nullable */Save<Color> save)
			throws UnbuildableLevel {
		super(gi, save);

		this.gameScreen = gameScreen;

		final GameInputProcessor ip = new GameInputProcessor(this, new GDXKeysInterpretation());
		final GestureListener gl = new GameGestureListener(this);

		this.inputProcessor = new InputMultiplexer(new AnywhereInputProcessor(gameScreen),
				new GestureDetector(gl), ip);

		this.menus = new MenusManager(this);
	}

	/**
	 * @param save
	 *            Whether the game was loaded.
	 */
	public void go(boolean save) {
		/* This call requires the players to be created */
		for (IAnimateElement player : players)
			buildAllPanels(player);

		putMapsForPlayers(true);

		initLayout();

		for (IAnimateElement player : players) {
			putStatusPanel(player, true, true);
			if (save)
				writeInInfoPanel(global.messages.welcomeBackToDepth(player.getLevel().depth), null);
		}
	}

	@Override
	public void putMapsForPlayers(boolean fow, boolean perlin) {
		/*
		 * Incude dead players, useful when player just got killed, and map is
		 * updated after monster turn.
		 */
		/* FIXME CH PERS */
		for (IAnimateElement player : getPlayers(false)) {
			final Level<?> level = player.getLevel();
			if (level != null) {
				final Set<IAnimateElement> set = new HashSet<>();
				set.add(player);
				level.computePlayersFOV(set);
			}
		}
		/* else weird */

		super.putMapsForPlayers(fow, perlin);
	}

	@Override
	public void putMaps(boolean fow, DrawOptions opts) {
		super.putMaps(fow, opts);
		rNeeds.stage |= true;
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
			rNeeds.stage = true;
		}

		if (menus.extraScreen != null) {
			if (menus.extraScreen instanceof AbstractMenuScreen
					&& ((AbstractMenuScreen) menus.extraScreen).isActing())
				menus.extraScreen.render(delta);
			return;
		}

		/* Now the usual cases */

		if (rNeeds.pendingResize) {
			/* Repaint everything in black */
			Global.log(Tags.RENDER, "A pending resize is being processed, repainting the screen black");
			Gdx.gl.glClearColor(0, 0, 0, 1);
			Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
			rNeeds.pendingResize = false;

			rNeeds.setAllExceptResize(true);
		}

		if (rNeeds.margin) {
			Global.logIfDebug(Tags.RENDER, "Rendering margins");
			putMargins();
			rNeeds.margin = false;
		}

		if (rNeeds.infoPanel) {
			Global.logIfDebug(Tags.RENDER, "Putting info panel");
			infoPanel.put();
		}

		final Level<Color> current = getCurrentLevel();
		if (current != null) {
			/* Do stuff that needs to be done at each frame: render liquids */
			final Set<Coord> perlinSensitive = current.getPerlinAffectedCells();
			if (!perlinSensitive.isEmpty() && !players.isEmpty()) {
				perlinCounter += delta * 15;
				final boolean upd = current.updatePerlinSensitiveData(global, perlinCounter, players.get(0));
				if (upd) {
					putMapsForPlayers(true, !rNeeds.stage);
					/* Schedule update */
					rNeeds.stage |= true;
				}
			}
		}

		if (rNeeds.hasSomething()) {
			Global.logIfDebug(Tags.RENDER, "Drawing the Stage");
			stage.draw();
			rNeeds.setAllExceptResize(false);

			if (menus.extraPanel != null) {
				if (menus.extraPanel instanceof ButtonsPanel<?>)
					((ButtonsPanel<?>) menus.extraPanel).putButtonsMarginsAndBorder();
				else if (menus.extraPanel instanceof TextPanel<?>)
					((TextPanel<?>) menus.extraPanel).putBorder();
				else
					Global.log(Tags.MENUS, "Unrecognized type in GDXGame::render(float): "
							+ menus.extraPanel.getClass().getSimpleName());
			}

			statusPanel.drawPowerButton(stage.getBatch());

			putMarginsWithinStage(null);
		}
	}

	public void resume() {
		render(0L);
	}

	@Override
	public void handleLoosing() {
		handle(GameScreen.ScreenKind.LOSS);
	}

	@Override
	public void handleWinning() {
		handle(GameScreen.ScreenKind.WIN);
	}

	private void handle(final GameScreen.ScreenKind next) {
		if (rNeeds.hasSomething()) {
			/* Flush */
			render(0L);
		}

		gameScreen.ipd.destroyCurrentSave();

		final float duration = 1.5f;

		final Color color = next == ScreenKind.LOSS ? colorCenter.getBlack() : colorCenter.getWhite();

		final int hcells = sizeManager.getVisibleHorizontalCellsOfMap();
		final int vcells = sizeManager.getVisibleVerticalCellsOfMap();
		for (int x = 0; x < hcells; x++) {
			for (int y = 0; y < vcells; y++)
				mapLightsPanel.fade(x, y, color, duration);
		}

		mapBGPanel.addAction(Actions.delay(duration, Actions.run(new Runnable() {
			@Override
			public void run() {
				GDXGame.this.quit(next);
			}
		})));
	}

	/**
	 * Method to call to quit this game, without saving or anything.
	 * 
	 * @param next
	 *            The screen to show afterwards.
	 */
	public void quit(GameScreen.ScreenKind next) {
		gameScreen.next = next;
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
	public boolean tryMove(IAnimateElement e, Direction d) {
		final boolean player = e.isPlayer();

		if (player)
			menus.clearExtraPanel();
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
	public void apply(/* @Nullable */RenderingNeeds rn) {
		if (rn != null)
			rNeeds.or(rn);
	}

	/**
	 * Method that plays until the turn of a player.
	 */
	public void playUntilPlayerTurn() {
		if (!menus.isRunicsMenuOpen())
			menus.clearExtraPanel();
		/*
		 * else the runics menu is opened, because the player stepped on a runic
		 * during its last run. This triggered opening of the menu, but it is
		 * the monster's turn now, and the player will dispatch the menu at its
		 * turn. Hence not dispatching now.
		 */

		while (!isLost()) {
			scheduler.playBeforePlayerTurn();
			if (scheduler.isPlayerTurnNext()) {
				final IAnimateElement ae = scheduler.getPlayerWhoseTurnIsNext();
				prePlayerTurn(ae);
				return;
			}
		}
	}

	@Override
	public void writeInInfoPanel(String s, /* @Nullable */Color color) {
		writeInInfoPanel(IColoredString.Impl.create(s, color));
	}

	@Override
	public void writeInInfoPanel(IColoredString<Color> cs) {
		if (super.infoPanel == null) {
			Global.logger.log(Tags.GAME, "Cannot write message: '" + cs.present()
					+ "', because I'm initializing. This is not a bug.");
			return;
		}

		final boolean written = super.infoPanel.write(cs);
		rNeeds.infoPanel |= written;
	}

	@Override
	public final boolean hasFontForCellOfSize(int cellSize) {
		return getPanelBuilder().hasFontForCellOfSize(cellSize);
	}

	@Override
	public IGameMenusManager getMenusManager() {
		return menus;
	}

	@Override
	public KeysInterpretation getKeysInterpretation() {
		return new GDXKeysInterpretation();
	}

	public void handleCellSizeOffset(Boolean offset) {
		/* Change size */
		final SizeManager novel = sizeManager.clone(offset);

		handleDisplayChange(novel);

		/* Rewrite preferences */
		{
			/* @Nullable */
			HProperties preferences = gameScreen.ipd.getPreferences();
			if (preferences == null)
				/* No preferences yet */
				preferences = gameScreen.ipd.getEmptyProperties();
			preferences.setProperty(IPlatformDependent.Impl.DESIRED_CELL_SIZE,
					String.valueOf(sizeManager.cellHeight));
			/* Write them */
			gameScreen.ipd.writePreferences(preferences);
		}
	}

	/**
	 * @param cellSize
	 *            A valid size.
	 */
	public void handleCellSize(int cellSize) {
		handleDisplayChange(sizeManager.changeCellSize(cellSize));
	}

	public void handleResize(int width, int height) {
		handleDisplayChange(sizeManager.changeScreenSize(width, height));
	}

	private void handleDisplayChange(SizeManager novel) {
		/* To repaint everything black */
		rNeeds.setAll(true);

		/* Cleanup existing state */
		stage.dispose();

		mapBGPanel = null;
		mapFGPanel = null;
		mapLightsPanelUnderFow = null;
		mapFowPanel = null;
		mapLightsPanel = null;

		/* It got disposed by 'stage.dispose()' */
		menus.extraPanel = null;
		stage.setKeyboardFocus(null);

		/* Change size */
		sizeManager = novel;

		gameScreen.setCellSize(sizeManager.cellHeight);

		/* Build new state */
		stage = buildStage();

		super.handleSizeManagerChange();

		initLayout();

		putMapsForPlayers(true);
	}

	/**
	 * @return A {@link TextCellFactory} with a font used by the map, if any.
	 */
	public TextCellFactory getAlreadyAllocatedTCF() {
		if (mapBGPanel != null)
			return mapBGPanel.getTextCellFactory();
		else if (mapFGPanel != null)
			return mapFGPanel.getTextCellFactory();
		else if (mapLightsPanelUnderFow != null)
			return mapLightsPanelUnderFow.getTextCellFactory();
		else if (mapFowPanel != null)
			return mapFowPanel.getTextCellFactory();
		else if (mapLightsPanel != null)
			return mapLightsPanel.getTextCellFactory();
		else
			return null;
	}

	@Override
	public void setColorFilter(com.hgames.shared.IGame.ColorFilterKind cfk) {
		final HColorCenter<Color> novel;
		if (colorCenter.hasFilter(cfk))
			/* Color center doesn't change */
			novel = colorCenter;
		else {
			IFilter<Color> filter = null;
			if (cfk != null) {
				switch (cfk) {
				case MONOCHROMATIC:
					filter = new Filters.GrayscaleFilter();
					break;
				}
				if (filter == null)
					throw Utils.newUnmatchedISE(cfk);
			}
			novel = colorCenter.withFilter(filter);
		}

		this.colorCenter = novel;
		for (Level<Color> lvl : toSchedule)
			lvl.setColorCenter(novel);
		if (mapBGPanel != null)
			mapBGPanel.setColorCenter(novel);
		if (mapFGPanel != null)
			mapFGPanel.setColorCenter(novel);
		if (mapLightsPanelUnderFow != null)
			mapLightsPanelUnderFow.setColorCenter(novel);
		if (mapLightsPanel != null)
			mapLightsPanel.setColorCenter(novel);
		if (mapFowPanel != null)
			mapFowPanel.setColorCenter(novel);
		if (infoAP != null)
			infoAP.setColorCenter(novel);
		if (statusPanel != null)
			statusPanel.setColorCenter(novel);
	}

	@Override
	protected ISquidPanel<Color> buildMapPanel(MapPanels.Kind kind, int width, int height) {
		final SquidPanel sp = buildSquidPanel(width, height, getAlreadyAllocatedTCF());
		switch (kind) {
		case BG:
			mapBGPanel = sp;
			break;
		case FG:
			mapFGPanel = sp;
			break;
		case LIGHTS_UNDER_FOW:
			mapLightsPanelUnderFow = sp;
			break;
		case FOW:
			mapFowPanel = sp;
			break;
		case LIGHTS:
			mapLightsPanel = sp;
			break;
		}
		return sp;
	}

	@Override
	protected AbstractInfoPanel<Color> buildInfoPanel() {
		final int height = sizeManager.cellHeight;
		final String fontname = "libertinage-" + height + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname,
				BitmapFont.class);
		gameScreen.assetManager.load(descriptor);
		gameScreen.assetManager.finishLoading();
		final BitmapFont font = gameScreen.assetManager.get(descriptor);
		infoAP = new ActorPanel<Color>(font, sizeManager.getInfoPanelPixelsWidth(),
				sizeManager.getInfoPanelPixelsHeight(),
				Global.DEBUG ? colorCenter.get(20, 20, 20) : colorCenter.getBlack(), colorCenter.getWhite());
		final Coord bl = sizeManager.getInfoPanelBottomLeft();
		infoAP.setPosition(bl.x, bl.y);
		infoAP.setYOffset(-(height / 4) - (32 < height ? 1 : 0));
		// System.out.println("Set position of ActorPanel: " + bl.x + "," +
		// bl.y);
		return new InfoPanel(this, infoAP);
	}

	@Override
	protected IStatusPanel buildStatusPanel(int width, int height) {
		statusPanel = new StatusPanel.Concrete(this, getPlayers(false).get(0));
		return statusPanel;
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
		final ShapeRenderer renderer = createMarginsRenderer();
		if (0 < sizeManager.botMargin)
			renderer.rect(0, 0, sizeManager.screenWidth, sizeManager.botMargin);
		putMarginsWithinStage(renderer);
		if (0 < sizeManager.topMargin)
			renderer.rect(0,
					sizeManager.getInfoPanelBottomLeft().y
							+ (sizeManager.getInfoPanelVerticallCells(true) * sizeManager.cellHeight),
					sizeManager.screenWidth, sizeManager.topMargin);
		if (0 < sizeManager.leftMargin)
			renderer.rect(0, 0, sizeManager.leftMargin, sizeManager.screenHeight);
		if (0 < sizeManager.rightMargin)
			renderer.rect(
					sizeManager.leftMargin
							+ (sizeManager.getVisibleHorizontalCellsOfMap() * sizeManager.cellWidth),
					0, sizeManager.rightMargin, sizeManager.screenHeight);
		renderer.end();
		renderer.dispose();
	}

	private ShapeRenderer createMarginsRenderer() {
		final ShapeRenderer renderer = new ShapeRenderer();
		renderer.begin(ShapeType.Filled);
		renderer.setColor(Global.DEBUG ? colorCenter.get(30, 30, 30) : colorCenter.getBlack());
		return renderer;
	}

	private void putMarginsWithinStage(/* @Nullable */ ShapeRenderer sr) {
		final ShapeRenderer renderer = sr == null ? createMarginsRenderer() : sr;
		if (0 < sizeManager.statusPanelMapMarginHeight)
			renderer.rect(0, (sizeManager.getMapBottomLeft().y - sizeManager.statusPanelMapMarginHeight) + 1,
					sizeManager.screenWidth, sizeManager.statusPanelMapMarginHeight);
		if (0 < sizeManager.mapInfoPanelMarginHeight) {
			final Coord bl = sizeManager.getInfoPanelBottomLeft();
			renderer.rect(0, bl.y - sizeManager.mapInfoPanelMarginHeight, sizeManager.screenWidth,
					sizeManager.mapInfoPanelMarginHeight);
		}
		if (sr == null) {
			/* The renderer was created by this method */
			renderer.end();
			renderer.dispose();
		}
	}

	@Override
	public void putStatusPanel(IAnimateElement player, boolean playerPart, boolean monstersPart) {
		if (playerPart)
			statusPanel.putPlayerPart();
		if (monstersPart)
			putRightPartInStatusPanel(player);
	}

	private boolean hasActiveAnimations() {
		return mapBGPanel.hasActiveAnimations() || mapFGPanel.hasActiveAnimations()
				|| mapLightsPanelUnderFow.hasActiveAnimations() || mapFowPanel.hasActiveAnimations()
				|| mapLightsPanel.hasActiveAnimations();
	}

	private void initLayout() {
		final HInputListener hip;
		{
			mapGroup = new Group();

			/* At the bottom left */
			final Coord mapBottomLeft = sizeManager.getMapBottomLeft();
			mapGroup.setPosition(mapBottomLeft.x, mapBottomLeft.y);

			mapGroup.addActorAt(0, mapBGPanel);
			mapGroup.addActorAt(1, mapFGPanel);
			mapGroup.addActorAt(2, mapLightsPanelUnderFow);
			mapGroup.addActorAt(3, mapFowPanel);
			mapGroup.addActorAt(4, mapLightsPanel);

			hip = MapInputListener.create(this);
			mapGroup.addListener(MapInputListener.create(this));

			stage.addActor(mapGroup);
		}

		{
			Coord infoPanelBottomLeft = sizeManager.getInfoPanelBottomLeft();
			infoAP.setPosition(infoPanelBottomLeft.x, infoPanelBottomLeft.y);

			((InfoPanel) infoPanel).setMapListener(hip.getDelegate());

			stage.addActor(infoAP);
		}

		{
			final Coord statusPanelBottomLeft = sizeManager.getStatusPanelBottomLeft();
			statusPanel.setPosition(statusPanelBottomLeft.x, statusPanelBottomLeft.y);

			statusPanel.setMapListener(hip.getDelegate());

			stage.addActor(statusPanel);
		}

		rNeeds.stage = true;
		rNeeds.margin = true;

		postProcessPanels();
	}

	private void postProcessPanels() {
		for (IAnimateElement player : getPlayers(true)) {
			if (player.getAttributes().hasEffect(TemporaryEffectKind.MONOCHROMATISM)) {
				setColorFilter(ColorFilterKind.MONOCHROMATIC);
				break;
			}
		}
	}

	private IPanelBuilder getPanelBuilder() {
		if (gameScreen == null) {
			/*
			 * Should not happen, but harmless (it'st just that we aren't using
			 * the AssetManager).
			 */
			Global.logger.log(SquidTags.LAYOUT, "Unexpected state in GDXGame#getPanelBuilder, recovering...");
			return new HPanelBuilder(colorCenter, null);
		} else
			return gameScreen.getPanelbuilder();
	}

	private static Stage buildStage() {
		return new Stage(new ScreenViewport());
	}

	/**
	 * @param panelWidth
	 *            The panel width, in number of cells.
	 * @param panelHeight
	 *            The panel height, in number of cells.
	 * @param cellWidth
	 *            The cell width to use, or something negative to let this
	 *            method choose.
	 * @param cellHeight
	 *            The cell height to use, or something negative to let this
	 *            method choose.
	 * @param tcf
	 *            The {@link TextCellFactory} to use, or {@code null} if none.
	 * @return A freshly brewed panel.
	 */
	public SquidPanel buildSquidPanel(int panelWidth, int panelHeight, int cellWidth, int cellHeight,
			/* @Nullable */ TextCellFactory tcf) {
		final int cw = cellWidth < 0 ? sizeManager.cellWidth : cellWidth;
		final int ch = cellHeight < 0 ? sizeManager.cellHeight : cellHeight;
		return getPanelBuilder().buildByCells(panelWidth, panelHeight, cw, ch, tcf);
	}

	public SquidPanel buildSquidPanel(int panelWidth, int panelHeight, /* @Nullable */TextCellFactory tcf) {
		return buildSquidPanel(panelWidth, panelHeight, -1, -1, tcf);
	}

}
