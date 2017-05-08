package com.hgames.core.dm.level.specialroom;

/**
 * @author smelC
 */
public interface SpecialRoomCreator {

	/**
	 * @param input
	 * @return The special room created, or null.
	 */
	public /* @Nullable */ SpecialRoomCreatorResult create(SpecialRoomCreatorInput input);

	/**
	 * @return The kind of room that {@code this} creates.
	 */
	public SpecialRoomKind getSpecialRoomKind();

	public SpecialRoomZoneRequest getSpecialZoneKind();
}
