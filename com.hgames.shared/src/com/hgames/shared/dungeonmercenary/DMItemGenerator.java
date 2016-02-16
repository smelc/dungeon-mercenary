package com.hgames.shared.dungeonmercenary;

import java.util.Collection;
import java.util.Collections;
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
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.EnglishMessages;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
final class DMItemGenerator extends IItemGenerator.Skeleton {

	public DMItemGenerator(int depth, int seenTheseTimes) {
		super(depth, seenTheseTimes);
	}

	@Override
	public Collection<Item> getItems(RNG stable) {
		if (0 < seenTheseTimes)
			/* Do not generate items for a depth already seen */
			return Collections.emptyList();

		final List<Item> result = Utils.newArrayListWithCapacity(16);

		/*
		 * There's always a potion of life at level 1, 50% chance at level 2,
		 * then 33% chance
		 */
		if (depth == Level.STARTING_DEPTH || (depth == Level.STARTING_DEPTH + 1 && stable.nextInt(2) == 0)
				|| stable.nextInt(3) == 0) {
			result.add(new Potion.Impl(PotionKind.LIFE, 1));
		}

		if (depth == Level.STARTING_DEPTH) {
			/*
			 * There'a always a dynamite bomb at level 1, because bombs are so
			 * kewwwwlll
			 */
			result.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE));

			/* The same goes for telepathyyyyyyyyyy */
			result.add(new Potion.Impl(PotionKind.TELEPATHY, 1));

			/* There's always a fancy (i.e. non boost) runic at level 1 */
			result.add(new IRunic.Impl(1, stable.getRandomElement(IRunic.Util.NON_VANILLAS)));
		} else {
			if (stable.nextBoolean())
				/* Throw in a bomb, because they are so kewwwwwwl */
				result.add(Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values())));
		}

		if (EnglishMessages.ITCH_IMAGE) {
			for (BombKind bk : BombKind.values())
				result.add(Bomb.Impl.unplantedBomb(bk));
		}

		if (Level.STARTING_DEPTH < depth) {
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

		if (6 <= depth && depth <= 7) {
			/*
			 * We need to give the player some decent stuff, otherwise there's
			 * no way he make it through the uruk hais at depth 8.
			 */
			final EnumSet<ItemCategory> middle = EnumSet.of(ItemCategory.MIDDLE);
			if (stable.nextBoolean()) {
				if (stable.nextBoolean())
					result.add(getWeapon(stable, middle));
				else {
					final Shield shield = new Shield.Impl(ShieldKind.MIDDLE_WOOD_SHIELD,
							getRunics0(stable, ShieldKind.MIDDLE_WOOD_SHIELD.getRunicsLikeliness()));
					result.add(shield);
				}
			}
		}

		/* There's always a potion of health per level */
		result.add(new Potion.Impl(PotionKind.HEALTH, 1));

		/* -2/+2 variation */
		final int off = stable.nextInt(3);
		/* nb items: 5 + [-2,+2] */
		final int nbItems = stable.nextInt(5 + (stable.nextBoolean() ? -off : off));

		for (int i = 0; i < nbItems; i++) {
			Item next = null;
			switch (stable.nextInt(7)) {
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
				next = Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values()));
				break;
			case 5:
			case 6:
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