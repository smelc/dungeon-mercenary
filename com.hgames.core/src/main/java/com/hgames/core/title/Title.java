package com.hgames.core.title;

import java.util.Collection;
import java.util.List;

import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * 
 * @param <I>
 */
public interface Title<I extends ILevelIdentifier> {

	/**
	 * Adds to {@code acc} all identifiers of levels that are connected to
	 * {@code levelID}.
	 * 
	 * @param levelID
	 * @param acc
	 */
	public void addConnections(I levelID, Collection<I> acc);

	/**
	 * @param levelID
	 * @return Whether such a level exists
	 */
	public boolean exists(I levelID);

	public List<I> getAllLevelIDs();

	public I getFirst();

	public TitleKind getKind();

	public String getName();

	/**
	 * @param levelID
	 * @return The next level, or null if none.
	 */
	// FIXME CH Remove me
	public /* @Nullable */ I getNext(I levelID);

	/**
	 * @return The game's acronym, such as "dm". May be used in filepaths so avoid
	 *         fancy stuff.
	 */
	public String getAcronym();

	/**
	 * @param levelID1
	 * @param levelID2
	 * @return Whether levelID1 is before levelID2 or is equal to it.
	 */
	public boolean isBefore(I levelID1, I levelID2);

	public boolean isLast(I levelID);

	/**
	 * @param levelID1
	 * @param levelID2
	 * @return Whether levelID1 is strictly before levelID2
	 */
	public boolean isStrictlyBefore(I levelID1, I levelID2);

}
