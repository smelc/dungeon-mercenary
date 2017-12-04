package com.hgames.core.color;

/**
 * {@link IFGColorProvider} for {@link FGColorProviderKind#BURNT}.
 * 
 * @author smelC
 */
public final class BurntColorProvider implements IFGColorProvider {

	public static final IFGColorProvider INSTANCE = new BurntColorProvider();

	private BurntColorProvider() {
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.BURNT;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

}
