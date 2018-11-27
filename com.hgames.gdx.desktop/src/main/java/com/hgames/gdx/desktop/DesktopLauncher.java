package com.hgames.gdx.desktop;

import com.badlogic.gdx.Files.FileType;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.tools.texturepacker.TexturePacker;
import com.hgames.core.ai.AIForAll;
import com.hgames.core.backend.tiles.TileMachine;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.AndroidOrDesktopPlatformDependent;
import com.hgames.gdx.closed.GdxApplicationAdapter;
import com.hgames.gdx.closed.PlatformDependent;

/**
 * @author smelC & GDX template
 */
public class DesktopLauncher {

	/**
	 * The entry point.
	 * 
	 * @param args
	 */
	@SuppressWarnings({ "rawtypes", "unused" })
	public static void main(String[] args) {
		try {
			System.out.println("desktop main is starting.");

			packTextures();

			LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
			config.addIcon("at-icon-16x16.png", FileType.Internal);

			// /* 16/9 */
			// config.width = 1024;
			// config.height = 900 / 2;

			/* Nexus 4/2 */
			// config.width = 768 / 2;
			// config.height = 1280 / 2;
			final PlatformDependent<?> ipd = new AndroidOrDesktopPlatformDependent(args);

			final HTitle title = ipd.getTitle();
			assert staticChecks(title);
			final String titleName = title.getName();
			System.out.println("Found title: " + titleName);
			config.title = titleName;
			final String acronym = title.getAcronym();
			// (TITLE-REQ)
			config.addIcon(acronym + "-icon-32x32.png", FileType.Internal);
			config.addIcon(acronym + "-icon-128x128.png", FileType.Internal);

			new LwjglApplication(new GdxApplicationAdapter(ipd, args), config);
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}

	private static void packTextures() {
		TexturePacker.process("../com.hgames.gdx.closed/assets", "tpacker", "tpacked");
		System.exit(0);
	}

	private static boolean staticChecks(HTitle<?> title) {
		assert AIForAll.staticCheck();
		// GridIteratorsTest.main(null);
		// LevelGeneratorTest.main(1, false);
		// EnglishMessagesTests.main(null);
		// EnglishDescriptionsTest.main(null);
		assert new TileMachine(title).invariant();
		return true;
	}

}
