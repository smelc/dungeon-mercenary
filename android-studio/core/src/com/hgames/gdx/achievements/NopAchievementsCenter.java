package com.hgames.gdx.achievements;

import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.AchievementsCenter;
import com.hgames.shared.achievements.AchievementsRecordingHandler;

/**
 * @author smelC
 */
public class NopAchievementsCenter implements AchievementsCenter {

	@Override
	public void recordAchievement(Achievement a) {
		/* Nothing done */
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		/* Nothing done */
	}

}
