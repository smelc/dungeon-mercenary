package com.hgames.core.dungeonmercenary;

import java.util.HashMap;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.MudColors;
import com.hgames.core.color.UndeadDesolationGridColors;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.level.Level;
import com.hgames.core.level.QuestKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.RNG;

/**
 * The quests generator. All quests are generated at construction time so you
 * may call {@link #getQuests(int)} multiple time.
 * 
 * @author smelC
 */
class DMQuestGenerator implements IQuestGenerator {

	/** The classes of players */
	protected final EnumMultiset<com.hgames.core.player.Class> players;

	/** It is complete for {@link #getFirstDepth()}-{@link #getLastDepth()} */
	private final Map<Integer, EnumMultiset<QuestKind>> todos;

	// XXX CH Choose QUEEN or KING at the start, otherwise KING has less chances
	// to be generated.

	private static final long serialVersionUID = -7617979674387781469L;

	/**
	 * @param rng
	 */
	public DMQuestGenerator(RNG rng, EnumMultiset<com.hgames.core.player.Class> players) {
		this.players = players;
		this.todos = new HashMap<Integer, EnumMultiset<QuestKind>>();

		final int firstDepth = getFirstDepth();
		final int lastDepth = getLastDepth();

		final EnumMultiset<QuestKind> grandMix = EnumMultiset.noneOf(QuestKind.class);

		for (int depth = firstDepth; depth <= lastDepth; depth++) {
			final EnumMultiset<QuestKind> atThisDepth = EnumMultiset.noneOf(QuestKind.class);
			todos.put(depth, atThisDepth);
			for (QuestKind qk : QuestKind.values()) {
				final int proba = questProbability(grandMix, depth, qk);
				assert 0 <= proba;
				if (0 < proba) {
					final int roll = rng.nextInt(proba);
					if (roll == 0) {
						atThisDepth.add(qk);
						grandMix.add(qk);
					}
				}
			}
		}
	}

	@Override
	public EnumMultiset<QuestKind> getQuests(int depth) {
		return todos.get(depth);
	}

	@Override
	public void questsDone(int depth, EnumMultiset<QuestKind> dones) {
		final EnumMultiset<QuestKind> objective = todos.get(depth);
		if (objective == null) {
			assert false;
			return;
		}
		{
			if (Global.DEBUG) {
				for (QuestKind done : dones.keySet()) {
					final int count = dones.count(done);
					assert 0 < count;
					Global.infoLog(Tags.QUESTS,
							"Generated " + done + " quest" + (1 < count ? " (x" + count + ")" : ""));
				}
			}
		}
		final EnumMultiset<QuestKind> misseds = EnumMultiset.copyOf(objective, QuestKind.class);
		misseds.removeAll(dones);
		final EnumMultiset<QuestKind> nexts = todos.get(depth + 1);
		if (nexts == null)
			/* 'depth' is the last level, it's okay */
			return;
		if (misseds.isEmpty())
			return;
		for (QuestKind qk : misseds.keySet()) {
			final int count = misseds.count(qk);
			assert 0 < count;
			if (missShouldBePropagatedDownard(qk, depth + 1))
				nexts.multiAdd(qk, count);
		}
	}

	private static final int AC_MAX_DEPTH = UndeadDesolationGridColors.STARTING_DEPTH - 1;
	private static final int GK_MAX_DEPTH = 6;
	private static final int GQ_MAX_DEPTH = 5;
	private static final int PA_MAX_DEPTH = Level.MAX_DEPTH - 2;
	private static final int SW_MAX_DEPTH = MudColors.END_DEPTH;
	private static final int VC_MAX_DEPTH = UndeadDesolationGridColors.END_DEPTH;

