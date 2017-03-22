package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.item.Item;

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
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return item == null || item == cdc.phantom ? this : item;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.BOOKSHELF;
	}

	@Override
	public Object toFGColorProvider() {
		return item == null ? this : item;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.BOOKSHELF;
	}

	@Override
	public WallKind getWallKind() {
		return WallKind.BOOKSHELF;
	}

	@Override
	public char getSymbol() {
		return item == null ? Constants.BOOKSHELF : item.toDraw();
	}

	@Override
	public RawMapSymbol toRawMapSymbol() {
		return RawMapSymbol.WALL;
	}

}
