package com.hgames.shared.level;

import com.hgames.shared.Utils;
import com.hgames.shared.group.IGroup.GroupKind;
import com.hgames.shared.monster.MKind;

/**
 * @author smelC
 */
public interface IQuest {

	public static enum QuestKind {
		FIRECAMP, CEMETERY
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
				return true;
			case RAT_GROUP:
			case SKELETON_GROUP:
				return false;
			}
			throw Utils.newUnmatchedISE(gk);
		}

		public static boolean canBeWokenUpInCemetery(MKind mkind) {
			switch (mkind) {
			case BLACK_SPIDER:
			case CHAOS_DOG:
			case WHITE_GHOST:
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
			case GOBLIN:
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case MUD_GOLEM:
			case ORC:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PINK_SPIDER:
			case PLAYER:
			case RAT:
			case RAT_LEADER:
			case URUK_HAI:
			case WHITE_SPIDER:
				return false;
			case SKELETON:
				return true;
			}
			throw Utils.newUnmatchedISE(mkind);
		}
	}
}
