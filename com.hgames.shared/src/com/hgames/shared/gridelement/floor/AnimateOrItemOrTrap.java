package com.hgames.shared.gridelement.floor;

import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.gridelement.IAnimate;

/**
 * Interface to type code returning {@link IAnimate} or {@link ItemOrTrap}.
 * 
 * @author smelC
 */
public interface AnimateOrItemOrTrap {

	public boolean isAnimate();

}
