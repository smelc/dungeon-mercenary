package com.hgames.shared.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.Strings;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 * 
 * @see Inventories
 */
public class Inventory implements Serializable {

	/** The weapons. The wielded ones are in there. */
	protected IWeapon[] weapons;

	/** The armors. The worn one is in there. */
	protected IArmor[] armors;

	protected final int maxNbPotions;

	/** This map should not contain value 0 */
	protected @Nullable EnumMap<PotionKind, Integer> potions;

	/** If non-{@code null}, it belongs to {@link #weapons}. */
	protected @Nullable IWeapon firstHand;

	/**
	 * If non-{@code null}, and if a weapon, it belongs to {@link #weapons}. If
	 * this a weapon, it is only non-{@code null} if {@link #firstHand} is.
	 */
	protected @Nullable Item secondHand;

	protected @Nullable IArmor wornArmor;

	private static final long serialVersionUID = 8481599471328715125L;

	/**
	 * @param nbWeapons
	 *            The maximum number of weapons that this inventory accepts.
	 *            This number includes the weapons being wielded.
	 * @param nbArmors
	 *            The maximum number of armors that this inventory accepts. This
	 *            number includes the armor being worn.
	 */
	public Inventory(int nbWeapons, int nbArmors, int nbPotions) {
		this(null, nbWeapons, nbArmors, nbPotions);
	}

	/**
	 * @param wielded
	 *            The wielded weapon.
	 * @param nbWeapons
	 *            The maximum number of weapons that this inventory accepts. If
	 *            {@code wielded} is non-{@code null}, this must be >= 1.
	 * @param nbArmors
	 *            The maximum number of armors that this inventory accepts. This
	 *            number includes the armor being worn.
	 * @param nbPotions
	 *            The maximum number of potions that this inventory accepts.
	 *            This
	 */
	public Inventory(@Nullable IWeapon wielded, int nbWeapons, int nbArmors, int nbPotions) {
		if (nbWeapons < 1 && wielded != null)
			throw new IllegalStateException("Cannot build a 0-space inventory with a wielded weapon");
		this.firstHand = wielded;
		this.weapons = new IWeapon[nbWeapons];
		this.armors = new IArmor[nbArmors];
		this.maxNbPotions = nbPotions;
	}

	public @Nullable IArmor getWornArmor() {
		return wornArmor;
	}

	/**
	 * @return The stuff in the right hand.
	 */
	public @Nullable Item getFirstHand() {
		return firstHand;
	}

	/**
	 * @return The stuff in the left hand.
	 */
	public @Nullable Item getSecondHand() {
		return secondHand;
	}

	public @Nullable IWeapon getFirstWieldedWeapon() {
		return firstHand;
	}

	public @Nullable IWeapon getSecondWieldedWeapon() {
		return secondHand instanceof IWeapon ? (IWeapon) secondHand : null;
	}

	public boolean isFirstHandFree() {
		return firstHand == null;
	}

	public boolean isSecondHandFree() {
		return secondHand == null;
	}

	public boolean isWielded(Item i) {
		return firstHand == i || secondHand == i;
	}

	/**
	 * @return A freshly brewed list.
	 */
	public List<Item> getEligibleToRunicsItems() {
		final List<Item> result = Utils.newArrayListWithCapacity(4);

		for (Item item : getAll()) {
			if (item.eligibleToReceiveRunics())
				result.add(item);
		}

		return result;
	}

	public boolean acceptAdditional(Item.Kind itemKind) {
		switch (itemKind) {
		case RUNIC:
			return false;
		case WEAPON:
			return containsNull(weapons);
		case POTION:
			return getNbPotions() < maxNbPotions;
		case ARMOR:
			return containsNull(armors);
		}
		throw Utils.newUnmatchedISE(itemKind);
	}

