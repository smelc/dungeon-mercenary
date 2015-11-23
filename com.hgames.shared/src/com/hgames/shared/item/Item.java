package com.hgames.shared.item;

import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * The interface of items.
 * 
 * @author Clément Hurlin
 */
public interface Item extends IColorProvider, ItemOrTrap {

	/**
	 * @return The character representing this item.
	 */
	public char toDraw();

	public boolean eligibleToReceiveRunics();

	/**
	 * @return A variant of {@code this} where {@code runics} has been added. It
	 *         is of the same item kind as {@code this}.
	 * @throws IllegalStateException
	 *             If this item cannot receive runics (i.e. if
	 *             {@link #eligibleToReceiveRunics()} doesn't hold.
	 */
	public Item addRunics(IRunics runics);

	/**
	 * @param msg
	 * @param expandRunics
	 * @return The text to display to the user for this item in the inventory.
	 */
	public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg,
			boolean expandRunics);

	/**
	 * @return The kind of {@code this}. Allows to safely cast {@code this}.
	 */
	public Kind getItemKind();

	/**
	 * The various kind of items.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		ARMOR, POTION, RUNIC, WEAPON;
	}

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements Item {

		private static final long serialVersionUID = 236909863554283759L;

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.ITEM;
		}

		@Override
		public final boolean isItem() {
			return true;
		}

		@Override
		public final boolean isTrap() {
			return false;
		}

		@Override
		public final Object toIColorProvider() {
			return this;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Util {

		/**
		 * @param i
		 * @return The number of runics within {@code i} or {@code 0} if none or
		 *         if it makes no sense for {@code i}.
		 */
		public static int nbNonVanillaRunics(Item i) {
			switch (i.getItemKind()) {
			case WEAPON:
				return ((IWeapon) i).nbRunics();
			case POTION:
				return 0;
			case RUNIC:
				return ((IRunic) i).getLevel();
			case ARMOR:
				return ((IArmor) i).nbRunics();
			}
			throw Utils.newUnmatchedISE(i.getItemKind());
		}

	}
}
