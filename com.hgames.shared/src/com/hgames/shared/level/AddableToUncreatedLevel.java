package com.hgames.shared.level;

import java.io.Serializable;

import com.hgames.shared.Positioned;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.ItemNCoord;

/**
 * @author smelC
 */
public interface AddableToUncreatedLevel extends Positioned, Serializable {

	public AddableToUncreatedLevelKind getAddableToUncreatedLevelKind();

	public static enum AddableToUncreatedLevelKind {
		/** The kind identifying {@link IAnimate}. */
		ANIMATE,
		/** The kind identifying {@link BarrelNCoord}. */
		BARREL,
		/** The kind identifying {@link ItemNCoord}. */
		ITEM,
	}

}
