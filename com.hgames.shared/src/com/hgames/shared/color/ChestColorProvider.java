package com.hgames.shared.color;

/**
 * @author Clément Hurlin
 */
public class ChestColorProvider implements IColorProvider {

	public final boolean opened;

	public ChestColorProvider(boolean opened) {
		this.opened = opened;
	}

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.CHEST;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

	public static final IColorProvider OPENED = new ChestColorProvider(true);
	public static final IColorProvider CLOSED = new ChestColorProvider(false);

}
