package com.hgames.core.level.specialroom;

import java.util.List;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public interface SpecialRoomCreator<T> {

	/**
	 * @param input
	 * @return The special rooms created, or null.
	 */
	public /* @Nullable */ List<SpecialRoomCreatorResult<T>> create(SpecialRoomCreatorInput input);

	/**
	 * @return The kind of room that {@code this} creates.
	 */
	public SpecialRoomKind getSpecialRoomKind();

	public SpecialRoomZoneRequest getSpecialZoneKind();
}
