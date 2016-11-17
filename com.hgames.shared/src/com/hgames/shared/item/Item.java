package com.hgames.shared.item;

import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import com.hgames.shared.InRightPartElement;
import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * The interface of items.
 * 
 * @author smelC
 */
public interface Item extends IFGColorProvider, ItemOrTrap, InRightPartElement {

	/**
	 * @return The character representing this item.
	 */
	public char toDraw();

	/**
	 * @return {@link #toDraw()} with its color.
	 */
	public <T> IColoredString<T> prettyDraw(HColorCenter<T> hcc);

	/**
	 * @return Whether this item can receive runics. If yes, it MUST be an
	 *         instance of {@link ItemWithRunics}.
	 */
	public boolean eligibleToReceiveRunics();

	/**
	 * @param msg
	 * @return The text to display to the user for this item in the inventory.
	 */
	public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg);

	/**
	 * @return The kind of {@code this}. Allows to safely cast {@code this}.
	 */
	public ItemKind getItemKind();

	public boolean isMetallic();

	public boolean shouldAutoPick();

	public/* @Nullable */IRunics getRunics();

	/**
	 * The various kind of items.
	 * 
	 * @author smelC
	 */
	public static enum ItemKind {
		ARMOR, BOMB, POTION, RUNIC, SHIELD, WEAPON;
	}

	/**
	 * An enum that helps classifying items.
	 * 
	 * @author smelC
	 */
	public static enum ItemCategory {
		/** Bad items */
		LIGHT,
		/** Moderately good items */
		MIDDLE,
		/** Awesome items */
		HEAVY
	}

	/**
	 * Actions for shields and weapons.
	 * 
	 * @author smelC
	 */
	public static enum WeaponOrShieldActionKind {
		WIELD, UNEQUIP, DROP;
	}

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements Item {

		private static final long serialVersionUID = 236909863554283759L;

		@Override
		public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
			return IFGColorProvider.FGColorProviderKind.ITEM;
		}

		@Override
		public final AITKind getAITKind() {
			return AITKind.ITEM;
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
		public final Object toFGColorProvider() {
			return this;
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.ITEM;
		}

		@Override
		public <T> IColoredString<T> prettyDraw(HColorCenter<T> hcc) {
			final T c = hcc.getFGColor(this);
			final IColoredString<T> result = new IColoredString.Impl<T>();
			result.append(toDraw(), c);
			return result;
		}

		public int getVanillaLevel() {
			if (eligibleToReceiveRunics()) {
				final IRunics runics = getRunics();
				if (runics == null)
					return 0;
				else {
					final IRunic vr = runics.getVanillaRunic();
					return vr == null ? 0 : vr.getLevel();
				}
			} else
				return 0;
		}

		public List<IRunic> getOrderedRunics(boolean includeVanilla) {
			if (eligibleToReceiveRunics()) {
				final IRunics runics = getRunics();
				if (runics == null)
					return Collections.emptyList();
				else
					return runics.getOrderedRunics(includeVanilla);
			} else
				return Collections.emptyList();
		}

		protected static void presentNonVanillaRunics(IMessages msgs, IColoredString<IColor> buf,
				IRunics runics) {
			if (runics == null)
				return;
			final Iterator<IRunic> it = runics.getNonVanillaRunics().iterator();
			boolean first = true;
			while (it.hasNext()) {
				if (first) {
					buf.append(" (", null);
					first = false;
				} else
					buf.append(" ", null);
				final IRunic r = it.next();
				final int level = r.getLevel();

				final IColor runicColor = r.getRunicKind().getColor();

				if (level < 0)
					buf.append('-', runicColor);
				else if (0 < level)
					buf.append('+', runicColor);

				if (level != 0)
					buf.appendInt(Math.abs(level), runicColor);
				if (!it.hasNext())
					buf.append(")", null);
			}
		}
	}

	/**
	 * @author smelC
	 */
	public static abstract class SkeletonWithRunics extends Skeleton implements ItemWithRunics {

		protected final /* @Nullable */ IRunics runics;
		protected final boolean isCursed;

		private static final long serialVersionUID = 3186191358438892433L;

		protected SkeletonWithRunics(IRunics runics, boolean isCursed) {
			this.runics = runics;
			this.isCursed = isCursed;
		}

		@Override
		public final IRunics getRunics() {
			return runics;
		}

		@Override
		public final ItemKind getItemKind() {
			return getIWRKind().toItemKind();
		}

		@Override
		public final boolean isCursed() {
			return isCursed;
		}

		@Override
		public final boolean eligibleToReceiveRunics() {
			return true;
		}

		@Override
		public final int nbRunics() {
			return runics == null ? 0 : Utils.size(runics.getNonVanillaRunics());
		}

		@Override
		public final ItemWithRunics addRunics(IRunics r) {
			if (runics == null)
				return setRunics(r);
			else
				return setRunics(runics.addRunics(r));
		}

		@Override
		public final ItemWithRunics addToRunicKindLevel(RunicKind rk, int variation) {
			if (runics == null) {
				/* Create it */
				final IRunic novel = new IRunic.Impl(variation, rk);
				return setRunics(new IRunics.Impl(novel));
			} else {
				final IRunic runic = runics.getRunic(rk);
				if (runic == null) {
					return setRunics(runics.addToKind(rk, variation));
				} else
					return setRunics(runics.replaceRunicByKind(runic.enchant(variation)));
			}
		}

		@Override
		public int getLevel(RunicKind rk) {
			if (runics == null)
				return 0;
			final IRunic r = runics.getRunic(rk);
			return r == null ? 0 : r.getLevel();
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + (isCursed ? 1231 : 1237);
			result = prime * result + (getItemKind().hashCode());
			result = prime * result + ((runics == null) ? 0 : runics.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			SkeletonWithRunics other = (SkeletonWithRunics) obj;
			if (getItemKind() != other.getItemKind())
				return false;
			if (isCursed != other.isCursed)
				return false;
			if (runics == null) {
				if (other.runics != null)
					return false;
			} else if (!runics.equals(other.runics))
				return false;
			return true;
		}

	}

	/**
	 * @author smelC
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
			case SHIELD:
				return ((Shield) i).nbRunics();
			case BOMB:
			case POTION:
				return 0;
			case RUNIC:
				return ((IRunic) i).getLevel();
			case ARMOR:
				return ((IArmor) i).nbRunics();
			}
			throw Utils.newUnmatchedISE(i.getItemKind());
		}

		/**
		 * @param i
		 * @param rk
		 * @return The level of runic {@code rk} in {@code i}.
		 */
		public static int getLevel(/* @Nullable */Item i, RunicKind rk) {
			if (i == null)
				return 0;
			if (i.eligibleToReceiveRunics())
				return ((ItemWithRunics) i).getLevel(rk);
			else
				return 0;
		}

		public static Comparator<Item> getComparator(final Inventory inventory) {
			return new Comparator<Item>() {
				@Override
				public int compare(Item o1, Item o2) {
					if (inventory.isInHand(o1)) {
						if (!inventory.isInHand(o2))
							return -1;
					} else if (inventory.isInHand(o2))
						return 1;

					/* Ordering: WEAPON, ARMOR, SHIELD, RUNIC, POTION, BOMB */

					final ItemKind lk = o1.getItemKind();
					final ItemKind rk = o2.getItemKind();
					switch (lk) {
					case WEAPON:
						return -1;
					case ARMOR:
						switch (rk) {
						case WEAPON:
							return 1;
						case ARMOR:
							return 0;
						case SHIELD:
						case RUNIC:
						case POTION:
						case BOMB:
							return -1;
						}
						throw Utils.newUnmatchedISE(rk);
					case SHIELD:
						switch (rk) {
						case WEAPON:
						case ARMOR:
							return -1;
						case SHIELD:
							return 0;
						case RUNIC:
						case POTION:
						case BOMB:
							return 1;
						}
						throw Utils.newUnmatchedISE(rk);
					case RUNIC:
						switch (rk) {
						case WEAPON:
						case ARMOR:
						case SHIELD:
							return -1;
						case RUNIC:
							return 0;
						case POTION:
						case BOMB:
							return 1;
						}
						throw Utils.newUnmatchedISE(rk);
					case POTION:
						switch (rk) {
						case WEAPON:
						case ARMOR:
						case SHIELD:
						case RUNIC:
							return -1;
						case POTION:
							return 0;
						case BOMB:
							return 1;
						}
						throw Utils.newUnmatchedISE(rk);
					case BOMB:
						switch (rk) {
						case WEAPON:
						case ARMOR:
						case SHIELD:
						case RUNIC:
						case POTION:
							return -1;
						case BOMB:
							return 0;
						}
						throw Utils.newUnmatchedISE(rk);
					}
					throw Utils.newUnmatchedISE(lk);
				}
			};
		}

	}
}
