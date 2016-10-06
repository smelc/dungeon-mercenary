package com.hgames.shared;

import java.io.Serializable;

import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.gridelement.floor.AnimateOrItemOrTrap;

/**
 * @author smelC
 */
/* When traps get implemented, search for (TRAP) markers */
public interface ItemOrTrap extends IFGColorProvider, AnimateOrItemOrTrap, Serializable {

	public boolean isItem();

	public boolean isTrap();

}
