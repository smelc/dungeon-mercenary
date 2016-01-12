package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.color.IColorProvider;

/**
 * Instances of this class are immutable.
 * 
 * @author smelC
 */
public class LiquidOrPlant implements IColorProvider, Serializable {

	public final Kind kind;

	/**
	 * Some value, that makes sense w.r.t. {@link #kind}. For the grass, it goes
	 * from 0 (inclusive) to 9 (inclusive); the larger the it, the more trampled
	 * under foot the grass is.
	 */
	public final int i;

	public static final LiquidOrPlant[] GRASSES;

	public static final LiquidOrPlant WATER = new LiquidOrPlant(Kind.WATER, 0);

	private static final long serialVersionUID = -3727801529660622831L;

	static {
		GRASSES = new LiquidOrPlant[10];
		for (int i = 0; i < GRASSES.length; i++)
			GRASSES[i] = new LiquidOrPlant(Kind.GRASS, i);
	}

	private LiquidOrPlant(Kind kind, int i) {
		this.kind = kind;
		this.i = i;
	}

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.LIQUID_OR_PLANT;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

	/**
	 * @author smelC
	 */
	public static enum Kind {
		GRASS, LAVA, MUD, @SuppressWarnings("hiding") WATER;
	}

}
