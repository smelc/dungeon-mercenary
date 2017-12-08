package com.hgames.core.gridelement.fiddle;

import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;

/**
 * @author smelC
 */
public enum FiddledKind {
	/** Kind identifying {@link BarrelKind} */
	BARREL,
	/** Kind identifying {@link IDoor} */
	DOOR,
	/** Kind identifying {@link Item} */
	ITEM,
	/** Kind identifying {@link IMapCell.Wall} */
	WALL,
}
