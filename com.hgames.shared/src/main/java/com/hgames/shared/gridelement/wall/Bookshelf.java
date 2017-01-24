package com.hgames.shared.gridelement.wall;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.CellDrawingConfiguration;
import com.hgames.shared.item.Item;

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

}
