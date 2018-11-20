package com.hgames.core;

import com.hgames.core.pool.HPool;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle;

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

	/**
	 * The RNG that doesn't matter for stability. It is nevertheless used to resolve
	 * attacks.
	 */
	public final IRNG detailRNG;

	public static boolean OMNISCIENT = false;

	public static final boolean DEBUG;
	public static final boolean EXTRA_DEBUG;
	public static final String MAIL = "";

	/** The gap between two consecutive cell sizes */
	public static final int ASCII_OFFSET = 2;
	public static final int PIXELS_TILE_SIZE = 24;
	/** The gap between two consecutive cell sizes */
	public static final int PIXELS_OFFSET = PIXELS_TILE_SIZE / 4;

	/**
	 * <b>No reference to this field should be added.</b>
	 * 
	 * Can be overridden by the command line when {@link #DEBUG} holds (give --ascii
	 * or --pixels).
	 */
	public static final boolean PIXELS = true;

	/**
	 * This field configures the instance of the game. Can be overridden by the
	 * command line when {@link #DEBUG} holds (give "--game foo")
	 */
	private static final String TITLE_ACRONYM = "rve"; // "dm"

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
	public Global(HPool pool, IRNG detailRng) {
		this.pool = pool;
		this.detailRNG = detailRng;
	}

	public HPool getPool() {
		return pool;
	}

	/**
	 * <b>No calls to this method should be added.</b>
	 * 
	 * @param acronym
	 *            The acronym overriding {@link #TITLE_ACRONYM} or null
	 * @param ascii
	 *            Whether to use the ASCII backend or the pixels one
	 */
	public static HTitle<?> getTitle(/* @Nullable */ String acronym, boolean ascii) {
		final String base = acronym == null ? TITLE_ACRONYM : acronym;
		final HTitle<?> dm = new DMTitle(ascii);
		if (base.equals(dm.getAcronym()))
			return dm;
		final HTitle<?> oma = new RVETitle(ascii);
		if (base.equals(oma.getAcronym()))
			return oma;
		throw new IllegalStateException("Unrecognized game acronym: " + base);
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
			logger.log("hgames " + tag, message, err);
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
	public interface ILogger {

		public void log(String tag, String message, boolean err);

		public void log(String tag, String message, Throwable t);

	}
}
