package com.hgames.core.rogueversusevil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.color.MudColors;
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
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class RVELevelGenerator<T> extends SkeletalLevelGenerator<RVELevelIdentifier, T> {

	private transient IQuestGenerator<RVELevelIdentifier> quests;
	private final IItemGenerator<RVELevelIdentifier> items;

	private static final long serialVersionUID = 8029387580805640985L;

	public RVELevelGenerator(HTitle<RVELevelIdentifier> title) {
		super(title);
		this.quests = new RVEQuestGenerator();
		this.items = new RVEItemGenerator(title.getFoundry());
	}

	@Override
	public EnumMultiset<AltarKind> getAltars(IRNG stable) {
		return null;
	}

	@Override
	public EnumMap<ForgeKind, Integer> getForges(IRNG stable, RVELevelIdentifier depth) {
		return null;
	}

	@Override
	public LevelColorsBuilder getGridColors(RVELevelIdentifier depth) {
		switch (depth.toDungeonKind()) {
		case EVIL:
		case GOBLINS:
			break;
		case KOBOLDS:
			return new MudColors();
		case OGRES_N_TROLLS:
		case ORCS:
			break;
		case RATS:
			return new GreyCastleGridColors();
		case UNDEAD_EASY:
		case UNDEAD_HARD:
			break;
		}
		final LevelColorsBuilder result = new GreyCastleGridColors();
		Global.errLog(Tags.GAME, "Using default color theme for level " + depth + ": " + result.getTheme() + ". Please specify it explicitly.");
		return result;
	}

	@Override
	public IItemGenerator<RVELevelIdentifier> getItemGenerator(RVELevelIdentifier depth) {
		return items;
	}

	@Override
	public HMonstersGenerator<RVELevelIdentifier> getMonsterGenerator() {
		return new RVEMonstersGenerator();
	}

	@Override
	public int getNumberOfBarrelsSpots(IRNG stable, RVELevelIdentifier depth) {
		return stable.between(1, 5);
	}

	@Override
	public int getNumberOfChests(IRNG stable, RVELevelIdentifier depth) {
		return 0;
	}

	@Override
	public int getNumberOfClosedDoors(IRNG stable, RVELevelIdentifier depth) {
		return 0;
	}

	@Override
	public int getNumberOfCorpses(IRNG stable, RVELevelIdentifier depth) {
		return 32;
	}

	@Override
	public int getNumberOfMonsters(IRNG stable, RVELevelIdentifier depth) {
		// FIXME OMA Replace this dummy value
		return 8;
	}

	@Override
	public IQuestGenerator<RVELevelIdentifier> getQuestGenerator() {
		if (quests == null)
			quests = new RVEQuestGenerator();
		return quests;
	}

	@Override
	public int getSizeOfPoisonousArea(IRNG stable, RVELevelIdentifier depth) {
		return 0;
	}

	@Override
	public ArrayList<SpecialRoomCreator<RVELevelIdentifier, T>> getSpecialRoomCreators(IRNG stable,
			RVELevelIdentifier depth) {
		return null;
	}

	@Override
	public List<Statue> getStableStatues(IRNG stable, RVELevelIdentifier depth) {
		// There are no sprites for statues in tiny dungeon (MISSING-TILE)
		return Collections.emptyList();
	}

	@Override
	public int getTaintingProbability(RVELevelIdentifier depth) {
		return 6;
	}

	@Override
	public double getTorchDistribution(RVELevelIdentifier depth) {
		return TORCHES_BASE_DISTRIBUTION;
	}

	@Override
	public boolean isDangerous(RVELevelIdentifier depth, MKind mk) {
		return false;
	}

	@Override
	public boolean isSaved() {
		return true; // For the rewards
	}

	@Override
	protected void configureDungeonForQuests(IRNG stable, RVELevelIdentifier depth, DungeonGenerator dgen) {
		/* Nothing done for now */
	}

	@Override
	protected MapGenerator<RVELevelIdentifier> getMapGenerator() {
		return new RVEMapGenerator(title);
	}

}
