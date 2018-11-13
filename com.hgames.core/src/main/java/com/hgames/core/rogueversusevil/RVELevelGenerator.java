package com.hgames.core.rogueversusevil;

import java.util.EnumMap;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.color.MudColors;
import com.hgames.core.color.UndeadDesolationGridColors;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.generation.SkeletalLevelGenerator;
import com.hgames.core.gridelement.floor.TrapKind;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class RVELevelGenerator<T> extends SkeletalLevelGenerator<RVELevelIdentifier, T> {

	private final IQuestGenerator<RVELevelIdentifier> quests;
	private final IItemGenerator<RVELevelIdentifier> items;

	private static final long serialVersionUID = 8029387580805640985L;

	public RVELevelGenerator(HTitle<RVELevelIdentifier> title, IRNG stable) {
		super(title);
		this.quests = new RVEQuestGenerator(title, stable);
		this.items = new RVEItemGenerator(title.getFoundry());
	}

	@Override public EnumMultiset<AltarKind> getAltars(IRNG stable) { return null; }

	@Override public List<Item> getDrops(IRNG stable, RVELevelIdentifier depth) {
		final List<Item> result = Lists.newArrayList();
		result.add(Potion.HEALTH);
		final int bound = 1 + stable.nextInt(2);
		final IItemGenerator<RVELevelIdentifier> gen = getItemGenerator(depth);
		for (int i = 0; i < bound; i++)
			result.add(gen.getRandom(stable, depth));
		return result;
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
			return new UndeadDesolationGridColors();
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
		switch (depth.toDungeonKind()) {
		case EVIL:
		case GOBLINS:
			break;
		case KOBOLDS:
			return 12 + depth.depthInDungeon();
		case OGRES_N_TROLLS:
		case ORCS:
			break;
		case RATS:
			/* Should not matter, generator ignores the value */
			return 12;
		case UNDEAD_EASY:
			// These dungeons are quite crowded
			return 16 + (depth.depthInDungeon() * 5);
		case UNDEAD_HARD:
			break;
		}
		assert false;
		return 8;
	}

	@Override
	public IQuestGenerator<RVELevelIdentifier> getQuestGenerator() {
		return quests;
	}

	@Override
	public int getSizeOfPoisonousArea(IRNG stable, RVELevelIdentifier depth) {
		return 0;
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
	public EnumMultiset<TrapKind> getTraps(IRNG stable, RVELevelIdentifier depth) {
		TrapKind[] kinds = null;
		int num = 0;
		switch (depth.toDungeonKind()) {
		case KOBOLDS:
			num += 3 + stable.nextInt(3);
			kinds = TrapKind.SMALL;
			break;
		case ORCS:
			num += stable.nextInt(3);
			kinds = TrapKind.values();
			break;
		case EVIL:
			num += stable.nextInt(8);
			kinds = TrapKind.LARGE;
			break;
		case GOBLINS:
			num += stable.nextInt(2);
			kinds = TrapKind.SMALL;
			break;
		case RATS:
			num = 1;
			kinds = TrapKind.SMALL;
			break;
		case OGRES_N_TROLLS:
		case UNDEAD_EASY:
		case UNDEAD_HARD:
			break;
		}
		if (num == 0) return null;
		if (kinds == null) { assert false; return null; }
		final EnumMultiset<TrapKind> result = EnumMultiset.noneOf(TrapKind.class);
		for (int i = 0; i < num; i++)
			result.add(stable.getRandomElement(kinds));
		return result;
	}

	@Override
	public int getTrapKnowledgeProbability(RVELevelIdentifier depth) {
		switch (depth.toDungeonKind()) {
		case EVIL:
			return 0;
		case GOBLINS:
		case ORCS:
			return 33;
		case KOBOLDS:
			return 50;
		case UNDEAD_EASY:
			return 40;
		case OGRES_N_TROLLS:
			return 25;
		case RATS:
			return 100;
		case UNDEAD_HARD:
			return 10;
		}
		throw Exceptions.newUnmatchedISE(depth.toDungeonKind());
	}

	@Override
	public boolean isDangerous(RVELevelIdentifier depth, MKind mk) {
		return false;
	}

	@Override
	public boolean isSaved() {
		return true; // For the rewards
	}

	@Override protected IItemGenerator<RVELevelIdentifier> getItemGenerator() { return items; }
	@Override protected MapGenerator<RVELevelIdentifier> getMapGenerator() { return new RVEMapGenerator(title); }

	@Override
	protected int getNumberStableStatues(IRNG stable, RVELevelIdentifier depth) {
		switch (depth.toDungeonKind()) {
		case GOBLINS:
		case KOBOLDS:
		case OGRES_N_TROLLS:
		case ORCS:
		case UNDEAD_HARD:
			return 0;
		case RATS:
			return 1;
		case EVIL:
		case UNDEAD_EASY:
			return (stable.nextInt(3) == 0 ? 1 : 0) + (stable.nextInt(3) == 0 ? 1 : 0);
		}
		throw Exceptions.newUnmatchedISE(depth.toDungeonKind());
	}

}
