package com.hgames.gdx;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.hgames.shared.Utils;

/**
 * Interface gathering platform dependent stuff.
 * 
 * @author Clément Hurlin
 */
public interface IPlatformDependent {

	public @Nullable Properties getPreferences();

	public void writePreferences(Properties property);

	public boolean canSave();

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IPlatformDependent {

		protected final String gameAcronym;

		protected final static String PREFERENCES_FILES = "preferences";

		public static final String DESIRED_CELL_SIZE = "DESIRED_CELL_SIZE";

		public Impl(String gameAcronym) {
			this.gameAcronym = gameAcronym;
		}

		@Override
		public final @Nullable Properties getPreferences() {
			final FileHandle fh = getPropertiesHandle();
			if (fh == null || !fh.exists())
				/* No properties yet */
				return null;

			final Properties result = new Properties();

			final InputStream is;
			try {
				is = fh.read();
			} catch (GdxRuntimeException e) {
				Gdx.app.log(Tags.STORAGE, "Cannot read preferences", e);
				return null;
			}

			try {
				/* Use XML as it uses UTF-8 instead of crappy latin */
				result.loadFromXML(is);
				Gdx.app.log(Tags.STORAGE, "Loaded preferences from " + fh.path());
				return result;
			} catch (IOException e) {
				Gdx.app.log(Tags.STORAGE, "Cannot load preferences", e);
				return null;
			} finally {
				try {
					is.close();
				} catch (IOException e) {
					Gdx.app.log(Tags.STORAGE, "Exception while closing stream to read preferences", e);
				}
			}
		}

		@Override
		public final void writePreferences(Properties property) {
			final FileHandle fh = getPropertiesHandle();

			final OutputStream os;
			try {
				os = fh.write(false);
			} catch (GdxRuntimeException e) {
				Gdx.app.log(Tags.STORAGE, "Could not write preferences", e);
				return;
			}

			try {
				/* Use XML as it uses UTF-8 instead of crappy latin */
				property.storeToXML(os, "");
				os.flush();
				Gdx.app.log(Tags.STORAGE, "Written preferences to " + fh.path());
			} catch (IOException e) {
				Gdx.app.log(Tags.STORAGE, "Could not write preferences", e);
			} finally {
				try {
					os.close();
				} catch (IOException e) {
					Gdx.app.log(Tags.STORAGE, "Exception while closing stream to write preferences", e);
				}
			}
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
		public final void quit() {
			Gdx.app.exit();
		}

		private @Nullable FileHandle getPropertiesHandle() {
			switch (Gdx.app.getType()) {
			case Android:
			case WebGL:
				return Gdx.files.local("preferences");
			case Desktop:
			case HeadlessDesktop:
			case iOS:
				/* Not sure for 'Applet' */
			case Applet:
				return Gdx.files.external(".hgames/" + gameAcronym + "/preferences");
			}
			throw Utils.newUnmatchedISE(Gdx.app.getType());
		}

		public static int getDesiredCellSize(@Nullable Properties p) {
			if (p == null)
				return -1;
			final String property = p.getProperty(DESIRED_CELL_SIZE);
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
	}

}
