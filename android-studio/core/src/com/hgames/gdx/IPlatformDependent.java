package com.hgames.gdx;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.Properties;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.persistent.Save;

/**
 * Interface gathering stuff that is often platform dependent. It appears that
 * it's not that much here.
 * 
 * @author smelC
 */
public interface IPlatformDependent {

	public @Nullable Properties getPreferences();

	public void writePreferences(Properties property);

	public void destroyCurrentSave();

	public void save(Save save);

	public @Nullable Save load();

	public boolean canSave();

	public boolean hasSave();

	/**
	 * Callback to do when quitting.
	 */
	public void quit();

	/**
	 * @author smelC
	 */
	public static class Impl implements IPlatformDependent {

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

		public Impl(String gameAcronym) {
			this.gameAcronym = gameAcronym;
		}

		@SuppressWarnings("resource")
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

		@SuppressWarnings("resource")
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
		public void destroyCurrentSave() {
			final FileHandle fh = getSaveHandle();
			if (fh == null || !fh.exists())
				/* Nothing to do */
				return;
			try {
				fh.delete();
			} catch (GdxRuntimeException e) {
				Gdx.app.log(Tags.STORAGE, "Cannot destroy save at " + fh.path(), e);
			}
		}

		@SuppressWarnings("resource")
		@Override
		public void save(Save save) {
			final FileHandle fh = getSaveHandle();
			if (fh == null) {
				Gdx.app.log(Tags.STORAGE, "Cannot obtain handle to save file. Not saving.");
				return;
			}

			OutputStream os = null;
			ObjectOutputStream out = null;
			try {
				try {
					os = fh.write(false);
				} catch (GdxRuntimeException e) {
					Gdx.app.log(Tags.STORAGE,
							String.format("Cannot convert file handle (at %s) to OutputStream", fh.path()),
							e);
					return;
				}

				try {
					out = new ObjectOutputStream(new BufferedOutputStream(os));
					try {
						out.writeObject(save);
						Gdx.app.log(Tags.STORAGE, "Saved to " + fh.path());
					} catch (IOException e) {
						Gdx.app.log(Tags.STORAGE, "An error happened while saving to " + fh.path(), e);
					}
				} catch (IOException e) {
					Gdx.app.log(Tags.STORAGE, String.format(
							"Cannot build ObjectOutputStream to save file at %s. Not saving.", fh.path()));
				}
			} finally {
				if (os != null && out != null) {
					try {
						out.flush();
						out.close();
					} catch (IOException e) {
						Gdx.app.log(Tags.STORAGE, "Discarded exception when saving to " + fh.path(), e);
					}
				}
			}
		}

		@SuppressWarnings("resource")
		@Override
		public @Nullable Save load() {
			final FileHandle fh = getSaveHandle();
			if (fh == null || !fh.exists()) {
				Gdx.app.log(Tags.STORAGE, "Requested loading of save, but there's no save");
				return null;
			}

			final InputStream is;
			try {
				is = fh.read();
			} catch (GdxRuntimeException e) {
				Gdx.app.log(Tags.STORAGE, "Cannot obtain InputStream to save handle at " + fh.path());
				return null;
			}

			BufferedInputStream bis = null;
			ObjectInputStream ois = null;

			try {
				bis = new BufferedInputStream(is);
				ois = new ObjectInputStream(bis);

				Object obj = null;
				try {
					obj = ois.readObject();
					if (obj instanceof Save)
						return (Save) obj;
					else {
						Gdx.app.log(Tags.STORAGE,
								"Expected a save file, but found something else: " + obj.getClass());
						return null;
					}
				} catch (Throwable e) {
					/* Exception got thrown at readObject */
					/*
					 * It is important to use Throwable here, as deserialization
					 * can fail in any manner, when the format changes.
					 */
					Gdx.app.log(Tags.STORAGE, "Cannot load save file at " + fh.path(), e);
					return null;
				}
			} catch (IOException e) {
				/* Exception got thrown at new ObjectInputStream(...) */
				Gdx.app.log(Tags.STORAGE, "Cannot load save file at " + fh.path(), e);

				if (bis != null) {
					try {
						bis.close();
					} catch (IOException e1) {
						Gdx.app.log(Tags.STORAGE, "While closing stream from " + fh.path(), e);
					}
				}

				return null;
			} finally {
				try {
					if (ois != null)
						ois.close();
					else if (bis != null)
						bis.close();
				} catch (IOException e) {
					Gdx.app.log(Tags.STORAGE, "While closing stream from " + fh.path(), e);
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
		public boolean hasSave() {
			final FileHandle fh = getSaveHandle();
			return fh != null && fh.exists();
		}

		@Override
		public final void quit() {
			Gdx.app.exit();
		}

		private @Nullable FileHandle getPropertiesHandle() {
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

		private @Nullable FileHandle getSaveHandle() {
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

		public static int getDesiredCellSize(@Nullable Properties p) {
			return getIntProperty(p, DESIRED_CELL_SIZE);
		}

		/**
		 * @param p
		 * @param width
		 *            Whether the width is requested.
		 * @return -1 if no width is preferred.
		 */
		public static int getPreferredSize(@Nullable Properties p, boolean width) {
			return getIntProperty(p, width ? PREFERRED_WINDOW_WIDTH : PREFERRED_WINDOW_HEIGHT);
		}

		/**
		 * @param p
		 * @return {@code true} if the user prefers to be in fullscreen,
		 *         {@code false} otherwise or if unknown.
		 */
		public static boolean getPreferFullscreen(@Nullable Properties p) {
			return getBooleanProperty(p, PREFER_FULLSCREEN);
		}

		private static int getIntProperty(@Nullable Properties p, String prop) {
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

		private static boolean getBooleanProperty(@Nullable Properties p, String prop) {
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
