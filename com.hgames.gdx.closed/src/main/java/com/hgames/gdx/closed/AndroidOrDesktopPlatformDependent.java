package com.hgames.gdx.closed;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.InvalidPropertiesFormatException;
import java.util.List;
import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.hgames.core.Global;
import com.hgames.core.Global.ILogger;
import com.hgames.core.achievements.IKongregateAPI;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.Save;
import com.hgames.core.persistent.SkeletalHProperties;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.gdx.gamejolt.GwtIncompatible;
import com.hgames.gdx.gamejolt.NonGwtGdxGameJolt;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
@GwtIncompatible
public class AndroidOrDesktopPlatformDependent<I extends ILevelIdentifier> extends PlatformDependent<I> {

	public AndroidOrDesktopPlatformDependent(/*@Nullable*/ String[] commandLine) {
		super(buildLogger(), commandLine);
	}

	@Override
	public IRNG newRNG(long seed_) {
		final long seed = seed_ < 0 ? new Random().nextLong() : seed_;
		Global.infoLog(Tags.INFOS, "Using seed: " + seed);
		return new GdxRNG(seed);
	}

	@Override
	public IRNG recreateRNG(Serializable state) {
		return recreateGdxRNG(state);
	}

	@Override
	public /* @Nullable */ GdxGameJolt buildGdxGameJolt(String[] commandLine) {
		if (commandLine == null || commandLine.length < 2)
			return null;

		String gjUserName = null;
		String gjToken = null;

		/* gjapi_username=NAME gjapi_token=TOKEN */
		for (int i = 0; i < commandLine.length; i++) {
			final String arg = commandLine[i];
			if (arg.startsWith("gjapi_username="))
				gjUserName = arg.substring("gjapi_username=".length());
			else if (arg.startsWith("gjapi_token="))
				gjToken = arg.substring("gjapi_token=".length());
		}

		if (gjUserName != null && !gjUserName.isEmpty() && gjToken != null && !gjToken.isEmpty()) {
			Global.log(Tags.GAMEJOLT,
					"Recognizing GameJolt's credentials: gjapi_username=" + gjUserName + " gjapi_token=" + gjToken,
					false);
			return new NonGwtGdxGameJolt(getGameGameJoltID(), getGameJoltKey(), gjUserName, gjToken, null);
		}

		return null;
	}

	@Override
	@SuppressWarnings("resource")
	public HighScores getHighScores() {
		final FileHandle fh = getStoredFileHandle(StoredFile.HIGHSCORES);
		if (fh == null || !fh.exists())
			return new HighScores.Impl(Collections.<HighScore>emptyList());

		final InputStream is;
		try {
			is = fh.read();
		} catch (GdxRuntimeException e) {
			Global.log(Tags.STORAGE, "Cannot read " + StoredFile.HIGHSCORES.name(), e);
			return new HighScores.Impl(Collections.<HighScore>emptyList());
		}

		final StringBuilder sbuf = new StringBuilder();
		try {
			final byte[] bbuf = new byte[128];
			while (true) {
				final int read = is.read(bbuf);
				if (read <= 0)
					break;
				sbuf.append(new String(bbuf, 0, read));
			}
		} catch (IOException e) {
			Global.log(Tags.STORAGE, "Cannot load " + StoredFile.HIGHSCORES.name(), e);
			return null;
		} finally {
			try {
				is.close();
			} catch (IOException e) {
				Global.log(Tags.STORAGE, "Exception while closing stream to read " + StoredFile.HIGHSCORES.name(), e);
			}
		}
		return HighScores.Impl.parse(sbuf.toString(), System.getProperty("line.separator"));
	}

	@Override
	public void recordHighScore(String id, HighScore score) {
		final List<HighScore> existing = new ArrayList<HighScore>(getHighScores().getHighScores());
		existing.add(score);
		Collections.sort(existing, HighScore.Impl.COMPARATOR);
		/* Never store more than 128 high scores */
		while (128 < existing.size())
			existing.remove(existing.size() - 1);

		final StringBuilder toWrite = new StringBuilder(existing.size() * 64);
		final int sz = existing.size();
		final String eol = System.getProperty("line.separator");
		for (int i = 0; i < sz; i++) {
			if (0 < i)
				toWrite.append(eol);
			existing.get(i).appendDiskLine(toWrite);
		}

		final boolean success = writeToDisk(toWrite.toString(), StoredFile.HIGHSCORES, false);
		Global.log(Tags.HIGHSCORES, success ? "Written highscores to disk" : "Could not write highscores to disk",
				!success);
	}

	@SuppressWarnings("resource")
	@Override
	protected final/* @Nullable */HProperties getStoredFile(StoredFile sf) {
		final FileHandle fh = getStoredFileHandle(sf);
		if (fh == null || !fh.exists())
			/* No file yet */
			return null;

		final HProperties result = getEmptyProperties();

		final InputStream is;
		try {
			is = fh.read();
		} catch (GdxRuntimeException e) {
			Global.log(Tags.STORAGE, "Cannot read " + sf.name(), e);
			return null;
		}

		try {
			/* Use XML as it uses UTF-8 instead of crappy latin */
			result.loadFromXML(is);
			Global.log(Tags.STORAGE, "Loaded " + sf.name() + " from " + fh.path(), false);
			return result;
		} catch (IOException e) {
			Global.log(Tags.STORAGE, "Cannot load " + sf.name(), e);
			return null;
		} finally {
			try {
				is.close();
			} catch (IOException e) {
				Global.log(Tags.STORAGE, "Exception while closing stream to read " + sf.name(), e);
			}
		}
	}

