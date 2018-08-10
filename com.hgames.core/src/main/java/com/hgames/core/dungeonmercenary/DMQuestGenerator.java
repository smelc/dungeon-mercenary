package com.hgames.core.dungeonmercenary;

import java.util.HashMap;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.ForestColors;
import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.color.MudColors;
import com.hgames.core.color.UndeadDesolationGridColors;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.level.QuestKind;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.squidmath.IRNG;

/**
 * The quests generator. All quests are generated at construction time so you
 * may call {@link #getQuests(int)} multiple time.
 * 
 * @author smelC
 * @see QuestKind
 */
// FIXME CH Introduce superclass to share code with OMAQuestGenerator
class DMQuestGenerator<I extends ILevelIdentifier> implements IQuestGenerator<I> {

	private transient HTitle<I> title;

	/** The classes of players */
	protected final EnumMultiset<com.hgames.core.player.Class> players;
	private final boolean goblinKingOrQueen;

	/** It is complete for {@link #getFirstDepth()}-{@link #getLastDepth()} */
	private final Map<I, EnumMultiset<QuestKind>> todos;

	private final Map<I, EnumMultiset<QuestKind>> dones;

	private static final long serialVersionUID = -7617979674387781469L;

	/**
	 * @param rng
	 */
	public DMQuestGenerator(HTitle<I> title, IRNG rng, EnumMultiset<com.hgames.core.player.Class> players) {
		this.title = title;
		this.players = players;
		this.goblinKingOrQueen = rng.nextBoolean();
		this.todos = new HashMap<I, EnumMultiset<QuestKind>>();
		this.dones = new HashMap<I, EnumMultiset<QuestKind>>();

		final EnumMultiset<QuestKind> grandMix = EnumMultiset.noneOf(QuestKind.class);

		for (I depth : title.getAllLevelIDs()) {
			final EnumMultiset<QuestKind> atThisDepth = EnumMultiset.noneOf(QuestKind.class);
			todos.put(depth, atThisDepth);
			for (QuestKind qk : QuestKind.values()) {
				final int proba = questProbability(grandMix, depth, qk);
				assert 0 <= proba;
				if (0 < proba) {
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
	}

	@Override
	public void reinit(HTitle<I> titre) {
		this.title = titre;
	}

	@Override
	public EnumMultiset<QuestKind> getQuests(I depth) {
		return todos.get(depth);
	}

	@Override
	public void questsDone(I depth, EnumMultiset<QuestKind> donesAtLevel) {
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

		switch (title.getKind()) {
		case DM:
			@SuppressWarnings("unchecked")
			final LinearTitle<I> linear = (LinearTitle<I>) title;
			final I nextDepth = linear.getNext(depth);
			final EnumMultiset<QuestKind> nexts = todos.get(nextDepth);
			if (nexts == null) {
				assert DMTitle.INSTANCE.isLast((IntegerLevelIdentifier) depth);
				return;
			}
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
			break;
		case OMA:
			assert false;
			break;
		}
	}

	@Override
	public Map<I, EnumMultiset<QuestKind>> getDones() {
		return dones;
	}

	private static final int AC_MAX_DEPTH = UndeadDesolationGridColors.STARTING_DEPTH - 1;
	private static final int DR_MAX_DEPTH = ForestColors.END_DEPTH;
	private static final int GK_MAX_DEPTH = 6;
	private static final int GQ_MAX_DEPTH = 5;
	private static final int PG_MAX_DEPTH = UndeadDesolationGridColors.STARTING_DEPTH;
	private static final int SW_MAX_DEPTH = MudColors.END_DEPTH;
	private static final int VC_MAX_DEPTH = UndeadDesolationGridColors.END_DEPTH;

	/**
	 * @param grandMix
	 *            Quests planned so far.
	 * @param identifier
	 * @param qk
	 * @return Against which bound to roll {@code 0} on the random number generator.
	 *         The smaller the more likely. 1 means 100% success.
	 */
	private int questProbability(EnumMultiset<QuestKind> grandMix, I depth_, QuestKind qk) {
		switch (title.getKind()) {
		case OMA:
			assert false;
			return 0;
		case DM:
			final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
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
			case DEFENDED_REWARD:
				if (grandMix.contains(QuestKind.DEFENDED_REWARD))
					/* no more */
					return 0;
				if (depth < ((UndeadDesolationGridColors.STARTING_DEPTH + UndeadDesolationGridColors.END_DEPTH) / 2)
						|| ForestColors.END_DEPTH < depth)
					return 0;
				/* 8 % */
				return 12;
			case GOBLIN_KING:
				if (!goblinKingOrQueen)
					return 0;
				assert !grandMix.contains(QuestKind.GOBLIN_QUEEN); // they should be exclusive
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
				if (goblinKingOrQueen)
					return 0;
				assert !grandMix.contains(QuestKind.GOBLIN_KING); // they should be exclusive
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
				final int qdones = grandMix.count(QuestKind.PETRIFIED_ALLY);
				if (2 <= qdones)
					/**
					 * No more, since we don't have a lot of different allies ({@link MKind} whose
					 * {@link MKind#getDefaultTeam() default team} is {@link Team#PLAYER_ALLIES})
					 */
					return 0;
				/* Consistent with missShouldBePropagatedDownward */
				if (6 <= depth && depth <= DMTitle.MAX_DEPTH - 2)
					return grandMix.contains(QuestKind.PETRIFIED_ALLY) ? /* 2% */ 66 : /* 5% */
							20;
				return 0;
			}
			case PETRIFIED_GARGOYLES:
				/* 16% chance, because hey it's only during 2 levels */
				return GreyCastleGridColors.GREY_CASTLE_END_DEPTH <= depth
						&& depth <= UndeadDesolationGridColors.STARTING_DEPTH ? /* 16% */ 6 : 0;
			case PRISONER_ROOM: {
				/* Consistent with missShouldBePropagatedDownward */
				if (depth <= 2 || DMTitle.MAX_DEPTH - 1 < depth)
					/* No allies at the beginning || No allies at the very end */
					return 0;
				final int qdones = grandMix.count(QuestKind.PRISONER_ROOM);
				if (5 <= qdones)
					/* No more */
					return 0;
				/* 10% */
				return 10;
			}
			case POISONOUS_AREA: {
				if (depth < GreyCastleGridColors.GREY_CASTLE_END_DEPTH)
					return 0;
				if (Ints.inInterval(ForestColors.STARTING_DEPTH, depth, ForestColors.END_DEPTH))
					return 0;
				/* 20% */
				return 6;
			}
			case SLAYER_WEAPON:
				if (depth <= UndeadDesolationGridColors.END_DEPTH || grandMix.contains(QuestKind.SLAYER_WEAPON))
					return 0;
				if (SW_MAX_DEPTH < depth)
					return 0;
				/* 5% */
				return 20;
			case TREASURE_CHOICE_ROOM:
				/* We aim for a room every 4 depths */
				final int qdones = grandMix.count(QuestKind.TREASURE_CHOICE_ROOM);
				if ((depth / 4) <= qdones)
					/* Generation was pretty standard so far */
					/* 25% */
					return 4;
				else {
					if (qdones <= (depth / 6))
						/* Generation wasn't very nice so far */
						return 2;
					else
						return 3;
				}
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
		throw Utils.newUnmatchedTitle(title);
	}

	/**
	 * @param qk
	 * @param downwardDepth
	 *            The next depth.
	 * @return Whether a missed instance of {@code qk} (i.e. that was returned by
	 *         {@link #getQuests(int)} but which could not be placed) should be
	 *         retried in the next level.
	 */
	private boolean missShouldBePropagatedDownward(QuestKind qk, I downwardDepth_) {
		switch (title.getKind()) {
		case DM:
			int downwardDepth = ((IntegerLevelIdentifier) downwardDepth_).getDepth().intValue();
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
			case DEFENDED_REWARD:
				return downwardDepth <= DR_MAX_DEPTH;
			case GOBLIN_KING:
				return downwardDepth <= GK_MAX_DEPTH;
			case GOBLIN_QUEEN:
				return downwardDepth <= GQ_MAX_DEPTH;
			case PETRIFIED_ALLY:
				return downwardDepth <= DMTitle.MAX_DEPTH - 2;
			case PETRIFIED_GARGOYLES:
				return downwardDepth <= PG_MAX_DEPTH;
			case PRISONER_ROOM:
				return downwardDepth <= DMTitle.MAX_DEPTH - 1;
			case POISONOUS_AREA:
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
		case OMA:
			assert false;
			return false;
		}
		throw Utils.newUnmatchedTitle(title);
	}
}
