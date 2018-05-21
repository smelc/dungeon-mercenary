package com.hgames.core.gridelement.wall;

import com.hgames.core.Global;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.item.Item;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.DungeonSymbol;

/**
 * Contrary to an {@link ItemOnRack}, {@link #item} can be null.
 * 
 * @author smelC
 * 
 * @see ItemOnRack
 */
public final class Bookshelf extends ItemOnWall {

	private static final long serialVersionUID = 8726169556845123006L;

	public Bookshelf(int x, int y, /* @Nullable */ Item item) {
		super(x, y, item);
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return item == null || item == cdc.phantom ? this : item;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.BOOKSHELF;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.BOOKSHELF;
	}

	@Override
	public char getSymbol() {
		return item == null ? Constants.BOOKSHELF : item.toDraw();
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		stack.push(item == null ? Tile.BOOKSHELF_EMPTY : Tile.BOOKSHELF_FILLED);
	}

	@Override
	public WallKind getWallKind() {
		return WallKind.BOOKSHELF;
	}

	public boolean hasItem() {
		return item != null;
	}

	public void removeItem() {
		if (item == null) {
			Global.infoLog(Tags.GAME, "Trying to remove an item from a " + getClass().getSimpleName()
					+ ", whereas there's none. Harmless, but a bug nonetheless");
			return;
		}
		this.item = null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return item == null || item == cdc.phantom ? Constants.BOOKSHELF : item.toDraw();
	}

	@Override
	public Object toFGColorProvider() {
		return item == null ? this : item;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

}
