package com.hgames.core.attack;

import java.io.Serializable;
import java.util.Collection;
import java.util.EnumMap;

import com.hgames.core.Utils;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.mutprimitive.MutableInt;

/**
 * A collection of spells.
 * 
 * @author smelC
 */
public class SpellBook implements Serializable {

	protected final EnumMap<SpellKind, Spell> spells;

	private static final long serialVersionUID = 5490659963990944428L;

	public SpellBook() {
		this.spells = new EnumMap<SpellKind, Spell>(SpellKind.class);
	}

	private static final int BASE = 4;
	private static final int RARE = 6;

	public static SpellBook createBlueKnightSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.TELEPORTATION));
		return result;
	}

	public static SpellBook createGoblinNecromancerSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.RAISE_SKELETON));
		return result;
	}

	public static SpellBook createCerberusSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.DRAGON_BREATH));
		return result;
	}

	public static SpellBook createChaosFairySpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.HEALTH));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.PROTECTION));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.TELEPORTATION));
		return result;
	}

	public static SpellBook createDeathMageSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.FINGER_OF_DEATH));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		return result;
	}

	public static SpellBook createHumanDruidSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.HEALTH));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.PROTECTION));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.INVOCATION));
		return result;
	}

	public static SpellBook createHumanMageSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.FIREBOLT));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.LIGHTNING));
		return result;
	}

	public static SpellBook createHumanPriestSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.HEALTH));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.PROTECTION));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		return result;
	}

	public static SpellBook createFairySpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.HEALTH));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.PARALYSIS));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.TELEPORTATION));
		return result;
	}

	public static SpellBook createKoboldWingedSpellBook() {
		final SpellBook result = new SpellBook();
		/* Not a very good spellcaster: */
		result.addSpell(SpellImpl.createMonsterSpell(BASE - 2, SpellKind.DRAGON_BREATH));
		return result;
	}

	public static SpellBook createKoboldWizardSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.FIREBOLT));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.TELEPORTATION));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		return result;
	}

	public static SpellBook createLichSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.FIREBOLT));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.LIGHTNING));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.INVOCATION));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.POISON));
		return result;
	}

	public static SpellBook createMageHuntressSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.MAGIC_DRAIN));
		return result;
	}

	public static SpellBook createMasterOfRatsSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(RARE, SpellKind.CRUMBLE_WALL));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.POISON));
		return result;
	}

	public static SpellBook createMotherOfSpidersSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.LAY_EGG));
		return result;
	}

	public static SpellBook createOgreShamanSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.HEALTH));
		return result;
	}

	public static SpellBook createOrcSpellBook(boolean shamanOrWitch) {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.BLOOD_LUST));
		if (!shamanOrWitch)
			/* Witches have an additonal spell */
			result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.PROTECTION));
		return result;
	}

	public static SpellBook createDragonSpellBook(DragonColor color, boolean baby) {
		final SpellBook result = new SpellBook();
		final int level = baby ? 0 : BASE;
		result.addSpell(SpellImpl.createMonsterSpell(baby ? 3 : 9, SpellKind.DRAGON_BREATH));
		if (!baby) {
			switch (color) {
			case BLUE:
				result.addSpell(SpellImpl.createMonsterSpell(level, SpellKind.TELEPORTATION));
				break;
			case GREEN:
				break;
			case RED:
			case BLACK:
				result.addSpell(SpellImpl.createMonsterSpell(level, SpellKind.FIREBOLT));
				break;
			case GOLD:
				/* Take all spells of other dragons */
				for (DragonColor other : DragonColor.values()) {
					if (other == DragonColor.GOLD)
						/* Do not loop for eternity */
						continue;
					result.addSpells(createDragonSpellBook(other, baby).getSpells());
				}
				result.addSpell(SpellImpl.createMonsterSpell(level, SpellKind.SLOWNESS));
			}
		}
		return result;
	}

	public static SpellBook createSkeletonSorcererSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.FIREBOLT));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.POISON));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.RAISE_SKELETON));
		return result;
	}

	public static SpellBook createUnicornSpellBook() {
		final SpellBook result = new SpellBook();
		result.addSpell(SpellImpl.createMonsterSpell(RARE, SpellKind.HEALTH));
		result.addSpell(SpellImpl.createMonsterSpell(RARE, SpellKind.PROTECTION));
		result.addSpell(SpellImpl.createMonsterSpell(BASE, SpellKind.SLOWNESS));
		return result;
	}

	public static SpellBook createVampireSpellBook(@SuppressWarnings("unused") boolean young) {
		final SpellBook result = new SpellBook();
		final int level = RARE;
		result.addSpell(SpellImpl.createMonsterSpell(level, SpellKind.RAISE_SKELETON));
		result.addSpell(SpellImpl.createMonsterSpell(level, SpellKind.VAMPIRISM));
		result.addSpell(SpellImpl.createMonsterSpell(level, SpellKind.POISON));
		return result;
	}

	public/* @Nullable */Spell getSpell(SpellKind sk) {
		return spells.get(sk);
	}

	public Collection<Spell> getSpells() {
		return spells.values();
	}

	public int getNbSpells() {
		return spells.size();
	}

	public boolean hasSpell(SpellKind sk) {
		return spells.containsKey(sk);
	}

	public boolean hasAsapReadySpell() {
		for (SpellKind sk : SpellKind.values()) {
			if (!sk.castAsap())
				continue;
			final Spell spell = spells.get(sk);
			if (spell == null)
				continue;
			if (!spell.isBlank() && spell.isReady())
				return true;
		}
		return false;
	}

	public boolean isEmpty() {
		return spells.isEmpty();
	}

	/**
	 * Adds {@code s} to {@code this} if this spell's kind isn't in there already.
	 * 
	 * @param s
	 * @return {@code this}.
	 */
	public SpellBook addSpell(Spell s) {
		final SpellKind sk = s.getSpellKind();
		if (sk != null) {
			if (!spells.containsKey(sk))
				spells.put(s.getSpellKind(), s);
		}
		return this;
	}

	/**
	 * Add spells of {@code others} whose kind isn't in {@code this} already.
	 * 
	 * @param others
	 * @return {@code this}.
	 */
	public SpellBook addSpells(Collection<Spell> others) {
		for (Spell other : others)
			addSpell(other);
		return this;
	}

	/** @return Whether the spell was removed */
	public boolean removeSpell(SpellKind sk) {
		final Spell rmed = spells.remove(sk);
		return rmed != null;
	}

	/** @return Whether the spell was drained */
	public boolean drainSpell(SpellKind sk) {
		final Spell spell = spells.get(sk);
		if (spell == null || spell.isBlank())
			return false;
		else {
			spell.drain();
			return true;
		}
	}

	/**
	 * @param manyColorsContribution
	 *            Where to record cooldowns done thanks to manyColorsLevel being > 0
	 * @return Whether something changed.
	 */
	public boolean tickTurn(int manyColorsLevel, /* @Nullable */ MutableInt manyColorsContribution) {
		assert manyColorsContribution == null || manyColorsContribution.i == 0;
		boolean change = false;
		for (Spell s : spells.values()) {
			change |= s.tickTurn(manyColorsLevel, manyColorsContribution);
			assert manyColorsContribution == null || manyColorsContribution.i == 0 || change;
		}
		return change;
	}

	@Override
	public String toString() {
		return spells.toString();
	}

	/**
	 * @author smelC
	 */
	public static enum WizardLevelBlah {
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

	}

}
