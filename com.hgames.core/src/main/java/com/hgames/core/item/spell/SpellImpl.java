package com.hgames.core.item.spell;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public final class SpellImpl extends Item.SkeletonWithBoostRunics implements Spell {

	// Null for a blank spell book
	protected final /* @Nullable */ SpellKind spellKind;

	private static final long serialVersionUID = -128994758663031937L;

	/** The cooldown until which the spell can be used */
	protected int cooldown;

	private static final IColor YELLOW_COLOR = new ImmutableIColor(238, 213, 25);
	private static final IColor ORANGE_COLOR = new ImmutableIColor(238, 126, 25);
	private static final IColor RED_COLOR = new ImmutableIColor(238, 25, 60);

	public SpellImpl(int level, /* @Nullable */ SpellKind spellKind, boolean cursed) {
		super(level, cursed);
		this.spellKind = spellKind;
		this.cooldown = 0;
	}

	public static Spell newSpellForItemPlacement(/* @Nullable */ SpellKind spellKind) {
		return new SpellImpl(spellKind == null ? 0 : 1, spellKind, false);
	}

	public static Spell createMonsterSpell(int level, SpellKind spellKind) {
		return new SpellImpl(level, spellKind, false);
	}

	@Override
	public char toDraw() {
		if (spellKind == null)
			return Constants.BLANK_SPELL;
		else {
			switch (spellKind) {
			case BLOOD_LUST:
			case CRUMBLE_WALL:
			case FINGER_OF_DEATH:
			case LAY_EGG:
				return Constants.NON_GENERATED_SPELL;
			case DRAGON_BREATH:
			case RAISE_SKELETON:
			case FIREBOLT:
			case HEALTH:
			case PROTECTION:
			case SLOWNESS:
			case TELEPORTATION:
				return Constants.NON_RUNE_SPELL;
			case DRAGON_SLAYING:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return Constants.RUNE_SPELL;
			}
			throw Utils.newUnmatchedISE(spellKind);
		}
	}

	@Override
	public boolean eligibleToReceiveRunics() {
		return true;
	}

	@Override
	public boolean eligibleToReceiveRune(RunicKind rk) {
		if (rk == RunicKind.VANILLA)
			return true;
		if (spellKind == null)
			/* A blank spell */
			return rk.toSpellKind() != null;
		else
			/*
			 * You can always apply a branded runic to boost a branded spell,
			 * even if the two brands differ
			 */
			return true;
	}

	@Override
	public final ItemKind getItemKind() {
		return ItemKind.SPELL;
	}

	@Override
	public final boolean equipable() {
		return false;
	}

	@Override
	public final boolean isMetallic() {
		return false;
	}

	@Override
	public final boolean canRust() {
		return false;
	}

	@Override
	public boolean shouldAutoPick() {
		return true;
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.SPELL;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ITEM;
	}

	@Override
	public Spell addToRunicKindLevel(RunicKind rk, int variation) {
		if (spellKind == null) {
			if (variation < 0) {
				Global.errLog(Tags.GAME,
						"Unexpected runic variation in ISpell.Impl::addToRunicKindLevel: " + variation);
				return this;
			}
			if (variation == 0)
				return this;
			else
				return new SpellImpl(variation, rk.toSpellKind(), isCursed);
		} else {
			return new SpellImpl(boost + variation, spellKind, isCursed);
		}
	}

	@Override
	public Spell curse() {
		return new SpellImpl(boost, spellKind, isCursed);
	}

	@Override
	public ItemWithRunicKind getIWRKind() {
		return ItemWithRunicKind.SPELL;
	}

	@Override
	public boolean isReady() {
		return !isBlank() && cooldown <= 0;
	}

	@Override
	public boolean isBlank() {
		return spellKind == null;
	}

	@Override
	public boolean tickTurn(int manyColorsLevel, /* @Nullable */ MutableInt manyColorsContribution) {
		if (0 < cooldown) {
			cooldown--;
			if (0 < cooldown) {
				// manyColorsLevel < 0 <==> no many colors
				final int extra = Math.min(cooldown, manyColorsLevel < 0 ? 0 : manyColorsLevel);
				cooldown -= extra;
				if (manyColorsContribution != null)
					manyColorsContribution.i += extra;
			}
			assert 0 <= cooldown;
			return true;
		} else
			return false;
	}

	@Override
	public void recordCast(IAnimate caster) {
		if (0 < cooldown)
			Global.errLog(Tags.GAME, "Casting a spell whose cooldown isn't finished: " + this);
		this.cooldown = getFormalCooldown();
	}

	@Override
	public int getCastDistance(IAnimate caster) {
		return spellKind.getCastDistance(caster.isPlayer()) + getCastDistanceModifier();
	}

	@Override
	public int getDuration() {
		if (spellKind.durationVaries()) {
			return getEffectiveLevel();
		} else {
			assert false;
			return 0;
		}
	}

	@Override
	public int getActualCooldown() {
		assert 0 <= cooldown;
		return Math.max(0, cooldown);
	}

	@Override
	public int getFormalCooldown() {
		if (spellKind == null) {
			Global.errLog(Tags.GAME, "getFormalCooldown should not be called on a blank spell");
			return 0;
		}
		return Math.max(0, spellKind.getCooldown() + getCooldownModifier());
	}

	@Override
	public int getRadius() {
		return spellKind.getRadius() + getRadiusModifier();
	}

	@Override
	public Spell boost() {
		return addToRunicKindLevel(RunicKind.VANILLA, 1);
	}

	@Override
	public ToDistanceItemKind getDistanceItemKind() {
		return ToDistanceItemKind.SPELL;
	}

	private int getCooldownModifier() {
		return spellKind.cooldownVaries() ? (spellKind.getCooldownVariationPerBoostLevel() * -boost) : 0;
	}

	private int getCastDistanceModifier() {
		return 0;
	}

	private int getRadiusModifier() {
		return 0;
	}

	@Override
	public IColor toOffensiveColor() {
		if (boost <= 3)
			return YELLOW_COLOR;
		else if (boost <= 6)
			return ORANGE_COLOR;
		else
			return RED_COLOR;
	}

	@Override
	public Spell deepClone() {
		return new SpellImpl(boost, spellKind, isCursed);
	}

	@Override
	public SpellKind getSpellKind() {
		return spellKind;
	}

	@Override
	public int getDisplayedLevel() {
		return boost;
	}

	@Override
	public int getEffectiveLevel() {
		return getDisplayedLevel() + 1;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((spellKind == null) ? 0 : spellKind.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		SpellImpl other = (SpellImpl) obj;
		if (spellKind != other.spellKind)
			return false;
		return true;
	}

	@Override
	public String toString() {
		final StringBuilder buf = new StringBuilder();
		buf.append(spellKind == null ? "blank" : spellKind);
		buf.append(" spell");
		if (isReady())
			buf.append(" (ready)");
		else {
			buf.append(" (");
			buf.append(cooldown);
			buf.append(")");
		}
		return buf.toString();
	}
}