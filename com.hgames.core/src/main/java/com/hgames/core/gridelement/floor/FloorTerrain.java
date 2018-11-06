package com.hgames.core.gridelement.floor;

import java.io.Serializable;
import java.util.EnumSet;

import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.lib.Exceptions;

/**
 * Terrain that is on a {@link com.hgames.core.gridelement.IMapCell.Floor}.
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
	 * <li>For grass, it goes from 0 (inclusive) to 9 (inclusive); the larger the
	 * it, the more trampled under foot the grass is.</li>
	 * <li>For water, it goes from 0 (inclusive) to 4 (inclusive), indicating
	 * different colors.</li>
	 * </ul>
	 */
	public final int i;

	public static final FloorTerrain BENCH = new FloorTerrain(Kind.BENCH, 0);

	public static final FloorTerrain CHASM_NEIGHBOR = new FloorTerrain(Kind.CHASM_NEIGHBOR, 0);

	public static final FloorTerrain[] GRASSES;
	public static final FloorTerrain[] HIGH_GRASSES;

	public static final FloorTerrain GRAVAS = new FloorTerrain(Kind.GRAVAS, 0);

	public static final FloorTerrain TOMB = new FloorTerrain(Kind.TOMB, 0);

	public static final FloorTerrain[] SHALLOW_WATERS = new FloorTerrain[5];
	public static final FloorTerrain[] WATERS = new FloorTerrain[SHALLOW_WATERS.length];

	public static final EnumSet<FloorTerrain.Kind> GRASSES_KINDS;

	private static final long serialVersionUID = -3727801529660622831L;

	static {
		GRASSES = new FloorTerrain[10];
		for (int i = 0; i < GRASSES.length; i++)
			GRASSES[i] = new FloorTerrain(Kind.GRASS, i);
		/* Must be half the length of 'GRASSES' */
		HIGH_GRASSES = new FloorTerrain[5];
		for (int i = 0; i < HIGH_GRASSES.length; i++)
			HIGH_GRASSES[i] = new FloorTerrain(Kind.HIGH_GRASS, i);
		for (int i = 0; i < SHALLOW_WATERS.length; i++)
			SHALLOW_WATERS[i] = new FloorTerrain(Kind.SHALLOW_WATER, i);
		for (int i = 0; i < WATERS.length; i++)
			WATERS[i] = new FloorTerrain(Kind.DEEP_WATER, i);

		GRASSES_KINDS = EnumSet.noneOf(Kind.class);
		for (Kind k : Kind.values()) {
			switch (k) {
			case GRASS:
			case HIGH_GRASS:
				GRASSES_KINDS.add(k);
				continue;
			case BENCH:
			case CHASM_NEIGHBOR:
			case DEEP_WATER:
			case GRAVAS:
			case LAVA:
			case MUD:
			case SHALLOW_WATER:
			case TOMB:
				continue;
			}
			throw Utils.newUnmatchedISE(k);
		}
	}

	private FloorTerrain(Kind kind, int i) {
		this.kind = kind;
		this.i = i;
	}

	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		switch (kind) {
		case BENCH:
			stack.push(Tile.BENCH, cdc.awareImmobileAffected());
			return;
		case CHASM_NEIGHBOR:
			// Not tracked
			return;
		case DEEP_WATER:
			stack.push(Tile.WATER_DEEP, false);
			return;
		case GRASS:
			stack.push(Tile.GRASS, false);
			return;
		case GRAVAS:
			stack.push(Tile.GRAVAS, false);
			return;
		case HIGH_GRASS:
		case LAVA:
		case MUD:
			// (MISSING-TILE)
			return;
		case SHALLOW_WATER:
			stack.push(Tile.WATER_SHALLOW, false);
			return;
		case TOMB:
			stack.push(Tile.TOMB, cdc.awareImmobileAffected());
			return;
		}
		throw Exceptions.newUnmatchedISE(kind);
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
		/** Benchs */
		@SuppressWarnings("hiding")
		BENCH,
		/**
		 * Neighbor of {@link com.hgames.core.gridelement.IMapCell.Chasm}.
		 */
		@SuppressWarnings("hiding")
		CHASM_NEIGHBOR,
		/** Grass */
		GRASS,
		/** Gravas */
		@SuppressWarnings("hiding")
		GRAVAS,
		/** High grass */
		HIGH_GRASS,
		/** Lava */
		LAVA,
		/** Lava */
		MUD,
		/** Shallow water */
		SHALLOW_WATER,
		/** A tomb */
		@SuppressWarnings("hiding")
		TOMB,
		/** Deep water */
		DEEP_WATER;

		public boolean isSafe() {
			switch (this) {
			case BENCH:
			case CHASM_NEIGHBOR:
			case GRASS:
			case GRAVAS:
			case HIGH_GRASS:
			case MUD:
			case SHALLOW_WATER:
			case TOMB:
				return true;
			case DEEP_WATER:
			case LAVA:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

}
