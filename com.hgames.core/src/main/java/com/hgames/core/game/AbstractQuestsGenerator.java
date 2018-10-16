package com.hgames.core.game;

import com.hgames.core.level.QuestKind;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.level.ILevelIdentifier;

public abstract class AbstractQuestsGenerator<I extends ILevelIdentifier> implements IQuestGenerator<I> {

	/**
	 * @param grandMix
	 * 			A set recording all quests generated so far
	 * @param depth_
	 * @param qk
	 * @return The probability of {@code qk} at {@code depth_}
	 */
	protected abstract int questProbability(EnumMultiset<QuestKind> grandMix, I depth_, QuestKind qk);

}
