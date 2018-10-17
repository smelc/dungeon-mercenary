package com.hgames.core.persistent;

import com.hgames.core.Platform;

/**
 * @author smelC
 */
public interface IPlatformHandler {

	public BloodSpatterLevel getPreferredBloodSpatterLevel();

	// FIXME Rename me into getPreferences()
	public HProperties getProperties();

	public /*@Nullable*/ String getTextMapFromDisk(String filename);

	public boolean isBackendAsciiOrPixels();

	/** The dual of {@link #getProperties()}. */
	public void writePreferences(HProperties property);

	public HProperties getAchievements();

	public void writeAchievements(HProperties props);

	public Platform getPlatform();

}
