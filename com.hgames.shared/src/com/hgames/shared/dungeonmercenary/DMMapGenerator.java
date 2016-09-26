package com.hgames.shared.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Game.UnbuildableLevel;
import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Utils;
import com.hgames.shared.color.MudColors;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.MapGenerator;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.Splash;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonGenerator;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidgrid.mapping.MixedGenerator;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidgrid.zone.CoordPackerZone;
import squidpony.squidgrid.zone.ListZone;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.CoordPacker;
import squidpony.squidmath.RNG;

/**
 * The map generator for <em>Dungeon Mercenary</em>.
 * 
 * @author smelC
 */
public class DMMapGenerator implements MapGenerator {

	protected final RNG stable;

	public DMMapGenerator(RNG stable) {
		this.stable = stable;
	}

	@Override
	public GeneratedMap getRawMap(IGridConfiguration config, int depth) throws UnbuildableLevel {
		final int width = SizeManager.MAP_WIDTH;
		final int height = SizeManager.MAP_HEIGHT;
		final DungeonGenerator dg = new DungeonGenerator(width, height);
		final int wp = getWaterPercentage(depth);
		/* nah SquidLib's generator for water sucks */
		// dg.addWater(wp);
		dg.addGrass(getGrassPercentage(depth));
		dg.addDoors(getDoorsPercentage(depth), true);
		final char[][] baseMap;
		if (4 <= depth && depth <= 7) {
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Using map generator for 4 <= depth <= 7");
			final MixedGenerator mg = new MixedGenerator(width, height, stable);
			mg.putBoxRoomCarvers(getBoxRoomCarvers(depth));
			mg.putCaveCarvers(getCaveCarvers(depth));
			mg.putRoundRoomCarvers(getRoundRoomCarvers(depth));
			mg.putWalledBoxRoomCarvers(getWalledBoxRoomCarvers(depth));
			mg.putWalledRoundRoomCarvers(getWalledRoundRoomCarvers(depth));
			baseMap = mg.generate();
		} else {
			baseMap = null;
			Global.infoLog(SquidTags.GENERATION, "Using map generator for depth < 4 && 8 <= depth");
		}
		final char[][] result = baseMap == null ? dg.generate(getTilesetType(depth)) : dg.generate(baseMap);

		/* Used to generate stairs */
		final List<Coord> validWallsForStairs = new ArrayList<Coord>(
				(result.length * (result.length == 0 ? 0 : result[0].length)) / 8);
		{
			for (int i = 0; i < width; ++i) {
				for (int j = 0; j < height; j++) {
					final char c = result[i][j];
					if (!config.isWall(c))
						continue;
					for (Direction d : Direction.CARDINALS) {
						if (d == Direction.NONE)
							continue;
						final int closex = i + d.deltaX;
						final int closey = j + d.deltaY;
						if (!DungeonUtility.inLevel(result, closex, closey))
							continue;
						final char ch = result[closex][closey];
						if (config.isEmpty(ch)) {
							validWallsForStairs.add(Coord.get(i, j));
							break;
						}
					}
				}
			}
		}

		final Coord stairUp;
		final Coord stairDown;
		{
			final boolean arch = depth == Level.STARTING_DEPTH;
			if (arch)
				stairUp = generateStartingArch(config, result);
			else
				stairUp = generateStair(stable, validWallsForStairs);
			if (stairUp == null)
				throw new UnbuildableLevel("Cannot place " + (arch ? "starting arch" : "stair up"));
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION,
						"Generated " + (arch ? "arch" : "upward stair") + " at " + stairUp);
			stairDown = generateStair(stable, validWallsForStairs);
			if (stairDown == null)
				throw new UnbuildableLevel("Cannot place stair down");
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Generated "
						+ (depth == Level.MAX_DEPTH ? "escape" : "downward stair") + " at " + stairDown);
		}

		result[stairUp.x][stairUp.y] = config.getRawStair(true);
		result[stairDown.x][stairDown.y] = config.getRawStair(false);

		final Set<Coord> betweenStairs;
		{
			final int w = result.length;
			final int h = w == 0 ? 0 : result[0].length;
			final double[][] map = new double[w][h];
			for (int x = 0; x < w; x++) {
				for (int y = 0; y < h; y++) {
					final RawMapSymbol rms = config.interpret(result[x][y]);
					if (rms == null) {
						assert false;
						/* In doubt */
						map[x][y] = -1;
						continue;
					}

					switch (rms) {
					case DOOR:
					case EMPTY:
					case GRASS:
						map[x][y] = 0.0;
						continue;
					case CHASM:
					case SHALLOW_WATER:
					case WATER:
						assert false : rms + " should not have been generated yet";
						map[x][y] = 0.0;
						continue;
					case STAIR_DOWN:
					case STAIR_UP:
						/*
						 * Yeah it's impassable for the player, but for path
						 * finding to work below, we need this.
						 */
						map[x][y] = 0.0;
						continue;
					case WALL:
						/* Impassable */
						map[x][y] = -1;
						continue;
					}
					throw Utils.newUnmatchedISE(rms);
				}
			}

			/*
			 * Find a path in-between stairs, and make sure water don't spill on
			 * that. If it does, turn it into shallow water.
			 */
			final Queue<Coord> path = new AStarSearch(map, SearchType.MANHATTAN).path(stairUp.x, stairUp.y,
					stairDown.x, stairDown.y);
			if (path == null)
				throw new UnbuildableLevel("Cannot find path between stairs");
			betweenStairs = Utils.toHashSet(path);
		}

		final GeneratedMap gmap = new GeneratedMap(result, betweenStairs);

		final int[] chasms = getChasms(depth);

		if (wp == 0 && chasms.length == 0)
			return gmap;
		/* else we'll mute gmap's char[][] */

		if (0 < wp) {
			/* Generate water */
			final int islands = wp / 10;
			final Splash spill = new Splash();
			for (RawMapSymbol rms : RawMapSymbol.values()) {
				switch (rms) {
				case DOOR:
				case EMPTY:
					/*
					 * If a case is added here, an assert below should change.
					 */
					/* Can spill water on */
					continue;
				case CHASM:
				case GRASS:
				case SHALLOW_WATER:
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL:
				case WATER:
					/* cannot be spilled on */
					spill.addImpassableChar(config.terpretni(rms));
					continue;
				}
			}
			final char wall = config.getWall();
			final char empty = config.getEmpty();
			final char water = config.getWater();
			final char shallowWater = config.getShallowWater();
			final char door = config.getDoor();
			/* Doors can be passed, otherwise spills cannot expand enough */
			final int walkables = nonWallsCells(config, result);
			final int totalVolume = (walkables * wp) / 100;
			final int eachIslandVolume = totalVolume / islands;
			final Set<Character> acceptable = new HashSet<Character>(1);
			acceptable.add(config.getEmpty());
			for (int i = 0; i < islands; i++) {
				final Coord start = DungeonUtility.getRandomCell(stable, result, acceptable, 32);
				if (start == null)
					continue;
				final Collection<Coord> spilled = spill.spill(stable, result, start, eachIslandVolume, 0);
				// if (!spilled.isEmpty() && Global.DEBUG) {
				// Global.log(SquidTags.GENERATION, "Generated spill of size
				// " +
				// spilled.size()
				// + " (requested " + eachIslandVolume + ")");
				// }
				for (Coord c : spilled) {
					final int x = c.x;
					final int y = c.y;
					/* Because of calls to 'addImpassableChar' above */
					assert result[x][y] == empty || result[x][y] == door
							|| result[x][y] == Constants.SQUIDLIB_ADDITIONAL_DOOR;
					result[x][y] = water;
				}
				nextc: for (Coord c : spilled) {
					if (betweenStairs.contains(c)) {
						/* Leave path intact */
						result[c.x][c.y] = shallowWater;
						continue nextc;
					}

					for (Direction dir : Direction.OUTWARDS) {
						final Coord d = c.translate(dir);
						if (DungeonUtility.inLevel(result, d)) {
							final char ch = result[d.x][d.y];
							if (ch != wall && ch != water) {
								/*
								 * A frontier with walkable terrain, make it
								 * shallow water
								 */
								result[d.x][d.y] = shallowWater;
								continue nextc;
							}
						}

					}
				}
			}
		}

		if (0 < chasms.length) {
			/* Generate chasms */
			final Splash spill = new Splash();
			spill.removeImpassableChar('#');
			final char empty = config.getEmpty();
			final char chasm = config.getChasm();
			final Set<Character> acceptable = new HashSet<Character>(1);
			acceptable.add(config.getEmpty());
			acceptable.add(config.getWall());
			acceptable.add(config.getGrass());
			int nbBrigdes = stable.nextInt(chasms.length + 1);
			for (int percent : chasms) {
				if (percent <= 0)
					/* Should not happen */
					continue;
				final int nbCells = width * height;
				final Coord start = DungeonUtility.getRandomCell(stable, result, acceptable, 32);
				if (start == null)
					continue;
				final float fp = percent;
				final List<Coord> spilt = spill.spill(stable, result, start, Math.round(nbCells * (fp / 100)),
						2);
				final int bound = spilt.size();
				if (bound == 0)
					/* 'spilt' isn't mutable */
					continue;
				final Iterator<Coord> it = spilt.iterator();
				boolean mayHaveBridge = false;
				while (it.hasNext()) {
					final Coord c = it.next();
					if (c.x <= 0 || c.y <= 0 || width - 1 <= c.x || height - 1 <= c.y) {
						it.remove();
						/* On the edge, do not take */
						continue;
					}
					if (betweenStairs.contains(c)) {
						/* Leave a bridge */
						/*
						 * Remove the door, if any; that would be weird on a
						 * bridge
						 */
						result[c.x][c.y] = empty;
						it.remove();
						mayHaveBridge |= true;
						continue;
					}
					result[c.x][c.y] = chasm;
				}
				if (mayHaveBridge) {
					/* Find the chasm's different parts */
					final ArrayList<short[]> seas = CoordPacker.split(CoordPacker.packSeveral(spilt));
					final int nbs = seas.size();
					for (int i = 0; i < nbs; i++) {
						final short[] packed = seas.get(i);
						gmap.addChasm(new CoordPackerZone(packed));
					}
				} else
					gmap.addChasm(new ListZone(spilt));
			}
		}

		return gmap;
	}

	private static int nonWallsCells(IGridConfiguration config, char[][] raw) {
		final int width = raw.length;
		final int height = width == 0 ? 0 : raw[0].length;

		int result = 0;

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++)
				if (!config.isWall(raw[x][y]))
					result++;
		}

		return result;
	}

	@Override
	public /* @Nullable */ TilesetType getTilesetType(int depth) {
		if (depth <= 4)
			return TilesetType.DEFAULT_DUNGEON;
		else if (depth <= 6) {
			Global.errLog(SquidTags.GENERATION,
					"Unexpected state in " + getClass().getSimpleName() + "::getTilesetType");
			return TilesetType.DEFAULT_DUNGEON;
		} else
			return TilesetType.DEFAULT_DUNGEON;
	}

	@Override
	public int getWaterPercentage(int depth) {
		if (Level.STARTING_DEPTH == depth)
			/*
			 * There's always water at depth 1 to show how the rendering is so
			 * kewwwl
			 */
			return 10;
		else if (MudColors.START_DEPTH == depth) {
			/* Always water, because it looks kewwwwl */
			return 15;
		} else if (Level.MAX_DEPTH == depth)
			return 0;
		else {
			if (stable.nextInt(3) == 0)
				return 15 + stable.nextInt(10);
			else
				return 0;
		}
	}

	@Override
	public int getGrassPercentage(int depth) {
		int result = 15;
		if (2 <= depth && depth <= 4)
			result += (depth - 1) * 5;
		return result;
	}

	@Override
	public int getDoorsPercentage(int depth) {
		int result = 50;
		if (2 <= depth && depth <= 4)
			result -= (depth - 1) * 10;
		return result;
	}

	private static final int[] EMPTY = new int[0];

	@Override
	public int[] getChasms(int depth) {
		if (depth == Level.STARTING_DEPTH) {
			final int[] result = { 40 };
			return result;
		} else {
			if (stable.nextBoolean()) {
				final int[] result = new int[stable.nextInt(3) + 1];
				for (int i = 0; i < result.length; i++)
					result[i] = 10 + stable.nextInt(15);
				return result;
			} else {
				return EMPTY;
			}
		}
	}

	/*
	 * We want the map to look more and more cave-like when depth grows from 4
	 * to 7
	 */
	public int getBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 2;
		case 7:
			return 1;
		default:
			Global.errLog(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getBoxRoomCarvers");
			return 0;
		}
	}

	public int getCaveCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 2;
		case 6:
			return 3;
		case 7:
			return 4;
		default:
			Global.errLog(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getCaveCarvers");
			return 0;
		}
	}

	public int getRoundRoomCarvers(int depth) {
		return 0;
	}

	public int getWalledBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 2;
		case 7:
			return 1;
		default:
			Global.errLog(SquidTags.GENERATION,
					"Unexpected state in AMAMapGenerator#getWalledBoxRoomCarvers");
			return 0;
		}
	}

	public int getWalledRoundRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 2;
		case 6:
			return 3;
		case 7:
			return 4;
		default:
			Global.errLog(SquidTags.GENERATION,
					"Unexpected state in AMAMapGenerator#getWalledRoundRoomCarvers");
			return 0;
		}
	}

	private Coord generateStartingArch(IGridConfiguration config, char[][] rawMap) {
		final int width = rawMap.length;
		final int height = width == 0 ? 0 : rawMap[0].length;
		final SquidIterators.BottomLeftToTopRight it = new SquidIterators.BottomLeftToTopRight(width, height);

		while (it.hasNext()) {
			final Coord p = it.next();

			if (it.hasAbove() && config.isWall(rawMap[p.x][p.y])) {
				final Coord above = it.above();
				final char above_ = rawMap[above.x][above.y];
				if (!config.isWall(above_) && !config.isWater(above_) && !config.isTrap(above_)) {
					return p;
				}
			}
		}

		throw new IllegalStateException(
				"Can't place starting arch. Either the dunjeon generator is weird or the map is too small.");
	}

	private Coord generateStair(RNG stable, List<Coord> wallsNextToWalkable) {
		for (Coord wall : stable.getRandomStartIterable(wallsNextToWalkable))
			return wall;

		// FIXME CH throw InvalidLevelException
		return null;
	}

	private static /* @Nullable */ Direction isBridgeStart(char[][] map, int x, int y, char chasm) {
		if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.RIGHT, chasm))
			return Direction.UP;
		else if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.DOWN, chasm))
			return Direction.RIGHT;
		else if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.UP, chasm))
			return Direction.LEFT;
		else if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.LEFT, chasm))
			return Direction.DOWN;
		else
			return null;
	}

	private static boolean thisDirAndFourAntiClockDirHave(char[][] map, int x, int y, Direction dir,
			char chasm) {
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		return true;
	}
}
