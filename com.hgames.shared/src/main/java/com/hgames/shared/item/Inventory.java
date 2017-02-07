package com.hgames.shared.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Strings;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @see Inventories
 */
public class Inventory implements Serializable {

	/** The weapons. The wielded ones (if any) are in there. */
	protected final IWeapon[] weapons;

	/** The armors. The worn one (if any) is in there. */
	protected final IArmor[] armors;

	/** The shields. The equipped one (if any) is in there. */
	protected final Shield[] shields;

	/** The spells. */
	protected final /* @Nullable */ ISpell[] spells;

	protected final int maxNbBombs;

	protected /* @Nullable */ EnumMap<BombKind, Integer> bombs;

	/* /!\ If a field is added, complete method 'present' /!\ */

	protected final int maxNbPotions;

	/** This map should not contain value 0 */
	protected/* @Nullable */EnumMap<PotionKind, Integer> potions;

	/** This map should not contain value 0 */
	protected/* @Nullable */EnumMap<RunicKind, Integer> runics;

	/**
	 * If non-{@code null}, it belongs to {@link #weapons}. This hand is
	 * sometimes referred as the 'right' hand.
	 */
	protected/* @Nullable */IWeapon firstHand;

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

	protected/* @Nullable */IArmor wornArmor;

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
	 */
	public Inventory(int nbWeapons, int nbArmors, int nbShields, int nbSpells, int nbPotions, int nbBombs) {
		/*
		 * If a kind of item is added, SizeManager::getInventoryPanelWidth
		 * should likely be updated.
		 */
		this.weapons = new IWeapon[nbWeapons];
		this.armors = new IArmor[nbArmors];
		this.shields = new Shield[nbShields];
		this.spells = nbSpells == 0 ? null : new ISpell[nbSpells];
		this.maxNbBombs = nbBombs;
		this.maxNbPotions = nbPotions;
	}

	public/* @Nullable */IArmor getWornArmor() {
		return wornArmor;
	}

	/**
	 * @return The stuff in the right hand.
	 */
	public/* @Nullable */IWeapon getFirstHand() {
		return firstHand;
	}

	/**
	 * @return The stuff in the left hand.
	 */
	public/* @Nullable */ItemWithRunics getSecondHand() {
		return secondHand;
	}

	public/* @Nullable */IWeapon getFirstWieldedWeapon() {
		return firstHand;
	}

	public/* @Nullable */IWeapon getSecondWieldedWeapon() {
		return secondHand instanceof IWeapon ? (IWeapon) secondHand : null;
	}

	/**
	 * @return All weapons in {@code this}. Can contain null.
	 */
	public IWeapon[] getWeapons() {
		return weapons;
	}

	public IArmor[] getArmors() {
		return armors;
	}

	public Shield[] getShields() {
		return shields;
	}

	public /* @Nullable */ EnumMap<BombKind, Integer> getBombs() {
		return bombs;
	}

	public /* @Nullable */ EnumMap<PotionKind, Integer> getPotions() {
		return potions;
	}

	public /* @Nullable */ EnumMap<RunicKind, Integer> getRunics() {
		return runics;
	}

	public /* @Nullable */ ISpell[] getSpells() {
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
		return result;
	}

	public boolean isFirstHandFree() {
		return getFirstHand() == null;
	}

	public boolean isSecondHandFree() {
		return getSecondHand() == null;
	}

	public boolean isInHand(Item i) {
		return firstHand == i || secondHand == i;
	}

	public boolean isWorn(IArmor a) {
		return wornArmor == a;
	}

