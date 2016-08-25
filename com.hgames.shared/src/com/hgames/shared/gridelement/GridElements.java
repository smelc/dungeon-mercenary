package com.hgames.shared.gridelement;

import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.item.Item;

/**
 * Constructors for instances of {@link IGridElement}.
 * 
 * @author smelC
 */
public class GridElements {

	/**
	 * @param c
	 *            This element symbol.
	 * @param x
	 *            This element's location, will never change.
	 * @param y
	 *            This element's location, will never change.
	 * @param fgColor
	 *            The color of this element, in the list returned by
	 *            {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
	 *            foreground layer.
	 * @return A wall at (x, y).
	 */
	public static IInanimateElement createWall(char c, int x, int y, int fgColor) {
		return new IInanimateElement.Impl("wall", c, x, y, true, fgColor, null);
	}

	/**
	 * @param empty
	 * @param filled
	 * @param x
	 *            This element's location, will never change.
	 * @param y
	 *            This element's location, will never change.
	 * @param item
	 *            The item in this chest.
	 * @return A chest at (x, y).
	 */
	public static IInanimateElement createChest(char empty, char filled, int x, int y,
			/* @Nullable */Item item) {
		return new IInanimateElement.Impl("chest", /* dumb value */ filled, x, y, false, -1,
				new ChestState(empty, filled, item));
	}

	/**
	 * @param x
	 *            This element's location, will never change.
	 * @param y
	 *            This element's location, will never change.
	 * @param a
	 *            The altar
	 * @return An altar at (x, y).
	 */
	public static IInanimateElement createAltar(int x, int y, Altar a) {
		return new IInanimateElement.Impl("altar", Constants.ALTAR, x, y, false, -1, a);
	}

	/**
	 * @param x
	 *            This element's location, will never change.
	 * @param y
	 *            This element's location, will never change.
	 * @param fk
	 * @return A forge at (x, y).
	 */
	public static IInanimateElement createForge(int x, int y, ForgeKind fk) {
		return new IInanimateElement.Impl("forge", Constants.FORGE, x, y, false, -1, new Forge(fk));
	}

}
