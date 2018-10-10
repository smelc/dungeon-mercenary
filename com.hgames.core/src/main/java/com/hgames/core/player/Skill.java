package com.hgames.core.player;

/**
 * Skills that the play can learn.
 * 
 * @author smelC
 */
public enum Skill {
	/** Critical on 18-20 (requires {@link #HENCHMAN}) */
	ASSASSIN,
	DOUBLE_WIELDER,
	/** +2 attack +2 damage with axes */
	EXPERT_AXE,
	/** +2 attack +2 damage with swords */
	EXPERT_SWORD,
	/** Dash distance 2 */
	FAST,
	/** Dash distance 3 (requires {@link #FAST}) */
	FAST_LIGHTING,
	/** Critical on 19-20 */
	HENCHMAN,
	/** Attack matches the opponent's attack */
	HEROISM,
	/** Inventory space +2 */
	HOARDER,
	/** +1 Damage */
	STRONG,
	/** Inventory space +2 (requires {@link HOARDER}) */
	SURVIVALIST,
}
