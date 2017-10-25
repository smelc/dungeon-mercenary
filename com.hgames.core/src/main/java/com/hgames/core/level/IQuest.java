package com.hgames.core.level;

import com.hgames.core.Utils;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.monster.IMonsterGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.Monsters.MonstersFactory;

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

		public static IMonsterGenerator.ByNumber monsterGeneratorForGoblinQuest(MonstersFactory mf,
				final boolean queenOrKing) {
			return new IMonsterGenerator.ByNumber(mf) {
				@Override
				protected int getSize(MKind mkind, boolean min) {
					switch (mkind) {
					case GOBLIN:
						return (min ? 3 : 5) + (queenOrKing ? 0 : 1);
					case GOBLIN_KING:
						return queenOrKing ? 0 : 1;
					case GOBLIN_LEADER:
					case GOBLIN_NECROMANCER:
					case GOBLIN_NINJA:
						return min ? 1 : (queenOrKing ? 1 : 2);
					case GOBLIN_QUEEN:
						return queenOrKing ? 1 : 0;
					case GOBLIN_ASSASSIN:
						return 0;
					case BLACK_SPIDER:
					case CHAOS_DANCER:
					case CHAOS_DOG:
					case CHAOS_FAIRY:
					case GREEN_BABY_DRAGON:
					case BLUE_BABY_DRAGON:
					case GREEN_DRAGON:
					case BLUE_DRAGON:
					case BLACK_DRAGON:
					case RED_DRAGON:
					case GOLD_DRAGON:
					case KNIGHT:
					case KOBOLD:
					case KOBOLD_WIZARD:
					case MUD_GOLEM:
					case OGRE:
					case OGRE_SHAMAN:
					case ORC:
					case ORC_SHAMAN:
					case ORC_WITCH:
					case PINK_SPIDER:
					case PLAYER:
					case RAT:
					case RAT_LEADER:
					case SKELETON:
					case URUK_HAI:
					case WHITE_GHOST:
					case WHITE_SPIDER:
					case TOTEM_FURY:
					case TOTEM_REGENERATION:
					case TOTEM_SLOWNESS:
					case TOTEM_HASTE:
					case TOTEM_TOUGHNESS:
					case TROLL:
					case MOUNTAIN_TROLL:
					case YOUNG_VAMPIRE:
						return 0;
					}
					throw Utils.newUnmatchedISE(mkind);
				}
			};
		}
	}
}
