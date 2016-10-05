package com.hgames.shared.color;

import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.StackTerrain;
import com.hgames.shared.gridelement.wall.Altar;
import com.hgames.shared.gridelement.wall.Forge;
import com.hgames.shared.item.Bomb;

import squidpony.IColorCenter;

/**
 * How to determine the color of an object. Objects that implements this
 * interface guarantee that {@link IColorCenter} will handle them.
 * 
 * @author smelC
 */
public interface IColorProvider {

	public IColorProvider.Kind getColorProviderKind();

	/**
	 * @return The view of {@code this} that can be cast according to
	 *         {@link #getColorProviderKind()}. Can be {@code this} but can be
	 *         another object too.
	 */
	public Object toIColorProvider();

	/**
	 * @author smelC
	 */
	public static enum Kind {
		/** The kind identifying {@link Altar}. */
		ALTAR,
		/** The kind identifying {@link IAnimate}. */
		ANIMATE,
		/** The kind identifying {@link BarrelColorProvider}. */
		BARREL,
		/** The kind identifying {@link IBloodSpatterColorProvider}. */
		BLOOD_SPATTER,
		/** The kind identifying {@link Bomb}. */
		BOMB,
		/** The kind identifying {@link ChasmColorProvider} */
		CHASM,
		/**
		 * The kind identifying {@link ChestColorProvider}.
		 */
		CHEST,
		/** The kind identifying {@link Combination}. */
		COMBINED,
		/** The kind identifying {@link Forge}. */
		FORGE,
		/** The kind identifying {@link StackTerrain}. */
		LIQUID_OR_PLANT,
		/** The kind identifying {@code FireColorProvider}. */
		FIRE,
		/**
		 * A kind that doesn't identify a single class, but tells that colors
		 * must the one of {@code Item}s.
		 */
		ITEM,
		/** The kind identifying {@code IPotion}. */
		POTION,
		/** The kind identifying {@code IRunic}. */
		RUNIC,
		/** The kind identifying {@code Torch}. */
		TORCH,
		/** The kind identifying {@code Vanilla}. */
		VANILLA_WALL
	}

	/**
	 * @author smelC
	 */
	public static class Combination implements IColorProvider {

		public final IColorProvider[] members;

		private Combination(IColorProvider icp1, IColorProvider icp2) {
			assert icp1 != null && icp2 != null;
			this.members = new IColorProvider[2];
			members[0] = icp1;
			members[1] = icp2;
		}

		public static IColorProvider of(IColorProvider lhs, IColorProvider rhs) {
			if (lhs == null)
				return rhs;
			if (rhs == null)
				return lhs;
			return new Combination(lhs, rhs);
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.COMBINED;
		}

		@Override
		public Object toIColorProvider() {
			return this;
		}

	}
}
