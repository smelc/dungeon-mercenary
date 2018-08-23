package com.hgames.gdx.closed.achievements;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Future;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.achievements.AchievementsRecordingHandler;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.title.HTitle;

/**
 * An instance of {@link AchievementsAndHighScoresCenter} that keep things in
 * runtime. Useful for platforms without storage facilities.
 * 
 * @author smelC
 */
public class RuntimeOnlyAchievementsAndHighScoresCenter implements AchievementsAndHighScoresCenter {

	private final HTitle<?> title;
	private final EnumSet<Achievement> achieveds = EnumSet.noneOf(Achievement.class);
	private /* @Nullable */ AchievementsRecordingHandler handler;
	/** Sorted according to {@link HighScore#getScore()} */
	private final List<HighScore> scores = new ArrayList<HighScore>();

	public RuntimeOnlyAchievementsAndHighScoresCenter(HTitle<?> title) {
		this.title = title;
	}

	@Override
	public boolean recordAchievement(Achievement a) {
		if (!title.supportsAchievement(a))
			return false;
		final boolean added = achieveds.add(a);
		if (!added || handler == null)
			return false;
		handler.recorded(a);
		return true;
	}

	@Override
	public boolean supportsGetAchievedAchievements() {
		return true;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		return Future.of(EnumSet.copyOf(achieveds));
	}

	@Override
	public boolean supportGetsHighScores() {
		return true;
	}

	@Override
	public Future<HighScores> getHighScores(String id) {
		final int sz = scores.size();
		final List<HighScore> result = new ArrayList<HighScore>(sz);
		// We need to do that to set HighScore#getLocal()
		for (int i = 0; i < sz; i++) {
			final HighScore hs = scores.get(i);
			result.add(new HighScore.Impl(hs.getScore(), hs.getDate(), i + 1, hs.getGlobalRank(),
					hs.getSeed(), hs.getDescription()));
		}
		return Future.<HighScores> of(new HighScores.Impl(result));
	}

	@Override
	public void recordHighScore(String id, HighScore hs) {
		final Iterator<HighScore> it = scores.iterator();
		final int now = hs.getScore();
		while (it.hasNext()) {
			final HighScore next = it.next();
			if (next == null) {
				assert false;
				continue;
			}
			if (now < next.getScore()) {
				scores.add(hs);
				return;
			}
		}
		scores.add(hs);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

}
