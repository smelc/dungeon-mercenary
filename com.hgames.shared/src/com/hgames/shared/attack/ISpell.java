package com.hgames.shared.attack;

import java.io.Serializable;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.SpellBook.WizardLevel;

/**
 * @author smelC
 */
public interface ISpell extends Serializable {

	public SpellKind getSpellKind();

	/**
	 * @param wl
	 *            The level of the caster
	 */
	public void recordCast(WizardLevel wl);

	public int getCastDistance(WizardLevel wl);

	/**
	 * @param wl
	 * @return The duration of this spell
	 * @throws IllegalStateException
	 *             If {@link SpellKind#getDuration()} throws this exception
	 */
	public int getDuration(WizardLevel wl);

	public boolean ready();

	/**
	 * @return If something changed.
	 */
	public boolean tickTurn();

	/**
	 * @author smelC
	 */
	public enum SpellKind {
		/** Fury without the decrease of damages taken */
		BLOOD_LUST, DRAGON_BREATH, PROTECTION, RAISE_SKELETON;

		public int getCooldown() {
			switch (this) {
			case DRAGON_BREATH:
			case BLOOD_LUST:
			case PROTECTION:
			case RAISE_SKELETON:
				return 5;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getCastDistance() {
			switch (this) {
			case DRAGON_BREATH:
				/*
				 * This depends on the shape of the burst, defined in
				 * Monsters.getDragonBreath
				 */
				return 3;
			case BLOOD_LUST:
			case RAISE_SKELETON:
				return 5;
			case PROTECTION:
				return 8;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getDuration() {
			switch (this) {
			case BLOOD_LUST:
			case PROTECTION:
				return 5;
			case DRAGON_BREATH:
			case RAISE_SKELETON:
				throw new IllegalStateException("getDuration() should not be called on " + this);
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return Whether this spell needs a line of sight to be cast.
		 */
		public boolean needLOS() {
			switch (this) {
			case DRAGON_BREATH:
			case BLOOD_LUST:
				return true;
			case PROTECTION:
			case RAISE_SKELETON:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static class Impl implements ISpell {

		protected final SpellKind spellKind;

		private static final long serialVersionUID = -128994758663031937L;

		/** The cooldown until which the spell can be used */
		protected int cooldown;

		public Impl(SpellKind spellKind) {
			this.spellKind = spellKind;
			this.cooldown = 0;
		}

		@Override
		public boolean ready() {
			return cooldown == 0;
		}

		@Override
		public boolean tickTurn() {
			if (0 < cooldown) {
				cooldown--;
				return true;
			} else
				return false;
		}

		@Override
		public void recordCast(WizardLevel wl) {
			if (0 < cooldown)
				Global.errLog(Tags.GAME, "Casting a spell whose cooldown isn't finished: " + this);
			this.cooldown = spellKind.getCooldown() + wl.getCooldownModifier();
		}

		@Override
		public int getCastDistance(WizardLevel wl) {
			return spellKind.getCastDistance() + wl.getCastDistanceModifier();
		}

		@Override
		public int getDuration(WizardLevel wl) {
			return spellKind.getDuration() + wl.getDurationModifier();
		}

		@Override
		public SpellKind getSpellKind() {
			return spellKind;
		}

		@Override
		public String toString() {
			final StringBuilder buf = new StringBuilder();
			buf.append(spellKind);
			if (ready())
				buf.append(" (ready)");
			else {
				buf.append(" (");
				buf.append(cooldown);
				buf.append(")");
			}
			return buf.toString();
		}
	}

}
