package com.hgames.core.dm.move;

import com.hgames.core.dm.level.BarrelKind;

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
