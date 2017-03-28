package com.hgames.core.dm.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Item.ItemCategory;
import com.hgames.core.dm.item.Item.ItemKind;
import com.hgames.core.dm.item.armor.Armor;
import com.hgames.core.dm.item.armor.ArmorImpl;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.PotionImpl;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.shield.Shield.ShieldKind;
import com.hgames.core.dm.item.shield.ShieldImpl;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.item.weapon.Weapons;
import com.hgames.core.dm.level.Level;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public interface IItemGenerator {

	/**
	 * @param stable
	 * @return The requested number of items. May not be honored. Most important
	 *         items are in the first positions (in other words: items that
	 *         should be placed no matter what). Optional items are last.
	 * 
	 *         <p>
	 *         The returned list is fresh if non empty, and mutable.
	 *         </p>
	 */
	public List<Item> getItems(RNG stable, int depth);

	public Item getRandom(RNG stable, int depth);

	public List<Item> getTreasureRooms(RNG stable, int nb, int depth);

	public /* @Nullable */Item getReward(RNG stable, int depth);

	public Collection<Item> getItemsForRack(RNG stable, int depth, int nb);

	public List<Item> getBookshelfInGoblinThroneRoom(RNG stable, int depth, int nb);

	/**
	 * A not-so-skeletal implemntation of {@link IItemGenerator}.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton implements IItemGenerator, Serializable {

		private static final long serialVersionUID = -2130000830789123775L;

		protected Skeleton() {
		}

		@Override
		// FIXME CH Change me
		public Item getReward(RNG stable, int depth) {
			final int i = stable.nextInt(5);
			switch (i) {
			case 0:
				return getWeapon(stable, null);
			case 1:
				return getShield(stable, depth);
			case 2:
				return getArmor(stable, depth);
			case 3:
			case 4:
				return getRunic(stable);
			}
			Global.errLog(SquidTags.GENERATION,
					"Unmatched index in IItemGenerator.Skeleton.getReward(RNG): " + i);
			return null;
		}

		@Override
		public Item getRandom(RNG stable, int depth) {
			switch (stable.nextInt(9)) {
			case 0:
				return getWeapon(stable, null);
			case 1:
				return getArmor(stable, depth);
			case 2:
				return getShield(stable, depth);
			case 3:
			case 4:
				return Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values()));
			case 5:
			case 6:
				return getPotion(stable);
			case 7:
				return getRing(stable);
			case 8:
				return getSpell(stable);
			default:
				Global.errLog(SquidTags.GENERATION,
						"Unexpected state in " + getClass().getSimpleName() + "::getItems(RNG)");
			}
			return null;
		}

		@Override
		public List<Item> getTreasureRooms(RNG stable, int nb, int depth) {
			EnumSet<ItemKind> authorizeds = null;
			switch (stable.nextInt(6)) {
			case 0:
				/* A spell room */
				authorizeds = EnumSet.of(ItemKind.SPELL);
				break;
			case 1:
				/* A warrior room */
				authorizeds = EnumSet.noneOf(ItemKind.class);
				authorizeds.add(ItemKind.WEAPON);
				authorizeds.add(ItemKind.ARMOR);
				authorizeds.add(ItemKind.SPELL);
				break;
			case 2:
				/* A bomb room */
				authorizeds = EnumSet.of(ItemKind.BOMB);
				break;
			default:
				/* Mix */
				authorizeds = EnumSet.allOf(ItemKind.class);
				/* Remove consumables */
				authorizeds.remove(ItemKind.POTION);
				authorizeds.remove(ItemKind.BOMB);
				break;
			}
			final List<Item> result = new ArrayList<Item>(nb);
			for (int i = 0; i < nb; i++)
				result.add(getTreasureRoom(stable, depth, authorizeds));
			return result;
		}

		private Item getTreasureRoom(RNG stable, int depth, EnumSet<ItemKind> authorizeds) {
			final ItemKind ik;
			if (authorizeds == null)
				ik = stable.getRandomElement(ItemKind.values());
			else
				ik = stable.getRandomElement(authorizeds);
			return getRandom(stable, ik, depth);
		}

		protected Item getRandom(RNG stable, ItemKind kind, int depth) {
			switch (kind) {
			case WEAPON:
				return getWeapon(stable, null);
			case ARMOR:
				return getArmor(stable, depth);
			case SHIELD:
				return getShield(stable, depth);
			case BOMB:
				return Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values()));
			case POTION:
				return getPotion(stable);
			case RING:
				return getRing(stable);
			case SPELL:
				return getSpell(stable);
			case RUNIC:
				return getRunic(stable);
			}
			throw Utils.newUnmatchedISE(kind);
		}

		protected Weapon getWeapon(RNG stable, /* @Nullable */EnumSet<ItemCategory> categories) {
			final Weapon.ItemCategory got = stable.getRandomElement(categories == null ? ItemCategory.values()
					: categories.toArray(new ItemCategory[categories.size()]));
			final Weapon result = Weapons.getRandom(stable, got);
			final EnumMultiset<RunicKind> runics = getRunics0(stable,
					result.getWeaponKind().getRunicsLikeliness());
			return (Weapon) Item.Util.addRunics(result, runics);
		}

		protected Armor getArmor(RNG stable, int depth) {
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

			final Armor.ArmorKind ak = stable.getRandomElement(Armor.ArmorKind.getAll(got));
			final EnumMultiset<RunicKind> runics = getRunics0(stable, ak.getRunicsLikeliness());
			return new ArmorImpl(ak, IRunics.Impl.of(runics), false);
		}

		protected Shield getShield(RNG stable, int depth) {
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
			return new ShieldImpl(sk, IRunics.Impl.of(getRunics0(stable, sk.getRunicsLikeliness())), false);
		}

		protected Spell getSpell(RNG stable) {
			/* k==null <==> blank spell */
			SpellKind k = stable.nextBoolean() ? null : stable.getRandomElement(SpellKind.values());
			int frustration = 0;
			while (k != null && !k.canBeGenerated() && frustration < 32) {
				k = stable.getRandomElement(SpellKind.values());
				frustration++;
			}
			if (k != null && !k.canBeGenerated()) {
				final List<SpellKind> possibles = new ArrayList<SpellKind>();
				for (SpellKind sk : SpellKind.values()) {
					if (sk.canBeGenerated())
						possibles.add(sk);
				}
				k = stable.getRandomElement(possibles);
			}
			final int boost;
			if (k == null)
				boost = 0;
			else {
				// Because branded spells are always generated +1
				boost = getNbRunics(stable, k.getBoostProbability()) + 1;
			}
			return new SpellImpl(boost, k, false);
		}

		protected Ring getRing(RNG stable) {
			final RingKind k = stable.getRandomElement(RingKind.values());
			int nbr = getNbRunics(stable, k.getBoostProbability());
			return new RingImpl(k, Math.max(1, nbr), false);
		}

		/**
		 * @param stable
		 * @return A potion whose kind belongs to
		 *         {@link PotionKind#getRandomOnes()}.
		 */
		protected Potion getPotion(RNG stable) {
			final PotionKind[] values = PotionKind.getRandomOnes();
			return new PotionImpl(stable.getRandomElement(values));
		}

		protected Bomb getBomb(RNG stable) {
			return new Bomb.Impl(stable.getRandomElement(BombKind.values()), null);
		}

		protected EnumMultiset<RunicKind> getRunics(RNG stable, int nb) {
			final EnumMultiset<RunicKind> result = EnumMultiset.noneOf(RunicKind.class);
			for (int i = 0; i < nb; i++) {
				final RunicKind kind = stable.nextBoolean() ? RunicKind.VANILLA
						: stable.getRandomElement(IRunic.Util.NON_VANILLAS);
				result.add(kind);
			}
			return result;
		}

		protected IRunic getRunic(RNG stable) {
			return new IRunic.Impl(1, stable.nextBoolean() ? RunicKind.VANILLA
					: stable.getRandomElement(IRunic.Util.NON_VANILLAS));
		}

		protected /* @Nullable */EnumMultiset<RunicKind> getRunics0(RNG stable, int likeliness) {
			return getRunics(stable, getNbRunics(stable, likeliness));
		}

		private int getNbRunics(RNG stable, int likeliness) {
			int ceil = 101;
			int i = 0;
			// if (Global.DEBUG)
			// Global.log(SquidTags.GENERATION, "Chance to have a runic: " +
			// likeliness + "/" + ceil);
			int roll = stable.nextInt(ceil);
			// if (Global.DEBUG)
			// Global.log(SquidTags.GENERATION, "Roll: " + roll);
			while (roll <= likeliness) {
				ceil *= 2;
				i++;
				// if (Global.DEBUG)
				// Global.log(SquidTags.GENERATION, "Chance to have a runic: " +
				// likeliness + "/" + ceil);
				roll = stable.nextInt(ceil);
				// if (Global.DEBUG)
				// Global.log(SquidTags.GENERATION, "Roll: " + roll);
			}
			return i;
		}

	}

}
