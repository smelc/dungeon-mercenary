package com.hgames.core.dm.level.specialroom;

import squidpony.squidgrid.zone.Zone;

/**
 * @author smelC
 */
public class PrisonerSpecialRoom extends AbstractSpecialRoomCreator implements SpecialRoomCreator {

	@Override
	public int minRoomSize() {
		return 9;
	}

	@Override
	public int maxRoomSize() {
		return 16;
	}

	@Override
	protected int getOccurencesBound() {
		return 4;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.PRISONER_ROOM;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		return null;
	}

	@Override
	public SpecialRoomZoneRequest getSpecialZoneKind() {
		return SpecialRoomZoneRequest.CLASSICAL;
	}

}
