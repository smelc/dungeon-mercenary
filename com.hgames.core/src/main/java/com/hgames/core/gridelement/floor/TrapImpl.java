package com.hgames.core.gridelement.floor;

import com.hgames.core.attack.attacker.AttackerKind;
import com.hgames.core.team.Team;

import squidpony.squidmath.Coord;

public final class TrapImpl implements Trap {

	protected final TrapKind kind;
	protected boolean known;

	private static final long serialVersionUID = -823238119723961375L;

	public TrapImpl(TrapKind kind, boolean known) {
		this.kind = kind;
		this.known = known;
	}

	@Override
	public AttackerKind getAttackerKind() {
		return AttackerKind.TRAP;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.TRAP;
	}

	@Override
	public Team getTeam() {
		return null;
	}

	@Override
	public TrapKind getTrapKind() {
		return kind;
	}

	@Override
	public boolean isKnown() {
		return known;
	}

	@Override
	public void setKnown(boolean val) {
		known = val;
	}

	@Override
	public Coord toCoord() {
		return null;
	}

	@Override
	public char toDraw() {
		return '^';
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

}
