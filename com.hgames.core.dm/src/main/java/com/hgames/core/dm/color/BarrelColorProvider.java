package com.hgames.core.dm.color;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.level.BarrelKind;

/**
 * @author smelC
 */
public class BarrelColorProvider implements IFGColorProvider {

	public final BarrelKind barrelKind;

	private BarrelColorProvider(BarrelKind bk) {
		this.barrelKind = bk;
	}

	@Override
	public final IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.BARREL;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	private static final IFGColorProvider VANILLA_CP = new BarrelColorProvider(BarrelKind.VANILLA);
	private static final IFGColorProvider DYNAMITE_CP = new BarrelColorProvider(BarrelKind.DYNAMITE);
	private static final IFGColorProvider POISON_CP = new BarrelColorProvider(BarrelKind.POISON);
	private static final IFGColorProvider PARALYSIS_CP = new BarrelColorProvider(BarrelKind.PARALYSIS);

	public static IFGColorProvider of(BarrelKind bk) {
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
