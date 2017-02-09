package com.hgames.shared.gridelement.floor;

import java.io.Serializable;

import com.hgames.shared.color.BarrelColorProvider;
import com.hgames.shared.level.BarrelKind;

/**
 * @author smelC
 */
public final class BarrelOnFloor implements IFloorFeature, Serializable {

	protected final BarrelKind bk;

	private static final long serialVersionUID = 8128360701664076698L;

	public BarrelOnFloor(BarrelKind bk) {
		assert bk != null;
		this.bk = bk;
	}

	public BarrelKind getBarrelKind() {
		return bk;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.BARREL;
	}

	@Override
	public Object toFGColorProvider() {
		return BarrelColorProvider.of(bk);
	}

	@Override
	public FloorFeatureKind getFloorFeatureKind() {
		return FloorFeatureKind.BARREL;
	}

}
