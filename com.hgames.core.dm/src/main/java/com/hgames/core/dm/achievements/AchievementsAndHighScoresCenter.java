package com.hgames.core.dm.achievements;

import java.util.EnumSet;

import com.hgames.core.dm.Future;
import com.hgames.core.dm.highscores.HighScore;
import com.hgames.core.dm.highscores.HighScores;

/**
 * Implementors of this class should honor
 * {@link #setHandler(AchievementsRecordingHandler)} and call the handler
 * accordingly in {@link #recordAchievement(Achievement)}.
 * 
 * @author smelC
 * 
 * @see AchievementsRecordingHandler
 */
public interface AchievementsAndHighScoresCenter {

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

	/**
	 * @return true if {@link #getHighScores(String)} can return something
	 *         non-null inside the future.
	 */
	// FIXME CH Rename me
	public boolean getHighScoresSupport();

	/**
	 * @param id
	 * @return The high scores for the table identified by {@code id}. May
	 *         contain {@code null} as a value if
	 *         {@link #getHighScoresSupport()} doesn't hold.
	 */
	public Future<HighScores> getHighScores(String id);

	/**
	 * @param id
	 *            The high score's table id, if not the primary one. Otherwise
	 *            null.
	 * @param hs
	 */
	public void recordHighScore(/* @Nullable */ String id, HighScore hs);

	public void setHandler(/* @Nullable */ AchievementsRecordingHandler handler);

	/**
	 * @author smelC
	 */
	public static enum HighScoreSupport {
		NONE, LOCAL, LOCAL_AND_GLOBAL,
	}
}
