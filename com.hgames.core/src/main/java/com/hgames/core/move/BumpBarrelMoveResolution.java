package com.hgames.core.move;

import com.hgames.core.level.BarrelKind;

/**
 * @author smelC
 */
public final class BumpBarrelMoveResolution implements IMoveResolution {

	public final BarrelKind barrelKind;

	public BumpBarrelMoveResolution(BarrelKind barrelKind) {
		this.barrelKind = barrelKind;
	}

	@Override
	public IMoveResolution.Kind getKind() {
		return IMoveResolution.Kind.BUMP_BARREL;
	}

}
