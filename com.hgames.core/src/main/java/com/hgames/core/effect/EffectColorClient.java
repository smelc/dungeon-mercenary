package com.hgames.core.effect;

/**
 * @author smelC
 */
public enum EffectColorClient {
	/** A client that uses the color to display text in a description */
	DESCRIPTION_TEXT,
	/** The overlay applied to the whole map, such as when drinking a fury potion */
	MAP_OVERLAY,
	/**
	 * A client that wants the old behavior (before the introduction of this enum)
	 */
	ORIGINAL,
	/** The "remains" part of a bar in the status panel */
	STATUS_PANEL_BAR_LEFT,
	/** The "consumed" part of a bar in the status panel */
	STATUS_PANEL_BAR_RIGHT,
	/**
	 * The text within a bar of the status panel, for a monster (on its life bar)
	 */
	STATUS_PANEL_BAR_TEXT_MONSTER,
	/** The text within a bar of the status panel (on its own bar) */
	STATUS_PANEL_BAR_TEXT_PLAYER,
	/** Colors for a tint like animation */
	TINT;
}
