package com.hgames.core.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.UndeadDesolationGridColors;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingImpl;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.shield.ShieldImpl;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface IItemGenerator<I extends ILevelIdentifier> extends Serializable {

	/**
	 * @param stable
	 * @return The requested number of items. May not be honored. Most important
	 *         items are in the first positions (in other words: items that should
	 *         be placed no matter what). Optional items are last.
	 * 
	 *         <p>
	 *         The returned list is fresh if non empty, and mutable.
	 *         </p>
	 */
	public List<Item> getItems(IRNG stable, I depth);

	public /* @Nullable */ Item getRandom(IRNG stable, I depth);

	public List<Item> getTreasureRooms(IRNG stable, int nb, I depth);

	public /* @Nullable */Item getReward(IRNG stable, I depth);

	public List<Item> getItemsForRack(IRNG stable, I depth, int nb);

	public List<Item> getBookshelfInGoblinThroneRoom(IRNG stable, I depth, int nb);

	public void reinit(HTitle<I> title);

	/**
	 * A not-so-skeletal implementation of {@link IItemGenerator}.
	 * 
	 * @author smelC
	 */
	public static abstract class Skeleton<I extends ILevelIdentifier> implements IItemGenerator<I> {

		protected transient Foundry foundry;
		protected boolean generatedStoneHearthPot;

		protected static final ItemKind[] AUTHORIZED_GET_ONE = new ItemKind[ItemKind.values().length - 1];

		static {
			int i = 0;
			for (ItemKind ik : ItemKind.values()) {
				switch (ik) {
				case MISC:
					// Not authorized
					continue;
				case ARMOR:
				case BOMB:
				case POTION:
				case RING:
				case RUNIC:
				case SHIELD:
				case SPELL:
				case WEAPON:
					AUTHORIZED_GET_ONE[i++] = ik;
					continue;
				}
				throw Exceptions.newUnmatchedISE(ik);
			}
			assert !Arrays.anyNull(AUTHORIZED_GET_ONE);
		}

		private static final long serialVersionUID = -2130000830789123775L;

		protected Skeleton(Foundry foundry) {
			this.foundry = foundry;
		}

		@Override
		public Item getReward(IRNG stable, I depth) {
			final int i = stable.nextInt(5);
			switch (i) {
			case 0:
				return getWeapon(stable, depth);
			case 1:
				return getShield(stable, depth);
			case 2:
				return getArmor(stable, depth);
			case 3:
			case 4:
				return getRunic(stable);
			}
			Global.errLog(Tags.GENERATION, "Unmatched index in IItemGenerator.Skeleton.getReward(RNG): " + i);
			return null;
		}

		@Override
		public /* @Nullable */ Item getRandom(IRNG stable, I depth) {
			final ItemKind ik = getNextItemKind(stable, depth);
			return getOne(stable, ik, depth);
		}

		@Override
		public List<Item> getTreasureRooms(IRNG stable, int nb, I depth) {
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
				authorizeds.add(ItemKind.SHIELD);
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
				/* Not authorized in 'getTreasureRoom' below */
				authorizeds.remove(ItemKind.MISC);
				break;
			}
			final List<Item> result = Lists.newArrayListWithExpectedSize(nb);
			outer: for (int i = 0; i < nb; i++) {
				int frustration = 0;
				while (frustration < 16) {
					final /* @Nullable */ Item next = getTreasureRoom(stable, depth, authorizeds);
					if (next == null)
						continue;
					if (!Item.Util.anyFuzzyMatch(result, next)) {
						result.add(next);
						continue outer;
					}
					frustration++;
				}
				assert 16 <= frustration;
				/* No choice. Generate an item of another kind. */
				result.add(getTreasureRoom(stable, depth, null));
			}
			return result;
		}

		@Override
		public void reinit(HTitle<I> titre) {
			this.foundry = titre.getFoundry();
		}

		@SuppressWarnings("deprecation")
		private /* @Nullable */ Item getTreasureRoom(IRNG stable, I depth,
				/* @Nullable */ EnumSet<ItemKind> authorizeds) {
			final ItemKind ik;
			if (authorizeds == null)
				ik = stable.getRandomElement(AUTHORIZED_GET_ONE);
			else {
				assert Arrays.containsAll(AUTHORIZED_GET_ONE, authorizeds, true);
				ik = stable.getRandomElement(authorizeds);
			}
			return getOne(stable, ik, depth);
		}

		protected abstract ItemKind getNextItemKind(IRNG stable, I depth);

		protected /* @Nullable */ Item getOne(IRNG stable, ItemKind kind, I depth) {
			switch (kind) {
			case ARMOR:
				return getArmor(stable, depth);
			case BOMB:
				return Bomb.Impl.unplantedBomb(stable.getRandomElement(BombKind.values()));
			case MISC:
				assert false;
				return null;
			case POTION:
				return getPotion(stable, depth);
			case RING:
				return getRing(stable);
			case RUNIC:
				return getRunic(stable);
			case SHIELD:
				return getShield(stable, depth);
			case SPELL:
				return getSpell(stable);
			case WEAPON:
				return getWeapon(stable, depth);
			}
			throw Utils.newUnmatchedISE(kind);
		}

		protected Weapon getWeapon(IRNG stable, I depth) {
			final int roll = stable.nextInt(101);
			final int heavyProba = getProbability(depth, ItemCategory.HEAVY);
			if (roll <= heavyProba)
				return getWeaponInCategory(stable, ItemCategory.HEAVY);
			final int middleProba = getProbability(depth, ItemCategory.HEAVY);
			if (roll <= middleProba)
				return getWeaponInCategory(stable, ItemCategory.MIDDLE);
			return getWeaponInCategory(stable, ItemCategory.LIGHT);
		}

		protected Armor getArmor(IRNG stable, I depth) {
			final int roll = stable.nextInt(101);
			final int heavyProba = getProbability(depth, ItemCategory.HEAVY);
			if (roll <= heavyProba)
				return getArmorInCategory(stable, ItemCategory.HEAVY);
			final int middleProba = getProbability(depth, ItemCategory.HEAVY);
			if (roll <= middleProba)
				return getArmorInCategory(stable, ItemCategory.MIDDLE);
			return getArmorInCategory(stable, ItemCategory.LIGHT);
		}

		protected Shield getShield(IRNG stable, I depth) {
			final int roll = stable.nextInt(101);
			final int heavyProba = getProbability(depth, ItemCategory.HEAVY);
			if (roll <= heavyProba)
				return getShieldInCategory(stable, ItemCategory.HEAVY);
			final int middleProba = getProbability(depth, ItemCategory.HEAVY);
			if (roll <= middleProba)
				return getShieldInCategory(stable, ItemCategory.MIDDLE);
			return getShieldInCategory(stable, ItemCategory.LIGHT);
		}

		protected Spell getSpell(IRNG stable) {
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

		protected Ring getRing(IRNG stable) {
			final RingKind k = stable.getRandomElement(RingKind.values());
			int nbr = getNbRunics(stable, k.getBoostProbability());
			return new RingImpl(k, Math.max(1, nbr), false);
		}

		/**
		 * @param stable
		 * @return A kinda random potion.
		 */
		protected Potion getPotion(IRNG stable, I depth_) {
			final Potion[] values = Potion.RANDOM_ONES;
			int sz = values.length;
			// (UNSAFE-LID)
			final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
			if (depth < UndeadDesolationGridColors.STARTING_DEPTH && !generatedStoneHearthPot)
				sz++;
			final int roll = stable.nextInt(sz);
			final Potion pk;
			if (roll < values.length)
				pk = values[roll];
			else {
				pk = Potion.STONE_HEART;
				generatedStoneHearthPot = true;
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, "Generated a " + pk + " potion. Won't do it anymore");
			}
			return pk;
		}

		protected Bomb getBomb(IRNG stable) {
			return new Bomb.Impl(stable.getRandomElement(BombKind.values()), null);
		}

		protected EnumMultiset<RunicKind> getRunics(IRNG stable, int nb) {
			final EnumMultiset<RunicKind> result = EnumMultiset.noneOf(RunicKind.class);
			for (int i = 0; i < nb; i++) {
				final RunicKind kind = stable.nextBoolean() ? RunicKind.VANILLA
						: stable.getRandomElement(IRunic.Util.NON_VANILLAS);
				result.add(kind);
			}
			return result;
		}

		protected IRunic getRunic(IRNG stable) {
			return new IRunic.Impl(1,
					stable.nextBoolean() ? RunicKind.VANILLA : stable.getRandomElement(IRunic.Util.NON_VANILLAS));
		}

		private Armor getArmorInCategory(IRNG stable, ItemCategory category) {
			final Armor.ArmorKind ak = stable.getRandomElement(Armor.ArmorKind.getAll(category));
			final EnumMultiset<RunicKind> runics = getRunics0(stable, ak.getRunicsLikeliness());
			Armor result = foundry.getArmor(ak, true);
			if (runics != null && !runics.isEmpty())
				result = result.addRunics(runics);
			return result;
		}

		private Shield getShieldInCategory(IRNG stable, ItemCategory category) {
			ShieldKind sk = null;
			switch (category) {
			case HEAVY:
				sk = ShieldKind.HEAVY_METAL_SHIELD;
				break;
			case LIGHT:
				sk = ShieldKind.LIGHT_WOOD_SHIELD;
				break;
			case MIDDLE:
				sk = ShieldKind.MIDDLE_WOOD_SHIELD;
				break;
			}
			if (sk == null)
				throw Utils.newUnmatchedISE(category);
			return new ShieldImpl(sk, IRunics.Impl.of(getRunics0(stable, sk.getRunicsLikeliness())), false);
		}

		private Weapon getWeaponInCategory(IRNG stable, ItemCategory category) {
			final Weapon result = foundry.getRandomForPlayer(stable, category);
			final EnumMultiset<RunicKind> runics = getRunics0(stable, result.getWeaponKind().getRunicsLikeliness());
			return (Weapon) Item.Util.addRunics(result, runics);
		}

		private int getProbability(I depth_, ItemCategory category) {
			// (UNSAFE-LID)
			final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
			switch (category) {
			case HEAVY:
				/* So that at the end it's 30% */
				return 2 * depth;
			case LIGHT:
				/* So that at the middle it's 30% */
				return 5 * depth;
			case MIDDLE:
				return Math.max(0, 100
						- (getProbability(depth_, ItemCategory.HEAVY) + getProbability(depth_, ItemCategory.MIDDLE)));
			}
			throw Utils.newUnmatchedISE(category);
		}

		protected /* @Nullable */EnumMultiset<RunicKind> getRunics0(IRNG stable, int likeliness) {
			return getRunics(stable, getNbRunics(stable, likeliness));
		}

		private int getNbRunics(IRNG stable, int likeliness) {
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
