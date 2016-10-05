package com.hgames.shared.level;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.wall.Altar;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * Container for cells affected by perlin noise, because they are close to an
 * altar.
 * 
 * @author smelC
 */
public class AltarAffectedPerlinCells implements Serializable {

	public final PatternKind pk;
	/** Where is the altar */
	public final Coord center;
	public final Altar altar;

	private transient Set<Coord> affecteds;

	private static final long serialVersionUID = 2166820106624843094L;

	AltarAffectedPerlinCells(PatternKind pk, Coord center, Altar altar) {
		this.pk = pk;
		this.center = center;
		this.altar = altar;
	}

	public Set<Coord> getAffectedCells() {
		if (altar.isActive()) {
			if (affecteds == null)
				this.affecteds = computeAffecteds(pk, center);
			return this.affecteds;
		} else
			return Collections.emptySet();
	}

	public boolean affectedsAreValidIn(IGridConfiguration config, char[][] rawMap) {
		for (Coord affected : getAffectedCells()) {
			if (!DungeonUtility.inLevel(rawMap, affected))
				return false;
			final char c = rawMap[affected.x][affected.y];
			if (!validForAltar(config, c))
				return false;
		}
		return true;
	}

	@Override
	public String toString() {
		return pk + " pattern around " + center + "[" + altar + "]";
	}

	/**
	 * @author smelC
	 */
	public static enum PatternKind {
		CROSS, SQUARE, X,
	}

	public static boolean validForAltar(IGridConfiguration config, char c) {
		switch (config.interpret(c)) {
		case EMPTY:
			return true;
		case CHASM:
		case DOOR:
		case GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
		case WATER:
			return false;
		}
		throw Utils.newUnmatchedISE(config.interpret(c));
	}

	private static Set<Coord> computeAffecteds(PatternKind pk, Coord center) {
		final Set<Coord> result = new HashSet<>(5);
		result.add(center);
		switch (pk) {
		case CROSS:
		case X:
			for (Direction dir : pk == PatternKind.X ? Direction.DIAGONALS : Direction.CARDINALS) {
				Coord d = center.translate(dir);
				result.add(d);
				d = d.translate(dir);
				result.add(d);
			}
			break;
		case SQUARE: {
			for (Direction d : Direction.values())
				result.add(center.translate(d));
		}
		}
		return result;
	}

}
