package com.hgames.shared.achievements;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;

/**
 * @author smelC
 */
public enum Achievement {
	/** The achievement to kill a monster with fists */
	CHUCK_NORRIS,
	/** Kill a spider */
	FRODO,
	/** Kill a uruk hai */
	GIMLI, PERMANENTLY_TELEPATHIC,
	/** Blast a door with a bomb */
	PYROTECHNIST, REACH_DEPTH_2, REACH_DEPTH_3, REACH_DEPTH_4, REACH_DEPTH_5, REACH_DEPTH_6, REACH_DEPTH_7, REACH_DEPTH_8, REACH_DEPTH_9, REACH_DEPTH_10;

	public static Achievement getDepthReach(int nextDepth) {
		switch (nextDepth) {
		case 2:
			return REACH_DEPTH_2;
		case 3:
			return REACH_DEPTH_3;
		case 4:
			return REACH_DEPTH_4;
		case 5:
			return REACH_DEPTH_5;
		case 6:
			return REACH_DEPTH_6;
		case 7:
			return REACH_DEPTH_7;
		case 8:
			return REACH_DEPTH_8;
		case 9:
			return REACH_DEPTH_9;
		case 10:
			return REACH_DEPTH_10;
		default:
			return null;
		}
	}

	public AchievementCategory getCategory() {
		switch (this) {
		case PYROTECHNIST:
		case CHUCK_NORRIS:
		case PERMANENTLY_TELEPATHIC:
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
			return AchievementCategory.BRONZE;
		case FRODO:
		case GIMLI:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
		case REACH_DEPTH_10:
			return AchievementCategory.SILVER;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public String getPropertyKey() {
		return this.name();
	}

	public int depth() {
		switch (this) {
		case CHUCK_NORRIS:
		case FRODO:
		case GIMLI:
		case PERMANENTLY_TELEPATHIC:
		case PYROTECHNIST:
			Global.log(Tags.ACHIEVEMENTS, "Unexpected state in " + getClass().getSimpleName() + "::depth()",
					true);
			return -1;
		case REACH_DEPTH_10:
			return 10;
		case REACH_DEPTH_2:
			return 2;
		case REACH_DEPTH_3:
			return 3;
		case REACH_DEPTH_4:
			return 4;
		case REACH_DEPTH_5:
			return 5;
		case REACH_DEPTH_6:
			return 6;
		case REACH_DEPTH_7:
			return 7;
		case REACH_DEPTH_8:
			return 8;
		case REACH_DEPTH_9:
			return 9;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public enum AchievementCategory {
		BRONZE, SILVER, GOLD, PLATINUM
	}
}
