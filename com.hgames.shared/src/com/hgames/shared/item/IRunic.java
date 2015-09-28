package com.hgames.shared.item;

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
		VANILLA, DRAGON_SLAYING, FORCE, LIGHTNING, ORC_N_GOBS_SLAYING, PARALYSIS, POISON, TROLL_SLAYING, QUIETUS, SANCTUARY, UNDEAD_SLAYING, VAMPIRISM,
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
