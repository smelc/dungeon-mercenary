package com.hgames.core;

import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;

/**
 * Values used in {@link HProperties}.
 * 
 * @author smelC
 * 
 * @see HPropertiesKeys
 */
public class HPropertiesValues {

	/** A value of the key {@link HPropertiesKeys#PREFERRED_FONT}. */
	public static final String FONT_CLASSY = "classy";

	/** A value of the key {@link HPropertiesKeys#PREFERRED_FONT}. The default. */
	public static final String FONT_PIXELY = "pixely";

	public static final boolean STATUS_PANEL_LEFT_VALUE = false;
	public static final boolean STATUS_PANEL_RIGHT_VALUE = !STATUS_PANEL_LEFT_VALUE;

}
