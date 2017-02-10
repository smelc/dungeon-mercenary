package com.hgames.core.dm.color;

/**
 * @author smelC
 */
public class ChasmColorProvider implements IFGColorProvider {

	public static final IFGColorProvider INSTANCE = new ChasmColorProvider();

	@Override
	public final IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.CHASM;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

}
