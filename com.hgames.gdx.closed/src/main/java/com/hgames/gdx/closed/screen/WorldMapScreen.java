package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.messages.IMessages;
import com.hgames.core.persistent.Save;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.player.Class;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.player.Players;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.world.WorldMap;
import com.hgames.core.world.WorldTile;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.actor.RosaceActor;
import com.hgames.gdx.closed.actor.RosaceActor.RosaceActorStyle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TileToTextureRegion;
import com.hgames.gdx.closed.assets.TilesMapping;
import com.hgames.gdx.closed.assets.TilesMapping.Bucket;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.menus.MenusManager;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.widget.OKPanel;
import com.hgames.gdx.closed.widget.TextAndChoicesPanel;
import com.hgames.gdx.closed.widget.TextAndChoicesPanel.TextAndChoicesStyle;
import com.hgames.gdx.closed.widget.YesNoPanel;
import com.hgames.gdx.closed.world.WorldMapActor;
import com.hgames.gdx.closed.world.WorldMapActor.WorldMapActorStyle;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * @author smelC
 */
public final class WorldMapScreen<I extends ILevelIdentifier> extends AbstractScreen<I, Color> {

	/** Whether to go back */
	protected boolean back = false;
	/** The dungeon to enter (setting to non-null will cause disposing) */
	protected /* @Nullable */ I dungeon;

	protected boolean needSave = false;

	protected /* @Nullable */ WorldMapActor<I> worldMap;
	protected /* @Nullable */ RosaceActor rosace;
	protected /* @Nullable */ MenusManager menus;
	protected final TilesMapping mapping;
	protected int mapWidthInCells;
	protected int mapHeightInCells;

	/** it's either null or {@link Save#isWorldOnly()} doesn't hold */
	protected final /* @Nullable */ Save<I, Color> save;
	protected final WorldSave wsave;

	private static final int MAP_CELL_SIZE = 24;

	public WorldMapScreen(ScreenInput<I, Color> si, /* @Nullable */ Save<I, Color> save,
			/* @Nullable */ WorldSave wsave) {
		super(si);
		this.mapping = getAssetManager().getTilesMapping(HAssetManager.WORLDMAP_MAPPING_FILE, false);
		this.save = save == null || save.isWorldOnly() ? null : save;
		/* Take WorldSave from Save if available, otherwise initialize it */
		final boolean alloc;
		if (wsave == null) {
			if (save == null || save.wsave == null) {
				this.wsave = new WorldSave();
				alloc = true;
			} else {
				this.wsave = save.wsave;
				alloc = false;
			}
		} else {
			this.wsave = wsave;
			alloc = false;
		}
		assert isValidSave(save);
		prepareSave(save);
		assert this.wsave != null;
		this.needSave = alloc; /* Because WorldMap will have filled wsave with initial data */
	}

	@Override
	public void dispose() {
		super.dispose();

		if (worldMap != null)
			Disposables.safeDispose(worldMap);
	}

