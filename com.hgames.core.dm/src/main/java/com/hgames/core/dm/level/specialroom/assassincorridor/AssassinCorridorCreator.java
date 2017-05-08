package com.hgames.core.dm.level.specialroom.assassincorridor;

import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.core.dm.level.specialroom.SpecialRoomZoneRequest;

import squidpony.squidgrid.zone.Zone;

/**
 * @author smelC
 */
public class AssassinCorridorCreator extends AbstractSpecialRoomCreator {

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.ASSASSIN_CORRIDOR;
	}

	@Override
	public SpecialRoomZoneRequest getSpecialZoneKind() {
		return SpecialRoomZoneRequest.CORRIDOR;
	}

	@Override
	protected int minRoomSize() {
		return 5;
	}

	@Override
	protected int maxRoomSize() {
		return 16;
	}

	@Override
	protected int getOccurencesBound() {
		return 1;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		// TODO Auto-generated method stub
		return null;
	}

}
