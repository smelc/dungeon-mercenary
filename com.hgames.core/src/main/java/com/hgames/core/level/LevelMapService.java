package com.hgames.core.level;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.level.SearchMaps.SearchMapsKind;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.ui.OryxTheme;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidai.DijkstraMap;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class LevelMapService implements ILevelMapService {

	private final Level<?, ?> level;

	/** Maps for non waterborn monsters. Lazily initialized. */
	private /* @Nullable */ SearchMaps groundMap;

	/**
	 * Maps for non waterborn monsters that are temporarily in deep water. Lazily
	 * initialized.
	 */
	private /* @Nullable */ SearchMaps groundPlusWaterbornMap;

	/** Maps for waterborn monsters. Lazily initialized. */
	private /* @Nullable */ SearchMaps waterbornMap;

	/** Maps for non waterborn, flying monsters. Lazily initialized. */
	private /* @Nullable */ SearchMaps flyersMap;

	private static EnumSet<WallKind> AUTOTILED_WALLS;

	LevelMapService(Level<?, ?> level) {
		this.level = level;
	}

	@Override
	public boolean compatibleWatermark(Zone zone, int watermark) {
		return level.dprepper.compatibleWatermark(watermark, zone);
	}

	@Override
	public void computeNeighborsBits(OryxTheme otheme) {
		final int width = level.getWidth();
		final int height = level.getHeight();
		if (AUTOTILED_WALLS == null) {
			AUTOTILED_WALLS = EnumSet.noneOf(WallKind.class);
			for (WallKind wk : WallKind.values()) {
				if (wk.isAutotiled())
					AUTOTILED_WALLS.add(wk);
			}
		}
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final Coord c = Coord.get(x, y);
				computeNeighborsBits(otheme, level.getMapCellAt(c), c);
			}
		}
	}

	@Override
	public AStarSearch getAStarSearch(IAnimate animate) {
		return getAStarSearch0(searchMapKindFor(animate));
	}

	@Override
	public DijkstraMap getDijkstraMap(IAnimate animate) {
		final SearchMaps smaps = initSearchMaps(searchMapKindFor(animate));
		if (smaps.dijsktraMap == null)
			smaps.initDijkstraSearch(level);
		return smaps.dijsktraMap;
	}

	@Override
	public SearchMaps getSearchMaps(IAnimate animate) {
		final SearchMaps.SearchMapsKind smk = searchMapKindFor(animate);
		initSearchMaps(smk);
		switch (smk) {
		case FLYING:
			return flyersMap;
		case WALKER:
			return groundMap;
		case WALKER_IN_DEEP_WATER:
			return groundPlusWaterbornMap;
		case WATERBORN:
			return waterbornMap;
		}
		throw Exceptions.newUnmatchedISE(smk);
	}

	@Override
	public Dungeon getDungeon() {
		return level.dungeon;
	}

	@Override
	public /* @Nullable */ Queue<Coord> getPathBetweenWalls(int xstart, int ystart, int xend, int yend,
			boolean mandatory) {
		final Coord altStart = level.grid.findClosestWalkableToGoTo(mandatory, Coord.get(xstart, ystart), false);
		if (altStart == null)
			return null;
		final Coord altDest = level.grid.findClosestWalkableToGoTo(mandatory, Coord.get(xend, yend), false);
		if (altDest == null)
			return null;
		final AStarSearch astar;
		if (mandatory) {
			final SearchMaps smaps = SearchMaps.createForMandatoryPath(level, SearchMaps.SearchMapsKind.WALKER);
			smaps.initStarSearch(level);
			astar = smaps.starSearch;
			// By initStarSearch
			assert astar != null;
		} else
			// This map isn't adequate for the mandatory path, since it allows
			// diagonal movement.
			astar = getAStarSearch0(SearchMapsKind.WALKER);
		return astar.path(altStart, altDest);
	}

	@Override
	public /* @Nullable */ Set<Coord> getMandatoryPath() {
		return level.mandatoryPath == null ? null : Collections.unmodifiableSet(level.mandatoryPath);
	}

	SearchMaps initSearchMaps(SearchMaps.SearchMapsKind smk) {
		switch (smk) {
		case FLYING:
			if (flyersMap == null)
				flyersMap = SearchMaps.createForMonstersAndPlayers(level, smk);
			return flyersMap;
		case WALKER:
			if (groundMap == null)
				groundMap = SearchMaps.createForMonstersAndPlayers(level, smk);
			return groundMap;
		case WALKER_IN_DEEP_WATER:
			if (groundPlusWaterbornMap == null)
				groundPlusWaterbornMap = SearchMaps.createForMonstersAndPlayers(level, smk);
			return groundPlusWaterbornMap;
		case WATERBORN:
			if (waterbornMap == null)
				waterbornMap = SearchMaps.createForMonstersAndPlayers(level, smk);
			return waterbornMap;
		}
		throw Exceptions.newUnmatchedISE(smk);
	}

	void installPixelsRedCarpet(IRNG detail) {
		final List<Zone> carpets = level.redCarpetZones;
		if (carpets == null) return;
		final int sz = carpets.size();
		for (int i = 0; i < sz; i++) {
			final Zone carpet = carpets.get(i);
			if (carpet == null) { assert false; continue; }
			for (Coord coord : carpet) {
				final IMapCell mc = level.getMapCellAt(coord);
				if (mc == null) { assert false; continue; }
				switch (mc.getMapCellKind()) {
				case CHASM:
					assert false; continue;
				case WALL:
					/* Happens (goblin throne room) */
					continue;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					if (floor.decal != null) { Global.errLog(Tags.GENERATION, "Not replacing decal by red carpet"); continue; }
					final int roll = detail.nextInt(3);
					switch (roll) {
					case 0: case 1: floor.decal = Tile.CARPET_RED_PRISTINE; continue;
					case 2: floor.decal = detail.nextBoolean() ? Tile.CARPET_RED_TAINTED_0 : Tile.CARPET_RED_TAINTED_1; continue;
					default: assert false; continue;
					}
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}
	}

	void updateSearchMaps(int x, int y, DungeonSymbol rms) {
		if (waterbornMap != null)
			waterbornMap.update(x, y, rms);
		if (flyersMap != null)
			flyersMap.update(x, y, rms);
		if (groundMap != null)
			groundMap.update(x, y, rms);
	}

	protected void computeNeighborsBits(OryxTheme otheme, IMapCell mc, Coord c) {
		if (mc == null) {
			assert false;
			return;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
			/* Unaffected */
			return;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			computeWallNeighborsBits(otheme, wall, c);
			return;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			computeGrassNeighborsBits(otheme, floor, c);
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void computeGrassNeighborsBits(OryxTheme otheme, IMapCell.Floor mc, Coord c) {
		switch (otheme) {
		case SIXTEEN_BITS_FANTASY:
			final FloorTerrain.Kind grassKind = FloorTerrain.Kind.GRASS;
			short bits = 0;
			final Direction[] dirs = Directions.OUTWARDS_FOR_BITMASKING;
			for (int i = 0; i < dirs.length; i++) {
				final Direction dir = dirs[i];
				if (dir.isDiagonal())
					continue;
				final IMapCell neighbor = level.getMapCellAt(c.translate(dir));
				if (neighbor == null)
					continue;
				final FloorTerrain nterrain = neighbor.getLiquidOrPlant();
				if (nterrain != null && nterrain.kind.equals(grassKind)) {
					if (dir.isDiagonal()
							&& (!UnsafeMapCell.hasTerrain(level.getTranslatedMapCell(c, dir.clockwise()), grassKind)
									|| !UnsafeMapCell.hasTerrain(level.getTranslatedMapCell(c, dir.counterClockwise()),
											grassKind)))
						/*
						 * Extra check to diminish number of possibilities. Only considered if
						 * neighboring tiles (reachable from the center) are also present.
						 */
						continue;
					bits += (short) Math.pow(2, i);
				}
			}
			mc.setGrassNeighborsBits(bits);
			return;
		case TINY_DUNGEON:
			mc.setGrassNeighborsBits((short) 0);
			return;
		}
	}

	private void computeWallNeighborsBits(OryxTheme otheme, IMapCell.Wall wall, Coord c) {
		final WallKind wk = wall.getWallKind();
		if (!AUTOTILED_WALLS.contains(wk))
			return;

		switch (otheme) {
		case SIXTEEN_BITS_FANTASY: {
			int bits = 0;
			final Direction[] dirs = Directions.OUTWARDS_FOR_BITMASKING;
			for (int i = 0; i < dirs.length; i++) {
				final Direction dir = dirs[i];
				final IMapCell neighbor = level.getMapCellAt(c.translate(dir));
				if (neighbor == null)
					continue;
				switch (neighbor.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					continue;
				case WALL:
					final IMapCell.Wall nwall = (IMapCell.Wall) neighbor;
					if (!nwall.getWallKind().isAutotiled())
						continue;
					if (dir.isDiagonal()
							&& (!UnsafeMapCell.isWall(level.getTranslatedMapCell(c, dir.clockwise()), AUTOTILED_WALLS)
									|| !UnsafeMapCell.isWall(level.getTranslatedMapCell(c, dir.counterClockwise()),
											AUTOTILED_WALLS)))
						/*
						 * Extra check to diminish number of possibilities. Only considered if
						 * neighboring tiles (reachable from the center) are also present.
						 */
						continue;
					bits += (int) Math.pow(2, i);
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(neighbor);
			}

			wall.setWallNeighborsBits((short) bits);
			return;
		}
		case TINY_DUNGEON:
			short bits = Wall.WALL_SOUTH;
			final IMapCell neighbor = level.getMapCellAt(c.translate(Direction.DOWN));
			/*
			 * The only case where we do not use the south tile is when there's a wall to
			 * the south
			 */
			if (neighbor != null) {
				switch (neighbor.getMapCellKind()) {
				case WALL:
					final IMapCell.Wall nwall = (IMapCell.Wall) neighbor;
					if (nwall.getWallKind().isAutotiled())
						bits = Wall.TINY_DUNGEON_FULL;
					break;
				case CHASM:
				case FLOOR:
					break;
				}
			}

			wall.setWallNeighborsBits(bits);
			return;
		}
		throw Utils.newUnmatchedISE(otheme);
	}

	private AStarSearch getAStarSearch0(SearchMapsKind srk) {
		final SearchMaps smaps = initSearchMaps(srk);
		if (smaps.starSearch == null)
			smaps.initStarSearch(level);
		return smaps.starSearch;
	}

	private static SearchMapsKind searchMapKindFor(IAnimate animate) {
		final MoverKind movek = animate.getMonsterKind().toMoverKind();
		switch (movek) {
		case FLYER:
			return SearchMapsKind.FLYING;
		case WALKER:
			final boolean dw = mustEscapeDeepWater(animate);
			if (dw && Global.DEBUG)
				Global.infoLog(Tags.GAME, animate + " must escape through deep water");
			return dw ? SearchMapsKind.WALKER_IN_DEEP_WATER : SearchMapsKind.WALKER;
		case WATERBORN:
			return SearchMapsKind.WATERBORN;
		}
		throw Exceptions.newUnmatchedISE(movek);
	}

	/**
	 * @param animate
	 * @return true if the only cardinal escapes from {@code animate}'s position is
	 *         through deep water.
	 */
	private static boolean mustEscapeDeepWater(IAnimate animate) {
		assert animate.getMonsterKind().toMoverKind() == MoverKind.WALKER;
		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			return false;
		final Coord coord = animate.toCoord();
		for (Direction dir : Direction.CARDINALS) {
			final Coord neighbor = coord.translate(dir);
			final IMapCell mc = level.getMapCellAt(neighbor);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final FloorTerrain terrain = floor.getLiquidOrPlant();
				if (terrain == null)
					return false;
				switch (terrain.kind) {
				case DEEP_WATER:
				case LAVA: // I cannot escape
					continue;
				case BENCH:
				case CHASM_NEIGHBOR:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					return false;
				}
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return true;
	}
}
