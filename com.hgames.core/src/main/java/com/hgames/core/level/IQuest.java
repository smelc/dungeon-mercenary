package com.hgames.core.level;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.monster.MKind;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;

/**
 * @author smelC
 */
public interface IQuest {

	public static enum QuestKind {
		FIRECAMP, CEMETERY, GOBLIN_KING, GOBLIN_QUEEN,
		/**
		 * There's actually nothing to do in this, but we keep track of it; to do it at
		 * most once
		 */
		ABANDONED_THRONE_ROOM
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
