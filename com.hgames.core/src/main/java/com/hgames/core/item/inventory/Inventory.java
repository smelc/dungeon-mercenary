package com.hgames.core.item.inventory;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.inventory.BoundedList;
import com.hgames.rhogue.inventory.InventoryPart;
import com.hgames.rhogue.inventory.StackableInventoryPart;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @see Inventories
 */
public final class Inventory implements IInventory {

	/** Weapons. The wielded ones (if any) are in there. */
	protected final BoundedList<Weapon> weapons;
	/** Armors. The worn one (if any) is in there. */
	protected final BoundedList<Armor> armors;
	/** Shields. The equipped one (if any) is in there. */
	protected final BoundedList<Shield> shields;
	/** Rings. The equipped ones (if any) is in there. */
	protected final BoundedList<Ring> rings;
	protected final BoundedList<Spell> spells;
	protected final StackableInventoryPart<BombKind> bombs;
	protected final StackableInventoryPart<Potion> potions;
	protected final StackableInventoryPart<RunicKind> runics;

	/* /!\ If a field is added, complete method 'present' /!\ */

	/**
	 * If non-{@code null}, it belongs to {@link #weapons}. This hand is sometimes
	 * referred as the 'right' hand.
	 */
	protected/* @Nullable */Weapon firstHand;

	/**
	 * If non-{@code null}, and if a weapon, it belongs to {@link #weapons}. If this
	 * a weapon, it is only non-{@code null} if {@link #firstHand} is. This is the
	 * only hand that can contain a {@link Shield}.
	 * 
	 * <p>
	 * This hand is sometimes referred as the 'left' hand.
	 * </p>
	 */
	protected/* @Nullable */ItemWithRunics secondHand;

	protected/* @Nullable */Armor wornArmor;

	/** Invariant wornRings != null ==> wornRings.length == nbFingers */
	protected/* @Nullable */Ring[] wornRings;
	protected final int nbFingers;

	private static final long serialVersionUID = 8481599471328715125L;

	/**
	 * @param nbWeapons
	 *            The maximum number of weapons that this inventory accepts. This
	 *            number includes the weapons being wielded.
	 * @param nbArmors
	 *            The maximum number of armors that this inventory accepts. This
	 *            number includes the armor being worn.
	 * @param nbShields
	 *            The maximum number of shield that this inventory accepts. This
	 *            number includes the shield being worn.
	 * @param nbPotions
	 *            The maximum number of potions that this inventory accepts.
	 * @param nbBombs
	 *            The maximum number of bombs that this inventory accepts.
	 * @param nbRings
	 *            The maximum number of rings that this inventory accepts.
	 * @param nbFingers
	 *            The maximum number of rings that this character can put.
	 * @param nbRunics
	 *            The maximum number of runics that this inventory accepts or
	 *            anything negative for being unbounded.
	 */
	public Inventory(int nbWeapons, int nbArmors, int nbShields, int nbSpells, int nbPotions, int nbBombs, int nbRings,
			int nbFingers, int nbRunics) {
		/*
		 * If a kind of item is added, SizeManager::getInventoryPanelWidth should likely
		 * be updated.
		 */
		this.weapons = nbWeapons == 0 ? IMMUT_EMPTY_WEAPONS : new BoundedList<Weapon>(nbWeapons);
		this.armors = nbArmors == 0 ? IMMUT_EMPTY_ARMORS : new BoundedList<Armor>(nbArmors);
		this.shields = nbShields == 0 ? IMMUT_EMPTY_SHIELDS : new BoundedList<Shield>(nbShields);
		this.nbFingers = nbFingers;
		this.rings = nbRings == 0 ? IMMUT_EMPTY_RINGS : new BoundedList<Ring>(nbRings);
		this.spells = nbSpells == 0 ? IMMUT_EMPTY_SPELLS : new BoundedList<Spell>(nbSpells);
		this.bombs = nbBombs == 0 ? IMMUT_EMPTY_BOMBS : new StackableInventoryPart<BombKind>(BombKind.class, nbBombs);
		this.potions = nbPotions == 0 ? IMMUT_EMPTY_POTIONS
				: new StackableInventoryPart<Potion>(Potion.class, nbPotions);
		this.runics = nbRunics == 0 ? IMMUT_EMPTY_RUNICS
				: new StackableInventoryPart<RunicKind>(RunicKind.class, nbRunics);
	}

	public static final Inventory EMPTY = new Inventory(0, 0, 0, 0, 0, 0, 0, 0, 0);

	@Override
	public/* @Nullable */Armor getWornArmor() {
		return wornArmor;
	}

