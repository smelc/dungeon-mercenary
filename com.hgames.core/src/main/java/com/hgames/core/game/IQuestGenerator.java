package com.hgames.core.game;

import java.io.Serializable;
import java.util.Map;

import com.hgames.core.level.QuestKind;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public interface IQuestGenerator<I extends ILevelIdentifier> extends Serializable {

	/**
	 * @param depth
	 * @return A null multiset iff {@link Level#STARTING_DEPTH} has been fiddled.
	 */
	public /* @Nullable */ EnumMultiset<QuestKind> getQuests(I depth);

	/**
	 * @param depth
	 * @param dones
	 *            A subset of the quests returned by the previous call to
	 *            {@link #getQuests(int)} for the same {@code depth}.
	 */
	public void questsDone(I depth, EnumMultiset<QuestKind> dones);

	/** @return All quests honored so far, by depth */
	public Map<I, EnumMultiset<QuestKind>> getDones();

	public void reinit(HTitle<I> title);
}
