package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * A single runic.
 * 
 * @author Clément Hurlin
 */
public interface IRunic extends Item {

	/**
	 * @return A variant of this runic whose strength has been increased by 1.
	 */
	public IRunic enchant();

	/**
	 * @return The level of enchantment on this runic.
	 */
	public int getLevel();

	public String present(IMessages msg);

	public RunicKind getRunicKind();

	@Override
	public boolean equals(Object o);

	@Override
	public int hashCode();

	/**
	 * @author Clément Hurlin
	 */
	public static enum RunicKind {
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

		public static final RunicKind[] NON_VANILLAS;

		static {
			final RunicKind[] rks = RunicKind.values();
			NON_VANILLAS = new RunicKind[rks.length - 1];
			int i = 0;
			for (int j = 0; j < rks.length; j++) {
				final RunicKind rk = rks[j];
				if (rk == RunicKind.VANILLA)
					continue;
				NON_VANILLAS[i++] = rk;
			}
		}

		/**
		 * @param level
		 */
		public static int arithmeticProbability(int level) {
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

		public static int getParalysisDuration(int level) {
			/* +1 required, because we tick turns before resolving them */
			return level == 0 ? 0 : level + 1;
		}
	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl extends Item.Skeleton implements IRunic {

		protected final int level;
		protected final IRunic.RunicKind kind;

		private static final long serialVersionUID = -5548225535248259118L;

		/**
		 * @param level
		 *            The level of enchantment.
		 * @param kind
		 *            The runic's kind.
		 */
		public Impl(int level, RunicKind kind) {
			this.level = level;
			this.kind = kind;
		}

		@Override
		public final boolean eligibleToReceiveRunics() {
			return false;
		}

		@Override
		public IRunics getRunics() {
			return new IRunics.Impl(this);
		}

		@Override
		public final Item addRunics(IRunics runics) {
			/* Should not happen */
			return this;
		}

		@Override
		public final char toDraw() {
			return Constants.RUNIC;
		}

		@Override
		public final IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.RUNIC;
		}

		@Override
		public final <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg,
				boolean expandRunics) {
			return IColoredString.Impl.create("Runics should not make it to the inventory, this is a bug",
					null);
		}

		@Override
		public final ItemKind getItemKind() {
			return Item.ItemKind.RUNIC;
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
			if (kind != RunicKind.VANILLA) {
				result.append(" ");
				result.append(msg.ofRunicKind(kind));
			}
			return result.toString();
		}

		@Override
		public IRunic.RunicKind getRunicKind() {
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
