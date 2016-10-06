package com.hgames.shared;

import java.io.Serializable;

import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.gridelement.AnimateOrItemOrTrap;

/**
 * @author smelC
 */
/* When traps get implemented, search for (TRAP) markers */
public interface ItemOrTrap extends IColorProvider, AnimateOrItemOrTrap, Serializable {

	public boolean isItem();

	public boolean isTrap();

}
