package com.hgames.shared.color;

/**
 * @author smelC
 */
public class ChasmColorProvider implements IColorProvider {

	public static final IColorProvider INSTANCE = new ChasmColorProvider();

	@Override
	public final IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.CHASM;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

}
