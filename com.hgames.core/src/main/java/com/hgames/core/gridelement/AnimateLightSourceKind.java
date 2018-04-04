package com.hgames.core.gridelement;

import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.TotemKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

/**
 * A projection from {@link MKind} to the members that cast light.
 * 
 * @author smelC
 */
public enum AnimateLightSourceKind {
	/** Kind corresponding to {@link MKind#PINK_ARCHER} */
	PINK_ARCHER,
	/** Kind corresponding to {@link MKind#LICH} */
	LICH,
	MASTER_OF_RATS,
	/** Kind corresponding to {@link MKind#TOTEM_FURY} */
	TOTEM_FURY,
	/** Kind corresponding to {@link MKind#TOTEM_REGENERATION} */
	TOTEM_REGENERATION,
	/** Kind corresponding to {@link MKind#TOTEM_SLOWNESS} */
	TOTEM_SLOWNESS,
	/** Kind corresponding to {@link MKind#TOTEM_HASTE} */
	TOTEM_HASTE,
	/** Kind corresponding to {@link MKind#TOTEM_TOUGHNESS} */
	TOTEM_TOUGHNESS;

	public int getIntensity() {
		switch (this) {
		case PINK_ARCHER:
			return 5;
		case LICH:
			return 6;
		case MASTER_OF_RATS:
			return 5;
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return 7;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public IColor getColor() {
		switch (this) {
		case TOTEM_FURY:
			return TotemKind.FURY.getIColor();
		case TOTEM_REGENERATION:
			return TotemKind.REGENERATION.getIColor();
		case TOTEM_SLOWNESS:
		case PINK_ARCHER:
		case LICH:
			return TotemKind.SLOWNESS.getIColor();
		case TOTEM_HASTE:
			return TotemKind.HASTE.getIColor();
		case TOTEM_TOUGHNESS:
			return TotemKind.TOUGHNESS.getIColor();
		case MASTER_OF_RATS:
			return RunicKind.POISON.getColor();
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public boolean isRemovedByNegation() {
		switch (this) {
		case PINK_ARCHER:
		case LICH:
		case MASTER_OF_RATS:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return true;
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
