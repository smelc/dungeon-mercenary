package com.hgames.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.Language;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.Save;

import squidpony.squidmath.RNG;

/**
 * Interface gathering stuff that is often platform dependent. It appears that
 * it's not that much here.
 * 
 * @author smelC
 */
public interface IPlatformDependent {

	public RNG newRNG();

	public/* @Nullable */HProperties getPreferences();

	public void writePreferences(HProperties property);

	public void destroyCurrentSave();

	public void save(Save<Color> save);

	public/* @Nullable */Save<Color> load();

	public boolean canSave();

	public boolean hasSave();

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

	/**
	 * @author smelC
	 */
	public static abstract class Impl implements IPlatformDependent {

		protected /*@Nullable*/ HProperties prefs;

		protected final String gameAcronym;

		protected final static String PREFERENCES_FILE = "preferences";
		protected final static String SAVE_FILE = "save0";

		public static final String DESIRED_CELL_SIZE = "DESIRED_CELL_SIZE";

		/**
		 * The preferred width when in windowed mode. Makes sense only on
		 * desktop.
		 */
		public static final String PREFERRED_WINDOW_WIDTH = "PREFERRED_WINDOW_WIDTH";

		/**
		 * The preferred height when in windowed mode. Makes sense only on
		 * desktop.
		 */
		public static final String PREFERRED_WINDOW_HEIGHT = "PREFERRED_WINDOW_HEIGHT";

		/**
		 * Whether the user prefers fullscreen. Makes sense only on desktop. It
		 * is a boolean property.
		 */
		public static final String PREFER_FULLSCREEN = "PREFER_FULLSCREEN";

		/**
		 * The preferred language. English if unset. The corresponding value
		 * must correspond to the <em>name</em> of a member of {@link Language}.
		 */
		public static final String PREFERRED_LANGUAGE = "PREFERRED_LANGUAGE";

		public Impl(String gameAcronym) {
			this.gameAcronym = gameAcronym;
		}

		@Override
		public final boolean canSave() {
			switch (Gdx.app.getType()) {
			case Android:
			case Desktop:
			case HeadlessDesktop:
			case iOS:
			case Applet:
				return true;
			case WebGL:
				return false;
			}
			throw Utils.newUnmatchedISE(Gdx.app.getType());
		}

		@Override
		public boolean hasSave() {
			final FileHandle fh = getSaveHandle();
			return fh != null && fh.exists();
		}

		@Override
		public final void quit() {
			Gdx.app.exit();
		}

		@Override
		public final HProperties getPreferences() {
			if (prefs == null) {
				prefs = getStoredPreferences();
				if (prefs == null)
					/* Platform doesn't support persistent storage */
					prefs = getEmptyProperties();
				assert prefs != null;
			}

			return prefs;
		}

		/**
		 * @return The preferences from the persistent location, if any.
		 */
		protected abstract /*@Nullable*/ HProperties getStoredPreferences();

		protected abstract HProperties getEmptyProperties();

		protected /* @Nullable */FileHandle getPropertiesHandle() {
			switch (Gdx.app.getType()) {
			case Android:
				/* Application-private storage */
				return Gdx.files.local("preferences");
			case WebGL:
				return Gdx.files.internal("preferences");
			case Desktop:
			case HeadlessDesktop:
			case iOS:
				/* Not sure for 'Applet' */
			case Applet:
				/* On the hard drive, in the user's home */
				return Gdx.files.external(".hgames/" + gameAcronym + "/" + PREFERENCES_FILE);
			}
			throw Utils.newUnmatchedISE(Gdx.app.getType());
		}

		protected/* @Nullable */FileHandle getSaveHandle() {
			switch (Gdx.app.getType()) {
			case Android:
				/* Application-private storage */
				return Gdx.files.local(SAVE_FILE);
			case WebGL:
				return Gdx.files.internal(SAVE_FILE);
			case Desktop:
			case HeadlessDesktop:
			case iOS:
				/* Not sure for 'Applet' */
			case Applet:
				/* On the hard drive, in the user's home */
				return Gdx.files.external(".hgames/" + gameAcronym + "/" + SAVE_FILE);
			}
			throw Utils.newUnmatchedISE(Gdx.app.getType());
		}

		public static int getDesiredCellSize(/* @Nullable */HProperties p) {
			return getIntProperty(p, DESIRED_CELL_SIZE);
		}

		/**
		 * @param p
		 * @param width
		 *            Whether the width is requested.
		 * @return -1 if no width is preferred.
		 */
		public static int getPreferredSize(/* @Nullable */HProperties p, boolean width) {
			return getIntProperty(p, width ? PREFERRED_WINDOW_WIDTH : PREFERRED_WINDOW_HEIGHT);
		}

		/**
		 * @param p
		 * @return {@code true} if the user prefers to be in fullscreen,
		 *         {@code false} otherwise or if unknown.
		 */
		public static boolean getPreferFullscreen(/* @Nullable */HProperties p) {
			return getBooleanProperty(p, PREFER_FULLSCREEN);
		}

		public static Language getPreferredLanguage(/* @Nullable */HProperties p) {
			if (p == null)
				return Language.ENGLISH;
			final String property = p.getProperty(PREFERRED_LANGUAGE);
			if (property == null)
				return Language.ENGLISH;
			final String lc = property.toLowerCase();
			for (Language l : Language.values()) {
				if (l.name().toLowerCase().equals(lc))
					return l;
			}
			return Language.ENGLISH;
		}

		private static int getIntProperty(/* @Nullable */HProperties p, String prop) {
			if (p == null)
				return -1;
			final String property = p.getProperty(prop);
			if (property == null)
				return -1;
			else {
				try {
					return Integer.valueOf(property);
				} catch (NumberFormatException __) {
					return -1;
				}
			}
		}

		private static boolean getBooleanProperty(/* @Nullable */HProperties p, String prop) {
			if (p == null)
				return false;
			final String property = p.getProperty(prop);
			if (property == null)
				return false;
			else
				return Boolean.valueOf(property);
		}
	}

}
