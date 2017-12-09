package com.hgames.core;

import java.io.Serializable;

import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.gridelement.floor.AnimateOrItemOrTrap;

/**
 * @author smelC
 */
/* When traps get implemented, search for (TRAP) markers */
public interface ItemOrTrap extends IFGColorProvider, AnimateOrItemOrTrap, Serializable {

	/** The kind identifying {@link Item} */
	public boolean isItem();

	public boolean isTrap();

}
