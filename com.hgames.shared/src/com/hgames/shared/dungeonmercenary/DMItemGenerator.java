package com.hgames.shared.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellKind;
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

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
final class DMItemGenerator extends IItemGenerator.Skeleton {

	public DMItemGenerator(int depth) {
		super(depth);
	}

	@Override
	public Collection<Item> getItems(RNG stable) {
		final List<Item> result = Utils.newArrayListWithCapacity(16);

		for (SpellKind sk : SpellKind.values()) {
			if (sk.canBeGenerated())
				result.add(new ISpell.Impl(0, sk, false));
		}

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
			/* There's always a boost runic at level 1 */
			result.add(new IRunic.Impl(1, RunicKind.VANILLA));
		} else {
			if (stable.nextBoolean())
				/* Add a bomb in the mix, because they are so kewwwwwwl */
				result.add(Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values())));
		}

		if (Level.STARTING_DEPTH < depth) {
			/* There's a runic at every level */
			/* 1/2 chance boost, 1/2 branded */
			final RunicKind rk = stable.nextBoolean() ? stable.getRandomElement(IRunic.Util.NON_VANILLAS)
					: RunicKind.VANILLA;
			result.add(new IRunic.Impl(1, rk));
		}

		if (6 <= depth && depth <= 7) {
			/*
			 * We need to give the player some decent stuff, otherwise there's
			 * no way he makes it through the uruk hais at depth 8.
			 */
			final EnumSet<ItemCategory> middle = EnumSet.of(ItemCategory.MIDDLE);
			if (stable.nextBoolean()) {
				if (stable.nextBoolean())
					result.add(getWeapon(stable, middle));
				else {
					final Shield shield = new Shield.Impl(ShieldKind.MIDDLE_WOOD_SHIELD,
							getRunics0(stable, ShieldKind.MIDDLE_WOOD_SHIELD.getRunicsLikeliness()), false);
					result.add(shield);
				}
			}
		}

		if (depth == 9) {
			/*
			 * The first depth before ogre shamans. Give a potion of negation.
			 * Otherwise it's quite difficult to handle them.
			 */
			result.add(new Potion.Impl(PotionKind.NEGATION, 1));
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
				Global.errLog(SquidTags.GENERATION,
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
				Global.errLog(SquidTags.GENERATION,
						"Unexpected state in " + getClass().getSimpleName() + "#getItemForRack");
				continue;
			}
			if (additional != null)
				result.add(additional);
		}
		return result;
	}

	@Override
	public List<Item> getBookshelfInGoblinThroneRoom(RNG stable, int nb) {
		final List<Item> result = new ArrayList<Item>(nb);
		int i = 0;
		while (i < nb) {
			i++;
			final int idx = stable.nextInt(3);
			switch (idx) {
			case 0:
				result.add(getPotion(stable));
				break;
			case 1:
				result.add(getBomb(stable));
				break;
			case 2:
				result.add(getRunic(stable));
				break;
			default:
				Global.errLog(SquidTags.GENERATION, "Unexpected index in " + getClass().getSimpleName()
						+ "::getBookshelfInGoblinThroneRoom: " + idx);
			}
		}
		return result;
	}
}