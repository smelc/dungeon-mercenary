package com.hgames.core.level.specialroom.priestsinvoking;

import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.level.Level;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.BaseSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

public final class PriestsInvokingRoomCreator<I extends ILevelIdentifier, T> extends BaseSpecialRoomCreator<I, T> {

	/** true for 5, false for cardinal, null if not set yet */
	private /*@Nullable*/ Boolean pattern;

	public PriestsInvokingRoomCreator() {
	}

	@Override
	public SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate, int callIdx) {
		assert callIdx == 0;
		final Coord center = candidate.getCenter();
		if (!candidate.contains(center)) return null;
		final boolean foundPattern = findPattern(input, candidate, center);
		/* Check */
		if (!foundPattern) return null;
		assert pattern != null;
		/* Commit */
		installPattern(input, center);
		return new SpecialRoomCreatorResult<I, T>(candidate, true, true, null, null);
	}

	@Override public int minRoomSize() { return 9; }
	@Override public int maxRoomSize() { return Integer.MAX_VALUE; }
	@Override public QuestKind getQuestKind() { return QuestKind.PRIESTS_INVOKING; }
	@Override public SpecialRoomKind getSpecialRoomKind() { return SpecialRoomKind.PRIESTS_INVOKING; }

	private boolean appropriate(Zone candidate, Level<I, ?> level, Coord c) {
		if (!candidate.contains(c)) return false;
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) return false;
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAnyAttribute()) return false;
			if (floor.hasWalker())       return false;
			if (floor.decal != null)     return false;
			final FloorTerrain terrain = floor.getLiquidOrPlant();
			if (terrain != null) {
				switch (terrain.kind) {
				case GRASS: case HIGH_GRASS:
					/* Accepted */
					break;
				case BENCH: case CHASM_NEIGHBOR: case DEEP_WATER:
				case GRAVAS: case LAVA: case MUD:
				case SHALLOW_WATER: case TOMB:
					/* Ruled out */
					return false;
				}
			}
			assert floor.isSafe();
			/* Success */ return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void installPattern(SpecialRoomCreatorInput<I> input, Coord center) {
		final Level<I, ?> level = input.getLevel();
		setDecal(level.getMapCellAt(center), Tile.DECAL_1);
		final Direction[] dirs = pattern.booleanValue() ? Direction.DIAGONALS : Direction.CARDINALS;
		for (Direction dir : dirs)
			setDecal(level.getMapCellAt(center.translate(dir)), Tile.DECAL_0);
	}

	private boolean findPattern(SpecialRoomCreatorInput<I> input, Zone candidate, Coord center) {
		return findPattern(input, candidate, center, true) || findPattern(input, candidate, center, false) ;
	}

	private boolean findPattern(SpecialRoomCreatorInput<I> input, Zone candidate, Coord center,
			boolean fiveOrCardinals) {
		pattern = null;
		final Level<I, ?> level = input.getLevel();
		if (!appropriate(candidate, level, center)) return false;
		final Direction[] dirs = fiveOrCardinals ? Direction.DIAGONALS : Direction.CARDINALS;
		for (Direction dir : dirs) {
			if (!appropriate(candidate, level, center.translate(dir))) return false;
		}
		pattern = Boolean.valueOf(fiveOrCardinals);
		return true;
	}

	private void setDecal(IMapCell mc, Tile decal1) {
		final IMapCell.Floor floor = (IMapCell.Floor) mc;
		assert floor.decal == null;
		floor.decal = decal1;
	}

}
