package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.color.IColorProvider;

/**
 * Terrain that is on a {@link IMapCell.Floor}.
 * 
 * <p>
 * Instances of this class are immutable.
 * </p>
 * 
 * @author smelC
 */
public class StackTerrain implements IColorProvider, Serializable {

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

	public static final StackTerrain CHASM_NEIGHBOR = new StackTerrain(Kind.CHASM_NEIGHBOR, 0);

	public static final StackTerrain[] GRASSES;

	public static final StackTerrain GRAVAS = new StackTerrain(Kind.GRAVAS, 0);

	public static final StackTerrain TOMB = new StackTerrain(Kind.TOMB, 0);

	public static final StackTerrain[] SHALLOW_WATERS = new StackTerrain[5];
	public static final StackTerrain[] WATERS = new StackTerrain[SHALLOW_WATERS.length];

	private static final long serialVersionUID = -3727801529660622831L;

	static {
		GRASSES = new StackTerrain[10];
		for (int i = 0; i < GRASSES.length; i++)
			GRASSES[i] = new StackTerrain(Kind.GRASS, i);
		for (int i = 0; i < SHALLOW_WATERS.length; i++)
			SHALLOW_WATERS[i] = new StackTerrain(Kind.SHALLOW_WATER, i);
		for (int i = 0; i < WATERS.length; i++)
			WATERS[i] = new StackTerrain(Kind.WATER, i);
	}

	private StackTerrain(Kind kind, int i) {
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
		/** Neighbor of {@link IMapCell.Chasm}. */
		@SuppressWarnings("hiding") CHASM_NEIGHBOR,
		/** Grass */
		GRASS, @SuppressWarnings("hiding") GRAVAS,
		/** Lava */
		LAVA,
		/** Lava */
		MUD,
		/** Shallow water */
		SHALLOW_WATER,
		/** A tomb */
		@SuppressWarnings("hiding") TOMB,
		/** Deep water */
		WATER;
	}

}
