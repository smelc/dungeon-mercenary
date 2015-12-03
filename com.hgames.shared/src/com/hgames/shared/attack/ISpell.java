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

	public boolean ready();

	public void tickTurn();

	/**
	 * @author smelC
	 */
	public enum SpellKind {
		RAISE_SKELETON;

		public int getCooldown() {
			switch (this) {
			case RAISE_SKELETON:
				return 5;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getCastDistance() {
			switch (this) {
			case RAISE_SKELETON:
				return 5;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return Whether this spell needs a line of sight to be cast.
		 */
		public boolean needLOS() {
			switch (this) {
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
		public void tickTurn() {
			if (0 < cooldown)
				cooldown--;
		}

		@Override
		public void recordCast(WizardLevel wl) {
			if (0 < cooldown)
				Global.log(Tags.GAME, "Casting a spell whose cooldown isn't finished: " + this);
			this.cooldown = spellKind.getCooldown() + wl.getCooldownModifier();
		}

		@Override
		public int getCastDistance(WizardLevel wl) {
			return spellKind.getCastDistance() + wl.getCastDistanceModifier();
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
