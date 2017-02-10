package com.hgames.core.dm.color;

/**
 * @author smelC
 */
public final class FireColorProvider implements IFGColorProvider {

	public static final IFGColorProvider INSTANCE = new FireColorProvider();

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.FIRE;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

}
