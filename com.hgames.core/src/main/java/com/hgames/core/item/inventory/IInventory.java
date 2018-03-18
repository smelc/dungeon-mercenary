package com.hgames.core.item.inventory;

import java.io.Serializable;
import java.util.List;

import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.misc.MiscItemKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;

/**
 * Inventories.
 * 
 * @author smelC
 */
public interface IInventory extends Serializable {

	/**
	 * @author smelC
	 */
	public enum NonStackableItem {
		ARMOR, MISC, RING, SHIELD, SPELL, WEAPON;

		public static /* @Nullable */ NonStackableItem of(ItemKind ik) {
			switch (ik) {
			case BOMB:
			case POTION:
			case RUNIC:
				return null;
			case ARMOR:
				return NonStackableItem.ARMOR;
			case MISC:
				return NonStackableItem.MISC;
			case RING:
				return NonStackableItem.RING;
			case SHIELD:
				return NonStackableItem.SHIELD;
			case SPELL:
				return NonStackableItem.SPELL;
			case WEAPON:
				return NonStackableItem.WEAPON;
			}
			throw Exceptions.newUnmatchedISE(ik);
		}
	}

	/**
	 * @author smelC
	 */
	public enum StackableItem {
		BOMB, POTION, RUNIC;

		public static /* @Nullable */ StackableItem of(ItemKind ik) {
			switch (ik) {
			case ARMOR:
			case MISC:
			case RING:
			case SHIELD:
			case SPELL:
			case WEAPON:
				return null;
			case BOMB:
				return StackableItem.BOMB;
			case RUNIC:
				return StackableItem.RUNIC;
			case POTION:
				return StackableItem.POTION;

			}
			throw Exceptions.newUnmatchedISE(ik);
		}
	}

	/**
	 * Equip all possible items. Order in which it is done is unspecified. You
	 * shouldn't likely call this method if not all things cannot be equipped.
	 * 
	 * @return The number of items equipped.
	 */
	public int autoEquip();

	public int count(BombKind k);

	public int count(Potion k);

	public int count(RunicKind k);

	/**
	 * @param ik
	 * @return The number of items of type {@code ik}.
	 */
	public int count(ItemKind ik);

	public int countWorn(RingKind rk);

	/**
	 * @return A variant of {@code this} (or {@code this} itself where there's space
	 *         for {@code count} additional elements of kind {@code ik}.
	 */
	public IInventory ensureSpace(ItemKind ik, int count);

	public/* @Nullable */Armor getWornArmor();

	/**
	 * @return The stuff in the right hand.
	 */
	public/* @Nullable */Weapon getFirstHand();

	/**
	 * @return The stuff in the left hand.
	 */
	public/* @Nullable */ItemWithRunics getSecondHand();

	public/* @Nullable */Weapon getFirstWieldedWeapon();

	public/* @Nullable */Weapon getSecondWieldedWeapon();

	public /* @Nullable */ List<Ring> getWornRings();

	public /* @Nullable */ EnumMultiset<BombKind> getBombs();

	public /* @Nullable */ EnumMultiset<Potion> getPotions();

	public /* @Nullable */ EnumMultiset<RunicKind> getRunics();

	public /* @Nullable */ List<Armor> getArmors();

	public /* @Nullable */ List<MiscItem> getMiscs();

	public /* @Nullable */ List<Ring> getRings();

	public /* @Nullable */ List<Shield> getShields();

	public /* @Nullable */ List<Spell> getSpells();

	/**
	 * @return All weapons in {@code this}. Can contain null. This may be a
	 *         reference to internal state, don't mutate it.
	 */
	public /* @Nullable */ List<Weapon> getWeapons();

	public List<ItemWithRunics> getEquippedItems();

	/** @return The sum of the levels of worn {@link RingKind#AWARENESS} rings */
	public int getAwareness();

	/** @return The sum of the levels of worn {@link RingKind#SIGHT} rings */
	public int getSight();

	/** @return The sum of the levels of worn {@link RingKind#STRENGTH} rings */
	public int getStrength();

	/** @return The sum of the levels of worn {@link RingKind#TOUGHNESS} rings */
	public int getToughness();

	public boolean hasGlobalSizeBound();

	public boolean isFirstHandFree();

	public boolean isSecondHandFree();

	public boolean isEquipped(Item i);

	public boolean isWielded(Weapon i);

	public boolean isWorn(Armor a);

	public boolean isOnFinger(Ring r);

	/**
	 * @param r
	 * @return null if not on hand, true for first hand, false for second hand.
	 */
	public Boolean onWhichHand(Ring r);

