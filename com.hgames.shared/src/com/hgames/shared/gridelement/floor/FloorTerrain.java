package com.hgames.shared.gridelement.floor;

import java.io.Serializable;

import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.gridelement.IMapCell.Floor;

/**
 * Terrain that is on a {@link IMapCell.Floor}.
 * 
 * <p>
 * Instances of this class are immutable.
 * </p>
 * 
 * @author smelC
 */
public class FloorTerrain implements IFGColorProvider, Serializable {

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

	public static final FloorTerrain CHASM_NEIGHBOR = new FloorTerrain(Kind.CHASM_NEIGHBOR, 0);

	public static final FloorTerrain[] GRASSES;

	public static final FloorTerrain GRAVAS = new FloorTerrain(Kind.GRAVAS, 0);

	public static final FloorTerrain TOMB = new FloorTerrain(Kind.TOMB, 0);

	public static final FloorTerrain[] SHALLOW_WATERS = new FloorTerrain[5];
	public static final FloorTerrain[] WATERS = new FloorTerrain[SHALLOW_WATERS.length];

	private static final long serialVersionUID = -3727801529660622831L;

	static {
		GRASSES = new FloorTerrain[10];
		for (int i = 0; i < GRASSES.length; i++)
			GRASSES[i] = new FloorTerrain(Kind.GRASS, i);
		for (int i = 0; i < SHALLOW_WATERS.length; i++)
			SHALLOW_WATERS[i] = new FloorTerrain(Kind.SHALLOW_WATER, i);
		for (int i = 0; i < WATERS.length; i++)
			WATERS[i] = new FloorTerrain(Kind.WATER, i);
	}

	private FloorTerrain(Kind kind, int i) {
		this.kind = kind;
		this.i = i;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.LIQUID_OR_PLANT;
	}

	@Override
	public Object toFGColorProvider() {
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
		/* FIXME CH RENAME ME INTO DEEP_WATER */
		WATER;
	}

}
