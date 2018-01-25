package com.hgames.core.item.misc;

import com.hgames.core.item.Item;

/**
 * @author smelC
 */
public interface MiscItem extends Item {

	/** @return The kind of this item. */
	public MiscItemKind getMiscItemKind();

	@Override
	public MiscItem deepClone();

}
