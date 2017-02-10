package com.hgames.gdx.dm;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.dm.persistent.IPlatformHandler;
import com.hgames.core.dm.persistent.Save;
import com.hgames.gdx.gamejolt.GdxGameJolt;

import squidpony.squidmath.RNG;

/**
 * Interface gathering stuff that is often platform dependent. It appears that
 * it's not that much here.
 * 
 * @author smelC
 */
public interface IPlatformDependent extends IPlatformHandler {

	public RNG newRNG();

	public void destroyCurrentSave();

	public void save(Save<Color> save);

	public/* @Nullable */Save<Color> load();

	public boolean canSave();

	public boolean hasSave();

	public GdxGameJolt buildGdxGameJolt(String[] commandLine);

	public AchievementsAndHighScoresCenter getAchievementsAndHighScoresCenter();

	/**
	 * @return An array of size three with the following content: year-month-day
	 *         in month. The year starts at 2000.
	 */
	public int[] getDate();

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

}
