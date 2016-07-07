package com.hgames.shared.color;

import com.hgames.shared.Utils;
import com.hgames.shared.level.BarrelKind;

/**
 * @author smelC
 */
public class BarrelColorProvider implements IColorProvider {

	public final BarrelKind barrelKind;

	private BarrelColorProvider(BarrelKind bk) {
		this.barrelKind = bk;
	}

	@Override
	public final IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.BARREL;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

	private static final IColorProvider VANILLA_CP = new BarrelColorProvider(BarrelKind.VANILLA);
	private static final IColorProvider DYNAMITE_CP = new BarrelColorProvider(BarrelKind.DYNAMITE);
	private static final IColorProvider POISON_CP = new BarrelColorProvider(BarrelKind.POISON);
	private static final IColorProvider PARALYSIS_CP = new BarrelColorProvider(BarrelKind.PARALYSIS);

	public static IColorProvider of(BarrelKind bk) {
		switch (bk) {
		case DYNAMITE:
			return DYNAMITE_CP;
		case PARALYSIS:
			return PARALYSIS_CP;
		case POISON:
			return POISON_CP;
		case VANILLA:
			return VANILLA_CP;
		}
		throw Utils.newUnmatchedISE(bk);
	}

}
