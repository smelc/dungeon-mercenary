package com.hgames.shared.andmyaxe;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.MapGenerator;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.KissSpill;
import squidpony.squidgrid.mapping.DungeonGenerator;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidgrid.mapping.MixedGenerator;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidmath.Coord;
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
	public char[][] getRawMap(IGridConfiguration config, int depth) {
		final int width = SizeManager.MAP_WIDTH;
		final int height = SizeManager.MAP_HEIGHT;
		final DungeonGenerator dg = new DungeonGenerator(width, height);
		final int wp = getWaterPercentage(depth);
		/* nah SquidLib's genrator for water sucks */
		// dg.addWater(wp);
		dg.addGrass(getGrassPercentage(depth));
		dg.addDoors(getDoorsPercentage(depth), true);
		final char[][] baseMap;
		if (4 <= depth) {
			final MixedGenerator mg = new MixedGenerator(width, height, stable);
			mg.putBoxRoomCarvers(getBoxRoomCarvers(depth));
			mg.putCaveCarvers(getCaveCarvers(depth));
			mg.putRoundRoomCarvers(getRoundRoomCarvers(depth));
			mg.putWalledBoxRoomCarvers(getWalledBoxRoomCarvers(depth));
			mg.putWalledRoundRoomCarvers(getWalledRoundRoomCarvers(depth));
			baseMap = mg.generate();
		} else
			baseMap = null;
		final char[][] result = baseMap == null ? dg.generate(getTilesetType(depth)) : dg.generate(baseMap);
		if (wp == 0)
			return result;

		/* Generate water */
		final int islands = wp / 10;
		if (0 < wp && Global.DEBUG)
			Global.log(SquidTags.GENERATION,
					"Water percentage: " + wp + " island" + (islands == 1 ? " " : "s ") + islands);
		final KissSpill spill = new KissSpill();
		final char wall = config.getWall();
		final char empty = config.getEmpty();
		final char grass = config.getGrass();
		final char water = config.getWater();
		final char shallowWater = config.getShallowWater();
		final char door = config.getDoor();
		spill.addImpassableChar(grass);
		spill.addImpassableChar(water);
		/* Doors can be passed, otherwise spills cannot expand enough */
		final int walkables = nonWallsCells(config, result);
		final int totalVolume = (walkables * wp) / 100;
		final int eachIslandVolume = totalVolume / islands;
		final Set<Character> acceptable = new HashSet<Character>(1);
		acceptable.add(config.getEmpty());
		for (int i = 0; i < islands; i++) {
			final Coord start = DungeonUtility.getRandomCell(stable, result, acceptable, 32);
			if (start != null) {
				final Collection<Coord> spilled = spill.spill(stable, result, start, eachIslandVolume);
				if (!spilled.isEmpty() && Global.DEBUG) {
					Global.log(SquidTags.GENERATION, "Generated spill of size " + spilled.size()
							+ " (requested " + eachIslandVolume + ")");
				}
				for (Coord c : spilled) {
					final int x = c.x;
					final int y = c.y;
					assert result[x][y] == empty || result[x][y] == door
							|| result[x][y] == Constants.SQUIDLIB_ADDITIONAL_DOOR;
					result[x][y] = water;
				}
				nextc: for (Coord c : spilled) {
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

		return result;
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
			Global.log(SquidTags.GENERATION,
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
		else if (Level.MAX_DEPTH == depth)
			return 0;
		else {
			if (stable.nextInt(3) == 0)
				return 11 + stable.nextInt(10);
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

	/* We want the map to look more and more cave-like when depth grows */
	public int getBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 1;
		default:
			Global.log(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getBoxRoomCarvers");
			return 0;
		}
	}

	public int getCaveCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 3;
		case 6:
			return 4;
		default:
			Global.log(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getCaveCarvers");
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
			return 1;
		default:
			Global.log(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getWalledBoxRoomCarvers");
			return 0;
		}
	}

	public int getWalledRoundRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 3;
		case 6:
			return 4;
		default:
			Global.log(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getWalledRoundRoomCarvers");
			return 0;
		}
	}

}
