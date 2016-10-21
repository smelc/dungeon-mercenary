package com.hgames.shared.level;

import java.io.Serializable;
import java.util.ArrayList;

import com.hgames.shared.level.Level.MoveBlocker;

/**
 * @author smelC
 */
public class LevelExtras<T> implements Serializable {

	protected final Level<T> level;

	public boolean seenWhiteGhost = false;

	private transient ArrayList<Level.MoveBlocker> blockersBuf;

	private static final long serialVersionUID = 5955601992175305193L;

	LevelExtras(Level<T> level) {
		this.level = level;
	}

	ArrayList<MoveBlocker> getBlockersBuf() {
		if (blockersBuf == null)
			blockersBuf = new ArrayList<Level.MoveBlocker>(4);
		else
			blockersBuf.clear();
		return blockersBuf;
	}

//	/**
//	 * @param l
//	 * @return true if {@code l} is of the form NONE+; OTHER
//	 */
//	boolean isNonePlusOther(ArrayList<MoveBlocker> l) {
//		final int sz = l.size();
//		if (sz <= 1)
//			return false;
//		else {
//			boolean inOther = true;
//			for (int i = 0; i < sz; i++) {
//				final MoveBlocker mb = l.get(i);
//			}
//		}
//	}

}
