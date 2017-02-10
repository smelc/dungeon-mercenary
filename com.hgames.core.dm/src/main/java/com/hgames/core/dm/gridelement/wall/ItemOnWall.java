package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.monster.IGuardable;

/**
 * @author smelC
 */
public abstract class ItemOnWall extends IMapCell.Wall {

	public final int x;
	public final int y;
	protected /*@Nullable*/ Item item;

	private static final long serialVersionUID = 3814847264651687787L;

	protected ItemOnWall(int x, int y, /*@Nullable*/ Item item) {
		this.x = x;
		this.y = y;
		this.item = item;
	}

	public /*@Nullable*/ Item getItem() {
		return item;
	}

	@Override
	public final /* @Nullable */ TelepathyTrigger telepathyTrigger() {
		return item == null ? null : ItemOnWall.telepathyTrigger(item);
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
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
