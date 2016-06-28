package com.hgames.shared.achievements;

import java.util.EnumSet;

import com.hgames.shared.Future;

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

	/**
	 * @return {@code true} if {@link #getAchievedAchievements()} can return
	 *         something non-null inside the future.
	 */
	public boolean supportsGetAchievedAchievements();

	/**
	 * @return The achievements achieved already. May contain {@code null} as a
	 *         value if {@link #supportsGetAchievedAchievements()} doesn't hold.
	 */
	public Future<EnumSet<Achievement>> getAchievedAchievements();

	public void setHandler(/* @Nullable */ AchievementsRecordingHandler handler);

}
