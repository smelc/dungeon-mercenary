package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.IColoredString;
import squidpony.squidmath.Coord;

import com.hgames.shared.Strings;
import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorCenter;
import com.hgames.shared.messages.IMessages;

/**
 * @author Clément Hurlin
 * 
 * @see Inventories
 */
public interface Inventory {

	/**
	 * @return The weapon wielded in this inventory.
	 */
	public @Nullable IWeapon getWielded();

	public boolean isWielded(Item i);

	/**
	 * @param itemKind
	 * @return Whether this inventory can receive an additional {@code itemKind}
	 *         .
	 */
	public boolean acceptAdditional(Item.Kind itemKind);

	/**
	 * Use {@link #acceptAdditional(com.hgames.shared.item.Item.Kind)} to check
	 * that this method can be called.
	 * 
	 * @param item
	 *            The item to add.
	 */
	public void add(Item item);

	/**
	 * @param msg
	 * @param size
	 *            The size of the panel on which to display {@code this}.
	 * @return {@code this} presented for a display of {@code size}. Each inner
	 *         list denotes a column.
	 */
	public <T extends IColor> List<List<InventoryItemDisplay<T>>> present(IColorCenter<T> icc, IMessages msg,
			Coord size);

	/**
	 * @return All items, in an order suitable to be displayed in the inventory.
	 */
	public List<Item> getAll();

	/**
	 * A convenience super class.
	 * 
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements Inventory {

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

	/**
	 * The classic implementation of {@link Inventory}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl extends Skeleton {

		/** The weapons. The wielded one, if any is {@code #weapons[0]}. */
		protected IWeapon[] weapons;

		/** If non-{@code null}, it belongs to {@link #weapons}. */
		protected @Nullable IWeapon wielded;

		/**
		 * @param nbWeapons
		 *            The maximum number of weapons that this inventory accepts.
		 */
		public Impl(int nbWeapons) {
			this(null, nbWeapons);
		}

		/**
		 * @param wielded
		 *            The wielded weapon.
		 * @param nbWeapons
		 *            The maximum number of weapons that this inventory accepts.
		 */
		public Impl(@Nullable IWeapon wielded, int nbWeapons) {
			this.wielded = wielded;
			this.weapons = new IWeapon[nbWeapons];
		}

		@Override
		public @Nullable IWeapon getWielded() {
			return wielded;
		}

		@Override
		public boolean isWielded(Item i) {
			return wielded == i;
		}

		@Override
		public boolean acceptAdditional(Item.Kind itemKind) {
			switch (itemKind) {
			case WEAPON:
				for (int i = 0; i < weapons.length; i++)
					if (weapons[i] == null)
						return true;
				return false;
			}
			throw Utils.newUnmatchedISE(itemKind);
		}

		@Override
		public void add(Item item) {
			switch (item.getItemKind()) {
			case WEAPON:
				for (int i = 0; i < weapons.length; i++) {
					if (weapons[i] == null) {
						weapons[i] = (IWeapon) item;
						return;
					}
				}
				throw new IllegalStateException("This inventory cannot receive a new weapon");
			}
			throw Utils.newUnmatchedISE(item.getItemKind());
		}

		private static final int INVENTORY_DISPLAY_WIDTH = 24;

		@Override
		public <T extends IColor> List<List<InventoryItemDisplay<T>>> present(IColorCenter<T> icc,
				IMessages msg, Coord size) {
			final List<Item> all = getAll();
			final int bound = all.size();
			final List<InventoryItemDisplay<T>> sall = new ArrayList<InventoryItemDisplay<T>>(all.size());
			for (int i = 0; i < bound; i++) {
				final Item item = all.get(i);
				final IColoredString<T> ics = new IColoredString.Impl<T>();
				final T c = icc.getColor(item);
				ics.append(item.toDraw(), c);
				ics.append(" ", /* doesn't matter */c);
				final String single = item.present(msg, false);
				ics.append(single, icc.getWhite());
				if (isWielded(item))
					ics.append(" (wielded)", icc.get(50, 50, 50));
				final int len = ics.length();
				if (INVENTORY_DISPLAY_WIDTH < len) {
					ics.setLength(INVENTORY_DISPLAY_WIDTH - 1);
					ics.append('…', icc.getWhite());
				}
				sall.add(new InventoryItemDisplay<T>(item, ics));
			}
			final int height = size.y;
			final int width = size.x;
			assert sall.size() == bound;
			if (bound <= height) {
				/* A single column */
				final List<List<InventoryItemDisplay<T>>> result = new LinkedList<List<InventoryItemDisplay<T>>>();
				result.add(sall);
				return result;
			} else {
				/* Arrondi à l'inférieur, c'est ce qu'il nous faut */
				final int nbColumns = width / (INVENTORY_DISPLAY_WIDTH + 1);
				final List<List<InventoryItemDisplay<T>>> result = new ArrayList<List<InventoryItemDisplay<T>>>(
						nbColumns);
				final int itemsPerColumns = bound / nbColumns;
				final Iterator<InventoryItemDisplay<T>> it = sall.iterator();
				List<InventoryItemDisplay<T>> current = new ArrayList<InventoryItemDisplay<T>>(
						itemsPerColumns);
				while (it.hasNext()) {
					final InventoryItemDisplay<T> next = it.next();
					if (current.size() < itemsPerColumns) {
						current.add(next);
					} else {
						result.add(current);
						current = new ArrayList<InventoryItemDisplay<T>>(itemsPerColumns);
						current.add(next);
					}
				}
				/* Flush before leaving */
				result.add(current);
				return result;
			}
		}

		@Override
		public List<Item> getAll() {
			final List<Item> result = new ArrayList<>();
			if (wielded != null)
				result.add(wielded);
			for (int i = 0; i < weapons.length; i++) {
				if (weapons[i] != null)
					result.add(weapons[i]);
			}
			return result;
		}

	}
}
