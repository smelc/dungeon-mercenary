package com.hgames.gdx.achievements;

import java.util.EnumSet;

import com.hgames.shared.Future;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.AchievementsAndHighScoresCenter;
import com.hgames.shared.achievements.AchievementsRecordingHandler;
import com.hgames.shared.highscores.HighScore;
import com.hgames.shared.highscores.HighScores;

/**
 * @author smelC
 */
// TODO Add things in runtime ?
public class NopAchievementsAndHighScoresCenter implements AchievementsAndHighScoresCenter {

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
	public HighScoreSupport getHighScoresSupport() {
		return HighScoreSupport.NONE;
	}

	@Override
	public Future<HighScores> getHighScores(String id) {
		return Future.of(null);
	}

	@Override
	public void recordHighScore(String id, HighScore hs) {
		/* Nothing done */
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		/* Nothing done */
	}

}
