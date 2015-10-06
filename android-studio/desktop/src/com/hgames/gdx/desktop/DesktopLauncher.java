package com.hgames.gdx.desktop;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.gdx.GdxApplicationAdapter;

public class DesktopLauncher {
	public static void main(String[] arg) {
		LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.title = "And My Axe!";
		/* FIXME CH Make that configurable */
		config.width = 60 * 12;
		config.height = 30 * 12;
		new LwjglApplication(new GdxApplicationAdapter(12, 12), config);
	}
}