	/**
	 * @param grandMix
	 *            Quests planned so far.
	 * @param depth
	 * @param qk
	 */
	private int questProbability(EnumMultiset<QuestKind> grandMix, int depth, QuestKind qk) {
		switch (qk) {
		case ABANDONED_THRONE_ROOM:
			return depth == 1 ? /* 100% */ 1 : 0;
		case ASSASSIN_CORRIDOR:
			if (grandMix.contains(QuestKind.ASSASSIN_CORRIDOR))
				return 0;
			if (Ints.inInterval(UndeadDesolationGridColors.STARTING_DEPTH - 2, depth, AC_MAX_DEPTH))
				/* 12% */
				return 8;
			else
				return 0;
		case CEMETERY:
			if (depth == 1)
				/* 100%, but there'll be no monsters */
				return 1;
			else if (depth == 4)
				/* 50% */
				return 2;
			else if (depth <= UndeadDesolationGridColors.END_DEPTH)
				/* 12% */
				return 8;
			else
				return 0;
		case CLOSING_ROOM_TRAP:
			if (depth == 1 || grandMix.contains(QuestKind.CLOSING_ROOM_TRAP))
				/* Don't lay traps to newcomers || don't repeat */
				return 0;
			/* 8% */
			return 12;
		case CRACKING_STATUE:
			if (grandMix.contains(QuestKind.CRACKING_STATUE))
				/* 3% */
				return 33;
			if (4 <= depth)
				/* 8 % */
				return 12;
			return 0;
		case GOBLIN_KING:
			if (grandMix.contains(QuestKind.GOBLIN_KING) || grandMix.contains(QuestKind.GOBLIN_QUEEN))
				/* No more */
				return 0;
			if (depth == 4)
				/* 25% */
				return 4;
			else if (depth == 5)
				/* 33% */
				return 3;
			else if (depth == GK_MAX_DEPTH)
				/* 25% */
				return 4;
			else
				return 0;
		case GOBLIN_QUEEN:
			if (grandMix.contains(QuestKind.GOBLIN_QUEEN) || grandMix.contains(QuestKind.GOBLIN_KING))
				/* No more */
				return 0;
			if (depth == 3)
				/* 25% */
				return 4;
			else if (depth == 4)
				/* 33% */
				return 3;
			else if (depth == GQ_MAX_DEPTH)
				/* 25% */
				return 4;
			else
				return 0;
		case PETRIFIED_ALLY: {
			final int dones = grandMix.count(QuestKind.PETRIFIED_ALLY);
			if (2 <= dones)
				/**
				 * No more, since we don't have a lot of different allies ({@link MKind} whose
				 * {@link MKind#getDefaultTeam() default team} is {@link Team#PLAYER_ALLIES})
				 */
				return 0;
			if (6 <= depth && depth <= PA_MAX_DEPTH)
				return grandMix.contains(QuestKind.PETRIFIED_ALLY) ? /* 2% */ 66 : /* 3% */
						33;
			return 0;
		}
		case PRISONER_ROOM:
			if (depth <= 2 || Level.MAX_DEPTH - 1 <= depth)
				/* No allies at the beginning || No allies at the very end */
				return 0;
			/* 16% */
			return 6 + (grandMix.count(QuestKind.PRISONER_ROOM) * 2);
		case SLAYER_WEAPON:
			if (depth <= UndeadDesolationGridColors.END_DEPTH || grandMix.contains(QuestKind.SLAYER_WEAPON))
				return 0;
			if (SW_MAX_DEPTH < depth)
				return 0;
			/* 5% */
			return 20;
		case TREASURE_CHOICE_ROOM:
			return 1;
		// /* We aim for a room every 4 depths */
		// final int dones = grandMix.count(QuestKind.TREASURE_CHOICE_ROOM);
		// if ((depth / 4) <= dones)
		// /* Generation was pretty standard so far */
		// /* 25% */
		// return 4;
		// else {
		// if (dones <= (depth / 6))
		// /* Generation wasn't very nice so far */
		// return 2;
		// else
		// return 3;
		// }
		case VAMPIRE_CROSS:
			if (grandMix.contains(QuestKind.VAMPIRE_CROSS))
				/* No more */
				return 0;
			if (Ints.inInterval(UndeadDesolationGridColors.STARTING_DEPTH, depth, VC_MAX_DEPTH))
				/* 12% */
				return 8;
			else
				return 0;
		case VAMPIRE_WEAPON:
			if (depth < UndeadDesolationGridColors.END_DEPTH || grandMix.contains(QuestKind.VAMPIRE_WEAPON))
				return 0;
			/* 5% */
			return 20;
		}
		throw Utils.newUnmatchedISE(qk);
	}

	private static int getFirstDepth() {
		// Not using Level.STARTING_DEPTH, to ease debugging
		return 1;
	}

	private static int getLastDepth() {
		return Level.MAX_DEPTH;
	}

	/**
	 * @param qk
	 * @param downwardDepth
	 *            The next depth.
	 * @return Whether a missed instance of {@code qk} (i.e. that was returned by
	 *         {@link #getQuests(int)} but which could not be placed) should be
	 *         retried in the next level.
	 */
	private static boolean missShouldBePropagatedDownard(QuestKind qk, int downwardDepth) {
		switch (qk) {
		case ABANDONED_THRONE_ROOM:
			return false;
		case ASSASSIN_CORRIDOR:
			return downwardDepth <= AC_MAX_DEPTH;
		case CEMETERY:
			return false;
		case CLOSING_ROOM_TRAP:
		case CRACKING_STATUE:
			return true;
		case GOBLIN_KING:
			return downwardDepth <= GK_MAX_DEPTH;
		case GOBLIN_QUEEN:
			return downwardDepth <= GQ_MAX_DEPTH;
		case PETRIFIED_ALLY:
			return downwardDepth <= PA_MAX_DEPTH;
		case PRISONER_ROOM:
			return true;
		case SLAYER_WEAPON:
			return downwardDepth <= SW_MAX_DEPTH;
		case TREASURE_CHOICE_ROOM:
			return false;
		case VAMPIRE_CROSS:
			return downwardDepth <= VC_MAX_DEPTH;
		case VAMPIRE_WEAPON:
			return true;
		}
		throw Exceptions.newUnmatchedISE(qk);
	}
}
