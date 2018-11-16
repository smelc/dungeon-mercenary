package com.hgames.core.rogueversusevil;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

public final class RVEItemGenerator extends IItemGenerator.Skeleton<RVELevelIdentifier> {

	private static final long serialVersionUID = 8786621288525184037L;

	public RVEItemGenerator(Foundry foundry) {
		super(foundry);
	}

	@Override
	public List<Item> getBookshelfInGoblinThroneRoom(IRNG stable, RVELevelIdentifier depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getItemsForLevel(IRNG stable, RVELevelIdentifier depth) {
		return Lists.newArrayList();
	}

	@Override
	public List<Item> getItemsForRack(IRNG stable, RVELevelIdentifier depth, int nb) {
		assert false;
		return Collections.emptyList();
	}

	@Deprecated
	public List<List<Item>> getItemsForRewardsScreen(IRNG stable, RVEDungeonKind dungeon, int nbLists) {
		final List<List<Item>> result = Lists.newArrayListWithExpectedSize(nbLists);
		{
			/* First batch */
			final List<Item> fst = Lists.newArrayList();
			/* Always a health pot first */
			fst.add(Potion.HEALTH);
			final Potion potion = getPotionRandomly(stable);
			fst.add(potion);
			if (!isMajor(potion) || stable.nextInt(5) == 0)
				fst.add(getPotionRandomly(stable));
		}
		final int bound = nbLists * 6;
		{
			final List<List<Item>> nexts = Lists.newArrayListWithExpectedSize(bound);
			while (nexts.size() < bound)
				nexts.add(generateRewards(stable, dungeon));
			float gsum = 0;
			final int sz = nexts.size();
			for (int i = 0; i < sz; i++) {
				final List<Item> list = nexts.get(i);
				gsum += (float) goodness(list) / (float) list.size();
			}
			final float mean = gsum / sz;
			Collections.sort(nexts, new Comparator<List<Item>>() {
				@Override
				public int compare(List<Item> o1, List<Item> o2) {
					final int goodness1 = goodness(o1);
					final int goodness2 = goodness(o1);
					final float diff1 = Math.abs(mean - goodness1);
					final float diff2 = Math.abs(mean - goodness2);
					return Float.compare(diff1, diff2);
				}});
			int i = 0;
			while (result.size() < nbLists && i < nexts.size())
				result.add(nexts.get(i++));
		}
		return result;
	}

	@Override
	public Item getReward(IRNG stable, RVELevelIdentifier depth) {
		final int i = stable.nextInt(5);
		switch (i) {
		case 0: return getWeapon(stable, depth);
		case 1: return getShield(stable, depth);
		case 2: return getArmor(stable, depth);
		case 3: return getPotion(stable, depth);
		case 4: return getSpell(stable, depth);
		}
		Global.errLog(Tags.GENERATION, "Unmatched index in " + getClass().getSimpleName() + "::getReward");
		return null;
	}

	@Override
	protected int getNbRunics(IRNG stable, RVELevelIdentifier depth, int itemRunicLikeliness) {
		final RVEDungeonKind dungeon = depth.toDungeonKind();
		int result = 0;
		switch (dungeon) {
		case EVIL:
			result = 4 + (stable.nextBoolean() ? 1 : 0);
			break;
		case GOBLINS:
			result = stable.nextInt(3) == 0 ? 0 : 1;
			break;
		case KOBOLDS:
		case UNDEAD_EASY:
			result = stable.nextBoolean() ? 1 : 0;
			break;
		case OGRES_N_TROLLS:
			result = 1 + (stable.nextBoolean() ? 1 : 0) + (stable.nextInt(3) == 0 ? 1 : 0);
			break;
		case ORCS:
			result = 1 + (stable.nextInt(3) == 0 ? 1 : 0);
			break;
		case RATS:
			result = stable.nextInt(3) == 0 ? 1 : 0;
			break;
		case UNDEAD_HARD:
			result = 2 + (stable.nextBoolean() ? 1 : 0) + (stable.nextBoolean() ? 1 : 0);
			break;
		}
		if (stable.nextInt(6) == 0)
			result++;
		return result;
	}

	@Override
	protected ItemKind getNextItemKind(IRNG stable, RVELevelIdentifier depth) {
		while (true) {
			final ItemKind result = stable.getRandomElement(ItemKind.values());
			switch (result) {
			case MISC: case RUNIC:
				/* Do not generate MISC (usual) and neither runics */
				continue;
			case ARMOR: case BOMB: case POTION:
			case RING: case SHIELD: case SPELL: case WEAPON:
				return result;
			}
		}
	}

	@Override
	protected int getProbability(RVELevelIdentifier depth_, ItemCategory category) {
		switch (depth_.toDungeonKind()) {
		case EVIL:
			switch (category) {
			case HEAVY: return 40;
			case MIDDLE: return 100 - (40 + 10);
			case LIGHT: default: return 10;
			}
		case KOBOLDS:
		case RATS:
			switch (category) {
			case HEAVY: case MIDDLE: default: return 0;
			case LIGHT: return 100;
			}
		case OGRES_N_TROLLS:
			switch (category) {
			case HEAVY: case LIGHT: case MIDDLE: default: return 33;
			}
		case ORCS:
			switch (category) {
			case HEAVY: default:  return 0;
			case LIGHT:  return 66;
			case MIDDLE: return 33;
			}
		case GOBLINS:
		case UNDEAD_EASY:
			switch (category) {
			case HEAVY: default:  return 0;
			case LIGHT:  return 80;
			case MIDDLE: return 20;
			}
		case UNDEAD_HARD:
			switch (category) {
			case HEAVY: default:  return 0;
			case LIGHT:  return 80;
			case MIDDLE: return 20;
			}
		}
		throw Exceptions.newUnmatchedISE(depth_.toDungeonKind());
	}

	@Override
	protected RingKind getRingKind(IRNG stable, RVELevelIdentifier depth) {
		while (true) {
			final RingKind result = super.getRingKind(stable, depth);
			switch (result) {
			case SIGHT: continue;
			case AWARENESS: case DEXTERITY: case STRENGTH: case TOUGHNESS:
						return result;
			}
		}
	}

	@Override
	protected RunicKind getRunicKind(IRNG stable) {
		return stable.nextInt(4) == 0 ? RunicKind.VANILLA : stable.getRandomElement(IRunic.Util.NON_VANILLAS);
	}

	@Override
	/*
	 * Contrary to its super implementation, this method returns more focused runics
	 * (less chance to have different runics)
	 */
	protected EnumMultiset<RunicKind> getRunics(IRNG stable, int nb) {
		if (nb == 1)
			return super.getRunics(stable, nb);
		else if (nb == 2) {
			if (stable.nextBoolean())
				/* 50%: +2 */
				return EnumMultiset.of(RunicKind.class, getRunicKind(stable), nb);
			else
				/* 50%: likely +1 +1 */
				return super.getRunics(stable, nb);
		} else if (nb == 3) {
			final int roll = stable.nextInt(8);
			assert 0 <= roll && roll < 8;
			if (roll <= 3)
				/* 0, 1, 2, 3: +3 */
				return EnumMultiset.of(RunicKind.class, getRunicKind(stable), nb);
			else if (roll <= 6) {
				/* 3, 4, 5, 6: +2, +1 */
				final EnumMultiset<RunicKind> result = EnumMultiset.noneOf(RunicKind.class);
				return result;
			} else {
				assert roll == 7;
				/* 7: likely +1 +1 +1 */
				return super.getRunics(stable, nb);
			}
		} else {
			final int quo = nb / 3;
			final int rest = nb % 3;
			final EnumMultiset<RunicKind> result = EnumMultiset.noneOf(RunicKind.class);
			for (int i = 0; i < quo; i++)
				result.union(getRunics(stable, 3));
			if (0 < rest)
				result.union(getRunics(stable, rest));
			return result;
		}
	}

	@Override
	/* Doesn't return null, we don't want blank spells */
	protected SpellKind getSpellKind(IRNG stable, RVELevelIdentifier depth) {
		while (true) {
			final SpellKind k = stable.getRandomElement(SpellKind.values());
			if (k.canBeGenerated())
				return k;
		}
	}

	private List<Item> generateRewards(IRNG stable, RVEDungeonKind dungeon) {
		final List<Item> result = Lists.newArrayList();
		final int nbWAS = 1 + (stable.nextInt(10) == 0 ? 1 : 0);
		int nbItems = 1;
		switch (dungeon) {
		case EVIL:
			assert false;
			break;
		case RATS:
		case UNDEAD_EASY:
		case KOBOLDS:
			nbItems += 1;
			break;
		case GOBLINS:
		case OGRES_N_TROLLS:
		case ORCS:
			nbItems += 2;
			break;
		case UNDEAD_HARD:
			nbItems += 3;
			break;
		}
		final RVELevelIdentifier first = dungeon.toStartingLevel();
		for (int i = 0; i < nbWAS && result.size() < nbItems; i++) {
			final Item item = getWeaponArmorOrShield(stable, first);
			if (item == null) assert false;
			else result.add(item);
		}
		return result;
	}

	/** @return true for a weapon, false for an armor, null for a shield */
	private Item getWeaponArmorOrShield(IRNG stable, RVELevelIdentifier depth) {
		final int roll = stable.nextInt(3);
		switch (roll) {
		case 0:
			/* Weapon */
			return getWeapon(stable, depth);
		case 1:
			/* Armor */
			return getArmor(stable, depth);
		case 2:
			/* Shield */
			return getShield(stable, depth);
		default:
			assert false;
			return null;
		}
	}

	private static int goodness(/*@Nullable*/ IRunics runics) {
		int result = 0;
		if (runics == null)
			return 0;
		for (RunicKind rkind : RunicKind.values())
			result += runics.getLevel(rkind);
		return result;
	}

	private static int goodness(Item item) {
		int result = 1;
		switch (item.getItemKind()) {
		case ARMOR:
			result += goodness(((Armor) item).getArmorKind().getItemCategory());
			break;
		case SHIELD:
			result += goodness(((Shield) item).getShieldKind().getItemCategory());
			break;
		case WEAPON:
			result += goodness(((Weapon) item).getWeaponKind().getItemCategory());
			break;
		case BOMB:
		case MISC:
		case POTION:
		case RING:
		case RUNIC:
		case SPELL:
			result += goodness(((Spell) item).getSpellKind());
			break;
		}
		if (item instanceof ItemWithRunics) {
			final ItemWithRunics iwr = (ItemWithRunics) item;
			result += goodness(iwr.getRunics());
		}
		return result;
	}

	private static int goodness(ItemCategory category) {
		switch (category) {
		case HEAVY:
			return 3;
		case LIGHT:
			return 1;
		case MIDDLE:
			return 2;
		}
		throw Exceptions.newUnmatchedISE(category);
	}

	private static int goodness(List<Item> items) {
		final int sz = items.size();
		int goodness = 0;
		for (int i = 0; i < sz; i++)
			goodness += goodness(items.get(i));
		return goodness;
	}

	private static int goodness(SpellKind skind) {
		switch (skind) {
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case DARK_INVOCATION:
		case DRAGON_BREATH:
		case DRAGON_SLAYING:
		case FIREBOLT:
		case FORCE:
		case HEALTH:
		case LAY_EGG:
		case LIGHTNING:
		case MAGIC_DRAIN:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case POISON:
		case PROTECTION:
		case RAISE_SKELETON:
		case SLOWNESS:
		case TELEPORTATION:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return 1;
		case FINGER_OF_DEATH:
		case PARALYSIS:
			return 2;
		case QUIETUS:
			return 3;
		}
		throw Exceptions.newUnmatchedISE(skind);
	}

	private static boolean isMajor(Potion potion) {
		switch (potion) {
		case FURY:
		case HEALTH:
		case MANY_COLORS:
		case NEGATION:
		case POISON_IMMUNITY:
		case TELEPATHY:
			return false;
		case LIFE:
		case STONE_HEART:
			return true;
		}
		throw Exceptions.newUnmatchedISE(potion);
	}

}