	public void add(Item item) {
		switch (item.getItemKind()) {
		case RUNIC:
			throw new IllegalStateException("Runics should not be added to the inventory");
		case WEAPON:
			final IWeapon w = (IWeapon) item;
			if (add(weapons, w)) {
				if (firstHand == null)
					/* Automatically equip it */
					firstHand = w;
				else if (secondHand == null)
					secondHand = w;
				return;
			} else
				throw new IllegalStateException("This inventory cannot receive an additional weapon");
		case POTION:
			final PotionKind pKind = ((Potion) item).getPotionKind();
			if (potions == null)
				potions = new EnumMap<PotionKind, Integer>(PotionKind.class);
			Integer i = potions.get(pKind);
			if (i == null)
				i = 0;
			i++;
			potions.put(pKind, i);
			return;
		case ARMOR:
			if (add(armors, (IArmor) item))
				return;
			else
				throw new IllegalStateException("This inventory cannot receive an additional armor");
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	/**
	 * Substitutes an item by another. They must be of the same kind.
	 * 
	 * @param inThere
	 * @param novel
	 */
	public void replace(Item inThere, Item novel) {
		substAll(weapons, inThere, novel);
		substAll(armors, inThere, novel);
		if (firstHand == inThere)
			firstHand = (IWeapon) novel;
		if (secondHand == inThere)
			secondHand = novel;
		if (wornArmor == inThere)
			wornArmor = (IArmor) novel;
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
	public boolean equip(Item i) {
		switch (i.getItemKind()) {
		case ARMOR: {
			boolean possible = false;
			for (IArmor a : armors) {
				if (a == i) {
					possible = true;
					break;
				}
			}

			if (!possible) {
				Global.log(Tags.GAME, "Cannot equip an armor you don't have!");
				return false;
			}

			if (wornArmor == null) {
				wornArmor = (IArmor) i;
				return true;
			}

			Global.log(Tags.GAME, "Cannot equip an armor while wearing one");
			return false;
		}
		case POTION:
			Global.log(Tags.GAME, "Cannot equip a potion");
			return false;
		case RUNIC:
			Global.log(Tags.GAME, "Cannot equip a runic");
			return false;
		case WEAPON:
			boolean possible = false;
			for (IWeapon w : weapons) {
				if (w == i) {
					possible = true;
					break;
				}
			}

			if (!possible) {
				Global.log(Tags.GAME, "Cannot equip a weapon you don't have!");
				return false;
			}

			if (firstHand == null) {
				firstHand = (IWeapon) i;
				return true;
			}
			if (secondHand == null) {
				secondHand = i;
				return true;
			}
			Global.log(Tags.GAME, "Cannot equip a weapon with the hands full");
			return false;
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
			}
			return false;
		case POTION:
			Global.log(Tags.GAME, "Cannot unequip a potion");
			return false;
		case RUNIC:
			Global.log(Tags.GAME, "Cannot unequip a runic");
			return false;
		case WEAPON:
			if (firstHand == equiped) {
				firstHand = null;
				if (secondHand != null && secondHand.getItemKind() == Item.Kind.WEAPON) {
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
		}
		throw Utils.newUnmatchedISE(equiped.getItemKind());
	}

	/**
	 * Removes an occurrence of {@code pk} from {@code this}, that must contain
	 * it.
	 * 
	 * @param pk
	 */
	public void removeOne(PotionKind pk) {
		Integer i = potions.get(pk);
		if (i == null || i <= 0) {
			System.out.println("Unexpected state in Inventory::removeOne(PotionKind)");
			if (i <= 0)
				/* Cleanup */
				potions.remove(pk);
			return;
		}

		if (i == 1)
			potions.remove(pk);
		else
			potions.put(pk, i - 1);
	}

	/**
	 * Removes {@code item} from {@code this}.
	 * 
	 * @param item
	 */
	public void removeNonPotion(Item item) {
		Object[] target = null;
		switch (item.getItemKind()) {
		case RUNIC:
			throw new IllegalStateException("Runics should not make it to the inventory");
		case ARMOR:
			target = armors;
			break;
		case WEAPON:
			target = weapons;
			break;
		case POTION:
			throw new IllegalStateException(
					"Inventory::removeNonPotion(Item) should not be called on a potion");
		}

		if (target == null) {
			System.out.println("Bug in Inventory::removeNonPotion(Item)");
			return;
		}

		for (int i = 0; i < target.length; i++) {
			if (target[i] == item) {
				target[i] = null;
				break;
			}
		}

		if (firstHand == item) {
			/* unwield */
			firstHand = null;
			if (secondHand != null && secondHand.getItemKind() == Item.Kind.WEAPON) {
				/* Switch left-hand weapon to right hand */
				firstHand = (IWeapon) secondHand;
				secondHand = null;
			}
		} else if (secondHand == item) {
			/* Unwield */
			secondHand = null;
		}
	}

	public <T> List<InventoryItemDisplay<IColor>> present(HColorCenter<T> cc, IMessages msg) {
		final List<InventoryItemDisplay<IColor>> result = new ArrayList<InventoryItemDisplay<IColor>>(size());

		/* Put worn items first */

		final IColor wielded = new IColor.Impl(30, 30, 30);

		if (firstHand != null) {
			InventoryItemDisplay<IColor> d = toDisplay(cc, msg, false, firstHand);
			d = d.append(new IColoredString.Impl<IColor>(" (right hand)", wielded));
			result.add(d);
		}
		if (secondHand != null) {
			InventoryItemDisplay<IColor> d = toDisplay(cc, msg, false, secondHand);
			d = d.append(new IColoredString.Impl<IColor>(" (left hand)", wielded));
			result.add(d);
		}
		if (wornArmor != null)
			result.add(toDisplay(cc, msg, false, wornArmor));

		for (Item w : weapons) {
			if (w != null && w != firstHand && w != secondHand)
				result.add(toDisplay(cc, msg, false, w));
		}

		for (Item a : armors) {
			if (a != null && a != wornArmor)
				result.add(toDisplay(cc, msg, false, a));
		}

		if (potions != null) {
			for (Map.Entry<PotionKind, Integer> entry : potions.entrySet()) {
				final Integer q = entry.getValue();
				if (q == 0)
					/* Should not happen */
					continue;
				result.add(toDisplay(cc, msg, false, Potions.newPotion(entry.getKey(), q)));
			}
		}

		if (result.isEmpty()) {
			/* Put a place holder */
			result.add(new InventoryItemDisplay<IColor>(null, new IColoredString.Impl<IColor>(
					msg.emptyInventory(), cc.toIColor(cc.getDefaultTextColor()))));
		}

		return result;
	}

	public List<Item> getAll() {
		final List<Item> result = new ArrayList<>();
		if (firstHand != null)
			result.add(firstHand);
		if (secondHand != null)
			result.add(secondHand);
		for (int i = 0; i < weapons.length; i++) {
			if (weapons[i] != null && weapons[i] != firstHand && weapons[i] != secondHand)
				result.add(weapons[i]);
		}
		for (int i = 0; i < armors.length; i++) {
			if (armors[i] != null && armors[i] != wornArmor)
				result.add(armors[i]);
		}
		if (potions != null) {
			for (PotionKind pKind : potions.keySet()) {
				final int quantity = potions.get(pKind);
				if (quantity == 0)
					/* Should not happen */
					continue;
				result.add(Potions.newPotion(pKind, quantity));
			}
		}
		return result;
	}

	/**
	 * @return The number of items in {@code this}.
	 */
	public int size() {
		int result = 0;
		for (Item i : weapons) {
			if (i != null)
				result++;
		}
		for (Item i : armors) {
			if (i != null)
				result++;
		}
		return result;
	}

	protected int getNbPotions() {
		int result = 0;
		if (potions != null) {
			for (Integer v : potions.values())
				result += v;
		}
		return result;
	}

	protected InventoryItemDisplay<IColor> toDisplay(HColorCenter<?> cc, IMessages msg, boolean expandRunics,
			Item i) {
		return new InventoryItemDisplay<IColor>(i, i.presentInInventory(cc, msg, expandRunics));
	}

	protected <T> boolean add(T[] ts, T t) {
		for (int i = 0; i < ts.length; i++) {
			if (ts[i] == null) {
				ts[i] = t;
				return true;
			}
		}
		return false;
	}

	protected boolean containsNull(Object[] objs) {
		for (int i = 0; i < objs.length; i++) {
			if (objs[i] == null)
				return true;
		}
		return false;
	}

	private void substAll(Object[] os, Item inThere, Item novel) {
		for (int i = 0; i < os.length; i++) {
			if (os[i] == inThere)
				os[i] = novel;
		}
	}

	@Override
	public String toString() {
		final StringBuilder buf = new StringBuilder();
		final List<Item> all = getAll();
		final int bound = all.size();
		for (int i = 0; i < bound; i++) {
			buf.append(all.get(i).toString());
			if (i < bound - 1)
				buf.append(Strings.EOL);
		}
		return buf.toString();
	}

}
