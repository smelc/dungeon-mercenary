package com.hgames.shared.item;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Strings;
import com.hgames.shared.Utils;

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
