package com.hgames.shared.color;

import com.hgames.shared.gridelement.LiquidOrPlant;

import squidpony.IColorCenter;

/**
 * How to determine the color of an object. Objects that implements this
 * interface guarantee that {@link IColorCenter} will handle them.
 * 
 * @author Clément Hurlin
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
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		/** The kind identifying {@link IBloodSpatterColorProvider}. */
		BLOOD_SPATTER,
		/**
		 * The kind identifying
		 * {@link com.hgames.shared.gridelement.IInanimateElement.ChestState}.
		 */
		CHEST,
		/** The kind identifying {@link Combination}. */
		COMBINED,
		/** The kind identifying {@link LiquidOrPlant}. */
		LIQUID_OR_PLANT,
		/** The kind identifying {@code IGridElement}. */
		GRID_ELEMENT,
		/** The kind identifying {@code Item} (except for potions). */
		ITEM,
		/** The kind identifying {@code IPotion}. */
		POTION,
		/** The kind identifying {@code IRunic}. */
		RUNIC,
		/** The kind identifying {@code ITorch}. */
		TORCH;
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Combination implements IColorProvider {

		public final IColorProvider[] members;

		public Combination(IColorProvider icp1, IColorProvider icp2) {
			this.members = new IColorProvider[2];
			members[0] = icp1;
			members[1] = icp2;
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
