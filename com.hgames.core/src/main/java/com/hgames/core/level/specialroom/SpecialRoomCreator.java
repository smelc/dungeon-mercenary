package com.hgames.core.level.specialroom;

import java.util.List;

import com.hgames.core.level.QuestKind;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;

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

	/**
	 * @return This creator's priority. The smallest priority is 0. It means this
	 *         creator will be executed before other creators. If this creator
	 *         doesn't care being executed first, return {@link Integer#MAX_VALUE}.
	 */
	public int priority();

	/**
	 * @param depth
	 * @return The identifier used by this room creator
	 *         ({@link DelegatingRoomGenerator#getIdentifier()}), or anything
	 *         negative if none.
	 * 
	 *         <p>
	 *         If this method returns something relevant, and
	 *         {@link DungeonGenerator} is unavailable (text map); this creator is
	 *         doomed to fail.
	 *         </p>
	 * 
	 *         <p>
	 *         This avoids passing such rooms to other creators, and dually makes
	 *         this generator only receive such rooms.
	 *         </p>
	 */
	public int getRoomGeneratorIdentifier(int depth);

}
