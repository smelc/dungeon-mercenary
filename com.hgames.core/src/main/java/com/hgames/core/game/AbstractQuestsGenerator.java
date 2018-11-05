package com.hgames.core.game;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.level.QuestKind;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

public abstract class AbstractQuestsGenerator<I extends ILevelIdentifier> implements IQuestGenerator<I>, Serializable {

	/** This map is complete w.r.t. to the list of all levels */
	protected final Map<I, EnumMultiset<QuestKind>> todos;

	protected final Map<I, EnumMultiset<QuestKind>> dones;

	private static final long serialVersionUID = 4854314687915658852L;

	protected AbstractQuestsGenerator(HTitle<I> title, IRNG rng) {
		this.todos = new HashMap<I, EnumMultiset<QuestKind>>();
		this.dones = new HashMap<I, EnumMultiset<QuestKind>>();

		final EnumMultiset<QuestKind> grandMix = EnumMultiset.noneOf(QuestKind.class);

		for (I depth : title.getAllLevelIDs()) {
			final EnumMultiset<QuestKind> atThisDepth = EnumMultiset.noneOf(QuestKind.class);
			todos.put(depth, atThisDepth);
			for (QuestKind qk : QuestKind.values()) {
				final int proba = questProbability(grandMix, atThisDepth, depth, qk);
				assert 0 <= proba;
				if (0 == proba)
					continue;
				final int maxInLevel = qk.maxInLevel();
				assert 1 <= maxInLevel;
				final boolean supportsMany = 1 < proba; // i.e. roll can fail
				int qdones = 0;
				while (qdones < maxInLevel) {
					final int roll = rng.nextInt(proba);
					if (roll == 0) {
						atThisDepth.add(qk);
						grandMix.add(qk);
						qdones++;
						if (!supportsMany)
							break;
					} else
						break;
				}
				if (1 <= qdones && Global.DEBUG)
					Global.infoLog(Tags.GENERATION,
							"Requesting quest " + qk + " " + qdones + " times at depth " + depth);
			}
		}
	}

	@Override
	public final EnumMultiset<QuestKind> getQuests(I depth) {
		return todos.get(depth);
	}

	@Override
	public final void questsDone(I depth, EnumMultiset<QuestKind> donesAtLevel) {
		{
			/* Record in #dones */
			EnumMultiset<QuestKind> record = dones.get(depth);
			if (record == null) {
				record = EnumMultiset.noneOf(QuestKind.class);
				dones.put(depth, record);
			}
			record.union(donesAtLevel);
		}

		/* Proceed with forwarding for misses */

		final EnumMultiset<QuestKind> objective = todos.get(depth);
		if (objective == null)
			return;
		{
			if (Global.DEBUG) {
				for (QuestKind done : donesAtLevel.keySet()) {
					final int count = donesAtLevel.count(done);
					assert 0 < count;
					Global.infoLog(Tags.QUESTS,
							"Generated " + done + " quest" + (1 < count ? " (x" + count + ")" : ""));
				}
			}
		}

		final I nextDepth = getNextDepth(depth);
		if (nextDepth == null) /* The last depth */ return;
		final EnumMultiset<QuestKind> nexts = todos.get(nextDepth);
		if (nexts == null) { assert false; return; }
		final EnumMultiset<QuestKind> misseds = EnumMultiset.copyOf(objective, QuestKind.class);
		misseds.minus(donesAtLevel);
		if (misseds.isEmpty())
			return;
		for (QuestKind qk : misseds.keySet()) {
			final int count = misseds.count(qk);
			assert 0 < count;
			if (missShouldBePropagatedDownward(qk, nextDepth)) {
				final int maxAdd = qk.maxInLevel() - nexts.count(qk);
				final int add = Math.min(maxAdd, count);
				nexts.multiAdd(qk, add);
				assert nexts.count(qk) <= qk.maxInLevel();
			}
		}
	}

	@Override
	public final Map<I, EnumMultiset<QuestKind>> getDones() {
		return dones;
	}

	protected abstract /*@Nullable*/ I getNextDepth(I depth);


	/**
	 * @param grandMix
	 * 			A set recording all quests generated so far
	 * @param atThisDepth 
	 * 			A set recording quests in this level
	 * @param depth_
	 * @param qk
	 * @return The probability of {@code qk} at {@code depth_}. Success is 0 on {@code qk}.
	 */
	protected abstract int questProbability(EnumMultiset<QuestKind> grandMix, EnumMultiset<QuestKind> atThisDepth, I depth_, QuestKind qk);

	protected abstract boolean missShouldBePropagatedDownward(QuestKind qk, I downwardDepth_);
}
