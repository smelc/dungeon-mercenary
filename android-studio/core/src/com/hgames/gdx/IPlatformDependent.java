package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.shared.achievements.AchievementsCenter;
import com.hgames.shared.persistent.IPlatformHandler;
import com.hgames.shared.persistent.Save;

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

	public GdxGameJolt buildGdxGameJolt(String gjUserName, String gjToken);

	public AchievementsCenter getAchievementsCenter();

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

}
