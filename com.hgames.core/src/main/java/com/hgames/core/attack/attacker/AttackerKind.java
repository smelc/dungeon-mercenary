package com.hgames.core.attack.attacker;

import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;

/**
 * @author smelC
 */
public enum AttackerKind {
	/** Kind corresponding to {@code IAnimate} */
	ANIMATE_ELEMENT,
	/** Kind corresponding to {@code Bomb} */
	BOMB,
	/** Kind corresponding to {@code Barrel} */
	BARREL,
	/** Kind used for poisoning */
	POISON,
	/** Kind corresponding to {@link PoisonousAreaKind} */
	POISONOUS_AREA;
}