package com.hgames.shared.attack;

import java.io.Serializable;
import java.util.Collection;
import java.util.EnumMap;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.color.IColor;

/**
 * A collection of spells, for some {@link WizardLevel}.
 * 
 * @author smelC
 */
public class SpellBook implements Serializable {

	protected final WizardLevel level;
	protected final EnumMap<SpellKind, ISpell> spells;

	private static final long serialVersionUID = 5490659963990944428L;

	public SpellBook(WizardLevel wl) {
		this.level = wl;
		this.spells = new EnumMap<SpellKind, ISpell>(SpellKind.class);
	}

	public static SpellBook createGoblinNecromancerSpellBook() {
		final SpellBook result = new SpellBook(WizardLevel.NOOB);
		result.addSpell(new ISpell.Impl(SpellKind.RAISE_SKELETON));
		return result;
	}

	public static SpellBook createKoboldWizardSpellBook() {
		final SpellBook result = new SpellBook(WizardLevel.NOOB);
		result.addSpell(new ISpell.Impl(SpellKind.FIREBOLT));
		result.addSpell(new ISpell.Impl(SpellKind.TELEPORTATION));
		result.addSpell(new ISpell.Impl(SpellKind.SLOWNESS));
		return result;
	}

	public static SpellBook createOrcSpellBook(boolean shamanOrWitch) {
		final SpellBook result = new SpellBook(WizardLevel.NORMAL);
		result.addSpell(new ISpell.Impl(SpellKind.BLOOD_LUST));
		if (!shamanOrWitch)
			/* Witches have an additonal spell */
			result.addSpell(new ISpell.Impl(SpellKind.PROTECTION));
		return result;
	}

	public static SpellBook createDragonSpellBook() {
		final SpellBook result = new SpellBook(/* OK for babies */ WizardLevel.NORMAL);
		result.addSpell(new ISpell.Impl(SpellKind.DRAGON_BREATH));
		return result;
	}

	public/* @Nullable */ISpell getSpell(SpellKind sk) {
		return spells.get(sk);
	}

	public WizardLevel getLevel() {
		return level;
	}

	public Collection<ISpell> getSpells() {
		return spells.values();
	}

	/**
	 * @param s
	 * @return {@code this}.
	 */
	public SpellBook addSpell(ISpell s) {
		spells.put(s.getSpellKind(), s);
		return this;
	}

	/**
	 * @return Whether something changed.
	 */
	public boolean tickTurn() {
		boolean result = false;
		for (ISpell s : spells.values())
			result |= s.tickTurn();
		return result;
	}

	@Override
	public String toString() {
		return spells.toString() + " level:" + level.toString();
	}

	/**
	 * @author smelC
	 */
	public static enum WizardLevel {
		NOOB, NORMAL, MASTER;

		public int getCooldownModifier() {
			switch (this) {
			case NOOB:
				return 2;
			case NORMAL:
				return 0;
			case MASTER:
				return -2;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getCastDistanceModifier() {
			return getCooldownModifier();
		}

		public int getDurationModifier() {
			return getCooldownModifier();
		}

		public int getRadiusModifier() {
			switch (this) {
			case MASTER:
				return 1;
			case NOOB:
			case NORMAL:
				return 0;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getDamageModifier() {
			switch (this) {
			case MASTER:
				return 10;
			case NOOB:
				return 0;
			case NORMAL:
				return 5;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public IColor toOffensiveColor() {
			switch (this) {
			case MASTER:
				/* Red */
				return new IColor.Impl(238, 25, 60);
			case NORMAL:
				/* Orange */
				return new IColor.Impl(238, 126, 25);
			case NOOB:
				/* Yellow */
				return new IColor.Impl(238, 213, 25);
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
