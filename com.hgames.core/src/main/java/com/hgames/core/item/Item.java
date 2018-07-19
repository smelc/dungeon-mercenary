package com.hgames.core.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.hgames.core.InRightPartElement;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.fiddle.FiddledKind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.status.Burnable;
import com.hgames.core.status.BurntKind;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * The interface of items. Beware that {@link Skeleton} isn't a supertype of all
 * implementations. There's {@link Potion} lying in a corner.
 * 
 * @author smelC
 */
public interface Item
		extends Burnable, Fiddled, IFGColorProvider, ItemOrTrap, InRightPartElement, com.hgames.rhogue.item.Item {

	/**
	 * @return The character representing this item.
	 */
	public char toDraw();

	/**
	 * If this method returns {@code false}, so should
	 * {@link #eligibleToReceiveRune(RunicKind)}.
	 * 
	 * @return Whether this item can receive runics. If yes, it MUST be an instance
	 *         of {@link ItemWithRunics}.
	 */
	public boolean eligibleToReceiveRunics();

	/**
	 * @return Whether this item can receive {@code rk}. If yes, it MUST be an
	 *         instance of {@link ItemWithRunics}.
	 */
	public boolean eligibleToReceiveRune(RunicKind rk);

	public boolean equipable();

	/**
	 * @return The kind of {@code this}. Allows to safely cast {@code this}.
	 */
	public ItemKind getItemKind();

	public boolean isCursed();

	public boolean isMetallic();

	/**
	 * If this method returns {@code true}, {@link #isMetallic()} should hold
	 */
	public boolean isMeltable();

	public boolean canBurn();

	/** If this method returns {@code true}, {@link #isMetallic()} should hold */
	public boolean canRust();

	public boolean shouldAutoPick();

	public/* @Nullable */IRunics getRunics();

	public Item deepClone();

	/**
	 * The various kind of items.
	 * 
	 * @author smelC
	 */
	public static enum ItemKind {
		/* If this enum is extended, check occurrences of (ITEMKIND-EXTEND) */
		/** The kind identifying {@link Armor} */
		ARMOR,
		/** The kind identifying {@link Bomb} */
		BOMB,
		/** The kind identifying {@link Potion} */
		POTION,
		/** Unclassified items. Identifies {@link MiscItem}. */
		MISC,
		/** The kind identifying {@link Ring} */
		RING,
		/** The kind identifying {@link Runic} */
		RUNIC,
		/** The kind identifying {@link Shield} */
		SHIELD,
		/** The kind identifying {@link Spell} */
		SPELL,
		/** The kind identifying {@link Weapon} */
		WEAPON;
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
	 * @author smelC
	 */
	public static enum WeaponOrShieldActionKind implements ItemAction, CurseAffectedAction {
		WIELD, UNEQUIP, DROP;

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case DROP:
			case UNEQUIP:
			case WIELD:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case DROP:
			case UNEQUIP:
			case WIELD:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case DROP:
				return CommonMenuAction.DROP;
			case UNEQUIP:
				return CommonMenuAction.UNEQUIP;
			case WIELD:
				return null;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenCursed() {
			switch (this) {
			case DROP:
			case UNEQUIP:
				return true;
			case WIELD:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

	/**
	 * @author smelC
	 */
	// Must be consistent with Potion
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
		public final BurntKind getBurntKind() {
			return BurntKind.ITEM;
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
		public final boolean isMeltable() {
			switch (getItemKind()) {
			case BOMB:
			case MISC:
			case POTION:
			case SPELL:
			case RUNIC:
				return false;
			case ARMOR:
			case RING:
			case SHIELD:
			case WEAPON:
				return isMetallic();
			}
			throw Utils.newUnmatchedISE(getItemKind());
		}

		@Override
		public final Object toFGColorProvider() {
			return this;
		}

		@Override
		public FiddledKind getFiddledKind() {
			return FiddledKind.ITEM;
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.ITEM;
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
	}

	/**
	 * @author smelC
	 */
	public static abstract class SkeletonRunicsLess extends Skeleton {

		private static final long serialVersionUID = -8899453706902644273L;

		@Override
		public final boolean eligibleToReceiveRunics() {
			return false;
		}

		@Override
		public final boolean eligibleToReceiveRune(RunicKind rk) {
			return false;
		}

		@Override
		public final /* @Nullable */ IRunics getRunics() {
			return null;
		}

		@Override
		public final boolean isCursed() {
			return false;
		}

	}

	/**
	 * Skeletal implementation of {@link ItemWithRunics} for items that can always
	 * receive all runics.
	 * 
	 * @author smelC
	 */
	public static abstract class SkeletonWithRunics extends Skeleton implements ItemWithRunics {

		protected final /* @Nullable */ IRunics runics;
		protected final boolean isCursed;

		private static final long serialVersionUID = 3186191358438892433L;

		protected SkeletonWithRunics(/* @Nullable */ IRunics runics, boolean isCursed) {
			this.runics = runics;
			this.isCursed = isCursed;
		}

		protected SkeletonWithRunics(/* @Nullable */ EnumMultiset<RunicKind> runics, boolean isCursed) {
			this.runics = IRunics.Impl.of(runics);
			this.isCursed = isCursed;
		}

		@Override
		public final void addPositiveRunicsTo(Collection<RunicKind> acc) {
			for (RunicKind rk : RunicKind.values()) {
				final int level = getLevel(rk);
				if (0 < level)
					acc.add(rk);
			}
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
		public final boolean eligibleToReceiveRune(RunicKind rk) {
			return true;
		}

		@Override
		public final int nbBrandedRunics() {
			return runics == null ? 0 : Utils.size(runics.getNonVanillaRunics());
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
	public static abstract class SkeletonWithBoostRunics extends Item.Skeleton implements ItemWithRunics {

		protected final int boost;
		protected final boolean isCursed;

		protected transient /* @Nullable */ List<IRunic> runics;
		protected transient IRunics runics_;

		private static final long serialVersionUID = 3037802070608207866L;

		protected SkeletonWithBoostRunics(int boost, boolean cursed) {
			this.boost = boost;
			this.isCursed = cursed;
		}

		@Override
		public void addPositiveRunicsTo(Collection<RunicKind> acc) {
			if (0 < getVanillaLevel())
				acc.add(RunicKind.VANILLA);
		}

		@Override
		public final int getLevel(RunicKind rk) {
			return rk == RunicKind.VANILLA ? boost : 0;
		}

		@Override
		public final int getVanillaLevel() {
			return boost;
		}

		@Override
		public final List<IRunic> getOrderedRunics(boolean includeVanilla) {
			if (boost == 0 || !includeVanilla)
				return Collections.emptyList();
			else {
				if (runics == null)
					runics = buildRunics();
				return runics;
			}
		}

		private List<IRunic> buildRunics() {
			final List<IRunic> result = new ArrayList<IRunic>(1);
			result.add(new IRunic.Impl(boost, RunicKind.VANILLA));
			return result;
		}

		@Override
		public final IRunics getRunics() {
			if (boost == 0)
				return null;
			if (runics_ == null) {
				if (runics == null)
					runics = buildRunics();
				runics_ = new IRunics.Impl(runics);
			}
			return runics_;
		}

		@Override
		public final boolean isCursed() {
			return isCursed;
		}

		@Override
		public final int nbBrandedRunics() {
			/* Because vanilla doesn't count */
			return 0;
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + boost;
			result = prime * result + (isCursed ? 1231 : 1237);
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
			SkeletonWithBoostRunics other = (SkeletonWithBoostRunics) obj;
			if (boost != other.boost)
				return false;
			if (isCursed != other.isCursed)
				return false;
			return true;
		}

	}

	/**
	 * @author smelC
	 */
	public static class Util {

		public static boolean fuzzyMatch(/* @Nullable */ Item i1, /* @Nullable */ Item i2) {
			if (i1 == null)
				return i2 == null;
			if (i2 == null)
				return false;
			final ItemKind ik = i1.getItemKind();
			if (ik != i2.getItemKind())
				return false;
			switch (ik) {
			case ARMOR:
			case MISC:
			case RING:
			case POTION:
			case SHIELD:
			case SPELL:
			case WEAPON:
				return i1.equals(i2);
			case BOMB: {
				final Bomb here = (Bomb) i1;
				final Bomb other_ = (Bomb) i2;
				return here.getBombKind() == other_.getBombKind();
			}
			case RUNIC: {
				final IRunic here = (IRunic) i1;
				final IRunic other_ = (IRunic) i2;
				/* Level not checked, intended */
				return here.getRunicKind() == other_.getRunicKind();
			}
			}
			throw Utils.newUnmatchedISE(ik);
		}

		public static boolean anyFuzzyMatch(List<Item> items, Item searched) {
			if (items == null)
				return false;
			final int sz = items.size();
			for (int i = 0; i < sz; i++) {
				final Item inThere = items.get(i);
				if (fuzzyMatch(inThere, searched))
					return true;
			}
			return false;
		}

		/**
		 * @param i
		 * @return The number of runics within {@code i} or {@code 0} if none or if it
		 *         makes no sense for {@code i}.
		 */
		public static int nbBrandedRunics(Item i) {
			switch (i.getItemKind()) {
			case WEAPON:
				return ((Weapon) i).nbBrandedRunics();
			case SHIELD:
				return ((Shield) i).nbBrandedRunics();
			case BOMB:
			case MISC:
			case POTION:
			case RING:
			case SPELL:
				return 0;
			case RUNIC:
				return ((IRunic) i).getLevel();
			case ARMOR:
				return ((Armor) i).nbBrandedRunics();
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

		public static ItemWithRunics addRunics(ItemWithRunics iwr, EnumMultiset<RunicKind> toAdd) {
			if (iwr == null || toAdd == null)
				return iwr;
			ItemWithRunics result = iwr;
			for (RunicKind rk : RunicKind.values()) {
				int count = toAdd.count(rk);
				if (count != 0)
					result = result.addToRunicKindLevel(rk, count);
			}
			return result;
		}

		private static final ItemKind[] ITEM_KIND_ORDER;

		static {
			final ItemKind[] values = ItemKind.values();
			ITEM_KIND_ORDER = new ItemKind[values.length];
			int i = 0;
			ITEM_KIND_ORDER[i++] = ItemKind.WEAPON;
			ITEM_KIND_ORDER[i++] = ItemKind.ARMOR;
			ITEM_KIND_ORDER[i++] = ItemKind.SHIELD;
			ITEM_KIND_ORDER[i++] = ItemKind.RING;
			ITEM_KIND_ORDER[i++] = ItemKind.SPELL;
			ITEM_KIND_ORDER[i++] = ItemKind.RUNIC;
			ITEM_KIND_ORDER[i++] = ItemKind.POTION;
			ITEM_KIND_ORDER[i++] = ItemKind.BOMB;
			ITEM_KIND_ORDER[i++] = ItemKind.MISC;
			assert !Utils.hasNull(ITEM_KIND_ORDER);
		}

		public static Comparator<Item> getComparator(final IInventory inventory) {
			return new Comparator<Item>() {
				@Override
				public int compare(Item o1, Item o2) {
					if (inventory.isEquipped(o1)) {
						if (!inventory.isEquipped(o2))
							return -1;
					} else if (inventory.isEquipped(o2))
						return 1;
					final int i1 = Utils.indexOf(ITEM_KIND_ORDER, o1.getItemKind(), true);
					final int i2 = Utils.indexOf(ITEM_KIND_ORDER, o2.getItemKind(), true);
					return Integer.compare(i1, i2);
				}
			};
		}

	}
}
