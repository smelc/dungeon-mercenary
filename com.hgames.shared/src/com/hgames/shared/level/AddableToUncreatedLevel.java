package com.hgames.shared.level;

import java.io.Serializable;

import com.hgames.shared.gridelement.IAnimate;

/**
 * @author smelC
 */
public interface AddableToUncreatedLevel extends Serializable {

	public AddableToUncreatedLevelKind getAddableToUncreatedLevelKind();

	public static enum AddableToUncreatedLevelKind {
		/** The kind identifying {@link IAnimate}. */
		ANIMATE,
		/** The kind identifying {@link BarrelNCoord}. */
		BARREL,
	}

}