	@Override
	public void render0(float delta) {
		clearScreen();

		if (stage != null) {
			stage.act(delta);
			stage.draw();
			return;
		}

		stage = buildStage();

		final ScreenSizeManager ssm = getScreenSizeManager();
		final HAssetManager assets = getAssetManager();

		final float leftWidth = ssm.screenWidth / 6;

		{
			/* The rosace */
			final RosaceActorStyle sty = new RosaceActorStyle(false);
			rosace = new RosaceActor(assets, sty) {
				@Override
				protected void pressed(Direction dir) {
					WorldMapScreen.this.handleDirection(dir);
				}
			};
			rosace.setSize(leftWidth, leftWidth);
			rosace.setPosition(0, (ssm.screenHeight - rosace.getHeight()) / 2);
			stage.addActor(rosace);
		}

		final int cellSize = getCellSize();
		final Actor spinner = buildZSpinner(true, (cellSize / 3) * 2);
		final float idealMapWidth = ssm.screenWidth - leftWidth;

		{
			/* The map */
			final TileToTextureRegion<WorldTile> tileToTextureRegion = new TileToTextureRegion<WorldTile>(assets,
					mapping, WorldTile.class,
					"worldmap",
					HAssetManager.PACKED_DIR + "/" + HAssetManager.PACKED_BASE_FILENAME + "3.png", assets.atlas());
			final Bucket bucket = tileToTextureRegion.getBucket(WorldTile.MAP);
			assert bucket != null;
			final int mapPixelsWidth = bucket == null ? 0 : bucket.w;
			final int mapPixelsHeight = bucket == null ? 0 : bucket.h;
			mapWidthInCells = mapPixelsWidth / MAP_CELL_SIZE;
			assert (mapWidthInCells * MAP_CELL_SIZE) == mapPixelsWidth;
			mapHeightInCells = mapPixelsHeight / MAP_CELL_SIZE;
			assert (mapHeightInCells * MAP_CELL_SIZE) == mapPixelsHeight;
			final WorldMapActorStyle sty = new WorldMapActorStyle(cellSize, mapWidthInCells, mapHeightInCells,
					MAP_CELL_SIZE, MAP_CELL_SIZE);
			assert wsave != null;
			final WorldMapUIService service = new WorldMapUIService();
			menus = service;
			worldMap = new WorldMapActor<I>(this, sty, tileToTextureRegion, wsave, service);
			final int rectMapWidth = MathUtils.floor(idealMapWidth / cellSize) * cellSize;
			assert rectMapWidth % cellSize == 0;
			final int idealMapHeight = ssm.screenHeight;
			final int rectMapHeight = MathUtils.floor(idealMapHeight / cellSize) * cellSize;
			assert rectMapHeight % cellSize == 0;
			float xOffset = (idealMapWidth - rectMapWidth) / 2;
			float yOffset = (idealMapHeight - rectMapHeight) / 2;
			final int mapWidth = Math.min(rectMapWidth, rectMapHeight);
			assert mapWidth <= rectMapWidth;
			xOffset += (rectMapWidth - mapWidth) / 2;
			final int mapHeight = Math.min(rectMapWidth, rectMapHeight);
			assert mapHeight <= rectMapHeight;
			yOffset += (rectMapHeight - mapHeight) / 2;
			worldMap.setSize(mapWidth, mapHeight);
			worldMap.setPosition(leftWidth + xOffset, yOffset);

			stage.addActor(worldMap);

			Gdx.graphics.requestRendering();
		}

		{
			/* Spinner */
			spinner.setPosition((leftWidth - spinner.getWidth()) / 2, 0);
			stage.addActor(spinner);
			stage.setScrollFocus(spinner);
		}

		/* Input */
		final List<InputProcessor> inputs = buildInputProcessors();
		final InputMultiplexer multiplexer = new InputMultiplexer(inputs.toArray(new InputProcessor[inputs.size()]));
		Gdx.input.setInputProcessor(multiplexer);
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		final Save<I, Color> locsave;
		/* We need to save the update of #wsave */
		if (save == null) {
			if (needSave) {
				/* Create an almost empty save */
				locsave = new Save<I, Color>();
				locsave.wsave = wsave;
			} else
				locsave = null;
		} else {
			assert !save.isWorldOnly();
			if (save.wsave == null)
				save.wsave = wsave;
			else
				assert save.wsave == wsave;
			locsave = save;
		}

		if (needSave && locsave != null) {
			Global.infoLog(Tags.STORAGE, "Saving world map");
			getIPlatformDependent().save(locsave);
		}

		if (back)
			return new StartupScreen<I>(toScreenInput());
		if (dungeon != null) {
			assert wsave != null;
			final Class pclass = com.hgames.core.player.Class.getDefaultClass();
			if (save == null) {
				/* First launch */
				assert dungeon == RVELevelIdentifier.RATS1;
				assert wsave.playerInvRestore == null;
				/* So that if player dies in first dungeon, he restarts with the initial inventory */
				wsave.playerInvRestore = Players.createInitialPlayerInventory(getTitle().getFoundry(), pclass);
			} else {
				/* Not the first dungeon, save the rogue's state in case he dies; to restore it */
				final IAnimate player = save.firstPlayer();
				if (player == null) assert false;
				else {
					wsave.playerInvRestore = player.getInventory().shallowClone();
					wsave.playerFullHealthRestore = (short) player.getFullHealth();
					wsave.playerStoneHeartPotRestore = player.hasAttributes() && Animates.drankStoneHeart(player);
				}
			}

			assert !getTitle().useClasses();
			final List<PlayerInput> pinput = save == null ?
					Collections.singletonList(new PlayerInput(pclass)) : null;
			return new GameScreen<I>(toScreenInput(), dungeon, save, wsave, pinput);
		}

		/* If going to the GameScreen, don't forget to give the wsave */
		Global.errLog(Tags.SCREEN, getClass().getSimpleName() + " doesn't know to which screen to go. Staying here.");
		return getNextAfterResize();
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new WorldMapScreen<I>(toScreenInput(), save, wsave);
	}

