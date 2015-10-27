package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Strings;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 * 
 * @see Inventories
 */
public class Inventory {

	/** The weapons. The wielded ones are in there. */
	protected IWeapon[] weapons;

	/** The armors. The worn one is in there. */
	protected IArmor[] armors;

	/** If non-{@code null}, it belongs to {@link #weapons}. */
	protected @Nullable IWeapon firstHand;

	/**
	 * If non-{@code null}, and if a weapon, it belongs to {@link #weapons}. If
	 * this a weapon, it is only non-{@code null} if {@link #firstHand} is.
	 */
	protected @Nullable Item secondHand;

	protected @Nullable IArmor wornArmor;

	/**
	 * @param nbWeapons
	 *            The maximum number of weapons that this inventory accepts.
	 *            This number includes the weapons being wielded.
	 * @param nbArmors
	 *            The maximum number of armors that this inventory accepts. This
	 *            number includes the armor being worn.
	 */
	public Inventory(int nbWeapons, int nbArmors) {
		this(null, nbWeapons, nbArmors);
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
	 */
	public Inventory(@Nullable IWeapon wielded, int nbWeapons, int nbArmors) {
		if (nbWeapons < 1 && wielded != null)
			throw new IllegalStateException("Cannot build a 0-space inventory with a wielded weapon");
		this.firstHand = wielded;
		this.weapons = new IWeapon[nbWeapons];
		this.armors = new IArmor[nbArmors];
	}

	public @Nullable IArmor getWornArmor() {
		return wornArmor;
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
		return firstHand == i;
	}

	public boolean acceptAdditional(Item.Kind itemKind) {
		switch (itemKind) {
		case WEAPON:
			return containsNull(weapons);
		case ARMOR:
			return containsNull(armors);
		}
		throw Utils.newUnmatchedISE(itemKind);
	}

	public void add(Item item) {
		switch (item.getItemKind()) {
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
		case ARMOR:
			if (add(armors, (IArmor) item))
				return;
			else
				throw new IllegalStateException("This inventory cannot receive an additional armor");
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	public <T> List<InventoryItemDisplay<IColor>> present(HColorCenter<T> cc, IMessages msg) {
		final List<InventoryItemDisplay<IColor>> result = new ArrayList<InventoryItemDisplay<IColor>>(size());

		/* Put worn items first */

		final IColor wielded = new IColor.Impl(30, 30, 30);

		if (firstHand != null) {
			InventoryItemDisplay<IColor> d = toDisplay(msg, false, firstHand);
			d = d.append(new IColoredString.Impl<IColor>(" (in right hand)", wielded));
			result.add(d);
		}
		if (secondHand != null) {
			InventoryItemDisplay<IColor> d = toDisplay(msg, false, secondHand);
			d = d.append(new IColoredString.Impl<IColor>(" (in left hand)", wielded));
			result.add(d);
		}
		if (wornArmor != null)
			result.add(toDisplay(msg, false, wornArmor));

		for (Item w : weapons) {
			if (w != null && w != firstHand && w != secondHand)
				result.add(toDisplay(msg, false, w));
		}

		for (Item a : armors) {
			if (a != null && a != wornArmor)
				result.add(toDisplay(msg, false, a));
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
		addAll(result, weapons);
		addAll(result, armors);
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

	protected InventoryItemDisplay<IColor> toDisplay(IMessages msg, boolean expandRunics, Item i) {
		return new InventoryItemDisplay<IColor>(i, i.present(msg, expandRunics));
	}

	protected void addAll(Collection<Item> acc, Item[] items) {
		for (Item i : items) {
			if (i != null)
				acc.add(i);
		}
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
