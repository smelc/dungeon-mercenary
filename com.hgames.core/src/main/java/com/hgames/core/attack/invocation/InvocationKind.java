package com.hgames.core.attack.invocation;

import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;

/**
 * The different instances of the {@link SpellKind#INVOCATION} spell.
 * 
 * @author smelC
 */
public enum InvocationKind {
	/** Invoke 3 ghouls */
	GHOUL_3,
	/** Invoke 9 skeletons */
	SKELETON_9,
	/** Invoke 3 treeling */
	TREELING_3,
	/** Invoke 1 vampire */
	YOUNG_VAMPIRE_1;

	/** @return The number of monsters to invoke. */
	public int size() {
		switch (this) {
		case GHOUL_3:   	  return 3;
		case SKELETON_9:	  return 9;
		case TREELING_3: 	  return 3;
		case YOUNG_VAMPIRE_1: return 1;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/** @return The kind of animate that this invocation produces. */
	public MKind toMKind() {
		switch (this) {
		case GHOUL_3: 		  return MKind.GHOUL;
		case SKELETON_9: 	  return MKind.SKELETON;
		case TREELING_3:	  return MKind.TREELING;
		case YOUNG_VAMPIRE_1: return MKind.YOUNG_VAMPIRE;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

}
