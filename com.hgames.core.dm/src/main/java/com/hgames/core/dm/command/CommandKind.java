package com.hgames.core.dm.command;

/**
 * @author smelC
 */
public enum CommandKind {
	/** Command to request an item */
	GIMME,
	/** Command to invoke a monster */
	INVOKE,
	/** Command to remove the cooldown of all spells */
	REJUVENATE;
}
