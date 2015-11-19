package com.hgames.gdx;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Interface gathering things that are typically platform dependent.
 * 
 * @author Clément Hurlin
 */
public interface IPlatformDependent {

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

	public @Nullable Preferences getPreferences();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IPlatformDependent {

		protected final String gameTitleAcronym;

		public static final String DESIRED_CELL_SIZE = "DESIRED_CELL_SIZE";

		public Impl(String gameTitleAcronym) {
			this.gameTitleAcronym = gameTitleAcronym;
		}

		@Override
		public Preferences getPreferences() {
			return Gdx.app.getPreferences("com.hgames." + gameTitleAcronym + ".preferences");
		}

		@Override
		public void quit() {
			Gdx.app.exit();
		}
	}
}
