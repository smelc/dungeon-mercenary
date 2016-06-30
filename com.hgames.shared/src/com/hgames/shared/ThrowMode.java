package com.hgames.shared;

import java.util.Queue;

import com.hgames.shared.gridelement.IAnimateElement;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class ThrowMode {

	public /* @Nullable */ Coord[] redPath;
	public /* @Nullable */ Coord greyPathEnd;

	public ThrowMode() {
		/* Nothing to do */
	}

	/**
	 * @param thrower
	 * @param fullPath
	 *            The path, starting from the player.
	 */
	public void set(IAnimateElement thrower, Queue<Coord> fullPath) {
		final int sz = fullPath.size();
		switch (sz) {
		case 0:
			unset();
			return;
		case 1:
			redPath = null;
			greyPathEnd = fullPath.poll();
			return;
		default: {
			final int throwDistance = thrower.getRace().getThrowDistance();
			/* Remove thrower */
			final Coord first = fullPath.poll();
			assert first.equals(thrower.toCoord());
			/* Pour 'fullPath' into 'redPath', except the last element */
			redPath = new Coord[Math.min(fullPath.size() - 1, throwDistance)];
			Utils.pourInto(fullPath, redPath);
			assert fullPath.size() == 1;
			/* Poll last element */
			greyPathEnd = fullPath.poll();
			return;
		}
		}
		/* Unreachable */
	}

	private void unset() {
		this.redPath = null;
		this.greyPathEnd = null;
	}

}
