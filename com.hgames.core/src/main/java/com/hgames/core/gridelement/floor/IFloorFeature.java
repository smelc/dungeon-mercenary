package com.hgames.core.gridelement.floor;

import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.gridelement.IMapCell;

/**
 * There's no need for clients of {@link IMapCell} to use this.
 * 
 * @author smelC
 */
public interface IFloorFeature extends IFGColorProvider {

	public FloorFeatureKind getFloorFeatureKind();

	/**
	 * @author smelC
	 */
	/*
	 * If this enum is extended, all callers of IMapCell.Floor::hasAnyFeature() must
	 * be checked. As well as (FloorFeatureKind-EXTEND) points.
	 */
	static enum FloorFeatureKind {
		/** The kind identifying {@link BarrelOnFloor} */
		BARREL,
		/** The kind identifying {@link IDoor} */
		DOOR
	}

}
