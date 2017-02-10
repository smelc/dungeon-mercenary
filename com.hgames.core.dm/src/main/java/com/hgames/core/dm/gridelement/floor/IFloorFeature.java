package com.hgames.core.dm.gridelement.floor;

import com.hgames.core.dm.color.IFGColorProvider;

/**
 * @author smelC
 */
public interface IFloorFeature extends IFGColorProvider {

	public FloorFeatureKind getFloorFeatureKind();

	/**
	 * @author smelC
	 */
	/*
	 * If this enum is extended, all callers of IMapCell.Floor::hasAnyFeature()
	 * must be checked
	 */
	public static enum FloorFeatureKind {
		/** The kind identifying {@link BarrelOnFloor} */
		BARREL,
		/** The kind identifying {@link IDoor} */
		DOOR
	}

}
