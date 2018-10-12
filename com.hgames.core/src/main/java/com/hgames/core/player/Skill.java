package com.hgames.core.player;

import com.hgames.core.backend.tiles.Tile;
import com.hgames.lib.Exceptions;

/** Skills learnable by the player */
public enum Skill {
	/** Critical on 18-20 (requires {@link #EXPERT}) */
	ASSASSIN,
	/** +2 Damage (requires {@link STRONG}). */
	BRUTE,
	/** +2 to evasion */
	DODGE,
	// /** +4 Damage when attack is in same direction as move of previous turn */
	// CHARGE,
	/** Can wield two weapons simultaneously. Exclusive with {@link #STRONG}. */
	DOUBLE_WIELDER,
	/** Critical on 19-20. Exclusive with {@link #STRONG} */
	EXPERT,
	/** +2 to evasion (requires {@link #DODGE}) */
	EVASIVE,
	/** Dash distance 2 */
	FAST,
	/** Dash distance 3 (requires {@link #FAST}). Exclusive with {@link #STRONG}. */
	FAST_LIGHTING,
	// /** Free attack to an adjacent enemy after having killed one */
	// FOLLOW_THROUGH,
	/** +2 to evasion when wielding a shield */
	FOOT_SOLDIER,
	/** +2 to evasion and +2 to attack when wielding a shield and a sword (requires {@link #FOOT_SOLDIER}) */
	KNIGHT,
	/** Attack matches the opponent's attack */
	HEROISM,
	/** Inventory space +2 */
	HOARDER,
	/** 1/6 chance for spells not to use a charge when cast */
	MAGIC_INITIATE,
	/** 3/6 chance for spells not to use a charge when cast (requires {@link MAGIC_101}) */
	MAGIC_SORCERER,
	/** 5/6 chance for spells not to use a charge when cast (requires {@link MAGIC_SORCERER}) */
	MAGIC_WIZARD,
	/** +2 attack +2 damage with axes */
	MASTERY_AXE,
	/** +2 attack +2 damage with swords */
	MASTERY_SWORD,
	/** +2 attack */
	SOLDIER,
	/** +2 Damage.  Exclusive with {@link EXPERT}. */
	STRONG,
	/** Inventory space +2 (requires {@link HOARDER}) */
	SURVIVALIST,
	/** +2 attack (requires {@link SOLDIER}) */
	WARRIOR;
	/** Free attack on enemy moving on squares that are adjacent to you */
	// ZONE_OF_CONTROL

	public Tile toTile() {
		switch (this) {
		case ASSASSIN: return Tile.PSKILL_ASSASSIN;
		case BRUTE: return Tile.PSKILL_BRUTE;
		case DODGE: return Tile.PSKILL_DODGE;
		case DOUBLE_WIELDER: return Tile.PSKILL_DOUBLE_WIELDER;
		case EVASIVE: return Tile.PSKILL_EVASIVE;
		case EXPERT: return Tile.PSKILL_EXPERT;
		case FAST: return Tile.PSKILL_FAST;
		case FAST_LIGHTING: return Tile.PSKILL_FAST_LIGHTING;
		case FOOT_SOLDIER: return Tile.PSKILL_FOOT_SOLDIER;
		case HEROISM: return Tile.PSKILL_HEROISM;
		case HOARDER: return Tile.PSKILL_HOARDER;
		case KNIGHT: return Tile.PSKILL_KNIGHT;
		case MAGIC_INITIATE: return Tile.PSKILL_MAGIC_INITIATE;
		case MAGIC_SORCERER: return Tile.PSKILL_MAGIC_SORCERER;
		case MAGIC_WIZARD: return Tile.PSKILL_MAGIC_WIZARD;
		case MASTERY_AXE: return Tile.PSKILL_MASTERY_AXE;
		case MASTERY_SWORD: return Tile.PSKILL_MASTERY_SWORD;
		case SOLDIER: return Tile.PSKILL_SOLDIER;
		case STRONG: return Tile.PSKILL_STRONG;
		case SURVIVALIST: return Tile.PSKILL_SURVIVALIST;
		case WARRIOR: return Tile.PSKILL_WARRIOR;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
