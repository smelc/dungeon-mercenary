package com.hgames.core;

import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * Stuff that is global to a game.
 * 
 * <p>
 * This class isn't {@code Serializable}. C'est fait exprès :-) Faut pas le
 * changer..
 * </p>
 * 
 * @author smelC
 */
public class Global {

	public final HPool pool;

	public IMessages messages;

	/**
	 * The RNG that doesn't matter for stability. It is nevertheless used to resolve
	 * attacks.
	 */
	public final IRNG detailRNG;

	public static boolean OMNISCIENT = false;

	public static final boolean DEBUG;
	public static final boolean EXTRA_DEBUG;

	public static final int ASCII_OFFSET = 2;
	public static final int PIXELS_TILE_SIZE = 24;
	public static final int PIXELS_OFFSET = PIXELS_TILE_SIZE / 2;

	/** <b>No reference to this field should be added.</b> */
	public static final boolean PIXELS = true; // false;

	/** <b>No reference to this field should be added.</b> */
	@SuppressWarnings("rawtypes")
	public static final HTitle TITLE = new DMTitle();

	/**
	 * This field configures the instance of the game.
	 */
	public static final String TITLE_ACRONYM = DMTitle.INSTANCE.getAcronym();

	public static final String VERSION = "18-04-30";

	/**
	 * This is usually a design faux pas to have a public non-final static field,
	 * but this is the less-worst method.
	 */
	public static ILogger logger;

	static {
		boolean val;
		try {
			val = Boolean.valueOf(System.getProperty("com.hgames.core.global.extraDebug")).booleanValue();
		} catch (NumberFormatException e) {
			val = false;
		}
		EXTRA_DEBUG = val;

		if (val)
			DEBUG = true;
		else {
			try {
				val = Boolean.valueOf(System.getProperty("com.hgames.core.global.debug")).booleanValue();
			} catch (NumberFormatException e) {
				val = false;
			}
			DEBUG = val;
		}
	}

	/**
	 * A fresh instance, initialized with the defaults.
	 * 
	 * <b>There should be at most one living instance at all times.</b>
	 */
	public Global(HPool pool, Language l, IRNG detailRng) {
		this.pool = pool;
		this.detailRNG = detailRng;

		setLanguage(l);
	}

	/**
	 * If you're calling this method, you should also likely store the corresponding
	 * preference.
	 * 
	 * @param l
	 */
	public void setLanguage(Language l) {
		/* The default */
		switch (l) {
		case ENGLISH:
			this.messages = new EnglishMessages();
			break;
		// case GERMAN:
		// this.messages = new GermanMessages();
		// break;
		}

		log(Tags.INFOS, "Set language to " + l.name(), false);
	}

	public HPool getPool() {
		return pool;
	}

	/**
	 * Method calling {@code Gdx.app.log(String, String)} if possible.
	 * 
	 * @param tag
	 * @param message
	 * @param err
	 *            Whether this is an error message.
	 */
	public static void log(String tag, String message, boolean err) {
		if (logger == null) {
			(err ? System.err : System.out).println(tag + ":" + message);
		} else
			logger.log("dm " + tag, message, err);
	}

	public static void log(String tag, String message, Throwable t) {
		if (logger == null) {
			System.err.println("[" + tag + "] " + message);
			t.printStackTrace();
		} else
			logger.log(tag, message, t);
	}

	public static void logIfDebug(String tag, String message, boolean err) {
		if (DEBUG)
			log(tag, message, err);
	}

	public static void errLog(String tag, String message) {
		log(tag, message, true);
	}

	public static void infoLog(String tag, String message) {
		log(tag, message, false);
	}

	/**
	 * @author smelC
	 */
	// FIXME Use hgameslib's ILogger
	public interface ILogger {

		public void log(String tag, String message, boolean err);

		public void log(String tag, String message, Throwable t);

	}
}
