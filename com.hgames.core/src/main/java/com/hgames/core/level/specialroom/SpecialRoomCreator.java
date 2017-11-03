package com.hgames.core.level.specialroom;

/**
 * @author smelC
 */
// FIXME CH Rename me (SpecialAreaCreator?)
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