	@SuppressWarnings("resource")
	@Override
	public final void writeProperties(StoredFile sf, HProperties property) {
		final FileHandle fh = getStoredFileHandle(sf);

		final OutputStream os;
		try {
			os = fh.write(false);
		} catch (GdxRuntimeException e) {
			Global.log(Tags.STORAGE, "Could not write " + sf.name(), e);
			return;
		}

		try {
			/* Use XML as it uses UTF-8 instead of crappy latin */
			property.storeToXML(os, "");
			os.flush();
			Global.log(Tags.STORAGE, "Written " + sf.name() + " to " + fh.path(), false);
		} catch (IOException e) {
			Global.log(Tags.STORAGE, "Could not write " + sf.name(), e);
		} finally {
			try {
				os.close();
			} catch (IOException e) {
				Global.log(Tags.STORAGE, "Exception while closing stream to write " + sf.name(), e);
			}
		}
	}

	@Override
	protected HProperties getEmptyProperties() {
		return new AndroidOrDesktopProperties();
	}

	@Override
	protected final IKongregateAPI getKongregateAPI() {
		return null;
	}

	@Override
	public int[] getDate() {
		final int[] result = new int[3];
		final Calendar instance = Calendar.getInstance();
		result[0] = instance.get(Calendar.YEAR) - 2000;
		result[1] = instance.get(Calendar.MONTH) + 1;
		result[2] = instance.get(Calendar.DAY_OF_MONTH);
		return result;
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
	public void save(Save<I, Color> save) {
		final FileHandle fh = getSaveHandle();
		if (fh == null) {
			Global.errLog(Tags.STORAGE, "Cannot obtain handle to save file. Not saving.");
			return;
		}

		assert save.wsave == null || getTitle().useWorldMap();

		OutputStream os = null;
		ObjectOutputStream out = null;
		try {
			try {
				os = fh.write(false);
			} catch (GdxRuntimeException e) {
				Global.log(Tags.STORAGE,
						String.format("Cannot convert file handle (at %s) to OutputStream", fh.path()), e);
				return;
			}

			try {
				out = new ObjectOutputStream(new BufferedOutputStream(os));
				try {
					out.writeObject(save);
					Global.infoLog(Tags.STORAGE, "Saved to " + fh.path());
				} catch (IOException e) {
					Global.log(Tags.STORAGE, "An error happened while saving to " + fh.path(), e);
				}
			} catch (IOException e) {
				Global.errLog(Tags.STORAGE,
						String.format("Cannot build ObjectOutputStream to save file at %s. Not saving.", fh.path()));
			}
		} finally {
			if (os != null && out != null) {
				try {
					out.flush();
					out.close();
				} catch (IOException e) {
					Global.log(Tags.STORAGE, "Discarded exception when saving to " + fh.path(), e);
				}
			}
		}
	}

	@SuppressWarnings({ "resource", "unchecked" })
	@Override
	public/* @Nullable */Save<I, Color> load() {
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
					return (Save<I, Color>) obj;
				else {
					Gdx.app.log(Tags.STORAGE, "Expected a save file, but found something else: " + obj.getClass());
					return null;
				}
			} catch (Throwable e) {
				/* Exception got thrown at readObject */
				/*
				 * It is important to use Throwable here, as deserialization can fail in any
				 * manner, when the format changes.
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

	private static ILogger buildLogger() {
		return new Global.ILogger() {
			@Override
			public void log(String tag, String message, boolean err) {
				if (err) {
					if (Gdx.app == null)
						/*
						 * Happens on Windows, on packr-generated .exe, during initialization
						 */
						System.err.println("[" + tag + "] " + message);
					else
						Gdx.app.error(tag, message);
				} else {
					if (Gdx.app == null)
						/*
						 * Happens on Windows, on packr-generated .exe, during initialization
						 */
						System.out.println(message);
					else
						Gdx.app.log(tag, message);
				}
			}

			@Override
			public void log(String tag, String message, Throwable t) {
				if (Gdx.app == null) {
					/*
					 * Happens on Windows, on packr-generated .exe, during initialization
					 */
					System.err.println("[" + tag + "] " + message);
					t.printStackTrace();
				} else
					Gdx.app.error(tag, message, t);
			}
		};
	}

	/**
	 * @author smelC
	 */
	public static final class AndroidOrDesktopProperties extends SkeletalHProperties {

		protected final java.util.Properties backer;

		public AndroidOrDesktopProperties() {
			this.backer = new java.util.Properties();
		}

		@Override
		public boolean canBeSaved() {
			return true;
		}

		@Override
		public void setProperty(String key, String value) {
			backer.setProperty(key, value);
		}

		@Override
		public String getProperty(String key) {
			return backer.getProperty(key);
		}

		@Override
		public boolean containsKey(String key) {
			return backer.containsKey(key);
		}

		@Override
		public void remove(String key) {
			backer.remove(key);
		}

		@Override
		public void loadFromXML(InputStream is) throws InvalidPropertiesFormatException, IOException {
			backer.loadFromXML(is);
		}

		@Override
		public void storeToXML(OutputStream os, String comment) throws IOException {
			backer.storeToXML(os, comment);
		}

		@Override
		public String toString() {
			return backer.toString();
		}
	}

}
