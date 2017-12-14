package com.hgames.gdx.desktop;

import com.badlogic.gdx.Files.FileType;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.core.ai.AIForAll;
import com.hgames.core.tests.EnglishDescriptionsTest;
import com.hgames.core.tests.EnglishMessagesTests;
import com.hgames.gdx.closed.AndroidOrDesktopPlatformDependent;
import com.hgames.gdx.closed.GdxApplicationAdapter;
import com.hgames.gdx.closed.LevelGeneratorTest;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.rhogue.tests.grid.GridIteratorsTest;

/**
 * @author smelC & GDX template
 */
public class DesktopLauncher {

	/**
	 * The entry point.
	 * 
	 * @param arg
	 */
	@SuppressWarnings("unused")
	public static void main(String[] arg) {
		assert staticChecks();

		try {
			final String title = "Dungeon Mercenary";
			System.out.println(title + "'s desktop main is starting.");

			LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
			config.title = title;

			config.addIcon("at-icon-16x16.png", FileType.Internal);
			config.addIcon("dm-icon-32x32.png", FileType.Internal);
			config.addIcon("dm-icon-128x128.png", FileType.Internal);

			// /* 16/9 */
			// config.width = 1024;
			// config.height = 900 / 2;

			/* Nexus 4/2 */
			// config.width = 768 / 2;
			// config.height = 1280 / 2;
			final PlatformDependent ipd = new AndroidOrDesktopPlatformDependent("dm");
			new LwjglApplication(new GdxApplicationAdapter(ipd, arg), config);
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}

	private static boolean staticChecks() {
		assert AIForAll.staticCheck();
		GridIteratorsTest.main(null);
		LevelGeneratorTest.main(1, false);
		EnglishMessagesTests.main(null);
		EnglishDescriptionsTest.main(null);
		return true;
	}

}
