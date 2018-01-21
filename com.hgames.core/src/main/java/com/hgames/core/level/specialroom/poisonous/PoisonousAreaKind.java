package com.hgames.core.level.specialroom.poisonous;

import com.hgames.core.Colors;
import com.hgames.core.attack.attacker.AttackerKind;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public enum PoisonousAreaKind implements IFGColorProvider, IAttacker {
	PARALYSIS, POISON;

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.POISONOUS;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	public IColor getIColor() {
		switch (this) {
		case PARALYSIS:
			return RunicKind.PARALYSIS.getColor();
		case POISON:
			return Colors.POISON_FG;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/**
	 * @return The probability with which a cell of an area of this king triggers
	 *         (on 100).
	 */
	public int getTriggerProbability() {
		switch (this) {
		case PARALYSIS:
			/* 1/8 */
			return 12;
		case POISON:
			/* 1/3 */
			return 33;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public int getLevel() {
		switch (this) {
		case PARALYSIS:
			return 3;
		case POISON:
			return 5;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	@Override
	public Team getTeam() {
		return null;
	}

	@Override
	public AttackerKind getAttackerKind() {
		return AttackerKind.POISONOUS_AREA;
	}

	@Override
	public Coord toCoord() {
		return null;
	}
}
