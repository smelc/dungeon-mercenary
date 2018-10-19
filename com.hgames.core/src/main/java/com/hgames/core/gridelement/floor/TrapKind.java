package com.hgames.core.gridelement.floor;

import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

public enum TrapKind {
	FIREBALL,
	FIREBOLT,
	PARALYSIS,
	POISON,
	STUN,
	TOXIC;

	/* Should be consistent with #isSmall */
	public static final TrapKind[] SMALL = { FIREBOLT, STUN, TOXIC };
	public static final TrapKind[] LARGE = { FIREBALL, PARALYSIS, POISON };

	static {
		for (TrapKind small : SMALL)
			assert small.getLevel() == 2;
		for (TrapKind large : LARGE)
			assert large.getLevel() == 4;
	}

	public IColor getIColor() {
		switch (this) {
		case FIREBALL:  case FIREBOLT: return Colors.RED;
		case PARALYSIS: case STUN:     return RunicKind.PARALYSIS.getColor();
		case POISON:    case TOXIC:    return RunicKind.POISON.getColor();
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public Tile getTile() {
		switch (this) {
		case FIREBALL:  return Tile.FIRE_1;
		case FIREBOLT:  return Tile.FIRE_2_SMALLER;
		case PARALYSIS: return Tile.FIRE_PINK_1;
		case POISON:    return Tile.FIRE_GREEN_1;
		case STUN:      return Tile.FIRE_PINK_2_SMALLER;
		case TOXIC:     return Tile.FIRE_GREEN_2_SMALLER;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public int getLevel() {
		switch (this) {
		case FIREBOLT: case STUN: case TOXIC:       return 2;
		case FIREBALL: case PARALYSIS: case POISON: return 4;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public boolean isSmall() {
		switch (this) {
		case FIREBOLT: case STUN: case TOXIC: 		return true;
		case FIREBALL: case PARALYSIS: case POISON: return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
