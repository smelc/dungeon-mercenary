package com.hgames.shared.move;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class DiveIntoDepthsMoveResolution implements IMoveResolution {

	/** The chasm cell where the element is going when jumping */
	public final Coord jumpSrc;

	public DiveIntoDepthsMoveResolution(Coord jumpSrc) {
		this.jumpSrc = jumpSrc;
	}

	@Override
	public final Kind getKind() {
		return IMoveResolution.Kind.DIVE_INTO_DEPTHS;
	}

}
