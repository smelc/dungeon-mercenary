package com.hgames.core.level;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;

/**
 * @author smelC
 */
public enum QuestKind {
	/** Empty throne room */
	ABANDONED_THRONE_ROOM,
	/** Closing corridor in which a {@link MKind#GOBLIN_ASSASSIN} is created. */
	ASSASSIN_CORRIDOR,
	/** Rooms whose walls close when you enter it */
	CLOSING_ROOM_TRAP, CEMETERY,
	/** Statue that cracks when you walk nearby */
	CRACKING_STATUE,
	/** A room with a reward, guarded by something */
	DEFENDED_REWARD,
	/** A room packed with {@link MKind#CHAOS_DOG} and a reward inside */
	DOGS_IN_A_ROOM,
	/** Throne room with goblin king */
	GOBLIN_KING,
	/** Throne room with goblin queen */
	GOBLIN_QUEEN,
	/** A cell which invokes a monster when stepped upon by a player */
	INVOKE_EVIL_CELL,
	/**
	 * Room in which an ally is in a statue (any {@link MKind} whose default team is
	 * {@link Team#PLAYER_ALLIES}), there's a negation potion in the level; and
	 * possibly a note to give hints.
	 */
	PETRIFIED_ALLY,
	/**
	 * Room in which 1 to 3 gargoyles are petrified and whose trigger is the whole
	 * room.
	 */
	PETRIFIED_GARGOYLES,
	POISONOUS_AREA,
	PRIESTS_INVOKING,
	/** Room in which an ally can be obtained */
	PRISONER_ROOM,
	/** A room fully packed with {@link MKind#SKELETON}, potions of negations outside,
	 *  and a reward inside */
	SKELETONS_IN_A_ROOM,
	/** Slayer weapon that makes 4 monsters statues crack when picking it up */
	SLAYER_WEAPON,
	/** Treasure room */
	TREASURE_CHOICE_ROOM,
	/** Cross triggering a vampire to appear when stepping on it */
	VAMPIRE_CROSS,
	/** Vampire weapon that makes 4 vampire statues crack when picking it up */
	VAMPIRE_WEAPON,
	/** A cell decorated like a library, with a kobold wizard that shows up when entering it */
	WIZARD_LIBRARY;

	/** @return The maximum number of instances of this quest in a single level */
	public int maxInLevel() {
		switch (this) {
		case ABANDONED_THRONE_ROOM:
		case ASSASSIN_CORRIDOR:
		case CEMETERY:
		case CLOSING_ROOM_TRAP:
		case DEFENDED_REWARD:
		case DOGS_IN_A_ROOM:
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
		case INVOKE_EVIL_CELL:
		case PETRIFIED_ALLY:
		case PETRIFIED_GARGOYLES:
		case PRIESTS_INVOKING:
		case SKELETONS_IN_A_ROOM:
		case SLAYER_WEAPON:
		case VAMPIRE_CROSS:
		case VAMPIRE_WEAPON:
		case WIZARD_LIBRARY:
			return 1;
		case CRACKING_STATUE:
		case POISONOUS_AREA:
		case PRISONER_ROOM:
		case TREASURE_CHOICE_ROOM:
			return 3;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/**
	 * @return Something non-null if this quest kind is associated to an
	 *         implementation of {@link SpecialRoomCreator}.
	 */
	public /* @Nullable */ SpecialRoomKind toSpecialRoomKind() {
		switch (this) {
		case ABANDONED_THRONE_ROOM:
		case CEMETERY:
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
		case POISONOUS_AREA:
			return null;
		case CRACKING_STATUE:
		case PETRIFIED_ALLY:
		case PETRIFIED_GARGOYLES:
			return SpecialRoomKind.CRACKING_STATUE;
		case DEFENDED_REWARD:       return SpecialRoomKind.DEFENDED_REWARD;
		case DOGS_IN_A_ROOM: 	    
		case SKELETONS_IN_A_ROOM:   return SpecialRoomKind.PACKED_MONSTERS_ROOM;
		case INVOKE_EVIL_CELL: 	    return SpecialRoomKind.INVOKE_EVIL_CELL;
		case PRISONER_ROOM: 	    return SpecialRoomKind.PRISONER_ROOM;
		case ASSASSIN_CORRIDOR:     return SpecialRoomKind.ASSASSIN_CORRIDOR;
		case CLOSING_ROOM_TRAP:     return SpecialRoomKind.CLOSING_ROOM_TRAP;
		case PRIESTS_INVOKING:      return SpecialRoomKind.PRIESTS_INVOKING;
		case SLAYER_WEAPON:
		case VAMPIRE_WEAPON:	    return SpecialRoomKind.STATUES_GUARDED_WEAPON;
		case TREASURE_CHOICE_ROOM:  return SpecialRoomKind.TREASURE_CHOICE_ROOM;
		case VAMPIRE_CROSS: 		return SpecialRoomKind.VAMPIRE_CROSS;
		case WIZARD_LIBRARY: 		return SpecialRoomKind.WIZARD_LIBRARY;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public static IMonstersGroupGenerator<MKind, IAnimate> monsterGeneratorForGoblinQuest(boolean queenOrKing) {
		final IMonstersGroupGenerator<MKind, IAnimate> goblins = MGGBuilder.list(MKind.GOBLIN, 3,
				5 + (queenOrKing ? 0 : 1));
		final MKind ruler = queenOrKing ? MKind.GOBLIN_QUEEN : MKind.GOBLIN_KING;
		final int spiceMax = 1 + (queenOrKing ? 0 : 1);
		final IMonstersGroupGenerator<MKind, IAnimate> spices = MGGBuilder.and(
				MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN_MECHANIC, 1, spiceMax),
				MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN_NECROMANCER, 1, spiceMax),
				MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN_NINJA, 1, spiceMax));
		return MGGBuilder.and(goblins, ruler, spices);
	}

}
