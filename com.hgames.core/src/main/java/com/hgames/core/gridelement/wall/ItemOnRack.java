package com.hgames.core.gridelement.wall;

import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.item.Item;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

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
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return item == null ? FGColorProviderKind.VANILLA_WALL : IFGColorProvider.FGColorProviderKind.ITEM;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ITEM_ON_RACK;
	}

	@Override
	public char getSymbol() {
		assert item != null;
		return item == null ? Constants.WALL : item.toDraw();
	}

	@Override
	public WallKind getWallKind() {
		return WallKind.ITEM_ON_RACK;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		if (cdc.classic()) stack.push(getWallTile(), false);
		stack.push(Tile.RACK_SWORD, cdc.awareImmobileAffected());
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		assert item != null;
		return item == null ? Constants.WALL : (item == cdc.phantom ? Constants.WALL : item.toDraw());
	}

	@Override
	public Object toFGColorProvider() {
		assert item != null;
		return item == null ? this : item;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

}
