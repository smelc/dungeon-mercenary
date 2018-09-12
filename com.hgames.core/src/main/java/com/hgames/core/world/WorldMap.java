package com.hgames.core.world;

import java.util.Set;

import com.hgames.core.Global;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class WorldMap {

	private final Set<Coord> allowedPath;

	/** The player's point of view (in cells) */
	private int povx;
	/** The player's point of view (in cells) */
	private int povy;

	public WorldMap(Set<Coord> allowedPath, int povx, int povy) {
		if (allowedPath.contains(Coord.get(povx, povy))) {
			this.povx = povx;
			this.povy = povy;
		} else {
			Global.errLog(Tags.GAME,
					"Initial position (" + povx + "," + povy + ") should be in the allowed path (" + allowedPath + ")");
			if (allowedPath.isEmpty()) {
				Global.errLog(Tags.GAME, "Allowed path is empty, defaulting pov to (0,0)");
				this.povx = 0;
				this.povy = 0;
			} else {
				final Coord fst = allowedPath.iterator().next();
				this.povx = fst.x;
				this.povy = fst.y;
			}
			assert false;
		}
		this.allowedPath = allowedPath;
	}

	/** @return Whether the move is valid */
	public boolean tryMove(Direction dir, boolean dry) {
		final Coord now = getPov();
		final int deltay = -dir.deltaY; /* World map is bottom up (contrary to SquidLib) */
		final Coord dest = now.translate(dir.deltaX, deltay);
		if (allowedPath.contains(dest)) {
			if (!dry) {
				povx += dir.deltaX;
				povy += deltay;
			}
			return true;
		} else
			return false;
	}

	public int getPovX() {
		return povx;
	}

	public int getPovY() {
		return povy;
	}

	private Coord getPov() {
		return Coord.get(povx, povy);
	}

}
