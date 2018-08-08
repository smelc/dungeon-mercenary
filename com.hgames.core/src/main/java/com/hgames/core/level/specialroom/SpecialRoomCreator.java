package com.hgames.core.level.specialroom;

import com.hgames.core.level.QuestKind;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
public interface SpecialRoomCreator<I extends ILevelIdentifier, T> {

	/**
	 * This method is iteratively called, on all rooms provided by {@code input},
	 * that fits {@code this}'s constraints
	 * 
	 * @param input
	 * @param candidate
	 *            A room that fits {@code this}' constraints
	 * @param callIdx
	 *            The index of the call. 0 at first, then 1 if a room is returned
	 *            and {@link SpecialRoomCreatorResult#requiresAnotherRoom()} holds,
	 *            etc.
	 * @return The created room, or null to continue.
	 */
	public abstract SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx);

	/** @return The minimum room size that this creator requests. */
	public int minRoomSize();

	/** @return The maximum room size that this creator requests. */
	public int maxRoomSize();

	/** @return The quest for which this creator applies, or null */
	public /* @Nullable */ QuestKind getQuestKind();

	/** @return The kind of room that {@code this} creates. */
	public SpecialRoomKind getSpecialRoomKind();

	/**
	 * @param result
	 *            The result that this creator returned before in its call to
	 *            {@link #create(SpecialRoomCreatorInput, Zone, int)}.
	 * @param failingSuccessor
	 *            The successor that this specified in
	 *            {@link SpecialRoomCreatorResult#getNextCreator()} and which
	 *            failed.
	 * @return Whether the failure could be handled
	 */
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor);

	public boolean usesRoomsOrCorridors();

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
	public int getRoomGeneratorIdentifier(I depth);

	/**
	 * @return Whether to fallback to watermark less rooms if creation fails. Only
	 *         applies when {@link #usesRoomsOrCorridors()} holds and
	 *         {@link #getRoomGeneratorIdentifier(int)} is >= 0.
	 */
	public boolean fallbackToWatermarkLessRooms();

	/**
	 * @return Whether this creator should be removed. Some creators remark early on
	 *         that they aren't fitted for the current level and use this to avoid
	 *         useless search.
	 */
	public boolean shouldBeRemoved();

}
