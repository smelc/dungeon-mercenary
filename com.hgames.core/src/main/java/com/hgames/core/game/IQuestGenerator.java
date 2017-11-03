package com.hgames.core.game;

import java.io.Serializable;

import com.hgames.core.level.IQuest.QuestKind;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public interface IQuestGenerator extends Serializable {

	/**
	 * @param depth
	 */
	public EnumMultiset<QuestKind> getQuests(int depth);

	/**
	 * @param depth
	 * @param dones
	 *            A subset of the quests returned by the previous call to
	 *            {@link #getQuests(int)} for the same {@code depth}.
	 */
	public void questsDone(int depth, EnumMultiset<QuestKind> dones);

}
