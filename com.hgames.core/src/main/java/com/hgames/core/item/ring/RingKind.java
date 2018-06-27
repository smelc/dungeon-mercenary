package com.hgames.core.item.ring;

import com.hgames.core.Colors;
import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 */
public enum RingKind {
	// Do not rename members, names are used in i18n
	/** Ring that allows you to feel enemies */
	AWARENESS,
	/** Ring that increases your changes of doing successful special attacks */
	DEXTERITY,
	/** Ring that decreases the damages you take */
	TOUGHNESS,
	/** Ring that increases your damages */
	STRENGTH,
	/** Ring that increases your distance of vision */
	SIGHT;
	/*
	 * This one is too complex to balance for now. Let's wait until I have
	 * experience with spells.
	 */
	// /** Ring that decreases your cooldown time */
	// WISDOM;

	public IColor getColor() {
		switch (this) {
		case AWARENESS:
			return RunicKind.VANILLA.getColor();
		case DEXTERITY:
			return Potion.LIFE.getIColor();
		case STRENGTH:
			return Colors.MESSAGES_REDISH;
		case TOUGHNESS:
			return Colors.TOUGHNESS;
		case SIGHT:
			return Potion.TELEPATHY.getIColor();
		// case WISDOM:
		// return RunicKind.LIGHTNING.getColor();
		}
		throw Utils.newUnmatchedISE(this);
	}

	public int getBoostProbability() {
		switch (this) {
		case AWARENESS:
		case SIGHT:
			return 66;
		case DEXTERITY:
		case STRENGTH:
		case TOUGHNESS:
			return 33;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public static int getAwarenessIncrease(Ring r) {
		return Math.max(0, r.getVanillaLevel() * AWARENESS_MULTIPLIER);
	}

	/** The number of cells to which awareness extends per level */
	public static final int AWARENESS_MULTIPLIER = 2;

	/** The number of cells to which sight extends per level */
	public static final int SIGHT_MULTIPLIER = 1;

	/** The number of hit points that toughness saves per hit per level */
	public static final int TOUGHNESS_MULTIPLIER = 1;

}
