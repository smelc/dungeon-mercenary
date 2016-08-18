package com.hgames.shared.item;

import java.util.EnumMap;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * A single runic. Implementations must be immutable, and so can be shared
 * freely.
 * 
 * @author smelC
 */
public interface IRunic extends Item {

	/**
	 * A convenience method, equivalent to {@code enchant(1)}.
	 * 
	 * @return A variant of this runic whose strength has been increased by 1.
	 */
	public IRunic enchant();

	/**
	 * @return A variant of this runic whose strength has been
	 *         increased/decreased by {@code number}.
	 */
	public IRunic enchant(int number);

	/**
	 * @return The level of enchantment on this runic.
	 */
	public int getLevel();

	public RunicKind getRunicKind();

	@Override
	public boolean equals(Object o);

	@Override
	public int hashCode();

	/**
	 * @author smelC
	 */
	public static enum RunicKind {
		/** The kind that just increases the damages */
		VANILLA(new IColor.Impl(255, 255, 255)),
		/** The kind to slay dragons */
		DRAGON_SLAYING(new IColor.Impl(240, 214, 2)),
		/** The kind to push back opponents */
		FORCE(new IColor.Impl(248, 144, 131)),
		/** The kind to electrocute opponents */
		LIGHTNING(new IColor.Impl(0, 252, 252)),
		/** The kind to slay orc and goblins */
		ORC_N_GOBS_SLAYING(new IColor.Impl(160, 213, 0)),
		/** The kind to paralyze opponents */
		PARALYSIS(new IColor.Impl(250, 7, 119)),
		/** The kind to poison opponents */
		POISON(new IColor.Impl(26, 140, 0)), /* TROLL_SLAYING, */
		/** The kind to instantly kill */
		QUIETUS(new IColor.Impl(140, 0, 63)),
		/** The kind to slay undeads */
		UNDEAD_SLAYING(new IColor.Impl(181, 181, 181)),
		/** The kind to suck life of opponents */
		VAMPIRISM(new IColor.Impl(255, 0, 0));

		private final IColor color;

		private RunicKind(IColor color) {
			this.color = color;
		}

		public IColor getColor() {
			return color;
		}

		public SlayingKind toSlayingKind() {
			switch (this) {
			case DRAGON_SLAYING:
				return SlayingKind.DRAGON;
			case ORC_N_GOBS_SLAYING:
				return SlayingKind.ORC_N_GOBS;
			case UNDEAD_SLAYING:
				return SlayingKind.UNDEAD;
			case FORCE:
			case LIGHTNING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case VAMPIRISM:
			case VANILLA:
				throw new IllegalStateException(this + " isn't a runic of slaying");
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isSlaying() {
			switch (this) {
			case DRAGON_SLAYING:
			case ORC_N_GOBS_SLAYING:
			case UNDEAD_SLAYING:
				return true;
			case FORCE:
			case LIGHTNING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case VAMPIRISM:
			case VANILLA:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum SlayingKind {
		DRAGON, ORC_N_GOBS, UNDEAD;
	}

	/**
	 * Actions available on runics.
	 * 
	 * @author smelC
	 */
	public static enum RunicActionKind {
		APPLY, DROP
	}

	/**
	 * @author smelC
	 */
	public static class Util {

		public static final RunicKind[] NON_VANILLAS;

		private static final EnumMap<RunicKind, IRunic> RUNICS = new EnumMap<RunicKind, IRunic>(
				RunicKind.class);

		static {
			for (RunicKind rk : RunicKind.values())
				RUNICS.put(rk, new IRunic.Impl(1, rk));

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
		private static int arithmeticProbability(int level) {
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

		public static IRunic getReadOnlyLevel1(RunicKind rk) {
			return RUNICS.get(rk);
		}

		/**
		 * @param rk
		 * @param level
		 *            {@code rk}'s level.
		 * @return The probability that {@code rk} triggers
		 */
		public static int probability(RunicKind rk, int level) {
			int base = arithmeticProbability(level);
			switch (rk) {
			case DRAGON_SLAYING:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_SLAYING:
			case PARALYSIS:
			case POISON:
				// case TROLL_SLAYING:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return base;
			case VANILLA:
				Global.errLog(Tags.COMBAT, "Probability of boost runic should not be requested");
				return 0;
			case QUIETUS:
				return base / 2;
			}
			throw Utils.newUnmatchedISE(rk);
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

		/**
		 * @param msgs
		 * @param runic
		 * @return A string of the form "+x foo", except for the vanilla runic
		 *         for which it returns "+x".
		 */
		public static IColoredString<IColor> presentRunic(IMessages msgs, IRunic runic) {
			final IColoredString<IColor> result = IColoredString.Impl.create();
			final int level = runic.getLevel();

			final RunicKind rk = runic.getRunicKind();

			final IColor runicColor = runic.getRunicKind().getColor();

			if (level < 0)
				result.append('-', runicColor);
			else if (0 < level)
				result.append('+', runicColor);

			if (level != 0)
				result.appendInt(Math.abs(level), runicColor);

			if (rk != RunicKind.VANILLA) {
				result.append(' ', null);
				result.append(msgs.presentRunicKind(rk), runicColor);
			}

			return result;
		}
	}

	/**
	 * @author smelC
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
		public final <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg) {
			/* Method used for the inventory and the status panel */
			final IColoredString<IColor> buf = IColoredString.Impl.create();
			final IColor c = kind.getColor();
			buf.append(toDraw(), c);
			buf.append(' ', null);
			buf.append(msg.someRunic(level, kind), null);
			return buf;
		}

		@Override
		public final ItemKind getItemKind() {
			return Item.ItemKind.RUNIC;
		}

		@Override
		public IRunic enchant() {
			return enchant(1);
		}

		@Override
		public IRunic enchant(int number) {
			return number == 0 ? this : new Impl(level + number, kind);
		}

		@Override
		public int getLevel() {
			return level;
		}

		@Override
		public IRunic.RunicKind getRunicKind() {
			return kind;
		}

		@Override
		public boolean isMetallic() {
			return false;
		}

		@Override
		public boolean shouldAutoPick() {
			/* So that the AddRunicsPanel can pop up (see Game::tryMove) */
			return true;
		}

		@Override
		public String toString() {
			return kind + "+" + level;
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
