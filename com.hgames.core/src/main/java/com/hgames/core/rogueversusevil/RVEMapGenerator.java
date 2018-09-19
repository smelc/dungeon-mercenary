package com.hgames.core.rogueversusevil;

import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.title.TitleKind;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;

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
		// FIXME RVE Configure complexity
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
		// (MISSING-TILE-TINY) It's there actually, but it doesn't look
		// like shallow water
		dg.setAllowShallowWater(false);
	}

	@Override
	protected int[] getChasms(IRNG stable, RVELevelIdentifier depth) {
		return null;
	}

	@Override
	protected int getDoorsPercentage(IRNG stable, RVELevelIdentifier depth) {
		return stable.between(20, 60);
	}

	@Override
	protected int getGrassPercentage(IRNG stable, RVELevelIdentifier depth) {
		return stable.between(10, 31);
	}

	@Override
	protected int getLevelSize(IRNG stable, RVELevelIdentifier depth, boolean widthOrHeight) {
		return widthOrHeight ? 50 : 25;
	}

	@Override
	protected int getWaterPercentage(IRNG stable, RVELevelIdentifier depth) {
		return stable.between(10, 26);
	}

}
