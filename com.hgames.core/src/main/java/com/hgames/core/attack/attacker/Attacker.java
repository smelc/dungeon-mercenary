package com.hgames.core.attack.attacker;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class Attacker implements IAttacker {

	protected final Coord c;
	protected final Team t;
	protected final AttackerKind k;

	private static final long serialVersionUID = -6853573114086399893L;

	public Attacker(Coord c, Team t, AttackerKind k) {
		this.c = c;
		this.t = t;
		this.k = k;
	}

	@Override
	public Team getTeam() {
		return t;
	}

	@Override
	public AttackerKind getAttackerKind() {
		return k;
	}

	@Override
	public Coord toCoord() {
		return c;
	}

	/**
	 * @author smelC
	 *
	 */
	public static class Util {

		/**
		 * @param attacker
		 * @return {@code attacker}'s level, if can be obtained.
		 */
		public static /* @Nullable */ Level<?, ?> getLevel(IAttacker attacker) {
			if (attacker == null)
				return null;
			switch (attacker.getAttackerKind()) {
			case ANIMATE_ELEMENT:
				return ((IAnimate) attacker).getLevel();
			case BARREL:
			case BOMB:
			case POISON:
			case POISONOUS_AREA:
				return null;
			}
			throw Exceptions.newUnmatchedISE(attacker.getAttackerKind());
		}

	}
}