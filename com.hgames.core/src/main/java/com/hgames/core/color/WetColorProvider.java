package com.hgames.core.color;

/**
 * {@link IFGColorProvider} for {@link FGColorProviderKind#WET}.
 * 
 * @author smelC
 */
public final class WetColorProvider implements IFGColorProvider {

	public static final IFGColorProvider INSTANCE = new WetColorProvider();

	private WetColorProvider() {
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.WET;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

}
