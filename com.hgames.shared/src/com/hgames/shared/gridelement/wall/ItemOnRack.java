package com.hgames.shared.gridelement.wall;

import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;

/**
 * @author smelC
 */
public final class ItemOnRack extends IMapCell.Wall {

	public final int x;
	public final int y;
	protected final Item item;

	private static final long serialVersionUID = 3814847264651687787L;

	public ItemOnRack(int x, int y, Item item) {
		assert item != null;
		this.x = x;
		this.y = y;
		this.item = item;
	}

	public Item getItem() {
		assert item != null;
		return item;
	}

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		assert item != null;
		return IColorProvider.Kind.ITEM;
	}

	@Override
	public Object toIColorProvider() {
		assert item != null;
		return item == null ? this : item;
	}

	@Override
	public char getSymbol() {
		assert item != null;
		return item == null ? Constants.WALL : item.toDraw();
	}

	@Override
	public IColorProvider getFGColorProvider(Item phantom) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
		return item.toDraw();
	}

	@Override
	public final Wall.WallKind getWallKind() {
		return Wall.WallKind.ITEM_ON_RACK;
	}

	@Override
	public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
		return ItemOnRack.telepathyTrigger(item);
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ITEM_ON_RACK;
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	@Override
	public AllTerrainKind getTerrainKind() {
		/* FIXME CH Check ME */
		return AllTerrainKind.WALL;
	}

	static /* @Nullable */ TelepathyTrigger telepathyTrigger(Item item) {
		if (item == null || !item.eligibleToReceiveRunics())
			return null;
		else {
			final IRunics runics = item.getRunics();
			return runics != null && !runics.isEmpty() ? TelepathyTrigger.RUNIC : null;
		}
	}
}
