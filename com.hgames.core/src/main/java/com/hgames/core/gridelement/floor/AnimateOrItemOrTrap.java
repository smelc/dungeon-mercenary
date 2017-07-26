package com.hgames.core.gridelement.floor;

import com.hgames.core.ItemOrTrap;
import com.hgames.core.gridelement.IAnimate;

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
