package com.hgames.core.level.specialroom;

/**
 * The kind of zones that a {@link SpecialRoomCreator} needs.
 * 
 * @author smelC
 */
public enum SpecialRoomZoneRequest {
	/** Zones returned by {@code ZOIComputer.getSpecialRooms()} */
	CLASSICAL,
	/** Corridors */
	CORRIDOR;
}
