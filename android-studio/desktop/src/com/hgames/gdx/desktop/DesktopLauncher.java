package com.hgames.gdx.desktop;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.gdx.GdxApplicationAdapter;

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
		config.title = "And My Axe!";
		/* 16/9 */
		config.width = 1600 / 2;
		config.height = 900 / 2;
		new LwjglApplication(new GdxApplicationAdapter(), config);
	}

}
