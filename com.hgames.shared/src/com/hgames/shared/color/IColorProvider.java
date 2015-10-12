package com.hgames.shared.color;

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
		BLOOD_SPATTER, GRID_ELEMENT, ITEM, TORCH;
	}

}
