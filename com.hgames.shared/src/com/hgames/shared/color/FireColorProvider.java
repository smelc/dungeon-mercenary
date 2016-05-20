package com.hgames.shared.color;

/**
 * @author smelC
 */
public final class FireColorProvider implements IColorProvider {

	public static final IColorProvider INSTANCE = new FireColorProvider();

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.FIRE;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

}
