package com.hgames.gdx.desktop;

import squidpony.squidmath.Coord;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.hgames.gdx.GdxApplicationAdapter;

public class DesktopLauncher {
	public static void main(String[] arg) {
		LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.title = "And My Axe!";
		/* TODO CH Make that configurable */
		final int cellSize = 34;
		/* 16/9 */
		config.width = 1600 / 2;
		config.height = 900 / 2;
		new LwjglApplication(new GdxApplicationAdapter(Coord.get(config.width, config.height), cellSize, cellSize), config);
	}
}