	protected void handleDirection(Direction dir) {
		if (worldMap != null) {
			final boolean done = worldMap.tryMove(dir, false);
			if (done) {
				if (wsave == null)
					assert false;
				else {
					final WorldMap<?> core = worldMap.getCore();
					wsave.posx = core.getPovX();
					wsave.posy = core.getPovY();
					needSave |= true;
				}
				if (rosace != null)
					rosace.pressed(dir, true);
			} else {
				if (rosace != null)
					rosace.pressed(dir, false);
			}
		}
	}

	private List<InputProcessor> buildInputProcessors() {
		final List<InputProcessor> result = new ArrayList<InputProcessor>();
		result.add(new AnywhereInputProcessor(this));
		result.add(new InputAdapter() {
			@Override
			public boolean keyDown(int keycode) {
				/* To receive keyUp */
				return isBackKeycode(keycode) || keycode == Keys.ENTER;
			}

			@Override
			public boolean keyUp(int keycode) {
				if (isBackKeycode(keycode)) {
					if (menus != null && menus.isDisplayingPanel()) {
						menus.clearPanel(false);
					} else {
						back |= true;
						dispose();
					}
					return true;
				}
				return false;
			};

			@Override
			public boolean keyTyped(char character) {
				final Boolean offset = keys.isOffset(character);
				return offset != null && internalResize(offset.booleanValue());
			}
		});
		result.add(buildDirectionsInputProcessor());
		assert stage != null;
		result.add(stage);
		assert worldMap != null;
		worldMap.addListener(new InputListener() {
			@Override
			public boolean scrolled(InputEvent event, float x, float y, int amount) {
				return internalResize(amount < 0);
			}
		});
		return result;
	}

	private InputProcessor buildDirectionsInputProcessor() {
		return new InputAdapter() {
			@Override
			public boolean keyDown(int keycode) {
				return shouldHandle() && GameInputProcessor.getArrowDirection(keycode) != null;
			}

			@Override
			public boolean keyUp(int keycode) {
				if (!shouldHandle())
					return false;
				final Direction dir = GameInputProcessor.getArrowDirection(keycode);
				if (dir != null) {
					handleDirection(dir);
					return true;
				} else
					return false;
			}

			@Override
			public boolean keyTyped(char character) {
				if (!shouldHandle())
					return false;
				final Direction dir = keys.getDirection(character);
				if (dir != null) {
					handleDirection(dir);
					return true;
				} else
					return false;
			}

			private boolean shouldHandle() {
				/*
				 * A menu is being shown, we don't want to intercept its shortcut (for example
				 * 'n' which is both a vim shortcut and a shortcut in English YesNoPanel).
				 */
				return menus == null || !menus.isDisplayingPanel();
			}
		};
	}

	// Should match RewardsScreen::alterStateForWorldMapScreen
	private static boolean isValidSave(Save<?, ?> save) {
		if (save == null || save.isWorldOnly())
			return true;
		if (save.nbPlayersWithALevelSet() != 0)
			return false;
		if (save.depthToLevel != null && !save.depthToLevel.isEmpty())
			return false;
		if (save.toAddToNewDepth != null && !save.toAddToNewDepth.isEmpty())
			return false;
		if (save.scheduler != null && !save.scheduler.isEmpty())
			return false;
		return true;
	}

	private static void prepareSave(Save<?, ?> save) {
		if (save == null) return;
		if (save.pstates == null) return;
		for (IAnimate player : save.pstates.keySet())
			// Rejuvenate it if terminated a level, make it alive again if it failed
			player.setHealth(player.getFullHealth());
	}

