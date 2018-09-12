package com.hgames.gdx.closed.screen.rve;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.hgames.core.IKeysInterpretation;
import com.hgames.core.KeysInterpretation;
import com.hgames.core.title.RVETitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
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
import com.hgames.gdx.closed.screen.StartupScreen;
import com.hgames.gdx.closed.world.WorldTile;
import com.hgames.gdx.closed.world.WorldMapActor;
import com.hgames.gdx.closed.world.WorldMapActor.MapActorStyle;
import com.hgames.lib.collection.set.Sets;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class WorldMapScreen extends AbstractScreen<RVETitle.RVELevelIdentifier, Color> {

	protected boolean back = false;
	protected final IKeysInterpretation keys;
	protected /* @Nullable */ WorldMapActor worldMap;

	private static final int MAP_CELL_SIZE = 24;

	public WorldMapScreen(ScreenInput<RVELevelIdentifier, Color> si) {
		super(si);
		this.keys = new KeysInterpretation();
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
		final float mapWidth = ssm.screenWidth - rosaceWidth;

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
			final TilesMapping mapping = assets.getTilesMapping("map/rve_map.json");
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
			final MapActorStyle sty = new MapActorStyle(getCellSize(), mapWidthInCells, mapHeightInCells, MAP_CELL_SIZE,
					MAP_CELL_SIZE);
			final Coord start = getAllowedPathStart();
			worldMap = new WorldMapActor(sty, tileToTextureRegion, start.x, start.y, buildAllowedPath());
			worldMap.setSize(mapWidth, ssm.screenHeight);
			worldMap.setPosition(rosaceWidth, 0);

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
		if (back)
			return new StartupScreen<RVELevelIdentifier>(toScreenInput());
		return null;
	}

	@Override
	protected AbstractScreen<RVELevelIdentifier, Color> getNextAfterResize() {
		return new WorldMapScreen(toScreenInput());
	}

	protected void handleDirection(Direction dir) {
		if (worldMap != null)
			worldMap.tryMove(dir, false);
	}

	private List<InputProcessor> buildInputProcessors() {
		final List<InputProcessor> result = new ArrayList<InputProcessor>();
		result.add(new AnywhereInputProcessor(this));
		result.add(new InputAdapter() {
			@Override
			public boolean keyDown(int keycode) {
				/* To receive keyUp */
				return isBackKeycode(keycode);
			}

			@Override
			public boolean keyUp(int keycode) {
				if (isBackKeycode(keycode)) {
					back |= true;
					dispose();
					return true;
				}
				return false;
			};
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
