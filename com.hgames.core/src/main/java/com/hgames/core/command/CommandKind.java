package com.hgames.core.command;

/**
 * @author smelC
 */
public enum CommandKind {
	/** Command to fall to the next level */
	FALL,
	/** Command to request an item */
	GIMME,
	/** Command to invoke a monster */
	INVOKE,
	/** Command to kill all enemies of players in the current level */
	KILLALL,
	HIDESHOWALLTRAPS,
	/** Command to remove the cooldown of all spells */
	REJUVENATE;
}
