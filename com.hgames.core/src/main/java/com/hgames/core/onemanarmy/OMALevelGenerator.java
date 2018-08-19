package com.hgames.core.onemanarmy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.generation.SkeletalLevelGenerator;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class OMALevelGenerator<T> extends SkeletalLevelGenerator<OneManArmyLevelIdentifier, T> {

	private final IQuestGenerator<OneManArmyLevelIdentifier> quests;
	private final IItemGenerator<OneManArmyLevelIdentifier> items;

	private static final long serialVersionUID = 8029387580805640985L;

	public OMALevelGenerator(HTitle<OneManArmyLevelIdentifier> title) {
		super(title);
		this.quests = new OMAQuestGenerator();
		this.items = new OMAItemGenerator(title.getFoundry());
	}

	@Override
	public EnumMultiset<AltarKind> getAltars(IRNG stable) {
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
		return items;
	}

	@Override
	public HMonstersGenerator<OneManArmyLevelIdentifier> getMonsterGenerator() {
		return new OMAMonstersGenerator();
	}

	@Override
	public int getNumberOfBarrelsSpots(IRNG stable, OneManArmyLevelIdentifier depth) {
		return stable.between(1, 5);
	}

	@Override
	public int getNumberOfChests(IRNG stable, OneManArmyLevelIdentifier depth) {
		return 0;
	}

	@Override
	public int getNumberOfClosedDoors(IRNG stable, OneManArmyLevelIdentifier depth) {
		return 0;
	}

	@Override
	public int getNumberOfCorpses(IRNG stable, OneManArmyLevelIdentifier depth) {
		return 32;
	}

	@Override
	public int getNumberOfMonsters(IRNG stable, OneManArmyLevelIdentifier depth) {
		// FIXME OMA Replace this dummy value
		return 8;
	}

	@Override
	public IQuestGenerator<OneManArmyLevelIdentifier> getQuestGenerator() {
		return quests;
	}

	@Override
	public int getSizeOfPoisonousArea(IRNG stable, OneManArmyLevelIdentifier depth) {
		return 0;
	}

	@Override
	public ArrayList<SpecialRoomCreator<OneManArmyLevelIdentifier, T>> getSpecialRoomCreators(IRNG stable,
			OneManArmyLevelIdentifier depth) {
		return null;
	}

	@Override
	public List<Statue> getStableStatues(IRNG stable, OneManArmyLevelIdentifier depth) {
		// There are no sprites for statues in tiny dungeon (MISSING-TILE)
		return Collections.emptyList();
	}

	@Override
	public int getTaintingProbability(OneManArmyLevelIdentifier depth) {
		return 6;
	}

	@Override
	public double getTorchDistribution(OneManArmyLevelIdentifier depth) {
		return TORCHES_BASE_DISTRIBUTION;
	}

	@Override
	public boolean isDangerous(OneManArmyLevelIdentifier depth, MKind mk) {
		return false;
	}

	@Override
	public boolean isSaved() {
		return false;
	}

	@Override
	protected void configureDungeonForQuests(IRNG stable, OneManArmyLevelIdentifier depth, DungeonGenerator dgen) {
		/* Nothing done for now */
	}

	@Override
	protected MapGenerator<OneManArmyLevelIdentifier> getMapGenerator() {
		return new OMAMapGenerator(title);
	}

}