	private final /* non-static */ class WorldMapUIService extends MenusManager
			implements com.hgames.core.world.WorldMapUIService<I> {

		protected WorldMapUIService() {
			super(WorldMapScreen.this, false);
		}

		@Override
		public void closeAnyPanel() {
			clearPanel(false);
		}

		@Override
		public void enterDungeon(I levelID) {
			WorldMapScreen.this.dungeon = levelID;
			closeAnyPanel();
			WorldMapScreen.this.dispose();
		}

		@Override
		public void knownCellsExtension(int x, int y) {
			if (mapWidthInCells == 0 || mapHeightInCells == 0) {
				assert false;
				return;
			}
			wsave.setKnown(x, y, mapWidthInCells, mapHeightInCells);
			needSave |= true;
		}

		@Override
		public void openOKPanel(IColoredString<? extends IColor> itext, final Runnable atOK) {
			clearPanel(false);

			final TextAndChoicesStyle sty = new TextAndChoicesStyle(
					getTextFont(),
					getPanelPreferredWidth(),
					getColorCenter().getOverColor());

			final HColorCenter<Color> hcc = WorldMapScreen.this.getColorCenter();
			final IColoredString<Color> text = hcc.translate(itext);

			final TextAndChoicesPanel tp = new OKPanel(getAssetManager(), hcc, msgs, sty,
					Collections.singletonList(text)) {
				@Override
				protected void back() {
					clearPanel(false);
				}

				@Override
				protected void ok() {
					atOK.run();
				}
			};

			openPanel(tp, true);
		}

		@Override
		public void openYesNoPanel(IColoredString<? extends IColor> itext, final Runnable atYes, final Runnable atNo) {
			clearPanel(false);

			final TextAndChoicesStyle sty = new TextAndChoicesStyle(
					getTextFont(),
					getPanelPreferredWidth(),
					getColorCenter().getOverColor());

			final HColorCenter<Color> hcc = WorldMapScreen.this.getColorCenter();
			final IColoredString<Color> text = hcc.translate(itext);

			Global.infoLog(Tags.MESSAGES, "Yes NO message: " + text.toString());

			final TextAndChoicesPanel tp = new YesNoPanel(getAssetManager(), hcc, msgs, sty,
					Collections.singletonList(text)) {
				@Override
				protected void back() {
					clearPanel(false);
				}

				@Override
				protected void yes() {
					atYes.run();
				}

				@Override
				protected void no() {
					atNo.run();
				}
			};

			openPanel(tp, true);
		}

		@Override
		protected float getBordererPadding() {
			return 0; // getScreenSizeManager().cellWidth;
		}

		@Override
		protected HColorCenter<? extends Color> getColorCenter() {
			return WorldMapScreen.this.getColorCenter();
		}

		@Override
		protected IMessages getMessages() {
			return WorldMapScreen.this.msgs;
		}

		@Override
		protected float getPanelMaxSize(boolean widthOrHeight) {
			if (worldMap == null)
				return 0;
			final ScreenSizeManager ssm = getScreenSizeManager();
			final float result;
			if (widthOrHeight) result = ssm.screenWidth - (rosace == null ? 0 : rosace.getWidth());
			else 			   result = ssm.screenHeight;
			return result;
		}

		@Override
		protected BitmapFont getScrollMeFont() {
			return getTextFont();
		}

		@Override
		protected Stage getStage() {
			return WorldMapScreen.this.stage;
		}

		@Override
		protected void setPosition(Actor a, Direction layout_) {
			if (worldMap == null)
				return;
			final Direction layout = Direction.NONE;
			if (layout_ != layout)
				Global.errLog(Tags.LAYOUT, "Only direction " + layout + " is supported, but received " + layout_);
			final float xcenter = worldMap.getX(Align.center);
			final float ycenter = worldMap.getY(Align.center);
			a.setPosition(xcenter, ycenter, Align.center);
		}

		private float getPanelPreferredWidth() {
			return getPanelMaxSize(true) * (7f / 8f); // * MenusManager.MENU_WIDTH_RATIO;
		}

		private <T extends Table & HPanel> void openPanel(T actor, boolean takeFocus) {
			clearPanel(false);
			openPanelAtMapWhat0(actor, takeFocus, Direction.NONE);
		}

	}

}
