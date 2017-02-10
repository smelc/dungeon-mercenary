package com.hgames.core.dm.gridelement.floor;

import com.hgames.core.dm.ItemOrTrap;
import com.hgames.core.dm.gridelement.IAnimate;

/**
 * Interface to type code returning {@link IAnimate} or {@link ItemOrTrap}.
 * 
 * @author smelC
 */
public interface AnimateOrItemOrTrap {

	public AITKind getAITKind();

	public static enum AITKind {
		ANIMATE,
		ITEM,
		TRAP
	}

}
