package com.hgames.shared;

/**
 * @author Clément Hurlin
 */
public interface IColorProvider {

	public IColorProvider.Kind getColorProviderKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		GRID_ELEMENT, ITEM, TORCH;
	}

}
