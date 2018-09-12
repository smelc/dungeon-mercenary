package com.hgames.gdx.closed.screen.rve;

import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.hgames.core.title.RVETitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.assets.AbstractTileToTextureRegion;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TilesMapping;
import com.hgames.gdx.closed.assets.TilesMapping.Bucket;
import com.hgames.gdx.closed.map.MapActor;
import com.hgames.gdx.closed.map.MapActor.MapActorStyle;
import com.hgames.gdx.closed.map.MapTile;
import com.hgames.gdx.closed.screen.AbstractScreen;
import com.hgames.lib.collection.set.Sets;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class WorldMapScreen extends AbstractScreen<RVETitle.RVELevelIdentifier, Color> {

	private static final int MAP_CELL_SIZE = 24;

	public WorldMapScreen(ScreenInput<RVELevelIdentifier, Color> si) {
		super(si);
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

		{
			final HAssetManager assets = getAssetManager();
			final TilesMapping mapping = assets.getTilesMapping("map/rve_map.json");
			final AbstractTileToTextureRegion<MapTile> tileToTextureRegion = new AbstractTileToTextureRegion<MapTile>(
					assets, mapping, MapTile.class) {
				@Override
				protected Texture generateTexture(MapTile tile) {
					return null;
				}
			};
			final Bucket bucket = tileToTextureRegion.getBucket(MapTile.MAP);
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
			final MapActor map = new MapActor(assets, sty, mapping, tileToTextureRegion, start.x, start.y,
					buildAllowedPath());
			map.setSize(ssm.screenWidth, ssm.screenHeight);

			stage.addActor(map);
		}
	}

	@Override
	protected AbstractScreen<RVELevelIdentifier, Color> getNext0() {
		return null;
	}

	@Override
	protected AbstractScreen<RVELevelIdentifier, Color> getNextAfterResize() {
		return new WorldMapScreen(toScreenInput());
	}

	private static Set<Coord> buildAllowedPath() {
		final Set<Coord> result = Sets.newHashSet();
		Coord now = getAllowedPathStart();
		result.add(now);
		now = now.translate(Direction.UP);
		result.add(now);
		now = now.translate(Direction.UP);
		result.add(now);
		now = now.translate(Direction.UP);
		result.add(now);
		/* At a crossroad */
		/* Left path */
		result.add(now.translate(Direction.LEFT));
		/* Right path */
		now = now.translate(Direction.RIGHT);
		result.add(now);
		now = now.translate(Direction.UP);
		result.add(now); // The first castle
		return result;
	}

	private static Coord getAllowedPathStart() {
		return Coord.get(11, 0);
	}

}
