package com.hgames.shared.gridelement;

import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.OnWall.ChestState;
import com.hgames.shared.item.Item;

/**
 * Constructors for instances of {@link OnWall}.
 * 
 * @author smelC
 */
public class Walls {

	/**
	 * @param c
	 *            This element symbol.
	 * @param fgColor
	 *            The color of this element, in the list returned by
	 *            {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
	 *            foreground layer.
	 * @return A wall at (x, y).
	 */
	public static OnWall createWall(char c, int fgColor) {
		return new OnWall.Impl(c, fgColor, null);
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
	public static OnWall createChest(char empty, char filled, int x, int y, /* @Nullable */Item item) {
		return new OnWall.Impl(/* dumb value */ filled, -1, new ChestState(x, y, empty, filled, item));
	}

	/**
	 * @param a
	 *            The altar
	 * @return An altar at (x, y).
	 */
	public static OnWall createAltar(Altar a) {
		return new OnWall.Impl(Constants.ALTAR, -1, a);
	}

	/**
	 * @param fk
	 * @return A forge at (x, y).
	 */
	public static OnWall createForge(ForgeKind fk) {
		return new OnWall.Impl(Constants.FORGE, -1, new Forge(fk));
	}

}
