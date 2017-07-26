package com.hgames.core.move;

import com.hgames.core.gridelement.IAnimate;

/**
 * @author smelC
 */
public final class BumpAnimateMoveResolution implements IMoveResolution {

	protected final IAnimate bumpedInto;

	/**
	 * @param bumpedInto
	 *            The element bumped into.jkb
	 */
	public BumpAnimateMoveResolution(IAnimate bumpedInto) {
		this.bumpedInto = bumpedInto;
	}

	public IAnimate getBumpedInto() {
		return bumpedInto;
	}

	@Override
	public final Kind getKind() {
		return Kind.BUMP_ANIMATE;
	}

}
