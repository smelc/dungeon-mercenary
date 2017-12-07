package com.hgames.core.level.specialroom;

/**
 * The kind of special areas that can be generated.
 * 
 * @author smelC
 */
public enum SpecialRoomKind {
	/*
	 * If you add a kind corresponding to a quest, update
	 * QuestKind.toSpecialRoomKind
	 */
	ASSASSIN_CORRIDOR, CRACKING_STATUE, CLOSING_ROOM_TRAP, TREASURE_CHOICE_ROOM, PRISONER_ROOM,
	/** Room where 4 statues are around a special weapon */
	STATUES_GUARDED_WEAPON, VAMPIRE_CROSS;
}