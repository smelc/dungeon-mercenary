package com.hgames.core.dm;

import java.io.Serializable;

import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.gridelement.floor.AnimateOrItemOrTrap;

/**
 * @author smelC
 */
/* When traps get implemented, search for (TRAP) markers */
public interface ItemOrTrap extends IFGColorProvider, AnimateOrItemOrTrap, Serializable {

	public boolean isItem();

	public boolean isTrap();

}
