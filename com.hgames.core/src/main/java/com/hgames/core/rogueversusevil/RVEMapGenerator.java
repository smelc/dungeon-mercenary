package com.hgames.core.rogueversusevil;

import com.hgames.core.Utils;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator.Complexity;
import com.hgames.rhogue.generation.map.lifetime.Eternity;
import com.hgames.rhogue.generation.map.rgenerator.CaveRoomGenerator;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class RVEMapGenerator extends SkeletalMapGenerator<RVELevelIdentifier> {

	protected final HTitle<RVELevelIdentifier> title;

	public RVEMapGenerator(HTitle<RVELevelIdentifier> title) {
		this.title = title;
	}

	@Override
	public DungeonGenerator getDungeonGenerator(IRNG stable, RVELevelIdentifier depth) {
		assert title.getKind() == TitleKind.RVE;
		final DungeonGenerator dg = buildDungeonGenerator(stable, depth);
		configureDungeonGenerator(stable, depth, dg);
		return dg;
	}

	@Override
	protected DungeonGenerator buildDungeonGenerator(IRNG stable, RVELevelIdentifier depth) {
		final DungeonGenerator dgen = super.buildDungeonGenerator(stable, depth);
		if (depth.getLessDifficult() == depth)
			/* Stair up is a starting stair, constraint for looking good tilewise */
			dgen.setStairValidDirection(Direction.UP, true);
		if (depth.getMoreDifficult() == depth)
			/* Stair down is an ending stair, constraint for looking good tilewise */
			dgen.setStairValidDirection(Direction.UP, true);
		return dgen;
	}

	@Override
	protected void configureDungeonGenerator(IRNG stable, RVELevelIdentifier depth, DungeonGenerator dg) {
		super.configureDungeonGenerator(stable, depth, dg);
		// Shallow is there actually, but it doesn't look good
		dg.setAllowShallowWater(false);
		switch (depth.toDungeonKind()) {
		case RATS:    dg.setComplexity(Complexity.KID); break;
		case KOBOLDS: {
			dg.installRoomGenerator(new CaveRoomGenerator(), 1, Eternity.INSTANCE);
			dg.setComplexity(Complexity.KID); break;
		}
		case EVIL: case GOBLINS: case OGRES_N_TROLLS: case ORCS: case UNDEAD_EASY: case UNDEAD_HARD: break;
		}
	}

	@Override
	protected int[] getChasms(IRNG stable, RVELevelIdentifier depth) {
		switch (depth.toDungeonKind()) {
		case GOBLINS:
		case OGRES_N_TROLLS:
		case ORCS:
		case UNDEAD_HARD:
			return null;
		case EVIL:
		case KOBOLDS:
		case UNDEAD_EASY: {
			final int length = stable.nextInt(4);
			final int[] result = new int[length];
			return result;
		}
		case RATS: {
			final int[] result = { 1 };
			return result;
		}
		}
		throw Utils.newUnmatchedISE(depth.toDungeonKind());
	}

	@Override
	protected int getDoorsPercentage(IRNG stable, RVELevelIdentifier depth) {
		return stable.between(20, 60);
	}

	@Override
	protected int getGrassPercentage(IRNG stable, RVELevelIdentifier depth) {
		switch (depth.toDungeonKind()) {
		case KOBOLDS:
			/* Grass is nice */
			return stable.between(10, 31);
		case EVIL:
		case GOBLINS:
		case OGRES_N_TROLLS:
		case ORCS:
		case RATS:
		case UNDEAD_EASY:
		case UNDEAD_HARD:
			/* Grass untested or not nice */
			return 0;
		}
		throw Exceptions.newUnmatchedISE(depth.toDungeonKind());
	}

	@Override
	protected int getLevelSize(IRNG stable, RVELevelIdentifier depth, boolean widthOrHeight) {
		return widthOrHeight ? 50 : 25;
	}

	@Override
	protected int getWaterPercentage(IRNG stable, RVELevelIdentifier depth) {
		return stable.between(10, 26);
	}

	@Override
	protected boolean installRectangleRoomGenerator(RVELevelIdentifier depth) {
		switch (depth.toDungeonKind()) {
		case KOBOLDS:
			return false;
		case EVIL: case GOBLINS: case OGRES_N_TROLLS: case ORCS: case RATS: case UNDEAD_EASY: case UNDEAD_HARD:
			return true;
		}
		throw Exceptions.newUnmatchedISE(depth.toDungeonKind());
	}
}
