package com.hgames.shared.level;

import com.hgames.shared.Utils;
import com.hgames.shared.group.IGroup.GroupKind;

/**
 * @author smelC
 */
public interface IQuest {

	public static enum QuestKind {
		BUST_CAMP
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
				return false;
			}
			throw Utils.newUnmatchedISE(gk);
		}
	}
}