	public int size();

	/**
	 * Don't go crazy on this method, it's inefficient.
	 * 
	 * @return A freshly brewed list.
	 */
	public List<ItemWithRunics> getItemsEligibleToRunes();

	/**
	 * Don't go crazy on this method, it's inefficient.
	 * 
	 * @return A freshly brewed list.
	 */
	public List<ItemWithRunics> getItemsEligibleToRune(RunicKind rk);

	/**
	 * @param nsik
	 */
	public List<? extends Item> getItemsOfKind(NonStackableItem nsik);

	/**
	 * @param itemKind
	 * @return Whether {@code this} accepts {@code count} items of the specified
	 *         kind.
	 */
	public boolean acceptsAdditionals(Item.ItemKind itemKind, int count);

	/**
	 * We could deprecate this method, and use a parameterless version instead; but
	 * it would be cumbersome to implement in {@link InventoryWithParts}; hence we
	 * keeps this one and anyway don't show the player that we rely on this method.
	 * 
	 * @param itemKind
	 * @return Whether this accepts refuse any new instance of {@code itemKind}.
	 */
	public boolean atMax(Item.ItemKind itemKind);

	/**
	 * Adds this item to the inventory, possibly equipping it.
	 * 
	 * @param item
	 * @result What was done.
	 */
	public InventoryAddResult add(Item item);

	/** @return The number of bombs added */
	public int addBombs(BombKind k, int count);

	/** @return The number of potions added */
	public int addPotions(Potion k, int count);

	/** @return The number of potions added */
	public int addRunics(RunicKind k, int count);

	/**
	 * Substitutes an item by another. They must be of the same kind.
	 * 
	 * @param inThere
	 * @param novel
	 */
	public void replace(ItemWithRunics inThere, ItemWithRunics novel);

	/**
	 * Put an item already in {@code this} in hand (if a weapon) or wear it (if an
	 * armor). It shouldn't require unequipping something.
	 * 
	 * @param i
	 *            An item that {@code this} contains. Should not be a potion or a
	 *            runic.
	 * @return Whether {@code i} could be equipped.
	 */
	public InventoryEquipResult equip(Item i, boolean dry);

	/** @return Whether the item got equippped */
	public InventoryEquipResult equipIfPossible(Item i);

	/**
	 * Removes an item in hand (if a weapon) or worn (if an armor), from the hand
	 * 
	 * @param equiped
	 *            An item that {@code this} contains and that is wielded or worn.
	 *            Should not be a potion or a runic.
	 * @return Whether {@code i} could be unequipped. This should always be
	 *         {@code true}, otherwise you're screwing up.
	 */
	public boolean unequip(Item equiped);

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain it.
	 * 
	 * @param k
	 * @return Whether it got removed
	 */
	public boolean removeOne(Potion k);

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain it.
	 * 
	 * @param k
	 * @return Whether it got removed.
	 */
	public boolean removeOne(BombKind k);

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain it.
	 * 
	 * @param k
	 * @return Whether it got removed.
	 */
	public boolean removeOne(RunicKind k);

	/**
	 * Removes {@code item} from {@code this}.
	 * 
	 * @param item
	 */
	public void removeNonStackable(Item item);

	public void addPositiveRunic(RunicKind rk, int level);

	/**
	 * @param manyColorsLevel
	 *            0 if not of many colors.
	 * @param manyColorsContribution
	 *            Where to record cooldowns done thanks to manyColorsLevel being > 0
	 * @return Whether something changed
	 */
	public boolean tickTurn(int manyColorsLevel, /* @Nullable */ MutableInt manyColorsContribution);

	public <T> List<InventoryItemDisplay<IColor>> present(ItemPresenter<T> ip);

	/** Please don't go crazy on this method, it's inefficient */
	public List<Item> getAll(boolean onlyEligibleToRunics);

	public boolean containsNonRunic(Item i);

	public boolean containsRunic(RunicKind k, int level);

	/** @return The number of non blank spells */
	public int getNbNonBlankSpells();

	public int getNbMiscItems(MiscItemKind mik);

	public boolean hasAtLeastOne(BombKind k);

	public boolean hasAtLeastOne(Potion k);

	public boolean hasAtLeastOne(RunicKind k);

	/**
	 * Add the content of {@code this} into {@code other}. {@code other} is supposed
	 * to have enough capacity to receive everything.
	 * 
	 * @param other
	 */
	public void pourInto(IInventory other);

	/**
	 * @return A clone of {@code this}, with the same type. Items are not cloned.
	 */
	public IInventory shallowClone();

}
