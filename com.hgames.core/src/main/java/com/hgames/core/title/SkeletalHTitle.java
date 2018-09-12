package com.hgames.core.title;

import java.util.Collection;
import java.util.List;

import com.hgames.core.achievements.Achievement;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.item.foundry.SilLikeFoundry;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.SilLikeMonstersFactory;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;
import com.hgames.rhogue.title.SkeletalTitle;

/**
 * @author smelC
 */
public abstract class SkeletalHTitle<I extends ILevelIdentifier> extends SkeletalTitle<I> implements HTitle<I> {

	protected final boolean ascii;
	protected final Foundry foundry;
	protected final HMonstersFactory hatchery;

	/**
	 * @param ascii
	 *            Whether the backend is ASCII or pixels
	 */
	protected SkeletalHTitle(boolean ascii) {
		this.ascii = ascii;
		this.foundry = new SilLikeFoundry();
		this.hatchery = new SilLikeMonstersFactory(foundry);
	}

	@Override
	public final void addConnections2(I levelID, boolean beforeOrAfter, Collection<I> acc) {
		final List<I> buf = Lists.<I>newArrayList();
		/* Put connections at distance 1 in 'buf' */
		addConnections(levelID, beforeOrAfter, buf, !beforeOrAfter);
		final int sz = buf.size();
		/* Put connections at distance 2 in 'acc' */
		for (int i = 0; i < sz; i++) {
			final I atD1 = buf.get(i);
			addConnections(atD1, beforeOrAfter, acc, !beforeOrAfter);
		}
	}

	@Override
	public final Foundry getFoundry() {
		return foundry;
	}

	@Override
	public HMonstersFactory getHatchery() {
		return hatchery;
	}

	@Override
	public final boolean hasGameJoltAchievements() {
		for (Achievement a : Achievement.values()) {
			if (achievementToGameJoltTrophyID(a) != null)
				/* An achievement is mapped */
				return true;
		}
		return false;
	}

	@Override
	public final boolean hasKongregateAchievements() {
		for (Achievement a : Achievement.values()) {
			if (getKongregateStatName(a) != null)
				/* An achievement is mapped */
				return true;
		}
		return false;
	}

	@Override
	public boolean showItemCharacter() {
		return ascii;
	}

	@Override
	public final boolean showsInfoPanel() {
		return !useBriefMessages();
	}

	@Override
	public final boolean showsInventoryBar() {
		return !showsPermanentInventoryPanel();
	}

	@Override
	public final boolean showsPermanentInventoryPanel() {
		return ascii;
	}

	@Override
	public final boolean stackItemsInInventoryBar() {
		return false;
	}

	@Override
	public boolean supportsAchievement(Achievement a) {
		final int depth = a.depth();
		return depth < 0 || this instanceof LinearTitle;
	}

	@Override
	public boolean supportsHelp() {
		// Because help is unavailable in BriefMessages
		return !useBriefMessages();
	}

	@Override
	public final boolean useClasses() {
		// Because classes descriptions is unavailable in BriefMessages
		return !useBriefMessages();
	}

	@Override
	public final boolean useRust() {
		return ascii;
	}

	@Override
	public final boolean useVerticalStatusPanel() {
		return !ascii;
	}

	@Override
	public boolean useWorldMap() {
		return !useClasses();
	}
}
