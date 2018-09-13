package com.hgames.gdx.closed.screen.rve;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation;
import com.hgames.core.KeysInterpretation;
import com.hgames.core.persistent.Save;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.title.RVETitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.world.WorldMap;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.actor.RosaceActor;
import com.hgames.gdx.closed.actor.RosaceActor.RosaceActorStyle;
import com.hgames.gdx.closed.assets.AbstractTileToTextureRegion;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TilesMapping;
import com.hgames.gdx.closed.assets.TilesMapping.Bucket;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.screen.AbstractScreen;
import com.hgames.gdx.closed.screen.GameScreen;
import com.hgames.gdx.closed.screen.StartupScreen;
import com.hgames.gdx.closed.world.WorldMapActor;
import com.hgames.gdx.closed.world.WorldMapActor.WorldMapActorStyle;
import com.hgames.gdx.closed.world.WorldTile;
import com.hgames.lib.collection.set.Sets;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class WorldMapScreen extends AbstractScreen<RVETitle.RVELevelIdentifier, Color> {

	/** Whether to go back */
	protected boolean back = false;
	/** Whether to go to the game */
	protected boolean game = false;

	protected boolean needSave = false;

	protected final IKeysInterpretation keys;
	protected /* @Nullable */ WorldMapActor worldMap;
	protected final TilesMapping mapping;

	/** it's either null or {@link Save#isWorldOnly()} doesn't hold */
	protected final /* @Nullable */ Save<RVETitle.RVELevelIdentifier, Color> save;
	protected final WorldSave wsave;

	private static final int MAP_CELL_SIZE = 24;

	public WorldMapScreen(ScreenInput<RVELevelIdentifier, Color> si,
			/* @Nullable */ Save<RVETitle.RVELevelIdentifier, Color> save, /* @Nullable */ WorldSave wsave) {
		super(si);
		this.keys = new KeysInterpretation();
		this.mapping = getAssetManager().getTilesMapping("map/rve_map.json", false);
		this.save = save == null || save.isWorldOnly() ? null : null;
		/* Take WorldSave from Save if available, otherwise initialize it */
		this.wsave = wsave == null
				? (save == null || save.wsave == null ? new WorldSave(getAllowedPathStart()) : save.wsave)
				: wsave;
		assert this.wsave != null;
	}

	@Override
	public void dispose() {
		super.dispose();

		if (worldMap != null)
			Disposables.safeDispose(worldMap);
	}

	@Override
	public void render(float delta) {
		if (stage != null) {
			stage.act(delta);
			stage.draw();
			return;
		}

		stage = buildStage();

		final ScreenSizeManager ssm = getScreenSizeManager();
		final HAssetManager assets = getAssetManager();

		final float rosaceWidth = ssm.screenWidth / 6;
		final float idealMapWidth = ssm.screenWidth - rosaceWidth;

		{
			/* The rosace */
			final RosaceActorStyle sty = new RosaceActorStyle(false);
			final RosaceActor rosace = new RosaceActor(assets, sty);
			rosace.setSize(rosaceWidth, rosaceWidth);
			rosace.setPosition(0, (ssm.screenHeight - rosace.getHeight()) / 2);
			stage.addActor(rosace);
		}

		{
			/* The map */
			final AbstractTileToTextureRegion<WorldTile> tileToTextureRegion = new AbstractTileToTextureRegion<WorldTile>(
					assets, mapping, WorldTile.class) {
				@Override
				protected Texture generateTexture(WorldTile tile) {
					return null;
				}
			};
			final Bucket bucket = tileToTextureRegion.getBucket(WorldTile.MAP);
			assert bucket != null;
			final int mapPixelsWidth = bucket == null ? 0 : bucket.w;
			final int mapPixelsHeight = bucket == null ? 0 : bucket.h;
			final int mapWidthInCells = mapPixelsWidth / MAP_CELL_SIZE;
			assert (mapWidthInCells * MAP_CELL_SIZE) == mapPixelsWidth;
			final int mapHeightInCells = mapPixelsHeight / MAP_CELL_SIZE;
			assert (mapHeightInCells * MAP_CELL_SIZE) == mapPixelsHeight;
			final int cellSize = getCellSize();
			final WorldMapActorStyle sty = new WorldMapActorStyle(cellSize, mapWidthInCells, mapHeightInCells, MAP_CELL_SIZE,
					MAP_CELL_SIZE);
			assert wsave != null;
			final Coord start = wsave == null ? getAllowedPathStart() : Coord.get(wsave.posx, wsave.posy);
			worldMap = new WorldMapActor(this, sty, tileToTextureRegion, start.x, start.y, buildAllowedPath());
			final int mapWidth = MathUtils.floor(idealMapWidth / cellSize) * cellSize;
			final int idealMapHeight = ssm.screenHeight;
			final int mapHeight = MathUtils.floor(idealMapHeight / cellSize) * cellSize;
			final float xOffset = (idealMapWidth - mapWidth) / 2;
			final float yOffset = (idealMapHeight - mapHeight) / 2;
			worldMap.setSize(mapWidth, mapHeight);
			worldMap.setPosition(rosaceWidth + xOffset, yOffset);

			stage.addActor(worldMap);

			Gdx.graphics.requestRendering();
		}

		/* Input */
		final List<InputProcessor> inputs = buildInputProcessors();
		final InputMultiplexer multiplexer = new InputMultiplexer(inputs.toArray(new InputProcessor[inputs.size()]));
		Gdx.input.setInputProcessor(multiplexer);
	}

	@Override
	protected AbstractScreen<RVELevelIdentifier, Color> getNext0() {
		final Save<RVELevelIdentifier, Color> locsave;
		/* We need to save the update of #wsave */
		if (save == null) {
			if (needSave) {
				/* Create an almost empty save */
				locsave = new Save<RVELevelIdentifier, Color>();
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
			Global.infoLog(Tags.STORAGE, "World map needs saving");
			getIPlatformDependent().save(locsave);
		}

		if (back)
			return new StartupScreen<RVELevelIdentifier>(toScreenInput());
		if (game) {
			assert !getTitle().useClasses();
			final List<PlayerInput> pinput = save == null
					? Collections.singletonList(new PlayerInput(com.hgames.core.player.Class.getDefaultClass()))
					: null;
			return new GameScreen<RVELevelIdentifier>(toScreenInput(), save, wsave, pinput);
		}

		/* If going to the GameScreen, don't forget to give the wsave */
		Global.errLog(Tags.SCREEN, getClass().getSimpleName() + " doesn't know to which screen to go. Staying here.");
		return getNextAfterResize();
	}

	@Override
	protected AbstractScreen<RVELevelIdentifier, Color> getNextAfterResize() {
		return new WorldMapScreen(toScreenInput(), save, wsave);
	}

	protected void handleDirection(Direction dir) {
		if (worldMap != null) {
			final boolean done = worldMap.tryMove(dir, false);
			if (done) {
				if (wsave == null)
					assert false;
				else {
					final WorldMap core = worldMap.getCore();
					wsave.posx = core.getPovX();
					wsave.posy = core.getPovY();
					needSave |= true;
				}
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
					back |= true;
					dispose();
					return true;
				} else if (keycode == Keys.ENTER) {
					game |= true;
					dispose();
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
		return result;
	}

	private InputProcessor buildDirectionsInputProcessor() {
		return new InputAdapter() {
			@Override
			public boolean keyDown(int keycode) {
				return GameInputProcessor.getArrowDirection(keycode) != null;
			}

			@Override
			public boolean keyUp(int keycode) {
				final Direction dir = GameInputProcessor.getArrowDirection(keycode);
				if (dir != null) {
					handleDirection(dir);
					return true;
				} else
					return false;
			}

			@Override
			public boolean keyTyped(char character) {
				final Direction dir = keys.getDirection(character);
				if (dir != null) {
					handleDirection(dir);
					return true;
				} else
					return false;
			}
		};
	}

	private static Set<Coord> buildAllowedPath() {
		final Set<Coord> result = Sets.newHashSet();
		Coord now = getAllowedPathStart();
		result.add(now);
		/* World map is bottom up (contrary to SquidLib) */
		now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
		result.add(now);
		now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
		result.add(now);
		now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
		result.add(now);
		/* At a crossroad */
		/* Left path */
		result.add(now.translate(Direction.LEFT));
		/* Right path */
		now = now.translate(Direction.RIGHT);
		result.add(now);
		now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
		result.add(now); // The first castle
		return result;
	}

	private static Coord getAllowedPathStart() {
		return Coord.get(11, 0);
	}

}
