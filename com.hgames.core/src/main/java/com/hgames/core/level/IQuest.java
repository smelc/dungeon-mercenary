package com.hgames.core.level;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;

/**
 * @author smelC
 */
public interface IQuest {

	public static enum QuestKind {
		/** Empty throne room */
		ABANDONED_THRONE_ROOM,
		/** Closing corridor in which a {@link MKind#GOBLIN_ASSASSIN} is created. */
		ASSASSIN_CORRIDOR,
		/** Rooms whose walls close when you enter it */
		CLOSING_ROOM_TRAP, CEMETERY,
		/** Statue that cracks when you walk nearby */
		CRACKING_STATUE,
		/** Throne room with goblin king */
		GOBLIN_KING,
		/** Throne room with goblin queen */
		GOBLIN_QUEEN,
		/**
		 * Room in which an ally is in a statue (any {@link MKind} whose default team is
		 * {@link Team#PLAYER_ALLIES}), there's a negation potion in the level; and
		 * possibly a note to give hints.
		 */
		PETRIFIED_ALLY,
		/** Room in which an ally can be obtained */
		PRISONER_ROOM,
		/** Treasure room */
		TREASURE_CHOICE_ROOM,
		/** Treasure room */
		VAMPIRE_CROSS;

		/**
		 * @return Something non-null if this quest kind is associated to an
		 *         implementation of {@link SpecialRoomCreator}.
		 */
		public /* @Nullable */ SpecialRoomKind toSpecialRoomKind() {
			switch (this) {
			case ABANDONED_THRONE_ROOM:
			case CEMETERY:
			case GOBLIN_KING:
			case GOBLIN_QUEEN:
				return null;
			case CRACKING_STATUE:
			case PETRIFIED_ALLY:
				return SpecialRoomKind.CRACKING_STATUE;
			case PRISONER_ROOM:
				return SpecialRoomKind.PRISONER_ROOM;
			case ASSASSIN_CORRIDOR:
				return SpecialRoomKind.ASSASSIN_CORRIDOR;
			case CLOSING_ROOM_TRAP:
				return SpecialRoomKind.CLOSING_ROOM_TRAP;
			case TREASURE_CHOICE_ROOM:
				return SpecialRoomKind.TREASURE_CHOICE_ROOM;
			case VAMPIRE_CROSS:
				return SpecialRoomKind.VAMPIRE_CROSS;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

	/**
	 * @author smelC
	 */
	public static class QuestUtil {

		public static boolean acceptedGroupKindForBustCampQuest(/* @Nullable */GroupKind gk) {
			if (gk == null)
				return false;
			switch (gk) {
			case GOBLIN_GROUP:
			case ORC_GROUP:
			case OGRE_GROUP:
				return true;
			case RAT_GROUP:
			case SKELETON_GROUP:
				return false;
			}
			throw Utils.newUnmatchedISE(gk);
		}

		public static boolean canBeWokenUpInCemetery(MKind mkind) {
			return mkind == MKind.SKELETON;
		}

		public static IMonstersGroupGenerator<MKind, IAnimate> monsterGeneratorForGoblinQuest(boolean queenOrKing) {
			final IMonstersGroupGenerator<MKind, IAnimate> goblins = MGGBuilder.list(MKind.GOBLIN, 3,
					5 + (queenOrKing ? 0 : 1));
			final MKind ruler = queenOrKing ? MKind.GOBLIN_QUEEN : MKind.GOBLIN_KING;
			final int spiceMax = 1 + (queenOrKing ? 0 : 1);
			final IMonstersGroupGenerator<MKind, IAnimate> spices = MGGBuilder.and(
					MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN_LEADER, 1, spiceMax),
					MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN_NECROMANCER, 1, spiceMax),
					MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN_NINJA, 1, spiceMax));
			return MGGBuilder.and(goblins, ruler, spices);
		}
	}
}
