package com.hgames.core.monster.mkinds;

import com.hgames.core.Colors;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 */
// FIXME Move me to Monsters
public enum TotemKind {
	FURY, REGENERATION, SLOWNESS, HASTE, TOUGHNESS;

	public IColor getIColor() {
		switch (this) {
		case FURY:
			return Colors.TOTEM_FURY;
		case REGENERATION:
			return Colors.LIFE;
		case SLOWNESS:
			return SpellKind.SLOWNESS.getIColor();
		case HASTE:
			return Colors.HASTE;
		case TOUGHNESS:
			return Colors.TOTEM_TOUGHNESS;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public MKind toMKind() {
		switch (this) {
		case FURY:
			return MKind.TOTEM_FURY;
		case REGENERATION:
			return MKind.TOTEM_REGENERATION;
		case SLOWNESS:
			return MKind.TOTEM_SLOWNESS;
		case HASTE:
			return MKind.TOTEM_HASTE;
		case TOUGHNESS:
			return MKind.TOTEM_TOUGHNESS;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public boolean isPositive() {
		switch (this) {
		case FURY:
		case HASTE:
		case REGENERATION:
		case TOUGHNESS:
			return true;
		case SLOWNESS:
			return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
