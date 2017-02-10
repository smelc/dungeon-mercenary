package com.hgames.core.dm.persistent;

import com.hgames.core.dm.Platform;

/**
 * @author smelC
 */
public interface IPlatformHandler {

	public HProperties getProperties();

	public /*@Nullable*/ String getTextMapFromDisk(String filename);

	/** The dual of {@link #getProperties()}. */
	public void writePreferences(HProperties property);

	public HProperties getAchievements();

	public void writeAchievements(HProperties props);

	public Platform getPlatform();

}
