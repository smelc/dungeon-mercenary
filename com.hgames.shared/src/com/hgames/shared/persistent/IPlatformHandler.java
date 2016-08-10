package com.hgames.shared.persistent;

import com.hgames.shared.Platform;
import com.hgames.shared.highscores.HighScores;

/**
 * @author smelC
 */
public interface IPlatformHandler {

	public HProperties getProperties();

	/** The dual of {@link #getProperties()}. */
	public void writePreferences(HProperties property);

	public HProperties getAchievements();

	/**
	 * @return The high scores, or {@code null} if unsupported.
	 */
	public /* @Nullable */ HighScores getHighScores();

	public void writeAchievements(HProperties props);

	public Platform getPlatform();

}
