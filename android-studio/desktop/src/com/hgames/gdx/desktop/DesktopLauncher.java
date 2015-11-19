package com.hgames.gdx.desktop;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.gdx.GdxApplicationAdapter;
import com.hgames.gdx.IPlatformDependent;

/**
 * @author Clément Hurlin & GDX template
 */
public class DesktopLauncher {

	/**
	 * The entry point.
	 * 
	 * @param arg
	 */
	public static void main(String[] arg) {
		LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.title = "Dragon Hunt";
		/* 16/9 */
		config.width = 1024;
		config.height = 900 / 2;

		/* Nexus 4/2 */
		// config.width = 768 / 2;
		// config.height = 1280 / 2;
		new LwjglApplication(new GdxApplicationAdapter(new IPlatformDependent.Impl("adh")), config);
	}

}
