package com.hgames.gdx.closed.achievements;

import java.util.EnumSet;

import com.hgames.core.Future;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.achievements.AchievementsRecordingHandler;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.persistent.HProperties;
import com.hgames.gdx.closed.PlatformDependent;

/**
 * @author smelC
 */
public class DesktopAchievementsAndHighScoresCenter implements AchievementsAndHighScoresCenter {

	protected /* @Nullable */ AchievementsRecordingHandler handler;
	protected final PlatformDependent<?> iph;

	public DesktopAchievementsAndHighScoresCenter(PlatformDependent<?> iph) {
		this.iph = iph;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		final EnumSet<Achievement> result = EnumSet.noneOf(Achievement.class);
		final HProperties achievements = iph.getAchievements();
		for (Achievement a : Achievement.values()) {
			final String key = getPropertyKey(a);
			final String val = achievements.getProperty(key);
			if (val == null)
				continue;
			assert isSupported(a);
			if ("true".equals(val))
				result.add(a);
		}
		return Future.of(result);
	}

	@Override
	public Future<HighScores> getHighScores(String id) {
		return Future.of(iph.getHighScores());
	}

	@Override
	public boolean recordAchievement(Achievement a) {
		final HProperties added = addAchievementToRuntime(a);
		if (added == null)
			/* Not added */
			return false;
		assert isSupported(a);

		/* Record it do disk */
		iph.writeAchievements(added);
		if (handler == null)
			return false;

		handler.recorded(a);
		return true;
	}

	@Override
	public void recordHighScore(String id, HighScore hs) {
		iph.recordHighScore(id, hs);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

	@Override
	public boolean supportGetsHighScores() {
		return true;
	}

	@Override
	public boolean supportsGetAchievedAchievements() {
		return true;
	}

	/**
	 * @param a
	 * @return {@code null} if it wasn't added, otherwise where it was added.
	 */
	protected HProperties addAchievementToRuntime(Achievement a) {
		if (!isSupported(a))
			return null;
		final HProperties props = iph.getAchievements();
		if (props == null)
			return null;
		final String key = getPropertyKey(a);
		if (props.containsKey(key)) {
			final String value = props.getProperty(key);
			final String TRUE = String.valueOf(true);
			if (TRUE.equals(value))
				/* Was there already */
				return null;
			else {
				/* Something else was there, change it */
				props.setBooleanProperty(key, true);
				return null;
			}
		} else {
			props.setProperty(key, String.valueOf(true));
			return props;
		}
	}

	private boolean isSupported(Achievement a) {
		return iph.getTitle().supportsAchievement(a);
	}

	private static String getPropertyKey(Achievement a) {
		return a.name();
	}

}
