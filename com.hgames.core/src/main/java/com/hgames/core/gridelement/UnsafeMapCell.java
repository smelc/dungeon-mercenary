package com.hgames.core.gridelement;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;

/**
 * Methods on {@link IMapCell} that should not make it to {@link IMapCell} and
 * that should not be called too much (prefer deconstructing instances).
 * 
 * @author smelC
 */
public class UnsafeMapCell {

	public static /* @Nullable */ IAnimate getWalker(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			return cof.getWalker();
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasBuried(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.getBuried() != null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasDoor(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.hasAttribute(FloorAttribute.DOOR);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
