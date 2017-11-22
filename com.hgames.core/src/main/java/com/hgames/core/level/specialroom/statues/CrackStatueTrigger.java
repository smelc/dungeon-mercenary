package com.hgames.core.level.specialroom.statues;

/**
 * Why a statue is cracking.
 * 
 * @author smelC
 */
public enum CrackStatueTrigger {
	/** Trigger when an animate stepped on a cell triggering cracking */
	CELL_TRIGGER,
	/** Trigger because a statue was negated */
	NEGATION,
}
