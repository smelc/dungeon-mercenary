package com.hgames.shared.move;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * @author Clément Hurlin
 */
public class BumpAnimateMoveResolution implements IMoveResolution {

	protected final IAnimateElement bumpedInto;

	/**
	 * @param bumpedInto
	 *            The element bumped into.jkb
	 */
	public BumpAnimateMoveResolution(IAnimateElement bumpedInto) {
		this.bumpedInto = bumpedInto;
	}

	public IAnimateElement getBumpedInto() {
		return bumpedInto;
	}

	@Override
	public final Kind getKind() {
		return Kind.BUMP_ANIMATE;
	}

}
