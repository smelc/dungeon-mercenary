package com.hgames.gdx.desktop;

import com.badlogic.gdx.Files.FileType;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.gdx.AndroidOrDesktopPlatformDependent;
import com.hgames.gdx.GdxApplicationAdapter;
import com.hgames.gdx.IPlatformDependent;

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
		LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.title = "And My Axe!";

		config.addIcon("assets/ama-icon-16x16.png", FileType.Internal);
		config.addIcon("assets/ama-icon-32x32.png", FileType.Internal);
		config.addIcon("assets/ama-icon-128x128.png", FileType.Internal);

		// /* 16/9 */
		// config.width = 1024;
		// config.height = 900 / 2;

		/* Nexus 4/2 */
		// config.width = 768 / 2;
		// config.height = 1280 / 2;
		final IPlatformDependent ipd = new AndroidOrDesktopPlatformDependent("ama");
		new LwjglApplication(new GdxApplicationAdapter(ipd), config);
	}

}
