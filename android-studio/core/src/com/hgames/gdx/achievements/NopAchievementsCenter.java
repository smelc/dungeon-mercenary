package com.hgames.gdx.achievements;

import java.util.EnumSet;

import com.hgames.shared.Future;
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
	public boolean supportsGetAchievedAchievements() {
		return false;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		return Future.of(null);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		/* Nothing done */
	}

}
