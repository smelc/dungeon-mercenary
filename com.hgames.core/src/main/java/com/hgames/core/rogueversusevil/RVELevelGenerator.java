package com.hgames.core.rogueversusevil;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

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
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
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

	/** Levels where a life potion was dropped so far. We aim for one per dungeon (not one per level). */
	private final Set<RVEDungeonKind> lifeDrops;
	/** Drops besides the auto health and life */

	private final IQuestGenerator<RVELevelIdentifier> quests;
	private final IItemGenerator<RVELevelIdentifier> items;

	private static final long serialVersionUID = 8029387580805640985L;

	public RVELevelGenerator(HTitle<RVELevelIdentifier> title, IRNG stable) {
		super(title);
		this.quests = new RVEQuestGenerator(title, stable);
		this.items = new RVEItemGenerator(title.getFoundry());
		this.lifeDrops = EnumSet.noneOf(RVEDungeonKind.class);
	}

	@Override public EnumMultiset<AltarKind> getAltars(IRNG stable) { return null; }

	@Override
	public List<Item> getDrops(IRNG stable, RVELevelIdentifier depth) {
		final List<Item> result = Lists.newArrayList();
		final RVEDungeonKind dungeonKind = depth.toDungeonKind();
		if (dungeonKind == RVEDungeonKind.UNDEAD_HARD && depth.depthInDungeon() % 4 != 0)
			/* These levels are very small, do drops only every 4 levels */
			return result;
		if (!lifeDrops.contains(dungeonKind)) {
			/* No life pot in this dungeon yet */
			if (stable.nextBoolean()) {
				result.add(Potion.LIFE);
				lifeDrops.add(dungeonKind);
			}
			if (!lifeDrops.contains(dungeonKind) && depth.getMoreDifficult() == depth) {
				/* Last chance */
				if (stable.roll(4, 5)) {
					result.add(Potion.LIFE);
					lifeDrops.add(dungeonKind);
				}
			}
		} else {
			/*
			 * A life pot dropped in this dungeon already. If you're very lucky you can get
			 * another one (3/100).
			 */
			if (stable.roll(0, 33)) result.add(Potion.LIFE);
		}
		result.add(Potion.HEALTH); // A health potion in each level

		switch (depth) {
		case UNDEAD_EASY1:
			/* Add some negation potions, otherwise next level is too hard (clean up in front
			 * of escape stair) */
			result.add(Potion.NEGATION);
			result.add(stable.nextBoolean() ? Potion.FURY : Potion.NEGATION);
			break;
		case EVIL1:
		case EVIL2:
		case EVIL3:
		case EVIL4:
		case GOBLINS1:
		case GOBLINS2:
		case KOBOLDS1:
		case KOBOLDS2:
		case KOBOLDS3:
		case OGRES_N_TROLLS1:
		case OGRES_N_TROLLS2:
		case OGRES_N_TROLLS3:
		case ORCS1:
		case ORCS2:
		case RATS1:
		case UNDEAD_EASY2:
		case UNDEAD_HARD1:
		case UNDEAD_HARD2:
		case UNDEAD_HARD3:
		case UNDEAD_HARD4:
		case UNDEAD_HARD5:
		case UNDEAD_HARD6:
		case UNDEAD_HARD7:
		case UNDEAD_HARD8:
			break;
		}

		final int bound = 1 + stable.nextInt(3);
		final IItemGenerator<RVELevelIdentifier> gen = getItemGenerator(depth);

		final EnumMultiset<ItemKind> drops = EnumMultiset.noneOf(ItemKind.class);

		final EnumSet<ItemKind> core = EnumSet.of(ItemKind.ARMOR, ItemKind.SHIELD, ItemKind.WEAPON);
		final EnumSet<ItemKind> extra = EnumSet.allOf(ItemKind.class);
		{
			extra.removeAll(core);
			extra.remove(ItemKind.MISC);
			extra.remove(ItemKind.RUNIC);
		}

		boolean coreHere = false;
		boolean extraHere = false;
		for (int i = 0; i < bound; i++) {
			final Item item = gen.getRandom(stable, depth);
			final ItemKind kind = item.getItemKind();
			coreHere |= core.contains(kind);
			extraHere |= extra.contains(kind);
			result.add(item);
			drops.add(item.getItemKind());
		}

		if (!coreHere) {
			/* Add one */
			final ItemKind chosen = stable.getRandomElement(core.toArray(new ItemKind[core.size()]));
			result.add(gen.getOne(stable, chosen, depth));
			drops.add(chosen);
		}

		if (!extraHere) {
			/* Add one */
			final ItemKind chosen = stable.getRandomElement(extra.toArray(new ItemKind[extra.size()]));
			result.add(gen.getOne(stable, chosen, depth));
			drops.add(chosen);
		}

		if (!drops.contains(ItemKind.WEAPON)) {
			/* At least one offensive item per level */
			result.add(gen.getOne(stable, ItemKind.WEAPON, depth));
			drops.add(ItemKind.WEAPON);
			if (Global.DEBUG) Global.infoLog(Tags.GENERATION, "Added a weapon drop at " + depth);
		}

		if (!(drops.contains(ItemKind.ARMOR) || drops.contains(ItemKind.SHIELD))) {
			/* At least one defensive item per level */
			final ItemKind chosen = stable.nextBoolean() ? ItemKind.ARMOR : ItemKind.SHIELD;
			result.add(gen.getOne(stable, chosen, depth));
			drops.add(chosen);
			if (Global.DEBUG) Global.infoLog(Tags.GENERATION, "Added a " + chosen + " drop at " + depth);
		}

		if (Global.DEBUG) {
			if (result.isEmpty())
				Global.infoLog(Tags.GENERATION, "No drops at " + depth);
			else {
				Global.infoLog(Tags.GENERATION, result.size() + " drops at " + depth + ":");
				for (Item drop : result)
					Global.infoLog(Tags.GENERATION, "  " + drop);
			}
		}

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
