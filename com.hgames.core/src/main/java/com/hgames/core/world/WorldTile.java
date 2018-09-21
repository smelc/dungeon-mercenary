package com.hgames.core.world;

/**
 * @author smelC
 */
public enum WorldTile {
	/** Full black tile */
	BLACK,
	/** Dungeons */
	/** Evil */
	DUNGEON_EVIL, DUNGEON_EVIL_VANQUISHED,
	/** Goblins */
	DUNGEON_GOBLINS, DUNGEON_GOBLINS_VANQUISHED,
	/** Kobolds */
	DUNGEON_KOBOLDS, DUNGEON_KOBOLDS_VANQUISHED,
	/** Ogres and trolls */
	DUNGEON_OGRES_N_TROLLS, DUNGEON_OGRES_N_TROLLS_VANQUISHED,
	/** Orcs */
	DUNGEON_ORCS, DUNGEON_ORCS_VANQUISHED,
	/** Rats */
	DUNGEON_RATS, DUNGEON_RATS_VANQUISHED,
	/** Undead easy */
	DUNGEON_UNDEAD_EASY, DUNGEON_UNDEAD_EASY_VANQUISHED,
	/** Undead hard */
	DUNGEON_UNDEAD_HARD, DUNGEON_UNDEAD_HARD_VANQUISHED,
	/** Fog of war */
	FOW1, FOW2, FOW3, FOW4, FOW5, FOW6, FOW7, FOW8, FOW9,
	/** The tile of the full map */
	MAP, MONSTER_SWORDMAN_BLUE,
	/** Full white tile */
	WHITE,
}
