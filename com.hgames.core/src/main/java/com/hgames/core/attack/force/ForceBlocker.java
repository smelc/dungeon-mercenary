package com.hgames.core.attack.force;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.level.BarrelKind;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class ForceBlocker {

	// Do not access directly
	private /* @Nullable */ Object obj;
	Coord location;

	public ForceBlocker.ForceBlockerKind getKind() {
		if (obj instanceof IAnimate)
			return ForceBlockerKind.ANIMATE;
		else if (obj instanceof IMapCell.Wall)
			return ForceBlockerKind.WALL;
		else if (obj instanceof BarrelKind)
			return ForceBlockerKind.BARREL;
		else
			return null;
	}

	Coord getLocation() {
		return location;
	}

	public Object get() {
		return obj;
	}

	static ForceBlocker getBlocker(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM: {
			final IMapCell.Chasm chasm = (IMapCell.Chasm) mc;
			if (chasm.hasWalker())
				return ForceBlocker.get(chasm.getWalker());
			else
				return null;
		}
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasWalker())
				return ForceBlocker.get(floor.getWalker());
			else if (floor.hasAttribute(FloorAttribute.BARREL))
				return ForceBlocker.get(floor.getBarrelKind());
			else
				return null;
		case WALL:
			return ForceBlocker.get((IMapCell.Wall) mc);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private static transient ForceBlocker instance;

	// getKind depends on this prototype
	static ForceBlocker get(IAnimate animate) {
		getInstance().obj = animate;
		return instance;
	}

	// getKind depends on this prototype
	static ForceBlocker get(IMapCell.Wall wall) {
		getInstance().obj = wall;
		return instance;
	}

	// getKind depends on this prototype
	static ForceBlocker get(BarrelKind bk) {
		getInstance().obj = bk;
		return instance;
	}

	static ForceBlocker getInstance() {
		if (instance == null)
			instance = new ForceBlocker();
		/* Clear it up */
		instance.obj = null;
		instance.location = null;
		return instance;
	}

	/**
	 * @author smelC
	 */
	public static enum ForceBlockerKind {
		ANIMATE, BARREL, WALL
	}

}