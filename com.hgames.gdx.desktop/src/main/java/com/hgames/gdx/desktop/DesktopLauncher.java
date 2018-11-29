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
import com.hgames.gdx.closed.assets.HAssetManager;

/**
 * @author smelC & GDX template
 */
public class DesktopLauncher {

	private static final String ICONS_DIR = "icons";

	/**
	 * The entry point.
	 * 
	 * @param args
	 */
	@SuppressWarnings({ "rawtypes", "unused" })
	public static void main(String[] args) {
		try {
			System.out.println("desktop main is starting.");

			packTextures(args);

			LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
			config.addIcon(ICONS_DIR + "/" + "at-icon-16x16.png", FileType.Internal);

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
			config.addIcon(ICONS_DIR + "/" + acronym + "-icon-32x32.png", FileType.Internal);
			config.addIcon(ICONS_DIR + "/" + acronym + "-icon-128x128.png", FileType.Internal);

			new LwjglApplication(new GdxApplicationAdapter(ipd, args), config);
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}

	private static void packTextures(String[] args) {
		boolean found = false;
		for (String arg : args) {
			if ("--pack".equals(arg))
				{ found = true; break; }
		}
		if (!found) return;
		final TexturePacker.Settings settings = new TexturePacker.Settings();
		settings.paddingX = 0;
		settings.paddingY = 0;
		TexturePacker.process(settings,
							  "../com.hgames.gdx.closed/assets-to-pack",
							  "../com.hgames.gdx.closed/assets/" + HAssetManager.PACKED_DIR,
							  HAssetManager.PACKED_BASE_FILENAME);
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
