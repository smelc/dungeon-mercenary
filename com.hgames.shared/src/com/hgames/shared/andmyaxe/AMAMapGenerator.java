package com.hgames.shared.andmyaxe;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.level.MapGenerator;

import squidpony.SquidTags;
import squidpony.squidgrid.mapping.DungeonGenerator;
import squidpony.squidgrid.mapping.MixedGenerator;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class AMAMapGenerator implements MapGenerator {

	@Override
	public char[][] getRawMap(RNG stable, int depth) {
		final int width = SizeManager.MAP_WIDTH;
		final int height = SizeManager.MAP_HEIGHT;
		final DungeonGenerator dg = new DungeonGenerator(width, height);
		dg.addWater(getWaterPercentage());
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
		return baseMap == null ? dg.generate(getTilesetType(depth)) : dg.generate(baseMap);
	}

	@Override
	public @Nullable TilesetType getTilesetType(int depth) {
		if (depth <= 4)
			return TilesetType.DEFAULT_DUNGEON;
		else if (depth <= 6) {
			Global.log(SquidTags.GENERATION,
					"Unexpected state in " + getClass().getSimpleName() + "#getTilesetType");
			return TilesetType.DEFAULT_DUNGEON;
		} else
			return TilesetType.DEFAULT_DUNGEON;
	}

	@Override
	public int getWaterPercentage() {
		return 0;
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