	public boolean wears(IArmor armor) {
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
			return getNbBombs() < maxNbBombs;
		case RUNIC:
			return true;
		case WEAPON:
			return contains(weapons, null);
		case SPELL:
			return contains(spells, null);
		case POTION:
			return getNbPotions() < maxNbPotions;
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
					bombs = new EnumMap<BombKind, Integer>(BombKind.class);
				Integer i = bombs.get(k);
				if (i == null)
					i = 0;
				i++;
				bombs.put(k, i);
				return new InventoryAddResult.Impl(true, false, false, false);
			}
		}
		case RUNIC: {
			if (atMax(ItemKind.RUNIC))
				return new InventoryAddResult.Impl(false, false, false, false);
			else {
				final RunicKind rKind = ((IRunic) item).getRunicKind();
				if (runics == null)
					runics = new EnumMap<RunicKind, Integer>(RunicKind.class);
				Integer i = runics.get(rKind);
				if (i == null)
					i = 0;
				i++;
				runics.put(rKind, i);
				return new InventoryAddResult.Impl(true, false, false, false);
			}
		}
		case WEAPON:
			final IWeapon w = (IWeapon) item;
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
				final PotionKind pKind = ((Potion) item).getPotionKind();
				if (potions == null)
					potions = new EnumMap<PotionKind, Integer>(PotionKind.class);
				Integer i = potions.get(pKind);
				if (i == null)
					i = 0;
				i++;
				potions.put(pKind, i);
				return new InventoryAddResult.Impl(true, false, false, false);
			}
		}
		case SPELL: {
			final ISpell s = (ISpell) item;
			final boolean added = add(spells, s);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case ARMOR:
			final IArmor a = (IArmor) item;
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
				wornArmor = (IArmor) novel;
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
				firstHand = (IWeapon) novel;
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
				wornArmor = (IArmor) i;
				return new InventoryEquipResult(true, false, false);
			}

			Global.errLog(Tags.GAME, "Cannot equip an armor while wearing one");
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

			if (firstHand == null && secondHand instanceof IWeapon) {
				/* Switch weapon from left hand to right hand if possible */
				firstHand = (IWeapon) secondHand;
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
				firstHand = (IWeapon) i;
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
					firstHand = (IWeapon) secondHand;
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
	 */
	public void removeOne(PotionKind k) {
		Integer i = potions == null ? null : potions.get(k);
		if (i == null || i <= 0) {
			System.out.println("Unexpected state in Inventory::removeOne(PotionKind)");
			if (i <= 0)
				/* Cleanup */
				potions.remove(k);
			return;
		}

		if (i == 1)
			potions.remove(k);
		else
			potions.put(k, i - 1);
	}

	/**
	 * Removes an occurrence of {@code k} from {@code this}, that must contain
	 * it.
	 * 
	 * @param k
	 */
	public void removeOne(BombKind k) {
		Integer i = bombs == null ? null : bombs.get(k);
		if (i == null || i <= 0) {
			System.out.println("Unexpected state in Inventory::removeOne(BombKind)");
			if (i <= 0)
				/* Cleanup */
				bombs.remove(k);
			return;
		}

		if (i == 1)
			bombs.remove(k);
		else
			bombs.put(k, i - 1);
	}

	/**
	 * Removes an occurrence of {@code rk} from {@code this}, that must contain
	 * it.
	 * 
	 * @param rk
	 * @return Whether it got removed.
	 */
	public boolean removeOne(RunicKind rk) {
		Integer i = runics == null ? null : runics.get(rk);
		if (i == null || i <= 0) {
			System.out.println("Unexpected state in Inventory::removeOne(RunicKind)");
			if (i <= 0)
				/* Cleanup */
				runics.remove(rk);
			return false;
		}

		if (i == 1)
			runics.remove(rk);
		else
			runics.put(rk, i - 1);
		return true;
	}

	/**
	 * Removes {@code item} from {@code this}.
	 * 
	 * @param item
	 */
	public void removeNonPotionNonBombNonRunic(Item item) {
		Object[] target = null;
		switch (item.getItemKind()) {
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
				firstHand = (IWeapon) secondHand;
				secondHand = null;
			}
		} else if (secondHand == item) {
			/* Unwield */
			secondHand = null;
		}
		if (wornArmor == item)
			wornArmor = null;
	}

	public void addPositiveRunic(RunicKind rk, int level) {
		if (level < 0) {
			Global.log(Tags.INVENTORY, "Unexpected state in Inventory::addPositiveRunic", true);
			return;
		} else if (level == 0)
			/* Nothing to do */
			return;
		else {
			if (runics == null)
				runics = new EnumMap<RunicKind, Integer>(RunicKind.class);
			final Integer inThere = runics.get(rk);
			runics.put(rk, (inThere == null ? 0 : inThere) + level);
		}
	}

	public boolean atMax(ItemKind ik) {
		switch (ik) {
		case BOMB:
			return maxNbBombs <= getNbBombs();
		case ARMOR:
			return !contains(armors, null);
		case POTION:
			return maxNbPotions <= getNbPotions();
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
			for (ISpell spell : spells) {
				if (spell != null)
					change |= spell.tickTurn();
			}
		}
		return change;
	}

	public <T> List<InventoryItemDisplay<IColor>> present(HColorCenter<T> cc, IMessages msg) {
		final List<InventoryItemDisplay<IColor>> result = new ArrayList<InventoryItemDisplay<IColor>>(16);

		/* Put worn items first */

		final IColor wielded = new IColor.Impl(30, 30, 30);
		final IColor cursed = IColor.Impl.RED;

		if (firstHand != null)
			result.add(present(cc, msg, firstHand, msg.hand(true), wielded, cursed, 1));
		if (secondHand != null)
			result.add(present(cc, msg, secondHand, msg.hand(false), wielded, cursed, 1));
		if (wornArmor != null)
			result.add(present(cc, msg, wornArmor, msg.worn(), wielded, cursed, 1));

		for (Item w : weapons) {
			if (w != null && w != firstHand && w != secondHand)
				result.add(toDisplay(cc, msg, w, 1));
		}

		for (Item a : armors) {
			if (a != null && a != wornArmor)
				result.add(toDisplay(cc, msg, a, 1));
		}

		for (Item a : shields) {
			if (a != null && a != secondHand)
				result.add(toDisplay(cc, msg, a, 1));
		}

		if (spells != null) {
			for (ISpell s : spells) {
				if (s != null)
					result.add(toDisplay(cc, msg, s, 1));
			}
		}

		if (runics != null) {
			/* Done in this manner for stability of presentation */
			for (RunicKind k : RunicKind.values()) {
				final Integer q = runics == null ? 0 : runics.get(k);
				if (q != null && 0 < q) {
					final Item i = q == 1 ? IRunic.Util.getReadOnlyLevel1(k) : new IRunic.Impl(q, k);
					result.add(toDisplay(cc, msg, i, q));
				}
			}
		}

		/* Bombs before potions, like in the throw panel */

		if (bombs != null) {
			/* Done in this manner for stability of presentation */
			for (BombKind k : BombKind.values()) {
				final int c = count(k);
				if (0 < c)
					result.add(toDisplay(cc, msg, Bombs.getReadOnly(k), c));
			}
		}

		if (potions != null) {
			/* Done in this manner for stability of presentation */
			for (PotionKind k : PotionKind.values()) {
				final int c = count(k);
				if (0 < c)
					result.add(toDisplay(cc, msg, Potions.getReadOnly(k), c));
			}
		}

		if (result.isEmpty()) {
			/* Put a place holder */
			result.add(new InventoryItemDisplay<IColor>(null, new IColoredString.Impl<IColor>(
					msg.emptyInventory(), cc.toIColor(cc.getInGameMenusDefaultTextColor()))));
		}

		return result;
	}

	private InventoryItemDisplay<IColor> present(HColorCenter<?> hcc, IMessages msgs, ItemWithRunics iwr,
			String extra, IColor wielded, IColor cursed, int count) {
		InventoryItemDisplay<IColor> d = toDisplay(hcc, msgs, iwr, count);
		d = d.append(new IColoredString.Impl<IColor>(" (" + extra + ")", wielded));
		if (iwr.isCursed())
			d = d.append(IColoredString.Impl.create(" (" + msgs.cursed() + ")", cursed));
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
		if (runics != null) {
			for (RunicKind rKind : runics.keySet()) {
				final int quantity = runics.get(rKind);
				if (quantity <= 0)
					/* Should not happen */
					continue;
				result.add(new IRunic.Impl(1, rKind));
			}
		}
		if (!onlyEligibleToRunics && bombs != null) {
			for (BombKind k : bombs.keySet()) {
				final int count = bombs.get(k);
				if (count <= 0)
					continue;
				final Bomb i = Bombs.getReadOnly(k);
				for (int j = 0; j < count; j++)
					result.add(i);
			}
		}
		if (!onlyEligibleToRunics && potions != null) {
			for (PotionKind k : potions.keySet()) {
				final int count = potions.get(k);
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
			return contains(armors, (IArmor) i);
		case BOMB:
			final Bomb b = (Bomb) i;
			return hasAtLeastOne(b.getBombKind());
		case POTION: {
			return hasAtLeastOne(((Potion) i).getPotionKind());
		}
		case RUNIC: {
			Global.log(Tags.GAME, "Inventory::containsNonRunic should not be called on a runic", true);
			return false;
		}
		case SHIELD:
			return contains(shields, (Shield) i);
		case SPELL:
			return contains(spells, (ISpell) i);
		case WEAPON:
			return contains(weapons, (IWeapon) i);
		}
		throw Utils.newUnmatchedISE(i.getItemKind());
	}

	public boolean containsRunic(RunicKind rk, int level) {
		if (runics == null)
			return false;
		final Integer avail = runics.get(rk);
		return avail != null && level <= avail;
	}

	public boolean hasAtLeastOne(PotionKind k) {
		return 1 <= count(k);
	}

	public boolean hasAtLeastOne(BombKind k) {
		return 1 <= count(k);
	}

	public int count(PotionKind k) {
		return potions == null || !potions.containsKey(k) ? 0 : potions.get(k);
	}

	protected int count(BombKind k) {
		return bombs == null || !bombs.containsKey(k) ? 0 : bombs.get(k);
	}

	protected int getNbBombs() {
		return count(bombs);
	}

	protected int getNbPotions() {
		return count(potions);
	}

	protected int getNbRunics() {
		return count(runics);
	}

	protected InventoryItemDisplay<IColor> toDisplay(HColorCenter<?> cc, IMessages msg, Item i, int count) {
		return new InventoryItemDisplay<IColor>(i, i.presentInInventory(cc, msg, count));
	}

	/**
	 * @return {@code true} if {@code t} got added to {@code ts}.
	 */
	protected <T> boolean add(/* @Nullable */ T[] ts, T t) {
		if (ts == null)
			return false;
		for (int i = 0; i < ts.length; i++) {
			if (ts[i] == null) {
				ts[i] = t;
				return true;
			}
		}
		return false;
	}

	private void substAll(/* @Nullable */ Object[] os, Item inThere, Item novel) {
		if (os == null)
			return;
		for (int i = 0; i < os.length; i++) {
			if (os[i] == inThere)
				os[i] = novel;
		}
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

	private static int count(EnumMap<?, Integer> map) {
		int result = 0;
		if (map != null) {
			for (Integer v : map.values()) {
				if (v != null)
					result += v;
			}
		}
		return result;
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

}
