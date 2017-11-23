package com.hgames.core.level.specialroom;

import com.hgames.core.level.IQuest.QuestKind;
import com.hgames.lib.Exceptions;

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
	ASSASSIN_CORRIDOR, CRACKING_STATUE, CLOSING_ROOM_TRAP, TREASURE_CHOICE_ROOM, PRISONER_ROOM, VAMPIRE_CROSS;

	/**
	 * @return The {@link QuestKind} corresponding to {@code this}.
	 */
	public QuestKind toQuestKind() {
		switch (this) {
		case ASSASSIN_CORRIDOR:
			return QuestKind.ASSASSIN_CORRIDOR;
		case CRACKING_STATUE:
			return QuestKind.CRACKING_STATUE;
		case CLOSING_ROOM_TRAP:
			return QuestKind.CLOSING_ROOM_TRAP;
		case PRISONER_ROOM:
			return QuestKind.PRISONER_ROOM;
		case TREASURE_CHOICE_ROOM:
			return QuestKind.TREASURE_CHOICE_ROOM;
		case VAMPIRE_CROSS:
			return QuestKind.VAMPIRE_CROSS;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}