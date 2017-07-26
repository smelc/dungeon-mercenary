package com.hgames.core.move;

/**
 * @author smelC
 */
public final class CannotMoveBarrelMoveResolution implements IMoveResolution {

	public final boolean pullOrPush;

	public CannotMoveBarrelMoveResolution(boolean pullOrPush) {
		this.pullOrPush = pullOrPush;
	}

	@Override
	public IMoveResolution.Kind getKind() {
		return IMoveResolution.Kind.CANNOT_MOVE_BARREL;
	}

}
