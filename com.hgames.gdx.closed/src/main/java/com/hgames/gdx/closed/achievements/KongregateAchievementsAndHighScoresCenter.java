package com.hgames.gdx.closed.achievements;

import java.util.EnumSet;

import com.hgames.core.Future;
import com.hgames.core.Global;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.achievements.AchievementsRecordingHandler;
import com.hgames.core.achievements.IKongregateAPI;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class KongregateAchievementsAndHighScoresCenter implements AchievementsAndHighScoresCenter {

	private final HTitle<?> title;
	private final EnumSet<Achievement> sent;
	private final IKongregateAPI kapi;
	private AchievementsRecordingHandler handler;

	public KongregateAchievementsAndHighScoresCenter(HTitle<?> title, IKongregateAPI kapi) {
		this.title = title;
		this.kapi = kapi;
		this.sent = EnumSet.noneOf(Achievement.class);
		Global.infoLog(Tags.KONGREGATE, "Creating Kongregate Achievements and HighScores center");
	}

	@Override
	public boolean recordAchievement(Achievement a) {
		if (!title.supportsAchievement(a))
			return false;
		if (sent.contains(a))
			/* Sent already */
			return false;
		String stat = title.getKongregateStatName(a);
		final int val;
		if (stat == null) {
			final int depth = a.depth();
			if (depth < 0)
				return false;
			stat = "Deepest dungeon depth reached";
			val = depth;
		} else
			val = 1;
		assert stat != null;
		final boolean done = kapi.submitStat(stat, val);
		if (handler == null || !done)
			return false;

		Global.infoLog(Tags.KONGREGATE, "Submitting " + a);
		handler.recorded(a);
		sent.add(a);
		return true;
	}

	@Override
	public boolean supportsGetAchievedAchievements() {
		// Kongregate does it on its own
		return false;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		return Future.of(null);
	}

	@Override
	public boolean supportGetsHighScores() {
		// Kongregate has its own high scores.
		return false;
	}

	@Override
	public Future<HighScores> getHighScores(String id) {
		return Future.of(null);
	}

	@Override
	public void recordHighScore(String id, HighScore hs) {
		final int score = hs.getLocalRank();
		if (score < 0)
			return;
		kapi.submitScore(score);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

}
