package com.hgames.core.level.specialroom;

import java.util.List;

import com.hgames.core.level.IQuest.QuestKind;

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

	/** @return The quest for which this creator applies */
	public QuestKind getQuestKind();

	/**
	 * @return The kind of room that {@code this} creates.
	 */
	public SpecialRoomKind getSpecialRoomKind();

	public SpecialRoomZoneRequest getSpecialZoneKind();

}
