package com.hgames.shared.color;

/**
 * @author smelC
 */
public class ChestColorProvider implements IFGColorProvider {

	public final boolean opened;

	public ChestColorProvider(boolean opened) {
		this.opened = opened;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.CHEST;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	public static final IFGColorProvider OPENED = new ChestColorProvider(true);
	public static final IFGColorProvider CLOSED = new ChestColorProvider(false);

}
