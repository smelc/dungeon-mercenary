package com.hgames.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.hgames.gdx.achievements.DesktopAchievementsAndHighScoresCenter;
import com.hgames.gdx.achievements.GameJoltAchievementsAndHighScoresCenter;
import com.hgames.gdx.achievements.NopAchievementsAndHighScoresCenter;
import com.hgames.gdx.gamejolt.GdxGameJolt;
import com.hgames.gdx.gamejolt.requests.CloseSessionRequest;
import com.hgames.shared.Global;
import com.hgames.shared.Platform;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.achievements.AchievementsAndHighScoresCenter;
import com.hgames.shared.highscores.HighScore;
import com.hgames.shared.highscores.HighScores;
import com.hgames.shared.messages.Language;
import com.hgames.shared.persistent.HProperties;
import com.hgames.shared.persistent.HPropertiesKeys;

/**
 * @author smelC
 */
public abstract class PlatformDependent implements IPlatformDependent {

	/** {@code null} if GameJolt's parameters weren't given at creation time */
	/* @Nullable */ GdxGameJolt gamejoltAPI;

	protected AchievementsAndHighScoresCenter achievementsCenter;

	protected /* @Nullable */ HProperties prefs;

	protected /* @Nullable */ HProperties achievements;

	protected final String gameAcronym;

	/**
	 * @param gameAcronym
	 */
	public PlatformDependent(String gameAcronym) {
		this.gameAcronym = gameAcronym;
	}

	void setGameJoltAPI(/* @Nulllable */ GdxGameJolt gamejoltAPI) {
		this.gamejoltAPI = gamejoltAPI;
	}

	void init() {
		/* Not done in constructor, because we need Gdx.app to be initialized */
		this.achievementsCenter = buildAchievementsCenter();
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
		if (gamejoltAPI != null) {
			gamejoltAPI.closeSession(new CloseSessionRequest());
			Global.log(Tags.NET, "Sent a close session request to GameJolt", false);
		}

		Gdx.app.exit();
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
	public final void writePreferences(HProperties props) {
		writeProperties(StoredFile.PREFERENCES, props);
	}

	@Override
	public final void writeAchievements(HProperties props) {
		writeProperties(StoredFile.ACHIEVEMENTS, props);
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
	public AchievementsAndHighScoresCenter getAchievementsAndHighScoresCenter() {
		return achievementsCenter;
	}

	/**
	 * @return The high scores, or {@code null} if unsupported.
	 */
	public abstract /* @Nullable */ HighScores getHighScores();

	public abstract void recordHighScore(String id, HighScore score);

	protected boolean writeToDisk(String content, StoredFile sf, boolean append) {
		switch (getPlatform()) {
		case HTML:
			Global.log(Tags.STORAGE, "Not writing to disk on HTML backend", false);
			return false;
		case ANDROID:
		case DESKTOP:
			break;
		}

		final FileHandle fh = getStoredFileHandle(sf);
		try {
			fh.writeString(content, append);
			return true;
		} catch (GdxRuntimeException exc) {
			Global.log(Tags.STORAGE, "Could not " + (append ? "append" : "write") + " to " + sf.getFilename(),
					true);
			return false;
		}
	}

	protected abstract void writeProperties(StoredFile sf, HProperties props);

	/**
	 * @return The properties from the persistent location, if any.
	 */
	protected abstract /* @Nullable */ HProperties getStoredFile(StoredFile sf);

	protected abstract HProperties getEmptyProperties();

	protected /* @Nullable */FileHandle getStoredFileHandle(StoredFile sf) {
		if (Gdx.app == null) {
			Global.log(Tags.LIFE_CYCLE, "Cannot retrieve file handle when Gdx.app is null", true);
			return null;
		}

		switch (Gdx.app.getType()) {
		case Android:
			/* Application-private storage */
			return Gdx.files.local(sf.getFilename());
		case WebGL:
			return Gdx.files.internal(sf.getFilename());
		case Desktop:
		case HeadlessDesktop:
		case iOS:
			/* Not sure for 'Applet' */
		case Applet:
			/* On the hard drive, in the user's home */
			return Gdx.files.external(".hgames/" + gameAcronym + "/" + sf.getFilename());
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	protected/* @Nullable */FileHandle getSaveHandle() {
		if (Gdx.app == null) {
			Global.log(Tags.LIFE_CYCLE, "Cannot retrieve save handle when Gdx.app is null", true);
			return null;
		}

		switch (Gdx.app.getType()) {
		case Android:
			/* Application-private storage */
			return Gdx.files.local(HPropertiesKeys.SAVE_FILE);
		case WebGL:
			return Gdx.files.internal(HPropertiesKeys.SAVE_FILE);
		case Desktop:
		case HeadlessDesktop:
		case iOS:
			/* Not sure for 'Applet' */
		case Applet:
			/* On the hard drive, in the user's home */
			return Gdx.files.external(".hgames/" + gameAcronym + "/" + HPropertiesKeys.SAVE_FILE);
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	protected int getGameGameJoltID() {
		return 151692;
	}

	protected String getGameJoltKey() {
		return "REDACTED_GAMEJOLT_KEY";
	}

	private AchievementsAndHighScoresCenter buildAchievementsCenter() {
		if (gamejoltAPI == null) {
			switch (getPlatform()) {
			case ANDROID:
			case HTML:
				Global.log(Tags.ACHIEVEMENTS,
						"I'm either running on Android or HTML, hence disabling achievements", false);
				return new NopAchievementsAndHighScoresCenter();
			case DESKTOP:
				/* Use the local files */
				Global.log(Tags.ACHIEVEMENTS,
						"I'm running on non-GameJolt desktop, hence reading/writing achievements from/on disk",
						false);
				return new DesktopAchievementsAndHighScoresCenter(this);
			}
			throw Utils.newUnmatchedISE(getPlatform());
		} else {
			Global.log(Tags.ACHIEVEMENTS,
					"I'm running on GameJolt, hence reading/writing achievements on GameJolt", false);
			return new GameJoltAchievementsAndHighScoresCenter(gamejoltAPI);
		}
	}

	public static int getDesiredCellSize(/* @Nullable */HProperties p) {
		return getIntProperty(p, HPropertiesKeys.DESIRED_CELL_SIZE);
	}

	/**
	 * @param p
	 * @param width
	 *            Whether the width is requested.
	 * @return -1 if no width is preferred.
	 */
	public static int getPreferredSize(/* @Nullable */HProperties p, boolean width) {
		return getIntProperty(p,
				width ? HPropertiesKeys.PREFERRED_WINDOW_WIDTH : HPropertiesKeys.PREFERRED_WINDOW_HEIGHT);
	}

	/**
	 * @param p
	 * @return {@code true} if the user prefers to be in fullscreen,
	 *         {@code false} otherwise or if unknown.
	 */
	public static boolean getPreferFullscreen(/* @Nullable */HProperties p) {
		return getBooleanProperty(p, HPropertiesKeys.PREFER_FULLSCREEN);
	}

	public static Language getPreferredLanguage(/* @Nullable */HProperties p) {
		if (p == null)
			return Language.ENGLISH;
		final String property = p.getProperty(HPropertiesKeys.PREFERRED_LANGUAGE);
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

	/**
	 * The identifier of files that I store on disk.
	 * 
	 * @author smelC
	 */
	public enum StoredFile {
		PREFERENCES, ACHIEVEMENTS, HIGHSCORES;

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