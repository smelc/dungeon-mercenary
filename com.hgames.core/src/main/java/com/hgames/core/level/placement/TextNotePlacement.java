package com.hgames.core.level.placement;

import java.util.List;

import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class TextNotePlacement extends InRoomPlacement<TextNote> {

	public TextNotePlacement(Level<?> level, ILevelBuildingInstructions instructions, RNG stable, RNG detail) {
		super(level, instructions, stable, detail);
	}

	@Override
	protected List<Coord> withinZone(Zone room) {
		return room.getExternalBorder();
	}

	@Override
	protected boolean place(Coord coord, TextNote t, boolean dry) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	protected boolean placeAllCanReuseRoom() {
		// TODO Auto-generated method stub
		return false;
	}

}
