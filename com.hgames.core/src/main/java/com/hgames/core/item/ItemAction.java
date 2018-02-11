package com.hgames.core.item;

import com.hgames.core.ui.CommonMenuAction;

/**
 * @author smelC
 */
public interface ItemAction {

	public boolean forbiddenWhenDead();

	public boolean forbiddenWhenParalysed();

	/** @return The corresponding shortcut, or null */
	public /* @Nullable */ CommonMenuAction getCommonMenuAction();

}
