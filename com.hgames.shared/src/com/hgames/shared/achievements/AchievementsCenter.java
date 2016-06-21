package com.hgames.shared.achievements;

import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.IPlatformHandler;

/**
 * @author smelC
 * 
 * @see AchievementsRecordingHandler
 */
public interface AchievementsCenter {

	/**
	 * This method performs a callback to the handler if {@code a} wasn't
	 * achieved yet.
	 * 
	 * @param a
	 */
	public void recordAchievement(Achievement a);

	public void setHandler(/* @Nullable */ AchievementsRecordingHandler handler);

	/**
	 * A very partial implementation.
	 * 
	 * @author smelC
	 */
	public static abstract class Impl implements AchievementsCenter {

		protected final IPlatformHandler iph;

		protected Impl(IPlatformHandler iph) {
			this.iph = iph;
		}

		/**
		 * @param a
		 * @return {@code null} if it wasn't added, otherwise where it was
		 *         added.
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
}
