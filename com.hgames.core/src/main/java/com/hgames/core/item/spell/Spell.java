package com.hgames.core.item.spell;

import java.io.Serializable;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunic.SlayingKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public interface Spell extends Item, ItemWithRunics, DistanceItem, Serializable {

	public Spell boost();

	@Override
	public Spell deepClone();

	public void drain();

	/**
	 * @return The spell's kind or null for a blank spell.
	 */
	public /* @Nullable */ SpellKind getSpellKind();

	/** @return The level showed to the user */
	public int getDisplayedLevel();

	/**
	 * @return The level used to solve the spell, <i>most of the time<i>. Exceptions
	 *         are tagged (SPELL-USE-DLEVEL) (but some of them are missing I
	 *         believe).
	 */
	public int getEffectiveLevel();

	public void recordCast(IAnimate caster);

	public int getCastDistance(IAnimate caster);

	/**
	 * @return The duration of this spell
	 * @throws IllegalStateException
	 *             If {@link SpellKind#getDuration()} throws this exception
	 */
	public int getDuration();

	/** @return The cooldown that remains or 0 if the spell is ready */
	public int getActualCooldown();

	/** @return The cooldown to set when the spell is cast */
	public int getFormalCooldown();

	/** The spell's radius or anything negative if irrelevant */
	public int getRadius();

	public boolean isReady();

	public boolean isBlank();

	/**
	 * @param manyColorsLevel
	 *            0 if not of many colors.
	 * @param manyColorsContribution
	 *            Where to record cooldowns done thanks to manyColorsLevel being > 0
	 * @return Whether something changed
	 */
	public boolean tickTurn(int manyColorsLevel, /* @Nullable */ MutableInt manyColorsContribution);

	public IColor toOffensiveColor();

	/**
	 * @author smelC
	 */
	public enum SpellKind {
		// Don't rename members, they are used in i18n bundles
		/** Fury without the decrease of damages taken */
		BLOOD_LUST, CRUMBLE_WALL, DRAGON_BREATH, DRAGON_SLAYING, FINGER_OF_DEATH, FIREBOLT, FORCE, HEALTH, DARK_INVOCATION, LAY_EGG, LIGHTNING,
		/** Makes all spells need cooldown again */
		MAGIC_DRAIN, PARALYSIS, POISON, PROTECTION, ORC_N_GOBS_N_TROLLS_SLAYING, QUIETUS, RAISE_SKELETON, SLOWNESS, UNDEAD_SLAYING, TELEPORTATION, VAMPIRISM;

		static {
			for (SpellKind sk : SpellKind.values()) {
				int nbVariation = 0;
				if (sk.cooldownVaries())
					nbVariation++;
				if (sk.damageVaries())
					nbVariation++;
				if (sk.durationVaries())
					nbVariation++;
				if (nbVariation != 1)
					Global.errLog(Tags.GAME, "Unexpected number of boost variation for " + sk + ": " + nbVariation);
			}

			for (SpellKind sk : SpellKind.values())
				// Check assertion in getIColor
				sk.getIColor(null);
		}

		public boolean canBeGenerated() {
			switch (this) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case DARK_INVOCATION:
			case LAY_EGG:
				return false;
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return Whether this spell must be cast as soon as possible (no matter the
		 *         preferred distance, etc.)
		 */
		public boolean castAsap() {
			switch (this) {
			case DRAGON_BREATH:
			case LAY_EGG:
			case MAGIC_DRAIN:
				return true;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case DARK_INVOCATION:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public int getCooldown() {
			switch (this) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case LAY_EGG:
			case LIGHTNING:
			case FIREBOLT:
			case FORCE:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case POISON:
			case SLOWNESS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return 5 + 4;
			case RAISE_SKELETON:
				// 16
				return FIREBOLT.getCooldown() + 7;
			case DARK_INVOCATION:
			case FINGER_OF_DEATH:
				// 24
				return RAISE_SKELETON.getCooldown() + 8;
			case TELEPORTATION:
				/*
				 * Because it's quite a powerful spell (it is very versatile). Boosting it
				 * reduces cooldown by 2.
				 */
				return (PROTECTION.getCooldown() + PARALYSIS.getCooldown()) / 2;
			case PARALYSIS:
				return (QUIETUS.getCooldown() / 3) * 2;
			case HEALTH:
				/* Because waiting would make health too strong */
			case PROTECTION:
				/* Because protection stacks, it's pretty powerful */
				return 14 + 4;
			case QUIETUS:
				return 40 + 4;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getCooldownVariationPerBoostLevel() {
			switch (this) {
			case TELEPORTATION:
			case QUIETUS:
				return 2;
			case CRUMBLE_WALL:
			case BLOOD_LUST:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return 1;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getCastDistance(boolean casterIsPlayer) {
			if (casterIsPlayer)
				/* What is that ? */
				return 4;

			switch (this) {
			case FINGER_OF_DEATH:
			case LAY_EGG:
				return 1;
			case DRAGON_BREATH:
				return 4;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DARK_INVOCATION:
			case MAGIC_DRAIN:
			case RAISE_SKELETON:
				return 5 + 4;
			case FIREBOLT:
			case DRAGON_SLAYING:
			case FORCE:
			case HEALTH:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case PROTECTION:
			case POISON:
			case SLOWNESS:
			case QUIETUS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return 6 + 4;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public IColor getIColor(@SuppressWarnings("unused") SpellColorClient client) {
			final IColor result = getIColor0();
			assert result.getAlpha() == 255;
			return result;
		}

		public boolean cooldownVaries() {
			switch (this) {
			case BLOOD_LUST:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case SLOWNESS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return false;
			case LAY_EGG: // Dummy, because a variation is required
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case DARK_INVOCATION:
			case TELEPORTATION:
			case RAISE_SKELETON:
			case QUIETUS:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean durationVaries() {
			switch (this) {
			case BLOOD_LUST:
			case PARALYSIS:
			case POISON:
			case SLOWNESS:
				return true;
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean damageVaries() {
			switch (this) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
				return false;
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				/* Kind of for these last five */
			case FORCE:
			case HEALTH:
			case MAGIC_DRAIN:
			case PROTECTION:
			case VAMPIRISM:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/** The spell's radius or anything negative if irrelevant */
		public int getRadius() {
			switch (this) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case FINGER_OF_DEATH:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case MAGIC_DRAIN:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case FORCE:
			case LIGHTNING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case VAMPIRISM:
				return -1;
			case FIREBOLT:
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				return 1;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isDrainedByNegationPotion(boolean ownerIsPlayer) {
			switch (this) {
			case DRAGON_BREATH:
			case LAY_EGG:
				/*
				 * Because it is implemented as a spell for monsters, but it isn't one
				 */
				return ownerIsPlayer;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case HEALTH:
			case DARK_INVOCATION:
			case MAGIC_DRAIN:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case DRAGON_SLAYING:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return Whether this spell needs a line of sight to be cast.
		 */
		public boolean needLOS() {
			return toBeamSpellKind() != null || toProjectileSpellKind() != null;
		}

		public BeamSpellKind toBeamSpellKind() {
			switch (this) {
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case BLOOD_LUST:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case MAGIC_DRAIN:
			case PROTECTION:
			case RAISE_SKELETON:
			case TELEPORTATION:
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				return null;
			case FORCE:
				return BeamSpellKind.FORCE;
			case LIGHTNING:
				return BeamSpellKind.LIGHTNING;
			case PARALYSIS:
				return BeamSpellKind.PARALYSIS;
			case POISON:
				return BeamSpellKind.POISON;
			case QUIETUS:
				return BeamSpellKind.QUIETUS;
			case SLOWNESS:
				return BeamSpellKind.SLOWNESS;
			case VAMPIRISM:
				return BeamSpellKind.VAMPIRISM;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public ProjectileSpellKind toProjectileSpellKind() {
			switch (this) {
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case BLOOD_LUST:
			case FINGER_OF_DEATH:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case MAGIC_DRAIN:
			case PROTECTION:
			case RAISE_SKELETON:
			case TELEPORTATION:
			case FORCE:
			case LIGHTNING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case SLOWNESS:
			case VAMPIRISM:
				return null;
			case FIREBOLT:
				return ProjectileSpellKind.FIREBOLT;
			case DRAGON_SLAYING:
				return ProjectileSpellKind.DRAGON_SLAYING;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				return ProjectileSpellKind.ORC_N_GOBS_N_TROLLS_SLAYING;
			case UNDEAD_SLAYING:
				return ProjectileSpellKind.UNDEAD_SLAYING;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean shouldBeListedInMonstersDescription() {
			switch (this) {
			case LAY_EGG:
				return false;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case DARK_INVOCATION:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		private IColor getIColor0() {
			switch (this) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
				return Colors.WHITE;
			case LAY_EGG:
				return com.hgames.lib.color.Colors.GREEN;
			case FINGER_OF_DEATH:
				/* Delegate to QUIETUS */
				return SpellKind.QUIETUS.getIColor0();
			case DRAGON_BREATH:
			case FIREBOLT:
				return Colors.RED;
			case HEALTH:
				return Potion.HEALTH.getIColor();
			case MAGIC_DRAIN:
				return com.hgames.core.Colors.MAGIC_DRAIN;
			case PROTECTION:
				return com.hgames.core.Colors.PROTECTION;
			case SLOWNESS:
				return com.hgames.core.Colors.SLOWNESS;
			case DARK_INVOCATION:
			case RAISE_SKELETON:
				return RunicKind.ofSpellKind(SpellKind.UNDEAD_SLAYING).getColor();
			case TELEPORTATION:
				return com.hgames.core.Colors.TELEPORTATION;
			case DRAGON_SLAYING:
			case FORCE:
			case PARALYSIS:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
			case POISON:
			case QUIETUS:
			case VAMPIRISM:
				return RunicKind.ofSpellKind(this).getColor();
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return Whether there's an occurrence of {@code sk} in {@code spells} whose
		 *         effective level is not {@code effectiveLevel}.
		 */
		public static boolean differingLevel(/* @Nullable */ List<? extends Spell> spells, SpellKind sk,
				int effectiveLevel) {
			if (spells == null)
				return false;
			final int sz = spells.size();
			for (int i = 0; i < sz; i++) {
				final Spell spell = spells.get(i);
				if (spell == null)
					continue;
				final SpellKind in = spell.getSpellKind();
				if (in != null && in.equals(sk) && spell.getEffectiveLevel() != effectiveLevel)
					return true;
			}
			return false;
		}

		/** @return The number of occurrences of {@code sk} in {@code spells}. */
		public static int frequency(/* @Nullable */ List<? extends Spell> spells, SpellKind sk) {
			int result = 0;
			if (spells != null) {
				final int sz = spells.size();
				for (int i = 0; i < sz; i++) {
					final Spell spell = spells.get(i);
					if (spell == null)
						continue;
					final SpellKind in = spell.getSpellKind();
					if (in != null && in.equals(sk))
						result++;
				}
			}
			return result;
		}

		public static int getProtectionAmount(int level) {
			return Math.max(0, getFireboltOrSlayingDamage(true, level) - 3);
		}

		public static int getHealthAmount(int level) {
			return getFireboltOrSlayingDamage(true, level);
		}

		public static int getDamage(SpellKind sk, int level) {
			switch (sk) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case FORCE:
			case DARK_INVOCATION:
			case LAY_EGG:
			case LIGHTNING: /* Use LightningSolver::getLightningDamage instead */
			case MAGIC_DRAIN:
			case PARALYSIS:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
				Global.errLog(Tags.GAME,
						"Requesting damages of " + sk + ". This is unexpected to do so via this method.");
				return 0;
			case DRAGON_BREATH:
				return getVanillaBreathDamage(level);
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				return getFireboltOrSlayingDamage(false, level);
			case FIREBOLT:
				return getFireboltOrSlayingDamage(true, level);
			case HEALTH:
				return getHealthAmount(level);
			case POISON:
				return getPoisonCumulativeDamage(level);
			case PROTECTION:
				return getProtectionAmount(level);
			case VAMPIRISM:
				return getVampirismAmount(level);
			}
			throw Utils.newUnmatchedISE(sk);
		}

		public static int getDuration(int displayedLevel) {
			/* +1 required, because we tick turns before resolving them */
			return displayedLevel + 1;
		}

		/**
		 * @param effectiveLevel
		 * @return The maximum of skeletons that can be simultaneously commanded with
		 *         {@link SpellKind#RAISE_SKELETON}.
		 */
		public static int getMaxSkeletons(int effectiveLevel) {
			/* -3 so that the spell's effective level can be passed. max is a defense. */
			return Math.max(3, (effectiveLevel * 3) - 3);
		}

		public static int getPoisonCumulativeDamage(int duration) {
			int result = 0;
			int i = duration;
			while (0 < i) {
				result += i;
				i--;
			}
			return result;
		}

		private static int getVampirismAmount(int level) {
			return (getFireboltOrSlayingDamage(true, level) / 3) * 2;
		}

		private static int getFireboltOrSlayingDamage(boolean firebolt, int level) {
			return /* base */ 4 + /* boost */ ((level * 3) * (firebolt ? 1 : 2));
		}

		private static int getVanillaBreathDamage(int level) {
			return getFireboltOrSlayingDamage(true, level);
		}

		public PathChoosingSolver.ThrowableOrSpellTarget getTargetKind() {
			switch (this) {
			case CRUMBLE_WALL:
				return PathChoosingSolver.ThrowableOrSpellTarget.WALL;
			case BLOOD_LUST:
			case HEALTH:
			case PROTECTION:
				return PathChoosingSolver.ThrowableOrSpellTarget.ALLY_OR_ITSELF;
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return PathChoosingSolver.ThrowableOrSpellTarget.ENEMY;
			case RAISE_SKELETON:
				return PathChoosingSolver.ThrowableOrSpellTarget.BURIED;
			case DARK_INVOCATION:
			case LAY_EGG:
				return PathChoosingSolver.ThrowableOrSpellTarget.NONE;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/** @return The probability used when generating it, to obtain its level */
		public int getBoostProbability() {
			switch (this) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FINGER_OF_DEATH:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case POISON:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return 66;
			case PARALYSIS:
			case QUIETUS:
				return 33;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isRayUnstoppable() {
			switch (this) {
			case LIGHTNING:
			case DRAGON_BREATH:
				return true;
			case FINGER_OF_DEATH:
			case FORCE:
			case DARK_INVOCATION:
			case LAY_EGG:
			case MAGIC_DRAIN:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case SLOWNESS:
			case VAMPIRISM:
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case HEALTH:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PROTECTION:
			case RAISE_SKELETON:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum BeamSpellKind {
		FORCE, LIGHTNING, PARALYSIS, POISON, QUIETUS, SLOWNESS, VAMPIRISM;

		public /* @Nullable */ RunicKind toRunicKind() {
			switch (this) {
			case FORCE:
				return RunicKind.FORCE;
			case LIGHTNING:
				return RunicKind.LIGHTNING;
			case PARALYSIS:
				return RunicKind.PARALYSIS;
			case POISON:
				return RunicKind.POISON;
			case QUIETUS:
				return RunicKind.QUIETUS;
			case VAMPIRISM:
				return RunicKind.VAMPIRISM;
			case SLOWNESS:
				return null;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	public static enum ProjectileSpellKind {
		DRAGON_SLAYING, FIREBOLT, ORC_N_GOBS_N_TROLLS_SLAYING, UNDEAD_SLAYING;

		@Deprecated
		public boolean burnsSpellsDown() {
			switch (this) {
			case FIREBOLT:
				return true;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public SlayingKind toSlayingKind() {
			switch (this) {
			case FIREBOLT:
				return null;
			case DRAGON_SLAYING:
				return SlayingKind.DRAGON;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				return SlayingKind.ORC_N_GOBS_N_TROLLS;
			case UNDEAD_SLAYING:
				return SlayingKind.UNDEAD;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static /* @Nullable */ ProjectileSpellKind ofSpellKind(SpellKind sk) {
			switch (sk) {
			case FIREBOLT:
				return ProjectileSpellKind.FIREBOLT;
			case DRAGON_SLAYING:
				return ProjectileSpellKind.DRAGON_SLAYING;
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				return ProjectileSpellKind.ORC_N_GOBS_N_TROLLS_SLAYING;
			case UNDEAD_SLAYING:
				return ProjectileSpellKind.UNDEAD_SLAYING;
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case DRAGON_BREATH:
			case FINGER_OF_DEATH:
			case FORCE:
			case HEALTH:
			case DARK_INVOCATION:
			case LAY_EGG:
			case LIGHTNING:
			case MAGIC_DRAIN:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
			case VAMPIRISM:
				return null;
			}
			throw Exceptions.newUnmatchedISE(sk);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum SpellActionKind implements CurseAffectedAction, ItemAction {
		CAST, DROP;

		@Override
		public boolean forbiddenWhenCursed() {
			switch (this) {
			case CAST:
				return false;
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case CAST:
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case CAST:
			case DROP:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case CAST:
				return null;
			case DROP:
				return CommonMenuAction.DROP;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

}
