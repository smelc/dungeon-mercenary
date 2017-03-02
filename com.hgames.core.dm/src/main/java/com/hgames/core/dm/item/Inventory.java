package com.hgames.core.dm.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Strings;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Item.ItemKind;
import com.hgames.core.dm.item.armor.Armor;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bombs;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @see Inventories
 */
public class Inventory implements Serializable {

	/** The weapons. The wielded ones (if any) are in there. */
	protected final Weapon[] weapons;

	/** The armors. The worn one (if any) is in there. */
	protected final Armor[] armors;

	/** The shields. The equipped one (if any) is in there. */
	protected final Shield[] shields;

	/** The ring. The equipped ones (if any) is in there. */
	protected final Ring[] rings;

	/** The spells. */
	protected final /* @Nullable */ Spell[] spells;

	protected final int maxNbBombs;

	protected /* @Nullable */ EnumMultiset<BombKind> bombs;

	/* /!\ If a field is added, complete method 'present' /!\ */

	protected final int maxNbPotions;

	protected/* @Nullable */EnumMultiset<PotionKind> potions;

	protected/* @Nullable */EnumMultiset<RunicKind> runics;

	/**
	 * If non-{@code null}, it belongs to {@link #weapons}. This hand is
	 * sometimes referred as the 'right' hand.
	 */
	protected/* @Nullable */Weapon firstHand;

	/**
	 * If non-{@code null}, and if a weapon, it belongs to {@link #weapons}. If
	 * this a weapon, it is only non-{@code null} if {@link #firstHand} is. This
	 * is the only hand that can contain a {@link Shield}.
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
	 *            The maximum number of weapons that this inventory accepts.
	 *            This number includes the weapons being wielded.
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
	 */
	public Inventory(int nbWeapons, int nbArmors, int nbShields, int nbSpells, int nbPotions, int nbBombs,
			int nbRings, int nbFingers) {
		/*
		 * If a kind of item is added, SizeManager::getInventoryPanelWidth
		 * should likely be updated.
		 */
		this.weapons = new Weapon[nbWeapons];
		this.armors = new Armor[nbArmors];
		this.shields = new Shield[nbShields];
		this.rings = new Ring[nbRings];
		this.spells = nbSpells == 0 ? null : new Spell[nbSpells];
		this.maxNbBombs = nbBombs;
		this.maxNbPotions = nbPotions;
		this.nbFingers = nbFingers;
	}

	public/* @Nullable */Armor getWornArmor() {
		return wornArmor;
	}

	/**
	 * @return The stuff in the right hand.
	 */
	public/* @Nullable */Weapon getFirstHand() {
		return firstHand;
	}

	/**
	 * @return The stuff in the left hand.
	 */
	public/* @Nullable */ItemWithRunics getSecondHand() {
		return secondHand;
	}

	public/* @Nullable */Weapon getFirstWieldedWeapon() {
		return firstHand;
	}

	public/* @Nullable */Weapon getSecondWieldedWeapon() {
		return secondHand instanceof Weapon ? (Weapon) secondHand : null;
	}

	/**
	 * @return All weapons in {@code this}. Can contain null.
	 */
	public Weapon[] getWeapons() {
		return weapons;
	}

	public Armor[] getArmors() {
		return armors;
	}

	public Shield[] getShields() {
		return shields;
	}

	public Ring[] getRings() {
		return rings;
	}

	public /* @Nullable */ EnumMultiset<BombKind> getBombs() {
		return bombs;
	}

	public /* @Nullable */ EnumMultiset<PotionKind> getPotions() {
		return potions;
	}

	public /* @Nullable */ EnumMultiset<RunicKind> getRunics() {
		return runics;
	}

	public /* @Nullable */ Spell[] getSpells() {
		return spells;
	}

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

	public boolean isFirstHandFree() {
		return getFirstHand() == null;
	}

	public boolean isSecondHandFree() {
		return getSecondHand() == null;
	}

