package com.hgames.core.level.specialroom;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public interface SpecialRoomCreator<T> {

	/**
	 * @param input
	 * @return The special room created, or null.
	 */
	public /* @Nullable */ SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input);

	/**
	 * @return The kind of room that {@code this} creates.
	 */
	public SpecialRoomKind getSpecialRoomKind();

	public SpecialRoomZoneRequest getSpecialZoneKind();
}
