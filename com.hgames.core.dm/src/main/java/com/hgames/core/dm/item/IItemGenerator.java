package com.hgames.core.dm.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.item.Bomb.BombKind;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Item.ItemCategory;
import com.hgames.core.dm.item.Potion.PotionKind;
import com.hgames.core.dm.item.Shield.ShieldKind;
import com.hgames.core.dm.level.Level;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface IItemGenerator {

	/**
	 * @param stable
	 * @return The requested number of items. May not be honored.
	 */
	public Collection<Item> getItems(RNG stable);

	public /* @Nullable */Item getReward(RNG stable);

	public Collection<Item> getItemsForRack(RNG stable, int nb);

	public List<Item> getBookshelfInGoblinThroneRoom(RNG stable, int nb);

	/**
	 * A not-so-skeletal implemntation of {@link IItemGenerator}.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton implements IItemGenerator {

		protected final int depth;

		protected Skeleton(int depth) {
			this.depth = depth;
		}

		@Override
		// FIXME CH Change me
		public Item getReward(RNG stable) {
			final int i = stable.nextInt(5);
			switch (i) {
			case 0:
				return getWeapon(stable, null);
			case 1:
				return getShield(stable);
			case 2:
				return getArmor(stable);
			case 3:
			case 4:
				return getRunic(stable);
			}
			Global.errLog(SquidTags.GENERATION,
					"Unmatched index in IItemGenerator.Skeleton.getReward(RNG): " + i);
			return null;
		}

		protected IWeapon getWeapon(RNG stable, /* @Nullable */EnumSet<ItemCategory> categories) {
			final IWeapon.ItemCategory got = stable.getRandomElement(categories == null
					? ItemCategory.values() : categories.toArray(new ItemCategory[categories.size()]));
			final IWeapon result = Weapons.getRandom(stable, got);
			final IRunics runics = getRunics0(stable, result.getWeaponKind().getRunicsLikeliness());
			return runics == null ? result : (IWeapon) result.addRunics(runics);
		}

		protected IArmor getArmor(RNG stable) {
			final ItemCategory low;
			final ItemCategory high;
			/*
			 * At a given depth, armors can only be generated within two
			 * categories
			 */
			final int span = Level.MAX_DEPTH / 2;
			if (depth <= span) {
				low = ItemCategory.LIGHT;
				high = ItemCategory.MIDDLE;
			} else {
				low = ItemCategory.MIDDLE;
				high = ItemCategory.HEAVY;
			}
			/* The chance per level, since 'low's start */
			final int lowBucket = (100 / span);
			final int nbBuckets = (span - (depth / (low == ItemCategory.LIGHT ? 1 : 2))) + 1;
			final int lowChance = lowBucket * nbBuckets;

			final ItemCategory got;
			final int roll = stable.nextInt(101);
			if (roll <= lowChance)
				got = low;
			else if (roll == 100)
				got = ItemCategory.HEAVY;
			else
				got = high;

			final IArmor.ArmorKind ak = stable.getRandomElement(IArmor.ArmorKind.getAll(got));
			final IRunics runics = getRunics0(stable, ak.getRunicsLikeliness());
			final IArmor result = new IArmor.Impl(ak, runics, false);
			return runics == null ? result : (IArmor) result.addRunics(runics);
		}

		protected Shield getShield(RNG stable) {
			final int roll = stable.nextInt(101);
			final ShieldKind sk;
			if (roll <= 33)
				sk = ShieldKind.MIDDLE_WOOD_SHIELD;
			else {
				final float bucket = 66 / Level.MAX_DEPTH;
				final float lowSize = Level.MAX_DEPTH - depth;
				final float lowChance = bucket * lowSize;
				sk = (roll <= 33 + lowChance) ? ShieldKind.LIGHT_WOOD_SHIELD : ShieldKind.HEAVY_METAL_SHIELD;
			}
			return new Shield.Impl(sk, getRunics0(stable, sk.getRunicsLikeliness()), false);
		}

		/**
		 * @param stable
		 * @return A potion whose kind belongs to
		 *         {@link PotionKind#getRandomOnes()}.
		 */
		protected Potion getPotion(RNG stable) {
			final PotionKind[] values = PotionKind.getRandomOnes();
			return new Potion.Impl(stable.getRandomElement(values));
		}

		protected Bomb getBomb(RNG stable) {
			return new Bomb.Impl(stable.getRandomElement(BombKind.values()), null);
		}

		protected Collection<IRunic> getRunics(RNG stable, int nb) {
			final List<IRunic> result = new ArrayList<IRunic>(nb);
			for (int i = 0; i < nb; i++)
				result.add(new IRunic.Impl(1, stable.nextBoolean() ? RunicKind.VANILLA
						: stable.getRandomElement(IRunic.Util.NON_VANILLAS)));
			return result;
		}

		protected IRunic getRunic(RNG stable) {
			return new IRunic.Impl(1, stable.nextBoolean() ? RunicKind.VANILLA
					: stable.getRandomElement(IRunic.Util.NON_VANILLAS));
		}

		protected /* @Nullable */IRunics getRunics0(RNG stable, int likeliness) {
			int ceil = 101;
			int i = 0;
			// if (Global.DEBUG)
			// Global.log(SquidTags.GENERATION, "Chance to have a runic: " +
			// likeliness + "/" + ceil);
			int roll = stable.nextInt(ceil);
			// if (Global.DEBUG)
			// Global.log(SquidTags.GENERATION, "Roll: " + roll);
			while (roll <= likeliness) {
				ceil *= 10;
				i++;
				// if (Global.DEBUG)
				// Global.log(SquidTags.GENERATION, "Chance to have a runic: " +
				// likeliness + "/" + ceil);
				roll = stable.nextInt(ceil);
				// if (Global.DEBUG)
				// Global.log(SquidTags.GENERATION, "Roll: " + roll);
			}
			return i == 0 ? null : new IRunics.Impl(getRunics(stable, i));
		}

	}

}
