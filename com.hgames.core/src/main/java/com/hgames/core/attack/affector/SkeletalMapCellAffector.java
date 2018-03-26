package com.hgames.core.attack.affector;

import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCellAffector;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public abstract class SkeletalMapCellAffector implements IMapCellAffector {

	protected boolean requiresRealtime = false;

	/**
	 * Because subclasses can run asynchronously i.e. when the calling solver has
	 * been solved, hence stuff should be ran asap; not poured into an external
	 * solver.
	 */
	protected final boolean writeAsap = true;

	@Override
	public final void affect(Coord c, IMapCell mc, boolean dry) {
		requiresRealtime = false;
		if (c == null || mc == null) {
			assert false;
			return;
		}
		affect0(c, mc, dry);
	}

	protected abstract void affect0(Coord c, IMapCell mc, boolean dry);

	@Override
	public final boolean requiresRealtime() {
		return requiresRealtime;
	}

}
