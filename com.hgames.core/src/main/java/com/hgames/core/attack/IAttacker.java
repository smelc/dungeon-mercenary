package com.hgames.core.attack;

import java.io.Serializable;

import com.hgames.core.Positioned;
import com.hgames.core.team.Team;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface IAttacker extends Positioned, Serializable {

	/**
	 * @return This element's team or {@code null} if unapplicable.
	 */
	public Team getTeam();

	public AttackerKind getAttackerKind();

	/**
	 * @author smelC
	 */
	public static enum AttackerKind {
		/** Kind corresponding to {@code IAnimate} */
		ANIMATE_ELEMENT,
		/** Kind corresponding to {@code Bomb} */
		BOMB,
		/** Kind corresponding to {@code Barrel} */
		BARREL, POISON;
	}

	/**
	 * @author smelC
	 */
	public static final class Impl implements IAttacker {

		protected final Coord c;
		protected final Team t;
		protected final AttackerKind k;

		private static final long serialVersionUID = -6853573114086399893L;

		public Impl(Coord c, Team t, AttackerKind k) {
			this.c = c;
			this.t = t;
			this.k = k;
		}

		@Override
		public final int getX() {
			return c.x;
		}

		@Override
		public final int getY() {
			return c.y;
		}

		@Override
		public Coord toCoord() {
			return c;
		}

		@Override
		public boolean setCoord(Coord c) {
			return false;
		}

		@Override
		public boolean setX(int x) {
			return false;
		}

		@Override
		public boolean setY(int y) {
			return false;
		}

		@Override
		public boolean ensureCoord(int ensuredX, int ensuredY) {
			/* Because the coord cannot be set */
			return getX() == ensuredX && getY() == ensuredY;
		}

		@Override
		public Team getTeam() {
			return t;
		}

		@Override
		public AttackerKind getAttackerKind() {
			return k;
		}

	}

}
