package com.hgames.core.item;

import java.util.EnumMap;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttackSolver.Trigger;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.title.HTitle;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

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
	public IRunic deepClone();

	@Override
	public boolean equals(Object o);

	@Override
	public int hashCode();

	/**
	 * @author smelC
	 */
	public static enum RunicKind {
		/* Do not rename members, names are use in i18n */
		/** The kind that just increases the damages */
		VANILLA(new ImmutableIColor(255, 255, 255)),
		/** The kind to slay dragons */
		DRAGON_SLAYING(new ImmutableIColor(240, 214, 2)),
		/** The kind to push back opponents */
		FORCE(com.hgames.core.Colors.FORCE),
		/** The kind to electrocute opponents */
		LIGHTNING(new ImmutableIColor(0, 252, 252)),
		/** The kind to slay orc and goblins and trolls */
		ORC_N_GOBS_N_TROLLS_SLAYING(new ImmutableIColor(160, 213, 0)),
		/** The kind to paralyze opponents */
		PARALYSIS(new ImmutableIColor(250, 7, 119)),
		/** The kind to poison opponents */
		POISON(com.hgames.core.Colors.POISON),
		/** The kind to instantly kill */
		QUIETUS(new ImmutableIColor(140, 0, 63)),
		/** The kind to slay undeads */
		UNDEAD_SLAYING(new ImmutableIColor(181, 181, 181)),
		/** The kind to suck life of opponents */
		VAMPIRISM(new ImmutableIColor(255, 0, 0));

		private final IColor color;

		private RunicKind(IColor color) {
			this.color = color;
		}

		public IColor getColor() {
			return color;
		}

		public /* @Nullable */ SlayingKind toSlayingKind() {
			switch (this) {
			case DRAGON_SLAYING:
				return SlayingKind.DRAGON;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				return SlayingKind.ORC_N_GOBS_N_TROLLS;
			case UNDEAD_SLAYING:
				return SlayingKind.UNDEAD;
			case FORCE:
			case LIGHTNING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case VAMPIRISM:
			case VANILLA:
				return null;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The corresponding spell kind, or null if it's a boost rune.
		 */
		public /* @Nullable */ SpellKind toSpellKind() {
			switch (this) {
			case DRAGON_SLAYING:
				return SpellKind.DRAGON_SLAYING;
			case FORCE:
				return SpellKind.FORCE;
			case LIGHTNING:
				return SpellKind.LIGHTNING;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				return SpellKind.ORC_N_GOBS_N_TROLLS_SLAYING;
			case PARALYSIS:
				return SpellKind.PARALYSIS;
			case POISON:
				return SpellKind.POISON;
			case QUIETUS:
				return SpellKind.QUIETUS;
			case UNDEAD_SLAYING:
				return SpellKind.UNDEAD_SLAYING;
			case VAMPIRISM:
				return SpellKind.VAMPIRISM;
			case VANILLA:
				return null;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The runic kind corresponding to {@code sk}, or null if none.
		 */
		public static /* @Nullable */ RunicKind ofSpellKind(SpellKind sk) {
			switch (sk) {
			case DRAGON_SLAYING:
				return RunicKind.DRAGON_SLAYING;
			case FORCE:
				return RunicKind.FORCE;
			case LIGHTNING:
				return RunicKind.LIGHTNING;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				return RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING;
			case PARALYSIS:
				return RunicKind.PARALYSIS;
			case POISON:
				return RunicKind.POISON;
			case QUIETUS:
				return RunicKind.QUIETUS;
			case UNDEAD_SLAYING:
				return RunicKind.UNDEAD_SLAYING;
			case VAMPIRISM:
				return RunicKind.VAMPIRISM;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case HEALTH:
			case INVOCATION:
			case LAY_EGG:
			case MAGIC_DRAIN:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
				return null;
			}
			throw Utils.newUnmatchedISE(sk);
		}

		public boolean isSlaying() {
			return toSlayingKind() != null;
		}
	}

	/**
	 * @author smelC
	 */
	public static enum SlayingKind {
		DRAGON, ORC_N_GOBS_N_TROLLS, UNDEAD;

		public RunicKind toRunicKind() {
			switch (this) {
			case DRAGON:
				return RunicKind.DRAGON_SLAYING;
			case ORC_N_GOBS_N_TROLLS:
				return RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING;
			case UNDEAD:
				return RunicKind.UNDEAD_SLAYING;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * Actions available on runics.
	 * 
	 * @author smelC
	 */
	public static enum RunicActionKind implements ItemAction {
		APPLY, DROP;

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case APPLY:
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case APPLY:
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case APPLY:
				return CommonMenuAction.APPLY;
			case DROP:
				return CommonMenuAction.DROP;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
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
		 * @param title
		 * 			null for deprecated callers (transitional)
		 * @param rk
		 * @param level
		 *            {@code rk}'s level.
		 * @return The probability that {@code rk} triggers
		 */
		public static int probability(HTitle<?> title, RunicKind rk, int level, Trigger trigger) {
			switch (trigger) {
			case SHIELD:
				switch (rk) {
				case DRAGON_SLAYING:
				case FORCE:
				case LIGHTNING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case PARALYSIS:
				case POISON:
				case UNDEAD_SLAYING:
				case VAMPIRISM:
				case VANILLA:
					/* Should match ItemDescription.RunicsTableContributor#addRunic */
					return 100;
				case QUIETUS:
					/* Do not return 100! */
					/* Recurse */
					return probability(title, rk, level, Trigger.WEAPON) * 4;
				}
				throw Exceptions.newUnmatchedISE(rk);
			case ARMOR:
			case WEAPON:
				break;
			}

			switch (title.getKind()) {
			case DM:
				int base = arithmeticProbability(level);
				switch (rk) {
				case DRAGON_SLAYING:
				case FORCE:
				case LIGHTNING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case PARALYSIS:
				case POISON:
				case UNDEAD_SLAYING:
				case VAMPIRISM:
					return base;
				case VANILLA:
					Global.errLog(Tags.COMBAT, "Probability of boost runic should not be requested");
					return 0;
				case QUIETUS:
					/* Dividing by 2, because hey quietus is kickass */
					return base / 2;
				}
				throw Utils.newUnmatchedISE(rk);
			case RVE:
				switch (rk) {
				case DRAGON_SLAYING: case ORC_N_GOBS_N_TROLLS_SLAYING: case UNDEAD_SLAYING:
					return 100;
				default:
					assert false;
					//$FALL-THROUGH$
				case FORCE: case LIGHTNING: case PARALYSIS:
				case POISON: case QUIETUS: case VAMPIRISM: case VANILLA:
					return level <= 0 ? 0 : Math.min(100, (rk == RunicKind.QUIETUS ? 4 : 15) * level);
				}
			}
			throw Utils.newUnmatchedTitle(title);
		}

		/**
		 * @param flyingDistance
		 * @return The damages done when a monster was sent flying because of
		 *         force, and got stopped by a wall or another monster.
		 */
		public static int forceFlyingDamages(int flyingDistance) {
			return flyingDistance * 3;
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
	public static final class Impl extends Item.Skeleton implements IRunic {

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
		public final boolean eligibleToReceiveRune(RunicKind rk) {
			return false;
		}

		@Override
		public final boolean equipable() {
			return false;
		}

		@Override
		public IRunics getRunics() {
			return new IRunics.Impl(this);
		}

		@Override
		public boolean isCursed() {
			return false;
		}

		@Override
		public final char toDraw() {
			return Constants.RUNIC;
		}

		@Override
		public final IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
			return IFGColorProvider.FGColorProviderKind.RUNIC;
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
		public boolean canBurn() {
			return false;
		}

		@Override
		public boolean shouldAutoPick() {
			/* So that the AddRunicsPanel can pop up (see Game::tryMove) */
			return true;
		}

		@Override
		public IRunic deepClone() {
			return new Impl(level, kind);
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
