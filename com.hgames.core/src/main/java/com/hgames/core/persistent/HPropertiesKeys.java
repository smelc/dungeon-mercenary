package com.hgames.core.persistent;

import com.hgames.core.HPropertiesValues;
import com.hgames.core.messages.Language;

/**
 * Keys used in {@link HProperties}.
 * 
 * @author smelC
 * 
 * @see HPropertiesValues
 */
public class HPropertiesKeys {

	/** The key to indicate the amount of blood spatter */
	public static final String BLOOD_SPATTER_LEVEL = "BLOOD_SPATTER_LEVEL";

	/**
	 * The key of the property indicating whether the dagger's special attack has
	 * been already suggested. The corresponding value is a boolean.
	 */
	public static final String DAGGER_SPECIAL_ATTACK_SUGGESTION = "DAGGER_SPECIAL_ATTACK_SUGGESTION";

	/**
	 * The key of the property indicating whether the suggestion to do a dash move
	 * has been already suggested.
	 */
	public static final String DASH_SUGGESTION = "DASH_SUGGESTION";

	public static final String DESIRED_CELL_SIZE = "DESIRED_CELL_SIZE";

	/**
	 * The key of the property indicating whether the suggestion to drink a life or
	 * health potion has been already suggested. The corresponding value is a
	 * boolean.
	 */
	public static final String LIFE_OR_HEALTH_SUGGESTION = "LIFE_OR_HEALTH_SUGGESTION";
	/**
	 * Whether the user prefers fullscreen. Makes sense only on desktop. It is a
	 * Boolean property.
	 */
	public static final String PREFER_FULLSCREEN = "PREFER_FULLSCREEN";

	/**
	 * Whether the user likes its status panel (bars) to the right of the screen. It
	 * is a Boolean property.
	 */
	public static final String PREFER_STATUS_PANEL_RIGHT = "PREFER_STATUS_PANEL_RIGHT";

	/**
	 * The preferred font. Possible keys are {@link HPropertiesValues#FONT_CLASSY}
	 * and {@link HPropertiesValues#FONT_PIXELY}.
	 */
	public static final String PREFFERED_FONT = "PREFERRED_FONT";

	/**
	 * The preferred language. English if unset. The corresponding value must
	 * correspond to the <em>name</em> of a member of {@link Language}. If not (for
	 * example if a language support was removed), English will be used.
	 */
	public static final String PREFERRED_LANGUAGE = "PREFERRED_LANGUAGE";

	/**
	 * The preferred height when in windowed mode. Makes sense only on desktop.
	 */
	public static final String PREFERRED_WINDOW_HEIGHT = "PREFERRED_WINDOW_HEIGHT";

	/**
	 * The preferred width when in windowed mode. Makes sense only on desktop.
	 */
	public static final String PREFERRED_WINDOW_WIDTH = "PREFERRED_WINDOW_WIDTH";

	public final static String SAVE_FILE = "save0";

	/** The preferred volume. Mapped to 0, 1, .., 10 */
	public final static String SOUND_VOLUME = "SOUND_VOLUME";

}