	/**
	 * @return The stuff in the right hand.
	 */
	@Override
	public/* @Nullable */Weapon getFirstHand() {
		return firstHand;
	}

	/**
	 * @return The stuff in the left hand.
	 */
	@Override
	public/* @Nullable */ItemWithRunics getSecondHand() {
		return secondHand;
	}

	@Override
	public/* @Nullable */Weapon getFirstWieldedWeapon() {
		return firstHand;
	}

	@Override
	public/* @Nullable */Weapon getSecondWieldedWeapon() {
		return secondHand instanceof Weapon ? (Weapon) secondHand : null;
	}

	@Override
	public /* @Nullable */ Ring[] getWornRings() {
		return wornRings;
	}

	/**
	 * @return All weapons in {@code this}. Can contain null.
	 */
	@Override
	public BoundedList<Weapon> getWeapons() {
		return weapons;
	}

	@Override
	public BoundedList<Armor> getArmors() {
		return armors;
	}

	@Override
	public BoundedList<Shield> getShields() {
		return shields;
	}

	@Override
	public BoundedList<Ring> getRings() {
		return rings;
	}

	@Override
	public /* @Nullable */ EnumMultiset<BombKind> getBombs() {
		return bombs;
	}

	@Override
	public /* @Nullable */ EnumMultiset<Potion> getPotions() {
		return potions;
	}

	@Override
	public /* @Nullable */ EnumMultiset<RunicKind> getRunics() {
		return runics;
	}

	@Override
	public /* @Nullable */ BoundedList<Spell> getSpells() {
		return spells;
	}

