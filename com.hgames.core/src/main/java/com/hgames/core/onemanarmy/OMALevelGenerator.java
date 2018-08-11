package com.hgames.core.onemanarmy;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.generation.SkeletalLevelGenerator;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.level.MapOnlyLevelBuildingInstructions;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class OMALevelGenerator<T> extends SkeletalLevelGenerator<OneManArmyLevelIdentifier, T> {

	private HTitle<OneManArmyLevelIdentifier> title;

	private static final long serialVersionUID = 8029387580805640985L;

	public OMALevelGenerator(HTitle<OneManArmyLevelIdentifier> title) {
		super(title);
	}

	@Override
	public EnumMultiset<AltarKind> getAltars(IRNG stable) {
		return null;
	}

	@Override
	public MapOnlyLevelBuildingInstructions getBuildingInstructions(HPool pool, IRNG stable,
			OneManArmyLevelIdentifier depth)
			throws UnbuildableLevel {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public EnumMap<ForgeKind, Integer> getForges(IRNG stable, OneManArmyLevelIdentifier depth) {
		return null;
	}

	@Override
	public LevelColorsBuilder getGridColors(OneManArmyLevelIdentifier depth) {
		return new GreyCastleGridColors();
	}

	@Override
	public IItemGenerator<OneManArmyLevelIdentifier> getItemGenerator(OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HMonstersGenerator<OneManArmyLevelIdentifier> getMonsterGenerator() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfBarrelsSpots(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfChests(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfClosedDoors(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfCorpses(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfMonsters(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IQuestGenerator<OneManArmyLevelIdentifier> getQuestGenerator() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getSizeOfPoisonousArea(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<SpecialRoomCreator<OneManArmyLevelIdentifier, T>> getSpecialRoomCreators(
			IRNG stable,
			OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Statue> getStableStatues(IRNG stable, OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getTorchDistribution(OneManArmyLevelIdentifier depth) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean isDangerous(OneManArmyLevelIdentifier depth, MKind mk) {
		return false;
	}
}
