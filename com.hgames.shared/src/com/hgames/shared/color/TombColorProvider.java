package com.hgames.shared.color;

/**
 * @author smelC
 */
public class TombColorProvider implements IColorProvider {

	public static final IColorProvider INSTANCE = new TombColorProvider();

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.TOMB;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

}
