package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.messages.IMessages;

/**
 * A single runic.
 * 
 * @author Clément Hurlin
 */
public interface IRunic {

	/**
	 * @return A variant of this runic whose strength has been increased by 1.
	 */
	public IRunic enchant();

	/**
	 * @return The level of enchantment on this runic.
	 */
	public int getLevel();

	public String present(IMessages msg);

	public Kind getKind();

	@Override
	public boolean equals(Object o);

	@Override
	public int hashCode();

	/**
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		/** The kind that just increases the damages */
		VANILLA, DRAGON_SLAYING, FORCE, LIGHTNING, ORC_N_GOBS_SLAYING, PARALYSIS, POISON, TROLL_SLAYING, QUIETUS, UNDEAD_SLAYING, VAMPIRISM;

		public IColor getColor() {
			switch (this) {
			case DRAGON_SLAYING:
				return new IColor.Impl(240, 214, 2);
			case FORCE:
				return new IColor.Impl(248, 144, 131);
			case LIGHTNING:
				return new IColor.Impl(0, 252, 252);
			case ORC_N_GOBS_SLAYING:
				return new IColor.Impl(160, 213, 0);
			case PARALYSIS:
				return new IColor.Impl(250, 7, 119);
			case POISON:
				return new IColor.Impl(26, 140, 0);
			case QUIETUS:
				return new IColor.Impl(140, 0, 63);
			case TROLL_SLAYING:
				return new IColor.Impl(0, 83, 11);
			case UNDEAD_SLAYING:
				return new IColor.Impl(181, 181, 181);
			case VAMPIRISM:
				return new IColor.Impl(255, 0, 0);
			case VANILLA:
				return new IColor.Impl(255, 255, 255);
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Util {

		/**
		 * @param level
		 */
		public static int geometricProbability(int level) {
			int result = 0;
			int add = 10;
			/* 10+9+8+7+.. */
			for (int i = 1; i <= level && 0 < add; i++) {
				result += add;
				add--;
			}
			assert result <= 100;
			return result;
		}

		/**
		 * @param flyingDistance
		 * @return The damages done when a monster was sent flying because of
		 *         force, and got stopped by a wall or another monster.
		 */
		public static int forceFlyingDamages(int flyingDistance) {
			return flyingDistance * 3;
		}
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IRunic {

		protected final int level;
		protected final IRunic.Kind kind;

		/**
		 * @param level
		 *            The level of enchantment.
		 * @param kind
		 *            The runic's kind.
		 */
		public Impl(int level, Kind kind) {
			this.level = level;
			this.kind = kind;
		}

		@Override
		public IRunic enchant() {
			return new Impl(level + 1, kind);
		}

		@Override
		public int getLevel() {
			return level;
		}

		@Override
		public String present(IMessages msg) {
			if (level == 0)
				return "";

			final StringBuilder result = new StringBuilder();
			if (level < 0)
				result.append('-');
			result.append(Math.abs(level));
			if (kind != Kind.VANILLA) {
				result.append(" ");
				result.append(msg.of(kind));
			}
			return result.toString();
		}

		@Override
		public IRunic.Kind getKind() {
			return kind;
		}

		@Override
		public String toString() {
			return String.format("%s +%d", kind, level);
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((kind == null) ? 0 : kind.hashCode());
			result = prime * result + level;
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			final IRunic.Impl other = (IRunic.Impl) obj;
			if (kind != other.kind)
				return false;
			if (level != other.level)
				return false;
			return true;
		}

	}
}