	@Override
	public List<ItemWithRunics> getEquippedItems() {
		final List<ItemWithRunics> result = new ArrayList<>(3);
		if (firstHand != null)
			result.add(firstHand);
		if (secondHand != null)
			/* Correct, because IWeapon and Shield are ItemWithRunics */
			result.add(secondHand);
		if (wornArmor != null)
			result.add(wornArmor);
		if (wornRings != null) {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring r = wornRings[i];
				if (r != null)
					result.add(r);
			}
		}
		return result;
	}

	@Override
	public boolean isFirstHandFree() {
		return getFirstHand() == null;
	}

	@Override
	public boolean isSecondHandFree() {
		return getSecondHand() == null;
	}

	@Override
	public boolean canEquipRing() {
		if (wornRings == null)
			return 0 < nbFingers;
		else
			return contains(wornRings, null);
	}

	@Override
	public boolean isEquipped(Item i) {
		return firstHand == i || secondHand == i || wornArmor == i || contains(wornRings, i);
	}

	@Override
	public boolean isWielded(Weapon i) {
		return firstHand == i || secondHand == i;
	}

	@Override
	public boolean isWorn(Armor a) {
		return wornArmor == a;
	}

	@Override
	public boolean isOnFinger(Ring r) {
		return wornRings != null && contains(wornRings, r);
	}

	/**
	 * @param r
	 * @return null if not on hand, true for first hand, false for second hand.
	 */
	@Override
	public Boolean onHand(Ring r) {
		if (wornRings == null)
			return null;
		else {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring worn = wornRings[i];
				if (r == worn)
					return isRightHandRingIndex(i);
			}
			return null;
		}
	}

	@Override
	public int size() {
		int result = 0;
		for (ItemKind ik : ItemKind.values()) {
			switch (ik) {
			case ARMOR:
				result += armors.size();
				continue;
			case BOMB:
				result += bombs.size();
				continue;
			case POTION:
				result += potions.size();
				continue;
			case RING:
				result += rings.size();
				continue;
			case RUNIC:
				result += runics.size();
				continue;
			case SHIELD:
				result += shields.size();
				continue;
			case SPELL:
				result += spells.size();
				continue;
			case WEAPON:
				result += weapons.size();
				continue;
			}
			throw Utils.newUnmatchedISE(ik);
		}
		return result;
	}

	/**
	 * @return A freshly brewed list.
	 */
	@Override
	public List<ItemWithRunics> getEligibleToRunicsItems() {
		final List<ItemWithRunics> result = new ArrayList<ItemWithRunics>(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRunics())
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	@Override
	public List<? extends ItemWithRunics> getItemOfKind(ItemWithRunicKind iwr) {
		switch (iwr) {
		case ARMOR:
			return armors;
		case RING:
			return rings;
		case SHIELD:
			return shields;
		case SPELL:
			return spells;
		case WEAPON:
			return weapons;
		}
		throw Utils.newUnmatchedISE(iwr);
	}

	/**
	 * @return A freshly brewed list.
	 */
	@Override
	public List<ItemWithRunics> getItemsEligibleToRune(RunicKind rk) {
		final List<ItemWithRunics> result = new ArrayList<ItemWithRunics>(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRune(rk))
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	@Override
	public boolean acceptAdditional(Item.ItemKind itemKind) {
		return !getPart(itemKind).atMax();
	}

	@Override
	public boolean atMax(Item.ItemKind itemKind) {
		return getPart(itemKind).atMax();
	}

	/**
	 * Adds this item to the inventory, possibly equipping it.
	 * 
	 * @param item
	 * @result What was done.
	 */
	@Override
	public InventoryAddResult add(Item item) {
		final ItemKind ik = item.getItemKind();
		if (getPart(ik).atMax())
			return new InventoryAddResult.Impl(false, false, false, false);

		switch (item.getItemKind()) {
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			final boolean added = bombs.add(k);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case RING: {
			final Ring ring = (Ring) item;
			final boolean added = rings.add(ring);
			assert added;
			if (wornRings == null)
				wornRings = new Ring[nbFingers];
			int equipped = -1;
			for (int i = 0; i < wornRings.length; i++) {
				if (wornRings[i] == null) {
					wornRings[i] = (Ring) item;
					equipped = i;
					break;
				}
			}
			if (0 < equipped) {
				final boolean right = isRightHandRingIndex(equipped);
				return new InventoryAddResult.Impl(true, true, right, !right);
			} else
				return new InventoryAddResult.Impl(true, false, false, false);
		}
		case RUNIC: {
			final RunicKind k = ((IRunic) item).getRunicKind();
			final boolean added = runics.add(k);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case WEAPON: {
			final Weapon w = (Weapon) item;
			final boolean added = weapons.add(w);
			assert added;
			if (firstHand == null) {
				/* Automatically equip it */
				if (firstHand == item) {
					Global.errLog(Tags.GAME, "Item got duplicated: " + item + ".");
					return new InventoryAddResult.Impl(true, false, false, false);
				} else {
					firstHand = w;
					/* Added and equipped on right hand */
					return new InventoryAddResult.Impl(true, true, true, false);
				}
			} else if (secondHand == null) {
				if (secondHand == item) {
					Global.errLog(Tags.GAME, "Item got duplicated: " + item + ".");
					return new InventoryAddResult.Impl(true, false, false, false);
				} else {
					secondHand = w;
					/* Added and equipped on left hand */
					return new InventoryAddResult.Impl(true, true, false, true);
				}
			} else
				/* Added, but not equipped */
				return new InventoryAddResult.Impl(true, false, false, false);
		}
		case POTION: {
			final Potion k = (Potion) item;
			final boolean added = potions.add(k);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case SPELL: {
			final Spell s = (Spell) item;
			final boolean added = spells.add(s);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case ARMOR: {
			final Armor a = (Armor) item;
			final boolean added = armors.add(a);
			final boolean equip = wornArmor == null;
			if (equip) {
				/* Automatically equip it */
				wornArmor = a;
			}
			return new InventoryAddResult.Impl(added, equip, false, false);
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			final boolean added = shields.add(s);
			final boolean equip = secondHand == null;
			if (equip) {
				/* Equip automatically */
				secondHand = (ItemWithRunics) item;
			}
			return new InventoryAddResult.Impl(added, equip, false, false);
		}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public int addAll(/* @Nullable */ List<Item> list) {
		if (list == null)
			return 0;
		int result = 0;
		final int sz = list.size();
		for (int i = 0; i < sz; i++) {
			final Item item = list.get(i);
			if (item != null) {
				final InventoryAddResult add = add(item);
				if (add.added())
					result++;
			}
		}
		return result;
	}

	/** @return The number of bombs added */
	@Override
	public int addBombs(BombKind k, int count) {
		int result = 0;
		while (0 < count) {
			final boolean added = bombs.add(k);
			if (added)
				result++;
			else
				break;
			count--;
		}
		return result;
	}

	/** @return The number of potions added */
	@Override
	public int addPotions(Potion k, int count) {
		int result = 0;
		while (0 < count) {
			final boolean added = potions.add(k);
			if (added)
				result++;
			else
				break;
			count--;
		}
		return result;
	}

	/** @return The number of potions added */
	@Override
	public int addRunics(RunicKind k, int count) {
		int result = 0;
		while (0 < count) {
			final boolean added = runics.add(k);
			if (added)
				result++;
			else
				break;
			count--;
		}
		return result;
	}

	/**
	 * Substitutes an item by another. They must be of the same kind.
	 * 
	 * @param inThere
	 * @param novel
	 */
	@Override
	public void replace(ItemWithRunics inThere, ItemWithRunics novel) {
		final ItemKind ik = inThere.getItemKind();
		if (ik != novel.getItemKind()) {
			Global.errLog(Tags.INVENTORY, "Cannot replace a " + ik + " by " + novel.getItemKind());
			return;
		}

		switch (inThere.getIWRKind()) {
		case ARMOR:
			armors.replace((Armor) inThere, (Armor) novel);
			if (wornArmor == inThere)
				wornArmor = (Armor) novel;
			return;
		case RING:
			rings.replace((Ring) inThere, (Ring) novel);
			substAll(wornRings, inThere, novel);
			return;
		case SHIELD:
			shields.replace((Shield) inThere, (Shield) novel);
			if (secondHand == inThere)
				secondHand = novel;
			return;
		case SPELL:
			spells.replace((Spell) inThere, (Spell) novel);
			return;
		case WEAPON:
			weapons.replace((Weapon) inThere, (Weapon) novel);
			if (firstHand == inThere)
				firstHand = (Weapon) novel;
			if (secondHand == inThere)
				secondHand = novel;
			return;
		}
		throw Utils.newUnmatchedISE(inThere.getIWRKind());
	}

	/**
	 * Put an item already in {@code this} in hand (if a weapon) or wear it (if an
	 * armor).
	 * 
	 * @param i
	 *            An item that {@code this} contains. Should not be a potion or a
	 *            runic.
	 * @return Whether {@code i} could be equipped. This should always be
	 *         {@code true}, otherwise you're screwing up.
	 */
	@Override
	public InventoryEquipResult equip(Item i) {
		switch (i.getItemKind()) {
		case ARMOR: {
			final Armor a = (Armor) i;
			if (!armors.has(a)) {
				Global.errLog(Tags.GAME, "Cannot equip an armor you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (wornArmor == a) {
				Global.errLog(Tags.GAME, "Trying to equip an armor you wear already");
				return new InventoryEquipResult(false, false, false);
			}

			if (wornArmor == null) {
				wornArmor = a;
				return new InventoryEquipResult(true, false, false);
			}

			Global.errLog(Tags.GAME, "Cannot equip an armor while wearing one");
			return new InventoryEquipResult(false, false, false);
		}
		case RING: {
			final Ring r = (Ring) i;
			if (!rings.has(r)) {
				Global.errLog(Tags.GAME, "Cannot equip a ring you don't have!");
				return new InventoryEquipResult(false, false, false);
			}
			if (wornRings == null)
				wornRings = new Ring[nbFingers];
			for (int j = 0; j < wornRings.length; j++) {
				if (wornRings[j] == null) {
					wornRings[j] = r;
					final boolean right = isRightHandRingIndex(j);
					return new InventoryEquipResult(true, right, !right);
				}
			}
			return new InventoryEquipResult(false, false, false);
		}
		case BOMB:
		case POTION:
		case RUNIC:
		case SPELL:
			Global.errLog(Tags.GAME, "Cannot equip a " + i.getItemKind());
			return new InventoryEquipResult(false, false, false);
		case SHIELD: {
			final Shield s = (Shield) i;
			if (!shields.has(s)) {
				Global.errLog(Tags.GAME, "Cannot equip a shield you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == i || secondHand == i) {
				/* You have it already */
				Global.errLog(Tags.GAME, "Trying to equip a shield you wield already");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == null && secondHand instanceof Weapon) {
				/* Switch weapon from left hand to right hand if possible */
				firstHand = (Weapon) secondHand;
				secondHand = null;
			}

			if (secondHand == null) {
				secondHand = s;
				return new InventoryEquipResult(true, false, true);
			} else {
				Global.errLog(Tags.GAME, "Cannot equip a shield while left hand holds something");
				return new InventoryEquipResult(false, false, false);
			}
		}
		case WEAPON: {
			final Weapon w = (Weapon) i;
			if (!weapons.has(w)) {
				Global.errLog(Tags.GAME, "Cannot equip a weapon you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == w || secondHand == w) {
				/* You have it already */
				Global.errLog(Tags.GAME, "Trying to wield a weapon you wield already");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == null) {
				firstHand = w;
				return new InventoryEquipResult(true, true, false);
			}

			if (secondHand == null) {
				secondHand = w;
				return new InventoryEquipResult(true, false, true);
			}

			Global.errLog(Tags.GAME, "Cannot equip a weapon with the hands full");
			return new InventoryEquipResult(false, false, false);
		}
		}
		throw Utils.newUnmatchedISE(i.getItemKind());
	}

	/**
	 * Removes an item in hand (if a weapon) or worn (if an armor), from the hand
	 * 
	 * @param equiped
	 *            An item that {@code this} contains and that is wielded or worn.
	 *            Should not be a potion or a runic.
	 * @return Whether {@code i} could be unequipped. This should always be
	 *         {@code true}, otherwise you're screwing up.
	 */
	@Override
	public boolean unequip(Item equiped) {
		switch (equiped.getItemKind()) {
		case ARMOR:
			if (wornArmor == equiped) {
				wornArmor = null;
				return true;
			} else
				return false;
		case RING: {
			if (wornRings == null)
				return false;
			for (int i = 0; i < wornRings.length; i++) {
				if (wornRings[i] == equiped) {
					wornRings[i] = null;
					return true;
				}
			}
			return false;
		}
		case SHIELD: {
			if (secondHand == equiped) {
				secondHand = null;
				return true;
			} else
				return false;
		}
		case WEAPON:
			if (firstHand == equiped) {
				firstHand = null;
				if (secondHand != null && secondHand.getItemKind() == Item.ItemKind.WEAPON) {
					/* Take second hand weapon in first hand */
					firstHand = (Weapon) secondHand;
					secondHand = null;
				}
				return true;
			}
			if (secondHand == equiped) {
				secondHand = null;
				return true;
			}
			return false;
		case BOMB:
		case POTION:
		case RUNIC:
		case SPELL:
			Global.errLog(Tags.GAME, "Cannot unequip a " + equiped.getItemKind());
			return false;
		}
		throw Utils.newUnmatchedISE(equiped.getItemKind());
	}

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain it.
	 * 
	 * @param k
	 * @return Whether it got removed
	 */
	@Override
	public boolean removeOne(Potion k) {
		final boolean done = potions != null && potions.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(PotionKind)");
		return done;
	}

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain it.
	 * 
	 * @param k
	 * @return Whether it got removed.
	 */
	@Override
	public boolean removeOne(BombKind k) {
		final boolean done = bombs != null && bombs.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(BombKind)");
		return done;
	}

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain it.
	 * 
	 * @param k
	 * @return Whether it got removed.
	 */
	@Override
	public boolean removeOne(RunicKind k) {
		final boolean done = runics != null && runics.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(RunicKind)");
		return done;
	}

	/**
	 * Removes {@code item} from {@code this}.
	 * 
	 * @param item
	 */
	@Override
	public void removeNonPotionNonBombNonRunic(Item item) {
		final ItemKind ik = item.getItemKind();
		switch (ik) {
		case RING:
			rings.delete((Ring) item);
			break;
		case SHIELD:
			shields.delete((Shield) item);
			break;
		case ARMOR:
			armors.delete((Armor) item);
			break;
		case SPELL:
			spells.delete((Spell) item);
			break;
		case WEAPON:
			weapons.delete((Weapon) item);
			break;
		case BOMB:
		case RUNIC:
		case POTION:
			Global.errLog(Tags.INVENTORY, "Inventory::removeNonPotionNonRunic(Item) should not be called on: " + item);
			return;
		}

		if (firstHand == item) {
			/* unwield */
			firstHand = null;
			if (secondHand != null && secondHand.getItemKind() == Item.ItemKind.WEAPON) {
				/* Switch left-hand weapon to right hand */
				firstHand = (Weapon) secondHand;
				secondHand = null;
			}
		} else if (secondHand == item) {
			/* Unwield */
			secondHand = null;
		}
		if (wornArmor == item)
			wornArmor = null;
		if (wornRings != null) {
			int rmed = 0;
			for (int i = 0; i < wornRings.length; i++) {
				if (wornRings[i] == item) {
					wornRings[i] = null;
					rmed++;
					if (1 < rmed)
						Global.errLog(Tags.GAME, item + " was duplicated in this inventory");
				}
			}
		}
	}

	@Override
	public void addPositiveRunic(RunicKind rk, int level) {
		if (level < 0) {
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::addPositiveRunic");
			return;
		} else if (level == 0) {
			/* Nothing to do */
			return;
		} else
			runics.multiAdd(rk, level);
	}

	/**
	 * @param manyColorsLevel
	 *            0 if not of many colors.
	 * @param manyColorsContribution
	 *            Where to record cooldowns done thanks to manyColorsLevel being > 0
	 * @return Whether something changed
	 */
	@Override
	public boolean tickTurn(int manyColorsLevel, /* @Nullable */ MutableInt manyColorsContribution) {
		assert manyColorsContribution == null || manyColorsContribution.i == 0;
		boolean change = false;
		if (spells != null) {
			for (Spell spell : spells) {
				if (spell != null) {
					change |= spell.tickTurn(manyColorsLevel, manyColorsContribution);
					assert manyColorsContribution == null || manyColorsContribution.i == 0 || change;
				}
			}
		}
		return change;
	}

	@Override
	public <T> List<InventoryItemDisplay<IColor>> present(ItemPresenter<T> ip) {
		final List<InventoryItemDisplay<IColor>> result = new ArrayList<InventoryItemDisplay<IColor>>(16);

		/* Put worn items first */

		final IColor wielded = new ImmutableIColor(30, 30, 30);
		final IColor cursed = Colors.RED;

		final IMessages msg = ip.getMessages();

		if (firstHand != null)
			result.add(present(ip, firstHand, msg.hand(true), wielded, cursed, 1));
		if (secondHand != null)
			result.add(present(ip, secondHand, msg.hand(false), wielded, cursed, 1));
		if (wornArmor != null)
			result.add(present(ip, wornArmor, msg.worn(), wielded, cursed, 1));
		if (wornRings != null) {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring r = wornRings[i];
				if (r != null)
					result.add(present(ip, r, msg.hand(isRightHandRingIndex(i)), wielded, cursed, 1));
			}
		}

		for (Item i : weapons) {
			if (i != null && i != firstHand && i != secondHand)
				result.add(toDisplay(ip, i, 1));
		}

		for (Item i : armors) {
			if (i != null && i != wornArmor)
				result.add(toDisplay(ip, i, 1));
		}

		for (Item a : shields) {
			if (a != null && a != secondHand)
				result.add(toDisplay(ip, a, 1));
		}

		for (Item i : rings) {
			if (i != null && !contains(wornRings, i))
				result.add(toDisplay(ip, i, 1));
		}

		if (spells != null) {
			for (Spell s : spells) {
				if (s != null)
					result.add(toDisplay(ip, s, 1));
			}
		}

		if (runics != null) {
			/* Done in this manner for stability of presentation */
			for (RunicKind k : RunicKind.values()) {
				final int q = runics == null ? 0 : runics.count(k);
				if (0 < q) {
					final Item i = q == 1 ? IRunic.Util.getReadOnlyLevel1(k) : new IRunic.Impl(q, k);
					result.add(toDisplay(ip, i, q));
				}
			}
		}

		/* Bombs before potions, like in the throw panel */

		if (bombs != null) {
			/* Done in this manner for stability of presentation */
			for (BombKind k : BombKind.values()) {
				final int c = count(k);
				if (0 < c)
					result.add(toDisplay(ip, Bombs.getReadOnly(k), c));
			}
		}

		if (potions != null) {
			/* Done in this manner for stability of presentation */
			for (Potion k : Potion.values()) {
				final int c = count(k);
				if (0 < c)
					result.add(toDisplay(ip, k, c));
			}
		}

		if (result.isEmpty()) {
			final HColorCenter<T> cc = ip.getColorCenter();
			/* Put a place holder */
			result.add(new InventoryItemDisplay<IColor>(null, new IColoredString.Impl<IColor>(msg.emptyInventory(),
					cc.toIColor(cc.getInGameMenusDefaultTextColor()))));
		}

		return result;
	}

	private InventoryItemDisplay<IColor> present(ItemPresenter<?> ip, ItemWithRunics iwr, String extra, IColor wielded,
			IColor cursed, int count) {
		InventoryItemDisplay<IColor> d = toDisplay(ip, iwr, count);
		d = d.append(new IColoredString.Impl<IColor>(" (" + extra + ")", wielded));
		if (iwr.isCursed())
			d = d.append(IColoredString.Impl.create(" (" + ip.getMessages().cursed() + ")", cursed));
		return d;
	}

	@Override
	public List<Item> getAll(boolean onlyEligibleToRunics) {
		final List<Item> result = new ArrayList<>();
		/* This implementation, because we want 'worn' items first */
		if (firstHand != null)
			result.add(firstHand);
		if (secondHand != null)
			result.add(secondHand);
		if (wornArmor != null)
			result.add(wornArmor);
		if (wornRings != null) {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring r = wornRings[i];
				if (r != null)
					result.add(r);
			}
		}
		final List<Item> tmp = new ArrayList<>();
		weapons.pourInto(tmp);
		armors.pourInto(tmp);
		shields.pourInto(tmp);
		spells.pourInto(tmp);
		rings.pourInto(tmp);
		final int bound = tmp.size();
		for (int i = 0; i < bound; i++) {
			final Item item = tmp.get(i);
			if (!isEquipped(item))
				result.add(item);
		}
		if (runics != null) {
			for (RunicKind k : runics.keySet()) {
				final int count = runics.count(k);
				if (count <= 0)
					continue;
				final IRunic i = IRunic.Util.getReadOnlyLevel1(k);
				for (int j = 0; j < count; j++)
					result.add(i);
			}
		}
		if (!onlyEligibleToRunics) {
			for (BombKind k : bombs.keySet()) {
				int count = bombs.count(k);
				if (count <= 0)
					continue;
				final Bomb i = Bombs.getReadOnly(k);
				while (0 < count) {
					result.add(i);
					count--;
				}
			}
		}
		if (!onlyEligibleToRunics) {
			for (Potion k : potions.keySet()) {
				int count = potions.count(k);
				if (count <= 0)
					continue;
				while (0 < count) {
					result.add(k);
					count--;
				}
			}
		}
		return result;
	}

	@Override
	public boolean containsNonRunic(Item i) {
		if (i == null)
			return false;
		switch (i.getItemKind()) {
		case ARMOR:
			return armors.has((Armor) i);
		case BOMB:
			return hasAtLeastOne(((Bomb) i).getBombKind());
		case POTION:
			return hasAtLeastOne(((Potion) i));
		case RING:
			return rings.has((Ring) i);
		case RUNIC:
			Global.log(Tags.GAME, "Inventory::containsNonRunic should not be called on a runic", true);
			return false;
		case SHIELD:
			return shields.has((Shield) i);
		case SPELL:
			return spells.has((Spell) i);
		case WEAPON:
			return weapons.has((Weapon) i);
		}
		throw Utils.newUnmatchedISE(i.getItemKind());
	}

	@Override
	public boolean containsRunic(RunicKind k, int level) {
		return runics != null && level <= runics.count(k);
	}

	@Override
	public boolean hasAtLeastOne(Potion k) {
		return 1 <= count(k);
	}

	@Override
	public boolean hasAtLeastOne(BombKind k) {
		return 1 <= count(k);
	}

	@Override
	public int count(Potion k) {
		return potions == null ? 0 : potions.count(k);
	}

	protected int count(BombKind k) {
		return bombs == null ? 0 : bombs.count(k);
	}

	@Override
	public int count(RunicKind k) {
		return runics == null ? 0 : runics.count(k);
	}

	@Override
	public int count(IInventory.StackableItem si) {
		final EnumMultiset<?> multiset = getMultiset(si);
		return multiset == null ? 0 : multiset.size();
	}

	@Override
	public int countWorn(RingKind rk) {
		if (wornRings == null)
			return 0;
		else {
			int result = 0;
			for (Ring r : wornRings) {
				if (r != null && r.getRingKind() == rk)
					result++;
			}
			return result;
		}
	}

	@Override
	public int getStrength() {
		return getSum(RingKind.STRENGTH);
	}

	@Override
	public int getAwareness() {
		return getSum(RingKind.AWARENESS);
	}

	@Override
	public int getSight() {
		return getSum(RingKind.SIGHT);
	}

	@Override
	public int getToughness() {
		return getSum(RingKind.TOUGHNESS);
	}

	@Override
	public Inventory deepClone() {
		final Inventory result = new Inventory(weapons.getBound(), armors.getBound(), shields.getBound(),
				spells.getBound(), potions.getBound(), bombs.getBound(), rings.getBound(), nbFingers,
				runics.getBound());
		{
			final int sz = weapons.size();
			for (int j = 0; j < sz; j++) {
				final Weapon i = weapons.get(j);
				if (i != null) {
					final Weapon ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isWielded(i))
						result.equip(ic);
				}
			}
		}
		{
			final int sz = armors.size();
			for (int j = 0; j < sz; j++) {
				final Armor i = armors.get(j);
				if (i != null) {
					final Armor ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isWorn(i))
						result.equip(ic);
				}
			}
		}
		{
			final int sz = shields.size();
			for (int j = 0; j < sz; j++) {
				final Shield i = shields.get(j);
				if (i != null) {
					final Shield ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isEquipped(i))
						result.equip(ic);
				}
			}
		}
		{
			final int sz = rings.size();
			for (int j = 0; j < sz; j++) {
				final Ring i = rings.get(j);
				if (i != null) {
					final Ring ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isEquipped(i)) {
						final InventoryEquipResult equipped = result.equip(ic);
						assert equipped.equipped;
					}
				}
			}
		}
		{
			final int sz = spells.size();
			for (int j = 0; j < sz; j++) {
				final Spell i = spells.get(j);
				if (i != null) {
					final Spell ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					assert !isEquipped(i);
				}
			}
		}
		{
			for (BombKind k : BombKind.values()) {
				final int count = count(k);
				final int added = result.addBombs(k, count);
				assert added == count;
			}
		}
		{
			for (Potion k : Potion.values()) {
				final int count = count(k);
				final int added = result.addPotions(k, count);
				assert added == count;
			}
		}
		{
			for (RunicKind k : RunicKind.values()) {
				final int count = count(k);
				final int added = result.addRunics(k, count);
				assert added == count;
			}
		}
		assert result.size() == size();
		assert com.hgames.lib.collection.Collections.equivalent(result.weapons, weapons);
		assert com.hgames.lib.collection.Collections.equivalent(result.armors, armors);
		assert com.hgames.lib.collection.Collections.equivalent(result.shields, shields);
		assert com.hgames.lib.collection.Collections.equivalent(result.rings, rings);
		assert com.hgames.lib.collection.Collections.equivalent(result.spells, spells);
		assert com.hgames.lib.collection.Collections.equivalent(result.bombs, bombs);
		assert com.hgames.lib.collection.Collections.equivalent(result.potions, potions);
		assert com.hgames.lib.collection.Collections.equivalent(result.runics, runics);
		return result;
	}

	protected InventoryItemDisplay<IColor> toDisplay(ItemPresenter<?> ip, Item i, int count) {
		return new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, count));
	}

	private int getSum(RingKind k) {
		if (wornRings == null)
			return 0;
		else {
			int result = 0;
			for (Ring ring : wornRings) {
				if (ring != null && ring.getRingKind() == k)
					result += ring.getVanillaLevel();
			}
			return result;
		}
	}

	private void substAll(/* @Nullable */ Object[] os, Item inThere, Item novel) {
		if (os == null)
			return;
		for (int i = 0; i < os.length; i++) {
			if (os[i] == inThere)
				os[i] = novel;
		}
	}

	private boolean isRightHandRingIndex(int i) {
		return i % 2 == 0;
	}

	protected static <E> boolean contains(E[] objs, E e) {
		if (objs == null)
			return false;
		for (int i = 0; i < objs.length; i++) {
			if (objs[i] == e)
				return true;
		}
		return false;
	}

	private /* @Nullable */ EnumMultiset<?> getMultiset(IInventory.StackableItem si) {
		switch (si) {
		case BOMB:
			return bombs;
		case POTION:
			return potions;
		case RUNIC:
			return runics;
		}
		throw Utils.newUnmatchedISE(si);
	}

	private /* @Nullable */ InventoryPart<?> getPart(ItemKind k) {
		switch (k) {
		case ARMOR:
			return armors;
		case BOMB:
			return bombs;
		case POTION:
			return potions;
		case RING:
			return rings;
		case RUNIC:
			return runics;
		case SHIELD:
			return shields;
		case SPELL:
			return spells;
		case WEAPON:
			return weapons;
		}
		throw Utils.newUnmatchedISE(k);
	}

	@Override
	@GwtIncompatible
	public String toString() {
		final StringBuilder buf = new StringBuilder();
		final List<Item> all = getAll(false);
		final int bound = all.size();
		for (int i = 0; i < bound; i++) {
			buf.append(all.get(i).toString());
			if (i < bound - 1)
				buf.append(System.getProperty("line.separator"));
		}
		return buf.toString();
	}

	private static final BoundedList<Weapon> IMMUT_EMPTY_WEAPONS = new BoundedList<Weapon>(0);
	private static final BoundedList<Armor> IMMUT_EMPTY_ARMORS = new BoundedList<Armor>(0);
	private static final BoundedList<Shield> IMMUT_EMPTY_SHIELDS = new BoundedList<Shield>(0);
	private static final BoundedList<Spell> IMMUT_EMPTY_SPELLS = new BoundedList<Spell>(0);
	private static final BoundedList<Ring> IMMUT_EMPTY_RINGS = new BoundedList<Ring>(0);
	private static final StackableInventoryPart<BombKind> IMMUT_EMPTY_BOMBS = new StackableInventoryPart<BombKind>(
			BombKind.class, 0);
	private static final StackableInventoryPart<Potion> IMMUT_EMPTY_POTIONS = new StackableInventoryPart<Potion>(
			Potion.class, 0);
	private static final StackableInventoryPart<RunicKind> IMMUT_EMPTY_RUNICS = new StackableInventoryPart<RunicKind>(
			RunicKind.class, 0);
}
