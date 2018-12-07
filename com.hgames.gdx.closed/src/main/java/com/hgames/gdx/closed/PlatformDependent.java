package com.hgames.gdx.closed;

import java.io.Serializable;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.hgames.core.Global;
import com.hgames.core.Global.ILogger;
import com.hgames.core.HPropertiesValues;
import com.hgames.core.Platform;
import com.hgames.core.Utils;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.achievements.IKongregateAPI;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.core.messages.Language;
import com.hgames.core.persistent.BloodSpatterLevel;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.achievements.DesktopAchievementsAndHighScoresCenter;
import com.hgames.gdx.closed.achievements.GameJoltAchievementsAndHighScoresCenter;
import com.hgames.gdx.closed.achievements.KongregateAchievementsAndHighScoresCenter;
import com.hgames.gdx.closed.achievements.RuntimeOnlyAchievementsAndHighScoresCenter;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.gdx.gamejolt.requests.CloseSessionRequest;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public abstract class PlatformDependent<I extends ILevelIdentifier> implements IPlatformDependent<I> {

	/** {@code null} if GameJolt's parameters weren't given at creation time */
	/* @Nullable */ GdxGameJolt gamejoltAPI;
	protected /* @Nullable */ HProperties achievements;

	protected AchievementsAndHighScoresCenter achievementsCenter;

	protected /* @Nullable */ HProperties prefs;

	private /* @Nullable */ Disposable assetManager;

	/** The seed passed on the command line, or something negative if not set */
	private long cmdLineSeed = -1;

	private final ILogger logger;

	private final HTitle<I> title;
	private final boolean ascii;

	public static final float DEFAULT_VOLUME = 1.0f;

	/**
	 * @param gameAcronym
	 */
	@SuppressWarnings("unchecked")
	public PlatformDependent(ILogger logger, /*@Nullable*/ String[] commandLine) {
		this.ascii = readAsciiOrPixels(commandLine);
		this.title = (HTitle<I>) Global.getTitle(Global.DEBUG ? readGameAcronym(commandLine) : null, this.ascii);
		this.logger = logger;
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
	public final HProperties getAchievements() {
		if (achievements == null) {
			achievements = getStoredFile(StoredFile.ACHIEVEMENTS);
			if (achievements == null)
				/* Platform doesn't support persistent storage */
				achievements = getEmptyProperties();
			assert achievements != null;
		}

		return achievements;
	}

	@Override
	public AchievementsAndHighScoresCenter getAchievementsAndHighScoresCenter() {
		return achievementsCenter;
	}

	@Override
	public long getCommandLineSeed() {
		return cmdLineSeed;
	}

	/**
	 * @return The high scores, or {@code null} if unsupported.
	 */
	public abstract /* @Nullable */ HighScores getHighScores();

	@Override
	public Platform getPlatform() {
		switch (Gdx.app.getType()) {
		case Android:
			return Platform.ANDROID;
		case Desktop:
			return Platform.DESKTOP;
		case WebGL:
			return Platform.HTML;
		case Applet:
		case HeadlessDesktop:
		case iOS:
			throw Utils.newImplementMeISE();
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	@Override
	public BloodSpatterLevel getPreferredBloodSpatterLevel() {
		return getPreferredBloodSpatterLevel(getProperties());
	}

	@Override
	public final HProperties getProperties() {
		if (prefs == null) {
			prefs = getStoredFile(StoredFile.PREFERENCES);
			if (prefs == null)
				/* Platform doesn't support persistent storage */
				prefs = getEmptyProperties();
			assert prefs != null;
		}

		return prefs;
	}

	@Override
	public /* @Nullable */ String getTextMapFromDisk(String filename) {
		final FileHandle fh = getHandle(filename);
		if (fh == null || !fh.exists())
			return null;
		try {
			return fh.readString("UTF-8");
		} catch (Throwable e) {
			Global.log(Tags.CUSTOM_MAP, "Cannot load map from disk", e);
			return null;
		}
	}

	@Override
	public final HTitle<I> getTitle() {
		return title;
	}

	@Override
	public final boolean isBackendAsciiOrPixels() {
		return ascii;
	}

	@Override
	public boolean hasSave() {
		final FileHandle fh = getSaveHandle();
		return fh != null && fh.exists();
	}

	@Override
	public final void quit() {
		if (gamejoltAPI != null) {
			gamejoltAPI.closeSession(new CloseSessionRequest());
			Global.log(Tags.NET, "Sent a close session request to GameJolt", false);
		}

		if (assetManager != null)
			assetManager.dispose();

		final Platform platform = getPlatform();
		switch (platform) {
		case ANDROID:
		case DESKTOP:
		case HTML:
			Gdx.app.exit();
			break;
		case APPLE_PHONE:
			// Nothing done (see Gdx.app.exit() about that)
			break;
		}
	}

	public abstract void recordHighScore(String id, HighScore score);

	@Override
	public final void writeAchievements(HProperties props) {
		writeProperties(StoredFile.ACHIEVEMENTS, props);
	}

	@Override
	public final void writePreferences(HProperties props) {
		writeProperties(StoredFile.PREFERENCES, props);
	}

	final ILogger getLogger() {
		return logger;
	}

	void init(AssetManager am) {
		this.assetManager = am;
		/* Not done in constructor, because we need Gdx.app to be initialized */
		this.achievementsCenter = buildAchievementsCenter();
	}

	void setCommandLineSeed(long seed) {
		this.cmdLineSeed = seed;
	}

	void setGameJoltAPI(/* @Nulllable */ GdxGameJolt gamejoltAPI) {
		this.gamejoltAPI = gamejoltAPI;
	}

	protected abstract HProperties getEmptyProperties();

	protected int getGameGameJoltID() {
		return 151692;
	}

	protected String getGameJoltKey() {
		return "REDACTED_GAMEJOLT_KEY";
	}

	protected/* @Nullable */FileHandle getHandle(String filename) {
		if (Gdx.app == null) {
			Global.log(Tags.LIFE_CYCLE, "Cannot retrieve save handle when Gdx.app is null", true);
			return null;
		}

		switch (Gdx.app.getType()) {
		case Android:
			/* Application-private storage */
			return Gdx.files.local(filename);
		case WebGL:
			return Gdx.files.internal(filename);
		case Desktop:
		case HeadlessDesktop:
		case iOS:
			/* Not sure for 'Applet' */
		case Applet:
			/* On the hard drive, in the user's home */
			return Gdx.files.external(".hgames/" + title.getAcronym() + "/" + filename);
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	protected abstract /* @Nullable */ IKongregateAPI getKongregateAPI();

	protected/* @Nullable */FileHandle getSaveHandle() {
		return getHandle(HPropertiesKeys.SAVE_FILE);
	}

	/**
	 * @return The properties from the persistent location, if any.
	 */
	protected abstract /* @Nullable */ HProperties getStoredFile(StoredFile sf);

	protected /* @Nullable */FileHandle getStoredFileHandle(StoredFile sf) {
		return getHandle(sf.getFilename());
	}

	protected IRNG recreateGdxRNG(Serializable serial) {
		if (serial instanceof List) {
			/* (GdxRNG-SERIAL) */
			final List<?> list = (List<?>) serial;
			final int sz = list.size();
			if (0 < sz) {
				final List<Long> members = Lists.newArrayList();
				for (int i = 0; i < sz && i < 2; i++) {
					final Object o = list.get(i);
					if (o instanceof Long)
						members.add((Long) o);
					else {
						Global.errLog(Tags.GENERATION,
								"Unexpectedly seeing " + o + ", whereas an Long was expected (state of rng)");
						break;
					}
				}
				switch (members.size()) {
				case 1:
					return new GdxRNG(members.get(0).longValue());
				case 2:
					return new GdxRNG(members.get(0).longValue(), members.get(1).longValue());
				default:
					// Fallback below
					break;
				}
			}
		}

		Global.errLog(Tags.GENERATION,
				"Cannot recreate RNG from state, it's not a List<Integer>. Creating a fresh one instead.");
		return newRNG(getCommandLineSeed());
	}

	protected abstract void writeProperties(StoredFile sf, HProperties props);

	protected boolean writeToDisk(String content, StoredFile sf, boolean append) {
		switch (getPlatform()) {
		case HTML:
			Global.log(Tags.STORAGE, "Not writing to disk on HTML backend", false);
			return false;
		case ANDROID:
		case DESKTOP:
		case APPLE_PHONE:
			break;
		}

		final FileHandle fh = getStoredFileHandle(sf);
		try {
			fh.writeString(content, append);
			return true;
		} catch (GdxRuntimeException exc) {
			Global.log(Tags.STORAGE, "Could not " + (append ? "append" : "write") + " to " + sf.getFilename(), true);
			return false;
		}
	}

	private AchievementsAndHighScoresCenter buildAchievementsCenter() {
		if (gamejoltAPI == null || !title.hasGameJoltAchievements()) {
			switch (getPlatform()) {
			case ANDROID:
			case APPLE_PHONE:
				Global.log(Tags.ACHIEVEMENTS,
						"I'm running on Android, hence achievements/highscores will live as long as the session",
						false);
				return new RuntimeOnlyAchievementsAndHighScoresCenter(title);
			case HTML:
				final IKongregateAPI kapi = getKongregateAPI();
				if (kapi == null || !title.hasKongregateAchievements()) {
					Global.log(Tags.ACHIEVEMENTS,
							"I'm running on non-Kongregate HTML||Kongregate-achievement unsupported game, hence achievements/highscores will live as long as the session",
							false);
					return new RuntimeOnlyAchievementsAndHighScoresCenter(title);
				} else {
					Global.log(Tags.ACHIEVEMENTS, "I'm running on Kongregate (hence HTML), hence using its API", false);
					return new KongregateAchievementsAndHighScoresCenter(title, kapi);
				}
			case DESKTOP:
				/* Use the local files */
				Global.log(Tags.ACHIEVEMENTS,
						"I'm running on non-GameJolt desktop||GameJolt-unsupported game, hence reading/writing achievements from/on disk",
						false);
				return new DesktopAchievementsAndHighScoresCenter(this);
			}
			throw Utils.newUnmatchedISE(getPlatform());
		} else {
			Global.log(Tags.ACHIEVEMENTS, "I'm running on GameJolt, hence reading/writing achievements on GameJolt",
					false);
			return new GameJoltAchievementsAndHighScoresCenter(title, gamejoltAPI);
		}
	}

	/** @return -1 if no cell size is preferred. */
	public static int getDesiredCellSize(/* @Nullable */HProperties p) {
		return getIntProperty(p, HPropertiesKeys.DESIRED_CELL_SIZE, -1);
	}

	/**
	 * @param p
	 * @return {@code true} if the user prefers to be in fullscreen, {@code false}
	 *         otherwise or if unknown.
	 */
	public static boolean getPreferFullscreen(/* @Nullable */HProperties p) {
		return getBooleanProperty(p, HPropertiesKeys.PREFER_FULLSCREEN);
	}

	/**
	 * @param props
	 * @return Whether the user wants the status panel to the right or the left
	 */
	public static boolean getPreferStatusPanelRight(/* @Nullable */ HProperties props) {
		return getBooleanProperty(props, HPropertiesKeys.PREFER_STATUS_PANEL_RIGHT,
				HPropertiesValues.STATUS_PANEL_RIGHT_VALUE);
	}

	public static BloodSpatterLevel getPreferredBloodSpatterLevel(/* @Nullable */ HProperties p) {
		final BloodSpatterLevel default_ = BloodSpatterLevel.getDefault();
		if (p == null) return default_;
		final String key = HPropertiesKeys.BLOOD_SPATTER_LEVEL;
		final String prop = p.getProperty(key);
		if (prop == null) return default_;
		for (BloodSpatterLevel possible : BloodSpatterLevel.values()) {
			if (possible.getPreferenceValue().equals(prop))
				return possible;
		}
		Global.errLog(Tags.STORAGE, "Unexpected value associated to property key " + key + ": " + prop + ".");
		return default_;
	}

	/**
	 * @param p
	 * @return true for the pixely font, false for the classy font.
	 */
	public static boolean getPreferredFont(/* @Nullable */ HProperties p) {
		final boolean default_ = true;
		if (p == null) return default_;
		final String key = HPropertiesKeys.PREFFERED_FONT;
		final String prop = p.getProperty(key);
		if (prop == null) return default_;
		if (HPropertiesValues.FONT_PIXELY.equals(prop)) return true;
		if (HPropertiesValues.FONT_CLASSY.equals(prop)) return false;
		Global.errLog(Tags.STORAGE, "Unexpected value associated to property key " + key + ": " + prop + ". Expected "
				+ HPropertiesValues.FONT_PIXELY + " or " + HPropertiesValues.FONT_CLASSY);
		return default_;
	}

	public static Language getPreferredLanguage(/* @Nullable */HProperties p) {
		if (p == null)
			return Language.ENGLISH;
		final String property = p.getProperty(HPropertiesKeys.PREFERRED_LANGUAGE);
		if (property == null)
			return Language.ENGLISH;
		final String lc = property.toLowerCase();
		for (Language l : Language.values()) {
			if (languageForStorage(l).equals(lc))
				return l;
		}
		Global.infoLog(Tags.INFOS, "Unrecognized language: " + property + ". Defaulting to English.");
		return Language.ENGLISH;
	}

	/**
	 * @param p
	 * @param width
	 *            Whether the width is requested.
	 * @return -1 if no width is preferred.
	 */
	public static int getPreferredSize(/* @Nullable */HProperties p, boolean width) {
		return getIntProperty(p,
				width ? HPropertiesKeys.PREFERRED_WINDOW_WIDTH : HPropertiesKeys.PREFERRED_WINDOW_HEIGHT, -1);
	}

	/**
	 * @param p
	 * @return The percentage of volume of sound, in [0, 1].
	 */
	public static float getPreferredSoundVolume(/* @Nullable */ HProperties p) {
		final float default_ = DEFAULT_VOLUME;
		if (p == null) return default_;
		final String key = HPropertiesKeys.SOUND_VOLUME;
		final String prop = p.getProperty(key);
		if (prop == null) return default_;
		final int parsed;
		try {
			parsed = Integer.valueOf(prop).intValue();
		} catch (NumberFormatException e) {
			Global.errLog(Tags.STORAGE, "Cannot parse stored sound volume: " + prop);
			Global.errLog(Tags.STORAGE, "Expecting an integer in [0, 10]");
			return default_;
		}
		if (0 <= parsed && parsed <= 10) {
			return parsed / 10f;
		} else {
			Global.errLog(Tags.STORAGE, "Invalid stored sound volume: " + prop);
			Global.errLog(Tags.STORAGE, "Expecting an integer in [0, 10]");
			return default_;
		}
	}

	public static String languageForStorage(Language l) {
		return l.name().toLowerCase();
	}

	private static boolean getBooleanProperty(/* @Nullable */HProperties p, String prop) {
		if (p == null)
			return false;
		final String property = p.getProperty(prop);
		return property != null && Boolean.parseBoolean(property);
	}

	/**
	 * @param p
	 * @param prop
	 * @param default_
	 * @return The default value to return if {@code p} is null or if {@code p}
	 *         doesn't contain {@code prop}.
	 */
	private static boolean getBooleanProperty(/* @Nullable */HProperties p, String prop, boolean default_) {
		final String property = p == null ? null : p.getProperty(prop);
		return property == null ? default_ : Boolean.parseBoolean(property);
	}

	/**
	 * @param p
	 * @param prop
	 * @param default_
	 *            The default value returned.
	 * @return
	 */
	private static int getIntProperty(/* @Nullable */HProperties p, String prop, int default_) {
		if (p == null)
			return -1;
		final String property = p.getProperty(prop);
		if (property == null)
			return -1;
		else {
			try {
				return Integer.parseInt(property);
			} catch (NumberFormatException __) {
				return -1;
			}
		}
	}

	private static String readGameAcronym(/*@Nullable*/ String[] commandLine) {
		String result = null;

		if (commandLine != null) {
			for (int i = 0; i < commandLine.length; i++) {
				final String arg = commandLine[i];
				if ("--game".equals(arg)) {
					if (i == commandLine.length - 1)
						Global.errLog(Tags.CMDLINE, "--game should be followed by an argument");
					else {
						i++;
						result = commandLine[i];
						Global.infoLog(Tags.CMDLINE, "Read command line game acronym: " + result);
						break;
					}
				}
			}
		}

		return result;
	}

	/**
	 * @param commandLine
	 * @return Whether to use the ascii or pixels backend.
	 */
	private static boolean readAsciiOrPixels(String[] commandLine) {
		Boolean result = null;

		if (Global.DEBUG && commandLine != null) {
			for (int i = 0; i < commandLine.length; i++) {
				final String arg = commandLine[i];
				if ("--ascii".equals(arg)) {
					if (result == null)
						result = Boolean.TRUE;
					else if (!result.booleanValue())
						throw new IllegalStateException("--ascii and --pixels are exclusive");
				} else if ("--pixels".equals(arg)) {
					if (result == null)
						result = Boolean.FALSE;
					else if (result.booleanValue())
						throw new IllegalStateException("--ascii and --pixels are exclusive");
				}
			}
		}

		return result == null ? !Global.PIXELS : result.booleanValue();
	}

	/**
	 * The identifier of files that I store on disk.
	 * 
	 * @author smelC
	 */
	public enum StoredFile {
		ACHIEVEMENTS, HIGHSCORES, PREFERENCES;

		String getFilename() {
			switch (this) {
			case ACHIEVEMENTS:
				return "achievements";
			case PREFERENCES:
				return "preferences";
			case HIGHSCORES:
				return "highscores";
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}