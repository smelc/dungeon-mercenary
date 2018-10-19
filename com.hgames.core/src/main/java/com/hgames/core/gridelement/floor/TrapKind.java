package com.hgames.core.gridelement.floor;

import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

public enum TrapKind {
	FIREBALL,
	PARALYSIS,
	POISON;

	public IColor getIColor() {
		switch (this) {
		case FIREBALL: return Colors.RED;
		case PARALYSIS: return RunicKind.PARALYSIS.getColor();
		case POISON: return RunicKind.POISON.getColor();
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public Tile getTile() {
		switch (this) {
		case FIREBALL: return Tile.FIRE_1;
		case PARALYSIS: return Tile.FIRE_PINK_1;
		case POISON: return Tile.FIRE_GREEN_1;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
