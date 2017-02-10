package com.hgames.core.dm.attack.force;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.BarrelKind;

/**
 * @author smelC
 */
class Affected {

	// Do not access directly
	private /* @Nullable */ Object obj;

	Affected.AffectedKind getKind() {
		if (obj instanceof IAnimate)
			return AffectedKind.ANIMATE;
		else if (obj instanceof Item)
			return AffectedKind.ITEM;
		else if (obj instanceof BarrelKind)
			return AffectedKind.BARREL;
		else
			return null;
	}

	/* @Nullable */ Object get() {
		return obj;
	}

	private static transient Affected instance;

	// getKind depends on this prototype
	static Affected get(IAnimate animate) {
		getInstance().obj = animate;
		return instance;
	}

	// getKind depends on this prototype
	static Affected get(Item item) {
		getInstance().obj = item;
		return instance;
	}

	// getKind depends on this prototype
	static Affected get(BarrelKind bk) {
		getInstance().obj = bk;
		return instance;
	}

	static Affected getInstance() {
		if (instance == null)
			instance = new Affected();
		/* Clear it up */
		instance.obj = null;
		return instance;
	}

	/**
	 * @author smelC
	 */
	static enum AffectedKind {
		ANIMATE, ITEM, BARREL;
	}

}