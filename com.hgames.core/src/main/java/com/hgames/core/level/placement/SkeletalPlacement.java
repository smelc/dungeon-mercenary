package com.hgames.core.level.placement;

import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class SkeletalPlacement<I extends ILevelIdentifier> {

	protected final Level<I, ?> level;
	protected final /* @Nullable */ ILevelBuildingInstructions instructions;
	protected final IRNG stable;
	protected final IRNG detail;

	public SkeletalPlacement(Level<I, ?> level, ILevelBuildingInstructions instructions, IRNG stable, IRNG detail) {
		this.level = level;
		this.instructions = instructions;
		this.stable = stable;
		this.detail = detail;
	}

	/**
	 * @param zone_
	 *            The zone containing {@code coord} or null if to be determined
	 *            (please avoid it).
	 * @param coord
	 * @param dirs
	 * @return Whether {@code coord} is adjacent to a coord that is not in
	 *         {@code zone}, via {@code dirs}.
	 */
	public boolean adjacentToAnotherZone(/* @Nullable */ Zone zone_, Coord coord, Direction[] dirs) {
		final Dungeon dungeon = level.getMapService().getDungeon();
		final Zone zone = zone_ == null ? dungeon.findRoomOrCorridorContaining(coord) : zone_;
		for (Direction dir : dirs) {
			final Zone neighbor = dungeon.findRoomOrCorridorContaining(coord.translate(dir));
			if (neighbor != null && neighbor != zone)
				return true;
		}
		return false;
	}

	protected boolean adjacentToDoor(Coord c, Direction[] dirs) {
		for (Direction dir : dirs) {
			final IMapCell neighbor = level.getMapCellAt(c.translate(dir));
			if (neighbor != null && UnsafeMapCell.hasDoor(neighbor))
				return true;
		}
		return false;
	}
}