	public boolean canEquipRing() {
		if (wornRings == null)
			return 0 < nbFingers;
		else
			return contains(wornRings, null);
	}

	public boolean isInHand(Item i) {
		return firstHand == i || secondHand == i || contains(wornRings, i);
	}

	public boolean isWorn(Armor a) {
		return wornArmor == a;
	}

	public boolean wears(Armor armor) {
		return wornArmor == armor;
	}

	/**
	 * @return A freshly brewed list.
	 */
	public List<ItemWithRunics> getEligibleToRunicsItems() {
		final List<ItemWithRunics> result = new ArrayList<ItemWithRunics>(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRunics())
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	/**
	 * @return A freshly brewed list.
	 */
	public List<ItemWithRunics> getItemsEligibleToRune(RunicKind rk) {
		final List<ItemWithRunics> result = new ArrayList<ItemWithRunics>(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRune(rk))
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	public boolean acceptAdditional(Item.ItemKind itemKind) {
		switch (itemKind) {
		case BOMB:
			return count(StackableItem.BOMB) < maxNbBombs;
		case RING:
			return wornRings == null ? 0 < nbFingers : contains(wornRings, null);
		case RUNIC:
			return true;
		case WEAPON:
			return contains(weapons, null);
		case SPELL:
			return contains(spells, null);
		case POTION:
			return count(StackableItem.POTION) < maxNbPotions;
		case ARMOR:
			return contains(armors, null);
		case SHIELD:
			return contains(shields, null);
		}
		throw Utils.newUnmatchedISE(itemKind);
	}

	/**
	 * Adds this item to the inventory, possibly equipping it.
	 * 
	 * @param item
	 * @result What was done.
	 */
	public InventoryAddResult add(Item item) {
		switch (item.getItemKind()) {
		case BOMB: {
			if (atMax(ItemKind.BOMB))
				return new InventoryAddResult.Impl(false, false, false, false);
			else {
				final BombKind k = ((Bomb) item).getBombKind();
				if (bombs == null)
					bombs = EnumMultiset.noneOf(BombKind.class);
				bombs.add(k);
				return new InventoryAddResult.Impl(true, false, false, false);
			}
		}
		case RING: {
			if (add(rings, item)) {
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
			} else
				return new InventoryAddResult.Impl(false, false, false, false);
		}
		case RUNIC: {
			if (atMax(ItemKind.RUNIC))
				return new InventoryAddResult.Impl(false, false, false, false);
			else {
				final RunicKind k = ((IRunic) item).getRunicKind();
				if (runics == null)
					runics = EnumMultiset.noneOf(RunicKind.class);
				runics.add(k);
				return new InventoryAddResult.Impl(true, false, false, false);
			}
		}
		case WEAPON:
			final Weapon w = (Weapon) item;
			if (add(weapons, w)) {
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
			} else
				return new InventoryAddResult.Impl(false, false, false, false);
		case POTION: {
			if (atMax(ItemKind.POTION))
				return new InventoryAddResult.Impl(false, false, false, false);
			else {
				final PotionKind k = ((Potion) item).getPotionKind();
				if (potions == null)
					potions = EnumMultiset.noneOf(PotionKind.class);
				potions.add(k);
				return new InventoryAddResult.Impl(true, false, false, false);
			}
		}
		case SPELL: {
			final Spell s = (Spell) item;
			final boolean added = add(spells, s);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case ARMOR:
			final Armor a = (Armor) item;
			if (add(armors, a)) {
				final boolean equip = wornArmor == null;
				if (equip) {
					/* Automatically equip it */
					wornArmor = a;
				}
				return new InventoryAddResult.Impl(true, equip, false, false);
			} else {
				Global.infoLog(Tags.GAME, "This inventory cannot receive an additional armor");
				return new InventoryAddResult.Impl(false, false, false, false);
			}
		case SHIELD:
			if (add(shields, (Shield) item)) {
				final boolean equip = secondHand == null;
				if (equip) {
					/* Equip automatically */
					secondHand = (ItemWithRunics) item;
				}
				return new InventoryAddResult.Impl(true, equip, false, false);
			} else {
				Global.infoLog(Tags.GAME, "This inventory cannot receive an additional shield");
				return new InventoryAddResult.Impl(true, true, false, false);
			}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	/**
	 * Substitutes an item by another. They must be of the same kind.
	 * 
	 * @param inThere
	 * @param novel
	 */
	public void replace(ItemWithRunics inThere, ItemWithRunics novel) {
		switch (inThere.getIWRKind()) {
		case ARMOR:
			substAll(armors, inThere, novel);
			if (wornArmor == inThere)
				wornArmor = (Armor) novel;
			return;
		case RING:
			substAll(rings, inThere, novel);
			substAll(wornRings, inThere, novel);
			return;
		case SHIELD:
			substAll(shields, inThere, novel);
			if (secondHand == inThere)
				secondHand = novel;
			return;
		case SPELL:
			substAll(spells, inThere, novel);
			return;
		case WEAPON:
			substAll(weapons, inThere, novel);
			if (firstHand == inThere)
				firstHand = (Weapon) novel;
			if (secondHand == inThere)
				secondHand = novel;
			return;
		}
		throw Utils.newUnmatchedISE(inThere.getIWRKind());
	}

	/**
	 * Put an item already in {@code this} in hand (if a weapon) or wear it (if
	 * an armor).
	 * 
	 * @param i
	 *            An item that {@code this} contains. Should not be a potion or
	 *            a runic.
	 * @return Whether {@code i} could be equipped. This should always be
	 *         {@code true}, otherwise you're screwing up.
	 */
	public InventoryEquipResult equip(Item i) {
		switch (i.getItemKind()) {
		case ARMOR: {
			if (!contains(armors, i)) {
				Global.errLog(Tags.GAME, "Cannot equip an armor you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (wornArmor == i) {
				Global.errLog(Tags.GAME, "Trying to equip an armor you wear already");
				return new InventoryEquipResult(false, false, false);
			}

			if (wornArmor == null) {
				wornArmor = (Armor) i;
				return new InventoryEquipResult(true, false, false);
			}

			Global.errLog(Tags.GAME, "Cannot equip an armor while wearing one");
			return new InventoryEquipResult(false, false, false);
		}
		case RING: {
			if (!contains(rings, i)) {
				Global.errLog(Tags.GAME, "Cannot equip a ring you don't have!");
				return new InventoryEquipResult(false, false, false);
			}
			if (wornRings == null)
				wornRings = new Ring[nbFingers];
			for (int j = 0; j < wornRings.length; j++) {
				if (wornRings[j] == null) {
					wornRings[j] = (Ring) i;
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
			if (!contains(shields, i)) {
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
				secondHand = (ItemWithRunics) i;
				return new InventoryEquipResult(false, false, true);
			} else {
				Global.errLog(Tags.GAME, "Cannot equip a shield while left hand holds something");
				return new InventoryEquipResult(false, false, false);
			}
		}
		case WEAPON: {
			if (!contains(weapons, i)) {
				Global.errLog(Tags.GAME, "Cannot equip a weapon you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == i || secondHand == i) {
				/* You have it already */
				Global.errLog(Tags.GAME, "Trying to wield a weapon you wield already");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == null) {
				firstHand = (Weapon) i;
				return new InventoryEquipResult(true, true, false);
			}

			if (secondHand == null) {
				secondHand = (ItemWithRunics) i;
				return new InventoryEquipResult(true, false, true);
			}

			Global.errLog(Tags.GAME, "Cannot equip a weapon with the hands full");
			return new InventoryEquipResult(false, false, false);
		}
		}
		throw Utils.newUnmatchedISE(i.getItemKind());
	}

	/**
	 * Removes an item in hand (if a weapon) or worn (if an armor), from the
	 * hand
	 * 
	 * @param equiped
	 *            An item that {@code this} contains and that is wielded or
	 *            worn. Should not be a potion or a runic.
	 * @return Whether {@code i} could be unequipped. This should always be
	 *         {@code true}, otherwise you're screwing up.
	 */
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
	 * Removes an occurrence of {@code k} from {@code this}, that must contain
	 * it.
	 * 
	 * @param k
	 * @return Whether it got removed
	 */
	public boolean removeOne(PotionKind k) {
		final boolean done = potions != null && potions.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(PotionKind)");
		return done;
	}

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain
	 * it.
	 * 
	 * @param k
	 * @return Whether it got removed.
	 */
	public boolean removeOne(BombKind k) {
		final boolean done = bombs != null && bombs.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(BombKind)");
		return done;
	}

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain
	 * it.
	 * 
	 * @param k
	 * @return Whether it got removed.
	 */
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
	public void removeNonPotionNonBombNonRunic(Item item) {
		Object[] target = null;
		switch (item.getItemKind()) {
		case RING:
			target = rings;
			break;
		case SHIELD:
			target = shields;
			break;
		case ARMOR:
			target = armors;
			break;
		case SPELL:
			target = spells;
			break;
		case WEAPON:
			target = weapons;
			break;
		case BOMB:
		case RUNIC:
		case POTION:
			Global.errLog(Tags.INVENTORY,
					"Inventory::removeNonPotionNonRunic(Item) should not be called on: " + item);
			return;
		}

		if (target != null) {
			for (int i = 0; i < target.length; i++) {
				if (target[i] == item) {
					target[i] = null;
					break;
				}
			}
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

	public void addPositiveRunic(RunicKind rk, int level) {
		if (level < 0) {
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::addPositiveRunic");
			return;
		} else if (level == 0) {
			/* Nothing to do */
			return;
		} else {
			if (runics == null)
				runics = EnumMultiset.noneOf(RunicKind.class);
			runics.multiAdd(rk, level);
		}
	}

	public boolean atMax(ItemKind ik) {
		switch (ik) {
		case BOMB:
			return maxNbBombs <= count(StackableItem.BOMB);
		case ARMOR:
			return !contains(armors, null);
		case POTION:
			return maxNbPotions <= count(StackableItem.POTION);
		case RING:
			return !contains(rings, null);
		case RUNIC:
			return false;
		case SHIELD:
			return !contains(shields, null);
		case SPELL:
			return !contains(spells, null);
		case WEAPON:
			return !contains(weapons, null);
		}
		throw Utils.newUnmatchedISE(ik);
	}

	/** @return Whether something changed */
	public boolean tickTurn() {
		boolean change = false;
		if (spells != null) {
			for (Spell spell : spells) {
				if (spell != null)
					change |= spell.tickTurn();
			}
		}
		return change;
	}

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
			for (PotionKind k : PotionKind.values()) {
				final int c = count(k);
				if (0 < c)
					result.add(toDisplay(ip, Potions.getReadOnly(k), c));
			}
		}

		if (result.isEmpty()) {
			final HColorCenter<T> cc = ip.getColorCenter();
			/* Put a place holder */
			result.add(new InventoryItemDisplay<IColor>(null, new IColoredString.Impl<IColor>(
					msg.emptyInventory(), cc.toIColor(cc.getInGameMenusDefaultTextColor()))));
		}

		return result;
	}

	private InventoryItemDisplay<IColor> present(ItemPresenter<?> ip, ItemWithRunics iwr, String extra,
			IColor wielded, IColor cursed, int count) {
		InventoryItemDisplay<IColor> d = toDisplay(ip, iwr, count);
		d = d.append(new IColoredString.Impl<IColor>(" (" + extra + ")", wielded));
		if (iwr.isCursed())
			d = d.append(IColoredString.Impl.create(" (" + ip.getMessages().cursed() + ")", cursed));
		return d;
	}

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
		for (int i = 0; i < weapons.length; i++) {
			if (weapons[i] != null && !isInHand(weapons[i]))
				result.add(weapons[i]);
		}
		for (int i = 0; i < armors.length; i++) {
			if (armors[i] != null && armors[i] != wornArmor)
				result.add(armors[i]);
		}
		for (int i = 0; i < shields.length; i++) {
			if (shields[i] != null && !isInHand(shields[i]))
				result.add(shields[i]);
		}
		for (int i = 0; i < rings.length; i++) {
			if (rings[i] != null && !isInHand(rings[i]))
				result.add(rings[i]);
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
		if (!onlyEligibleToRunics && bombs != null) {
			for (BombKind k : bombs.keySet()) {
				final int count = bombs.count(k);
				if (count <= 0)
					continue;
				final Bomb i = Bombs.getReadOnly(k);
				for (int j = 0; j < count; j++)
					result.add(i);
			}
		}
		if (!onlyEligibleToRunics && potions != null) {
			for (PotionKind k : potions.keySet()) {
				final int count = potions.count(k);
				if (count <= 0)
					continue;
				final Potion i = Potions.getReadOnly(k);
				for (int j = 0; j < count; j++)
					result.add(i);
			}
		}
		return result;
	}

	public boolean containsNonRunic(Item i) {
		if (i == null)
			return false;
		switch (i.getItemKind()) {
		case ARMOR:
			return contains(armors, (Armor) i);
		case BOMB:
			final Bomb b = (Bomb) i;
			return hasAtLeastOne(b.getBombKind());
		case POTION: {
			return hasAtLeastOne(((Potion) i).getPotionKind());
		}
		case RING:
			return contains(rings, i);
		case RUNIC: {
			Global.log(Tags.GAME, "Inventory::containsNonRunic should not be called on a runic", true);
			return false;
		}
		case SHIELD:
			return contains(shields, i);
		case SPELL:
			return contains(spells, i);
		case WEAPON:
			return contains(weapons, i);
		}
		throw Utils.newUnmatchedISE(i.getItemKind());
	}

	public boolean containsRunic(RunicKind k, int level) {
		return runics != null && level <= runics.count(k);
	}

	public boolean hasAtLeastOne(PotionKind k) {
		return 1 <= count(k);
	}

	public boolean hasAtLeastOne(BombKind k) {
		return 1 <= count(k);
	}

	public int count(PotionKind k) {
		return potions == null ? 0 : potions.count(k);
	}

	protected int count(BombKind k) {
		return bombs == null ? 0 : bombs.count(k);
	}

	public int count(StackableItem si) {
		final EnumMultiset<?> multiset = getMultiset(si);
		return multiset == null ? 0 : multiset.size();
	}

	protected InventoryItemDisplay<IColor> toDisplay(ItemPresenter<?> ip, Item i, int count) {
		return new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, count));
	}

	/**
	 * @return {@code true} if {@code t} got added to {@code ts}.
	 */
	protected <T> boolean add(/* @Nullable */ T[] ts, T t) {
		return 0 <= iadd(ts, t);
	}

	protected <T> int iadd(/* @Nullable */ T[] ts, T t) {
		if (ts == null)
			return -1;
		for (int i = 0; i < ts.length; i++) {
			if (ts[i] == null) {
				ts[i] = t;
				return i;
			}
		}
		return -1;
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

	private /* @Nullable */ EnumMultiset<?> getMultiset(StackableItem si) {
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

	@Override
	public String toString() {
		final StringBuilder buf = new StringBuilder();
		final List<Item> all = getAll(false);
		final int bound = all.size();
		for (int i = 0; i < bound; i++) {
			buf.append(all.get(i).toString());
			if (i < bound - 1)
				buf.append(Strings.EOL);
		}
		return buf.toString();
	}

	private static enum StackableItem {
		BOMB, POTION, RUNIC;
	}

}
