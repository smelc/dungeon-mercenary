package com.hgames.gdx.desktop;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.gdx.closed.AndroidOrDesktopPlatformDependent;
import com.hgames.gdx.closed.DungeonGeneratorApplicationAdapter;
import com.hgames.gdx.closed.PlatformDependent;

/**
 * @author smelC
 */
// FIXME CH Move me to com.hgames.gdx.desktop.tests
public class DungeonGeneratorLauncher {

	/**
	 * The entry point.
	 * 
	 * @param arg
	 */
	@SuppressWarnings("unused")
	public static void main(String[] arg) {
		try {
			final String title = "hgames dungeon generator";
			System.out.println(title + "'s desktop main is starting.");

			LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
			config.title = title;

			config.width = 320;
			config.height = 240;

			final PlatformDependent ipd = new AndroidOrDesktopPlatformDependent("hdungeongen");
			new LwjglApplication(new DungeonGeneratorApplicationAdapter(ipd), config);
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}

}
