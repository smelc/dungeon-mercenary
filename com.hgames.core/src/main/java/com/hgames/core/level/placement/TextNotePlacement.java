package com.hgames.core.level.placement;

import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class TextNotePlacement<I extends ILevelIdentifier> extends InRoomPlacement<I, TextNote> {

	public TextNotePlacement(Level<I, ?> level, ILevelBuildingInstructions instructions, IRNG stable, IRNG detail) {
		super(level, instructions, stable, detail);
	}

	@Override
	public List<Coord> withinZone(Zone room) {
		return room.getExternalBorder();
	}

	@Override
	public boolean place(Coord coord, TextNote tn, boolean dry) {
		final IMapCell mc = level.getMapCellAt(coord);
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			if (!wall.isVanilla())
				/* Don't replace another non standard walls */
				return false;
			if (!dry) {
				level.set(coord.x, coord.y, tn);
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	@Override
	protected boolean placeAllCanReuseRoom() {
		/* Not dangerous */
		return true;
	}

}
