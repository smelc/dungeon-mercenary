package com.hgames.gdx.achievements;

import java.util.EnumSet;

import com.hgames.shared.Future;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.AchievementsCenter;
import com.hgames.shared.achievements.AchievementsRecordingHandler;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.IPlatformHandler;

/**
 * @author smelC
 */
public class DesktopAchievementsCenter implements AchievementsCenter {

	protected final IPlatformHandler iph;
	protected /* @Nullable */ AchievementsRecordingHandler handler;

	public DesktopAchievementsCenter(IPlatformHandler iph) {
		this.iph = iph;
	}

	@Override
	public void recordAchievement(Achievement a) {
		final HProperties added = addAchievementToRuntime(a);
		if (added == null)
			/* Not added */
			return;

		/* Record it do disk */
		iph.writeAchievements(added);
		if (handler != null)
			handler.recorded(a);
	}

	@Override
	public boolean supportsGetAchievedAchievements() {
		return true;
	}

	@Override
	public Future<EnumSet<Achievement>> getAchievedAchievements() {
		final EnumSet<Achievement> result = EnumSet.noneOf(Achievement.class);
		final HProperties achievements = iph.getAchievements();
		for (Achievement a : Achievement.values()) {
			final String key = a.getPropertyKey();
			final String val = achievements.getProperty(key);
			if (val == null)
				continue;
			if ("true".equals(val))
				result.add(a);
		}
		return Future.of(result);
	}

	@Override
	public void setHandler(AchievementsRecordingHandler handler) {
		this.handler = handler;
	}

	/**
	 * @param a
	 * @return {@code null} if it wasn't added, otherwise where it was added.
	 */
	protected HProperties addAchievementToRuntime(Achievement a) {
		final HProperties props = iph.getAchievements();
		if (props == null)
			return null;
		final String key = a.getPropertyKey();
		if (props.containsKey(key)) {
			final String value = props.getProperty(key);
			final String TRUE = String.valueOf(true);
			if (TRUE.equals(value))
				/* Was there already */
				return null;
			else {
				/* Something else was there, change it */
				props.setProperty(key, TRUE);
				return null;
			}
		} else {
			props.setProperty(key, String.valueOf(true));
			return props;
		}
	}

}
