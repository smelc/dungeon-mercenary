package com.hgames.core.title;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.level.Level;
import com.hgames.lib.Ints;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;
import com.hgames.rhogue.title.SkeletalTitle;

/**
 * The implementation of {@link HTitle} for Dungeon Mercenary.
 * 
 * @author smelC
 */
public final class DMTitle extends SkeletalTitle<IntegerLevelIdentifier>
		implements HTitle<IntegerLevelIdentifier>, LinearTitle<IntegerLevelIdentifier> {

	/**
	 * References to this field should only be added when switching on the current
	 * title. No new direct acess should be added.
	 */
	public static final DMTitle INSTANCE = new DMTitle();

	private final List<IntegerLevelIdentifier> allLevelIDs;

	public DMTitle() {
		this.allLevelIDs = new ArrayList<IntegerLevelIdentifier>((Level.MAX_DEPTH - Level.STARTING_DEPTH) + 1);
		for (int i = Level.STARTING_DEPTH; i <= Level.MAX_DEPTH; i++)
			this.allLevelIDs.add(IntegerLevelIdentifier.get(Integer.valueOf(i)));
	}

	@Override
	public void addConnections(IntegerLevelIdentifier levelID, boolean before, Collection<IntegerLevelIdentifier> acc,
			boolean after) {
		assert acc != null;
		final int depth = levelID.getDepth().intValue();
		if (before && Level.STARTING_DEPTH < depth)
			acc.add(IntegerLevelIdentifier.get(Integer.valueOf(depth - 1)));
		if (after && depth < Level.MAX_DEPTH)
			acc.add(IntegerLevelIdentifier.get(Integer.valueOf(depth + 1)));
	}

	@Override
	public boolean areConnected(IntegerLevelIdentifier levelID1, IntegerLevelIdentifier levelID2) {
		return Math.abs(levelID1.getDepth().intValue() - levelID2.getDepth().intValue()) <= 1;
	}

	@Override
	public boolean exists(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		return Ints.inInterval(1, depth, Level.MAX_DEPTH);
	}

	@Override
	public boolean destroyFallingFrom(IntegerLevelIdentifier levelID) {
		return isLast(levelID);
	}

	@Override
	public boolean fallIntoTheAbyss(IntegerLevelIdentifier levelID) {
		return isLast(levelID);
	}

	@Override
	public String getAcronym() {
		return "dm";
	}

	@Override
	public List<IntegerLevelIdentifier> getAllLevelIDs() {
		return allLevelIDs;
	}

	@Override
	public IntegerLevelIdentifier getFirst() {
		return IntegerLevelIdentifier.get(Integer.valueOf(1));
	}

	@Override
	public TitleKind getKind() {
		return TitleKind.DM;
	}

	@Override
	public String getName() {
		return "Dungeon Mercenary";
	}

	@Override
	public IntegerLevelIdentifier getNext(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		if (depth == Level.MAX_DEPTH)
			return null;
		assert depth < Level.MAX_DEPTH;
		return IntegerLevelIdentifier.get(Integer.valueOf(depth + 1));
	}

	@Override
	public /* @Nullable */ IntegerLevelIdentifier getPrevious(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		if (depth == Level.STARTING_DEPTH)
			return null;
		return IntegerLevelIdentifier.get(Integer.valueOf(depth - 1));
	}

	@Override
	public boolean isFirst(IntegerLevelIdentifier levelID) {
		return getFirst().equals(levelID);
	}

	@Override
	public boolean isLast(IntegerLevelIdentifier levelID) {
		return levelID.getDepth().intValue() == Level.MAX_DEPTH;
	}

	@Override
	public boolean isStrictlyBefore(IntegerLevelIdentifier levelID1, IntegerLevelIdentifier levelID2) {
		return levelID1.getDepth().intValue() < levelID2.getDepth().intValue();
	}

}
