package com.hgames.core.level.placement;

import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class StatuePlacement<I extends ILevelIdentifier> extends InRoomPlacement<I, Statue> {

	private EnumSet<Wall.WallKind> allowedNeighbors = null;

	public StatuePlacement(Level<I, ?> level, ILevelBuildingInstructions instructions, IRNG stable, IRNG detail) {
		super(level, instructions, stable, detail);
	}

	/**
	 * Record that {@code wk} is an allowed neighbor to statues.
	 * 
	 * @param wk
	 */
	public void addAllowedNeighbor(Wall.WallKind wk) {
		if (allowedNeighbors == null)
			allowedNeighbors = EnumSet.noneOf(Wall.WallKind.class);
		allowedNeighbors.add(wk);
	}

	public void clearAllowedNeighbors() {
		if (allowedNeighbors != null)
			allowedNeighbors.clear();
	}

	@Override
	protected List<Coord> withinZone(Zone room) {
		return room.getInternalBorder();
	}

	@Override
	public boolean place(Coord coord, Statue statue, boolean dry) {
		final IMapCell mc = level.getMapCellAt(coord);
		if (mc == null)
			return false;
		final Dungeon dungeon = level.getMapService().getDungeon();
		for (Direction dir : Direction.OUTWARDS) {
			final Coord next = coord.translate(dir);
			final IMapCell neighbor = level.getMapCellAt(next);
			if (neighbor == null)
				/* On the map's edge, it's okay */
				continue;
			switch (neighbor.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				continue;
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) neighbor;
				if (allowedNeighbors == null && !wall.isVanilla()) {
					/* Do not place statue next to non standard wall */
					return false;
				}
				if (allowedNeighbors != null && !allowedNeighbors.contains(wall.getWallKind())) {
					/* Disallowed */
					return false;
				}
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(neighbor);
		}

		switch (mc.getMapCellKind()) {
		case CHASM:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAnyAttribute() || floor.hasWalker())
				return false;
			final FloorTerrain ft = floor.getLiquidOrPlant();
			if (ft != null) {
				switch (ft.kind) {
				case BENCH:
				case CHASM_NEIGHBOR:
				case DEEP_WATER:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					/* Don't want to replace those with a statue */
					return false;
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
					break;
				}
			}
			break;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			if (!wall.isVanilla()) {
				/* Do not replace a non standard wall */
				return false;
			}
		}

		final Zone zone = dungeon.findRoomOrCorridorContaining(coord);
		if (zone == null) {
			assert false;
			Global.errLog(Tags.GENERATION, "Cannot find room in which statue should be placed: " + statue);
			return false;
		}

		if (adjacentToAnotherZone(zone, coord, Direction.OUTWARDS))
			/* We don't want a statue to be at the border of two zones */
			return false;

		if (!dry) {
			/* This call sets the cell's background to the pedestal color */
			/* It also sets the statue's coordinate and the underlying animate's level */
			level.set(coord.x, coord.y, statue);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION,
						"Placing " + (statue.canCrackEasily() ? "unstable" : "stable") + " statue at " + coord);
		}

		assert dry || statue.toCoord().equals(coord);
		assert dry || statue.getAnimate().getLevel() == level;

		return true;
	}

	@Override
	protected boolean placeAllCanReuseRoom() {
		/* Why not */
		return true;
	}

}
