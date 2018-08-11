package com.hgames.core.onemanarmy;

import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.core.title.TitleKind;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class OMAMapGenerator extends SkeletalMapGenerator<OneManArmyLevelIdentifier> {

	protected final HTitle<OneManArmyLevelIdentifier> title;

	public OMAMapGenerator(HTitle<OneManArmyLevelIdentifier> title) {
		this.title = title;
	}

	@Override
	public DungeonGenerator getDungeonGenerator(IRNG stable, OneManArmyLevelIdentifier depth) {
		assert title.getKind() == TitleKind.DM;
		final DungeonGenerator dg = buildDungeonGenerato(stable, depth);
		// FIXME OMA Configure complexity
		configureDungeonGenerator(stable, depth, dg);
		return dg;
	}

	@Override
	public DungeonPrepper getDungeonPrepper(DungeonGenerator dgen) throws UnbuildableLevel {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected int[] getChasms(IRNG stable, OneManArmyLevelIdentifier depth) {
		return null;
	}

	@Override
	protected int getDoorsPercentage(IRNG stable, OneManArmyLevelIdentifier depth) {
		return stable.between(20, 60);
	}

	@Override
	protected int getGrassPercentage(IRNG stable, OneManArmyLevelIdentifier depth) {
		return stable.between(10, 31);
	}

	@Override
	protected int getLevelSize(IRNG stable, OneManArmyLevelIdentifier depth, boolean widthOrHeight) {
		return widthOrHeight ? 50 : 25;
	}

	@Override
	protected int getWaterPercentage(IRNG stable, OneManArmyLevelIdentifier depth) {
		return stable.between(10, 26);
	}

}
