package com.hgames.core.rogueversusevil;

import com.hgames.core.Utils;
import com.hgames.core.game.AbstractQuestsGenerator;
import com.hgames.core.level.QuestKind;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class RVEQuestGenerator extends AbstractQuestsGenerator<RVELevelIdentifier>  {

	private static final long serialVersionUID = -227565614542876422L;

	public RVEQuestGenerator(HTitle<RVELevelIdentifier> title, IRNG rng) {
		super(title, rng);
	}

	@Override
	public void reinit(HTitle<RVELevelIdentifier> title) {
		/* Nothign done */
	}

	@Override
	protected RVELevelIdentifier getNextDepth(RVELevelIdentifier depth) {
		final RVELevelIdentifier moreDifficult = depth.getMoreDifficult();
		return depth.equals(moreDifficult) ? null : moreDifficult;
	}

	@Override
	protected int questProbability(EnumMultiset<QuestKind> grandMix, EnumMultiset<QuestKind> atThisLevel, RVELevelIdentifier depth_, QuestKind qk) {
		switch (qk) {
		case ABANDONED_THRONE_ROOM:
			switch (depth_.toDungeonKind()) {
			case GOBLINS: case KOBOLDS: case RATS: case UNDEAD_EASY:
				return grandMix.contains(qk) ? 0 : 3;
			case EVIL: case OGRES_N_TROLLS: case ORCS: case UNDEAD_HARD:
				return 0;
			}
			throw Utils.newUnmatchedISE(depth_.toDungeonKind());
		case ASSASSIN_CORRIDOR: {
			switch (depth_.toDungeonKind()) {
			case GOBLINS:
				return grandMix.contains(qk) ? 0 : 3; /* 0 or 33% */
			case EVIL: case KOBOLDS: case OGRES_N_TROLLS: case ORCS: case RATS: case UNDEAD_EASY: case UNDEAD_HARD:
				return 0;
			}
			throw Exceptions.newUnmatchedISE(depth_.toDungeonKind());
		}
		case DEFENDED_REWARD: {
			switch (depth_.toDungeonKind()) {
			case KOBOLDS:
				return 1; // grandMix.contains(qk) ? 0 : 3; /* 0 or 33% */
			case EVIL: case GOBLINS: case OGRES_N_TROLLS: case ORCS: case RATS: case UNDEAD_EASY: case UNDEAD_HARD:
				return 0;
			}
			throw Exceptions.newUnmatchedISE(depth_.toDungeonKind());
		}
		case DOGS_IN_A_ROOM:
		case SKELETONS_IN_A_ROOM: {
			if (grandMix.contains(qk)) /* No more */ return 0;
			final QuestKind other = qk == QuestKind.DOGS_IN_A_ROOM ?
								      QuestKind.SKELETONS_IN_A_ROOM :
									  QuestKind.DOGS_IN_A_ROOM;
			if (atThisLevel.contains(other)) /* Not both in same level */ return 0;
			switch (depth_.toDungeonKind()) {
			case RATS: case UNDEAD_EASY: return 4; /* 33% */
			case EVIL: case GOBLINS: case KOBOLDS: case OGRES_N_TROLLS: case ORCS: case UNDEAD_HARD:
										 return 0;
			}
			throw Utils.newUnmatchedISE(depth_.toDungeonKind());
		}
		case INVOKE_EVIL_CELL: {
			switch (depth_.toDungeonKind()) {
			case RATS: 		  return 1; /* 100% */
			case UNDEAD_EASY: case UNDEAD_HARD: return 2; /* 50 */
			case EVIL: case GOBLINS: case KOBOLDS: case OGRES_N_TROLLS: case ORCS:
							  return 0; /* 0% */
			}
			throw Utils.newUnmatchedISE(depth_.toDungeonKind());
		}
		case GOBLIN_KING:
		case GOBLIN_QUEEN: {
			switch (depth_.toDungeonKind()) {
			case GOBLINS:
				if (depth_.getMoreDifficult() != depth_)
					return 0;
				/* The last goblins dungeon */
				final QuestKind other = qk == QuestKind.GOBLIN_KING ? QuestKind.GOBLIN_QUEEN : QuestKind.GOBLIN_KING;
				if (grandMix.contains(qk) || grandMix.contains(other))
					/* Done already */
					return 0;
				return 2; /* 50% */
			case EVIL: case RATS: case UNDEAD_EASY: case KOBOLDS: case OGRES_N_TROLLS: case ORCS: case UNDEAD_HARD:
				return 0;
			}
			throw Utils.newUnmatchedISE(depth_.toDungeonKind());
		}
		case WIZARD_LIBRARY: {
			switch (depth_.toDungeonKind()) {
			case KOBOLDS:
				if (depth_.getLessDifficult() == depth_)
					/* Not on the first level */
					return 0;
				if (grandMix.contains(qk))
					/* Done already */
					return 0;
				return 3; /* 33% */
			case EVIL: case RATS: case UNDEAD_EASY: case GOBLINS: case OGRES_N_TROLLS: case ORCS: case UNDEAD_HARD:
				return 0;
			}
			throw Utils.newUnmatchedISE(depth_.toDungeonKind());
		}
		case PRIESTS_INVOKING: {
			switch (depth_.toDungeonKind()) {
			case KOBOLDS: return grandMix.contains(qk) ? 0 : /* 33% */ 3;
			case EVIL: case GOBLINS: case OGRES_N_TROLLS: case ORCS:
			case RATS: case UNDEAD_EASY: case UNDEAD_HARD:
				return 0;
			default: return 0;
			}
		}
		case PRISONER_ROOM: {
			switch (depth_.toDungeonKind()) {
			case EVIL: case GOBLINS:
			case KOBOLDS: case OGRES_N_TROLLS:
			case ORCS: case RATS: case UNDEAD_HARD:
				return 0;
			case UNDEAD_EASY:
				if (depth_.depthInDungeon() == 1)
					return 1; /* 100% */
				return 0;
			}
			throw Exceptions.newUnmatchedISE(depth_.toDungeonKind());
		}
		case CEMETERY:
		case CLOSING_ROOM_TRAP:
		case CRACKING_STATUE:
		case PETRIFIED_ALLY:
		case PETRIFIED_GARGOYLES:
		case POISONOUS_AREA:
		case SLAYER_WEAPON:
		case TREASURE_CHOICE_ROOM:
		case VAMPIRE_CROSS:
		case VAMPIRE_WEAPON:
			return 0;
		}
		throw Utils.newUnmatchedISE(qk);
	}

	@Override
	protected boolean missShouldBePropagatedDownward(QuestKind qk, RVELevelIdentifier downwardDepth_) {
		switch (qk) {
		case PRISONER_ROOM:
			return true;
		case ABANDONED_THRONE_ROOM:
		case ASSASSIN_CORRIDOR:
		case CEMETERY:
		case CLOSING_ROOM_TRAP:
		case CRACKING_STATUE:
		case DEFENDED_REWARD:
		case DOGS_IN_A_ROOM:
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
		case INVOKE_EVIL_CELL:
		case PETRIFIED_ALLY:
		case PETRIFIED_GARGOYLES:
		case POISONOUS_AREA:
		case PRIESTS_INVOKING:
		case SKELETONS_IN_A_ROOM:
		case SLAYER_WEAPON:
		case TREASURE_CHOICE_ROOM:
		case VAMPIRE_CROSS:
		case VAMPIRE_WEAPON:
		case WIZARD_LIBRARY:
			return false;
		default:
			assert false;
			return false;
		}
	}

}
