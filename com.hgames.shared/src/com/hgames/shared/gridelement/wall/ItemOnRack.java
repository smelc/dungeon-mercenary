package com.hgames.shared.gridelement.wall;

import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.CellDrawingConfiguration;
import com.hgames.shared.item.Item;

/**
 * Contrary to BookShelf, {@link #item} should never be null.
 * 
 * @author smelC
 * 
 * @see Bookshelf
 */
public final class ItemOnRack extends ItemOnWall {

	private static final long serialVersionUID = 2507751149795956347L;

	public ItemOnRack(int x, int y, Item item) {
		super(x, y, item);
		assert item != null;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return item == null ? FGColorProviderKind.VANILLA_WALL : IFGColorProvider.FGColorProviderKind.ITEM;
	}

	@Override
	public Object toFGColorProvider() {
		assert item != null;
		return item == null ? this : item;
	}

	@Override
	public char getSymbol() {
		assert item != null;
		return item == null ? Constants.WALL : item.toDraw();
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ITEM_ON_RACK;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		assert item != null;
		return item == null ? Constants.WALL : (item == cdc.phantom ? Constants.WALL : item.toDraw());
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public WallKind getWallKind() {
		return WallKind.ITEM_ON_RACK;
	}

}
