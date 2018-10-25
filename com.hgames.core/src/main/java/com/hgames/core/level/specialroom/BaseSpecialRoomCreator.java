package com.hgames.core.level.specialroom;

import com.hgames.rhogue.level.ILevelIdentifier;

/** A subclass of {@link AbstractSpecialRoomCreator} that fills holes with classical defaults */
public abstract class BaseSpecialRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return true;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int priority() {
		return Integer.MAX_VALUE;
	}

	@Override
	public int getRoomGeneratorIdentifier(ILevelIdentifier depth) {
		return -1;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return false;
	}

}
