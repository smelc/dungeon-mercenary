package com.hgames.core.gridelement;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.IDoor;

/**
 * Methods on {@link IMapCell} that should not make it to {@link IMapCell} and
 * that should not be called too much (prefer deconstructing instances).
 * 
 * @author smelC
 */
public class UnsafeMapCell {

	public static boolean hasBuried(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return false;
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
		return getDoor(mc) != null;
	}

	public static boolean hasItem(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.hasAttribute(FloorAttribute.ITEM);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasWalker(IMapCell mc) {
		return getWalker(mc) != null;
	}

	public static /* @Nullable */ IAnimate getWalker(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return null;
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

	public static /* @Nullable */ IDoor getDoor(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return null;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return null;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.getDoor();
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
