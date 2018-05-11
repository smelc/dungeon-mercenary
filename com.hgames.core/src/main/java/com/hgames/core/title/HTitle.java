package com.hgames.core.title;

import java.util.Collection;

import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.Title;

/**
 * @author smelC
 * 
 * @param <I>
 */
public interface HTitle<I extends ILevelIdentifier> extends Title<I> {

	/**
	 * Adds to {@code acc} all identifiers of levels that are connected to
	 * {@code levelID}.
	 * 
	 * @param levelID
	 * @param acc
	 */
	public void addConnections(I levelID, Collection<I> acc);

	public I getFirst();

	public TitleKind getKind();

	/**
	 * @param levelID
	 * @return The next level, or null if none.
	 */
	// FIXME CH Remove me
	public /* @Nullable */ I getNext(I levelID);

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
