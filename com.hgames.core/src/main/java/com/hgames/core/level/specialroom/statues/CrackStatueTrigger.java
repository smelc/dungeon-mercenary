package com.hgames.core.level.specialroom.statues;

/**
 * Why a statue is cracking.
 * 
 * @author smelC
 */
public enum CrackStatueTrigger {
	/**
	 * Trigger when an animate stepped on a cell triggering cracking (used for
	 * slaying weapon quest and vampire weapon quest).
	 */
	CELL_TRIGGER,
	/** Trigger because a statue was negated */
	NEGATION,
}
