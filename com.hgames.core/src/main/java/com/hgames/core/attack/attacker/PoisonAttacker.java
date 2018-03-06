package com.hgames.core.attack.attacker;

import com.hgames.core.team.Team;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class PoisonAttacker implements IAttacker {

	public static final IAttacker INSTANCE = new PoisonAttacker();

	private static final long serialVersionUID = 8915413800597033684L;

	@Override
	public Team getTeam() {
		return null;
	}

	@Override
	public AttackerKind getAttackerKind() {
		return AttackerKind.POISON;
	}

	@Override
	public Coord toCoord() {
		return null;
	}

}
