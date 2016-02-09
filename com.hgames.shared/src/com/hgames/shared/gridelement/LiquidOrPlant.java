package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColorProvider;

/**
 * Instances of this class are immutable.
 * 
 * @author smelC
 */
public class LiquidOrPlant implements IColorProvider, Serializable {

	public final Kind kind;

	/**
	 * Some value, that makes sense w.r.t. {@link #kind}.
	 * 
	 * <ul>
	 * <li>For grass, it goes from 0 (inclusive) to 9 (inclusive); the larger
	 * the it, the more trampled under foot the grass is.</li>
	 * <li>For water, it goes from 0 (inclusive) to 4 (inclusive), indicating
	 * different colors.</li>
	 * </ul>
	 */
	public final int i;

	public static final LiquidOrPlant[] GRASSES;

	public static final LiquidOrPlant GRAVAS = new LiquidOrPlant(Kind.GRAVAS, 0);

	public static final LiquidOrPlant[] SHALLOW_WATERS = new LiquidOrPlant[5];
	public static final LiquidOrPlant[] WATERS = new LiquidOrPlant[SHALLOW_WATERS.length];

	private static final long serialVersionUID = -3727801529660622831L;

	static {
		GRASSES = new LiquidOrPlant[10];
		for (int i = 0; i < GRASSES.length; i++)
			GRASSES[i] = new LiquidOrPlant(Kind.GRASS, i);
		for (int i = 0; i < SHALLOW_WATERS.length; i++)
			SHALLOW_WATERS[i] = new LiquidOrPlant(Kind.SHALLOW_WATER, i);
		for (int i = 0; i < WATERS.length; i++)
			WATERS[i] = new LiquidOrPlant(Kind.WATER, i);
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
		GRASS, @SuppressWarnings("hiding") GRAVAS, LAVA, MUD, SHALLOW_WATER, WATER;

		public boolean isDeepWater() {
			switch (this) {
			case GRASS:
			case GRAVAS:
			case LAVA:
			case MUD:
			case SHALLOW_WATER:
				return false;
			case WATER:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
