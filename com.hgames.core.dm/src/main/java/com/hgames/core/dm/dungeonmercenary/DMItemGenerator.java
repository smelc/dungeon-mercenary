package com.hgames.core.dm.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.item.IItemGenerator;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.Item.ItemCategory;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.PotionImpl;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.shield.Shield.ShieldKind;
import com.hgames.core.dm.item.shield.ShieldImpl;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.level.Level;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
final class DMItemGenerator extends IItemGenerator.Skeleton {

	private final boolean isRackPossible;
	private int nbWeaponsSoFar;

	private static final long serialVersionUID = 5431980914744645907L;

	public DMItemGenerator(boolean isRackPossible) {
		this.isRackPossible = isRackPossible;
		this.nbWeaponsSoFar = 0;
	}

	@Override
	public Collection<Item> getItems(RNG stable, int depth) {
		final List<Item> result = new ArrayList<Item>(16);

		/*
		 * There's always a potion of life at level 1, 50% chance at level 2,
		 * then 33% chance
		 */
		if (depth == Level.STARTING_DEPTH || (depth == Level.STARTING_DEPTH + 1 && stable.nextInt(2) == 0)
				|| stable.nextInt(3) == 0) {
			result.add(new PotionImpl(PotionKind.LIFE));
		}

		if (depth == Level.STARTING_DEPTH) {
			/*
			 * There'a always a dynamite bomb at level 1, because bombs are so
			 * kewwwwlll
			 */
			result.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE));

			/* The same goes for telepathyyyyyyyyyy */
			result.add(new PotionImpl(PotionKind.TELEPATHY));

			/* There's always a fancy (i.e. non boost) runic at level 1 */
			result.add(new IRunic.Impl(1, stable.getRandomElement(IRunic.Util.NON_VANILLAS)));
			/* There's always a boost runic at level 1 */
			result.add(new IRunic.Impl(1, RunicKind.VANILLA));

			if (!isRackPossible && stable.nextBoolean()) {
				result.add(getWeapon(stable, EnumSet.of(ItemCategory.LIGHT)));
				nbWeaponsSoFar++;
			}
		} else {
			if (depth == Level.STARTING_DEPTH + 1) {
				if (!isRackPossible && nbWeaponsSoFar == 0) {
					/* So that you have a chance to make it */
					result.add(getWeapon(stable, EnumSet.of(ItemCategory.LIGHT)));
					nbWeaponsSoFar++;
				}

				/* There's always a blank spell at level 2 */
				result.add(SpellImpl.newSpellForItemPlacement(null));
			}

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
				if (stable.nextBoolean()) {
					result.add(getWeapon(stable, middle));
					nbWeaponsSoFar++;
				} else {
					final Shield shield = new ShieldImpl(ShieldKind.MIDDLE_WOOD_SHIELD,
							IRunics.Impl.of(
									getRunics0(stable, ShieldKind.MIDDLE_WOOD_SHIELD.getRunicsLikeliness())),
							false);
					result.add(shield);
				}
			}
		}

		if (depth == 9) {
			/*
			 * The first depth before ogre shamans. Give a potion of negation.
			 * Otherwise it's quite difficult to handle them.
			 */
			result.add(new PotionImpl(PotionKind.NEGATION));
		}

		/* There's always a potion of health per level */
		result.add(new PotionImpl(PotionKind.HEALTH));

		/* -2/+2 variation */
		final int off = stable.nextInt(3);
		/* nb items: 5 + [-2,+2] */
		final int nbItems = stable.nextInt(5 + (stable.nextBoolean() ? -off : off));

		for (int i = 0; i < nbItems; i++) {
			Item next = null;
			switch (stable.nextInt(9)) {
			case 0:
				next = getWeapon(stable, null);
				nbWeaponsSoFar += (next == null ? 0 : 1);
				break;
			case 1:
				next = getArmor(stable, depth);
				break;
			case 2:
				next = getShield(stable, depth);
				break;
			case 3:
			case 4:
				next = Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values()));
				break;
			case 5:
			case 6:
				next = getPotion(stable);
				break;
			case 7:
				next = getRing(stable);
				break;
			case 8:
				next = getSpell(stable);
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
	public Collection<Item> getItemsForRack(RNG stable, int depth, int nb) {
		final List<Item> result = new ArrayList<Item>(nb);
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
				if (additional != null)
					nbWeaponsSoFar++;
				break;
			case 2:
				/* armor */
				additional = getArmor(stable, depth);
				break;
			case 3:
				/* shield */
				additional = getShield(stable, depth);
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
	public List<Item> getBookshelfInGoblinThroneRoom(RNG stable, int depth, int nb) {
		final List<Item> result = new ArrayList<Item>(nb);
		int i = 0;
		while (i < nb) {
			i++;
			final int idx = stable.nextInt(4);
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
			case 3:
				result.add(getRing(stable));
				break;
			default:
				Global.errLog(SquidTags.GENERATION, "Unexpected index in " + getClass().getSimpleName()
						+ "::getBookshelfInGoblinThroneRoom: " + idx);
			}
		}
		return result;
	}
}