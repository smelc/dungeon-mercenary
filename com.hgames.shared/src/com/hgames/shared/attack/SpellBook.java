package com.hgames.shared.attack;

import java.io.Serializable;
import java.util.Collection;
import java.util.EnumMap;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.color.IColor;
import com.hgames.shared.monster.DragonColor;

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

	public static SpellBook createChaosFairySpellBook() {
		final SpellBook result = new SpellBook(WizardLevel.NORMAL);
		result.addSpell(new ISpell.Impl(SpellKind.HEALTH));
		result.addSpell(new ISpell.Impl(SpellKind.PROTECTION));
		result.addSpell(new ISpell.Impl(SpellKind.SLOWNESS));
		result.addSpell(new ISpell.Impl(SpellKind.TELEPORTATION));
		return result;
	}

	public static SpellBook createKoboldWizardSpellBook() {
		final SpellBook result = new SpellBook(WizardLevel.NOOB);
		result.addSpell(new ISpell.Impl(SpellKind.FIREBOLT));
		result.addSpell(new ISpell.Impl(SpellKind.TELEPORTATION));
		result.addSpell(new ISpell.Impl(SpellKind.SLOWNESS));
		return result;
	}

	public static SpellBook createOgreShamanSpellBook() {
		final SpellBook result = new SpellBook(WizardLevel.NORMAL);
		result.addSpell(new ISpell.Impl(SpellKind.SLOWNESS));
		result.addSpell(new ISpell.Impl(SpellKind.HEALTH));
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

	public static SpellBook createDragonSpellBook(DragonColor color, boolean baby) {
		final SpellBook result = new SpellBook(baby ? WizardLevel.NORMAL : WizardLevel.MASTER);
		result.addSpell(new ISpell.Impl(SpellKind.DRAGON_BREATH));
		if (!baby) {
			switch (color) {
			case BLUE:
				result.addSpell(new ISpell.Impl(SpellKind.TELEPORTATION));
				break;
			case GREEN:
				break;
			case RED:
			case BLACK:
				result.addSpell(new ISpell.Impl(SpellKind.FIREBOLT));
				break;
			case GOLD:
				/* Take all spells of other dragons */
				for (DragonColor other : DragonColor.values()) {
					if (other == DragonColor.GOLD)
						/* Do not loop for eternity */
						continue;
					result.addSpells(createDragonSpellBook(other, baby).getSpells());
				}
				result.addSpell(new ISpell.Impl(SpellKind.SLOWNESS));
			}
		}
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

	public int getNbSpells() {
		return spells.size();
	}

	public boolean hasSpell(SpellKind sk) {
		return spells.containsKey(sk);
	}

	/**
	 * Adds {@code s} to {@code this} if this spell's kind isn't in there
	 * already.
	 * 
	 * @param s
	 * @return {@code this}.
	 */
	public SpellBook addSpell(ISpell s) {
		final SpellKind sk = s.getSpellKind();
		if (!spells.containsKey(sk))
			spells.put(s.getSpellKind(), s);
		return this;
	}

	/**
	 * Add spells of {@code others} whose kind isn't in {@code this} already.
	 * 
	 * @param others
	 * @return {@code this}.
	 */
	public SpellBook addSpells(Collection<ISpell> others) {
		for (ISpell other : others)
			addSpell(other);
		return this;
	}

	/** @return Whether the spell was removed */
	public boolean removeSpell(SpellKind sk) {
		final ISpell rmed = spells.remove(sk);
		return rmed != null;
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
			return -getCooldownModifier();
		}

		public int getDurationModifier() {
			return -getCooldownModifier();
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
