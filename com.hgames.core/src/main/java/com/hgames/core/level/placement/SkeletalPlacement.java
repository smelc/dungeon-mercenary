package com.hgames.core.level.placement;

import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class SkeletalPlacement {

	protected final Level<?> level;
	protected final /* @Nullable */ ILevelBuildingInstructions instructions;
	protected final RNG stable;
	protected final RNG detail;

	public SkeletalPlacement(Level<?> level, ILevelBuildingInstructions instructions, RNG stable, RNG detail) {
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
}
