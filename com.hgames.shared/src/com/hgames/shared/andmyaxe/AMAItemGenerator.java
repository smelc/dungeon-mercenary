package com.hgames.shared.andmyaxe;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemCategory;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.level.Level;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
final class AMAItemGenerator extends IItemGenerator.Skeleton {

	public AMAItemGenerator(int depth, int seenTheseTimes) {
		super(depth, seenTheseTimes);
	}

	@Override
	public Collection<Item> getItems(RNG stable) {
		final List<Item> result = Utils.newArrayListWithCapacity(16);

		if (seenTheseTimes == 0) {
			if (!life) {
				/*
				 * There's always a potion of life at level 1, 50% chance at
				 * level 2, then 33% chance
				 */
				if (depth == Level.STARTING_DEPTH
						|| (depth == Level.STARTING_DEPTH + 1 && stable.nextInt(2) == 0)
						|| stable.nextInt(3) == 0) {
					result.add(Potions.newPotion(PotionKind.LIFE, 1));
					life |= true;
				}
			}
			// if (depth == Level.STARTING_DEPTH) {
			// /* There'a always a dynamic bomb at level 1 */
			// result.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE));
			// }
		}

		if (!health) {
			/* There's always a potion of health per level */
			result.add(Potions.newPotion(PotionKind.HEALTH, 1));
			health |= true;
		}

		if (seenTheseTimes == 0 && !fancyRunic && depth == Level.STARTING_DEPTH) {
			/* There's always a fancy (i.e. non boost) runic at level 1 */
			result.add(new IRunic.Impl(1, stable.getRandomElement(IRunic.Util.NON_VANILLAS)));
			fancyRunic = true;
		}

		if (seenTheseTimes == 0 && Level.STARTING_DEPTH < depth) {
			/* There's a runic at every level */
			final RunicKind rk;
			if (stable.nextInt(3) == 0)
				/* 1/3 chance to be fancy */
				rk = stable.getRandomElement(IRunic.Util.NON_VANILLAS);
			else
				/* 2/3 chance to be boost */
				rk = RunicKind.VANILLA;
			result.add(new IRunic.Impl(1, rk));
		}

		/* -2/+2 variation */
		final int off = stable.nextInt(3);
		/* nb items: 4 + [-2,+2] */
		final int nbItems = stable.nextInt(4 + (stable.nextBoolean() ? -off : off));

		for (int i = 0; i < nbItems; i++) {
			Item next = null;
			switch (stable.nextInt(5)) {
			case 0:
				next = getWeapon(stable, null);
				break;
			case 1:
				next = getArmor(stable);
				break;
			case 2:
				next = getShield(stable);
				break;
			case 3:
			case 4:
				next = getPotion(stable);
				break;
			default:
				Global.log(SquidTags.GENERATION,
						"Unexpected state in " + getClass().getSimpleName() + "::getItems(RNG)");
			}
			if (next != null)
				result.add(next);
		}

		return result;
	}

	@Override
	public/* @Nullable */Item getItemForChest(RNG stable) {
		switch (stable.nextInt(11)) {
		case 0:
			return getRunic(stable);
		case 1:
		case 2:
			return getWeapon(stable, null);
		case 3:
		case 4:
			return getShield(stable);
		case 5:
		case 6:
			return getArmor(stable);
		case 7:
			/* Because it cannot be returned by getPotion */
			return Potions.newPotion(PotionKind.HEALTH, 1);
		default:
			return getPotion(stable);
		}
	}

	@Override
	public Collection<Item> getItemsForRack(RNG stable, int nb) {
		final List<Item> result = Utils.newArrayListWithCapacity(nb);
		final ItemCategory category;
		final int batch = Level.MAX_DEPTH / 3;
		if (depth <= batch)
			category = ItemCategory.LIGHT;
		else if (depth <= 2 * batch)
			category = ItemCategory.MIDDLE;
		else
			category = ItemCategory.HEAVY;
		for (int i = 0; i < nb; i++) {
			final Item additional;
			switch (stable.nextInt(4)) {
			case 0:
			case 1:
				additional = getWeapon(stable, EnumSet.of(category));
				break;
			case 2:
				/* armor */
				additional = getArmor(stable);
				break;
			case 3:
				/* shield */
				additional = getShield(stable);
				break;
			default:
				Global.log(SquidTags.GENERATION,
						"Unexpected state in " + getClass().getSimpleName() + "#getItemForRack");
				continue;
			}
			if (additional != null)
				result.add(additional);
		}
		return result;
	}
}