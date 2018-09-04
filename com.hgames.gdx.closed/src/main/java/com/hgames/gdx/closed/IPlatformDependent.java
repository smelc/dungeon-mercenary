package com.hgames.gdx.closed;

import java.io.Serializable;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.persistent.Save;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * Interface gathering stuff that is often platform dependent. It appears that
 * it's not that much here.
 * 
 * @author smelC
 */
public interface IPlatformDependent<I extends ILevelIdentifier> extends IPlatformHandler {

	/** @return The seed given on the command line or something negative if none */
	public long getCommandLineSeed();

	public HTitle<I> getTitle();

	public boolean isBackendAsciiOrPixels();

	/**
	 * @param seed
	 *            The seed to use or anything negative to use a random seed
	 */
	public IRNG newRNG(long seed);

	/**
	 * @param state
	 *            A state obtained from an instance of {@link IRNG} created with
	 *            {@link #newRNG()} and on which {@link IRNG#toSerializable()} was
	 *            called.
	 * @return A RNG recreated from {@code state}
	 */
	public IRNG recreateRNG(Serializable state);

	public void destroyCurrentSave();

	public void save(Save<I, Color> save);

	public/* @Nullable */Save<I, Color> load();

	public boolean canSave();

	public boolean hasSave();

	public GdxGameJolt buildGdxGameJolt(String[] commandLine);

	public AchievementsAndHighScoresCenter getAchievementsAndHighScoresCenter();

	/**
	 * @return An array of size three with the following content: year-month-day in
	 *         month. The year starts at 2000.
	 */
	public int[] getDate();

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

}
