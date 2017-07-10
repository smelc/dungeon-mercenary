package com.hgames.core.dm.effect;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Colors;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

/**
 * @author smelC
 */
public enum EffectKind {
	BLOOD_LUST, DASH_COOLDOWN, FURY, MANY_COLORS, MONOCHROMATISM, ON_FIRE, PARALYSIS, PERMANENTLY_TELEPATHIC, PROTECTION, POISON, SPECIAL_ATTACK_COOLDOWN, STONE_HEART, SLOWNESS, TELEPATHY;

	public EffectCategory getCategory() {
		switch (this) {
		case STONE_HEART:
		case PERMANENTLY_TELEPATHIC:
		case PROTECTION:
			return EffectCategory.LASTING;
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case FURY:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PARALYSIS:
		case POISON:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case TELEPATHY:
			return EffectCategory.TEMPORARY;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public int getDuration() {
		switch (this) {
		case FURY:
			return 10;
		case MONOCHROMATISM:
			return 20;
		case DASH_COOLDOWN:
		case SPECIAL_ATTACK_COOLDOWN:
			return 5;
		case MANY_COLORS:
		case TELEPATHY:
			return 50;
		case BLOOD_LUST:
		case ON_FIRE:
		case PROTECTION:
		case PARALYSIS:
		case PERMANENTLY_TELEPATHIC:
		case POISON:
		case SLOWNESS:
		case STONE_HEART:
			// For the last three, duration must come from the spell's level
			throw new IllegalStateException("getDuration() should not be called on " + this);
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isRemovedByLifePotion() {
		switch (this) {
		case DASH_COOLDOWN:
		case MONOCHROMATISM:
		case PARALYSIS:
		case POISON:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
			return true;
		case BLOOD_LUST:
		case FURY:
		case MANY_COLORS:
		case ON_FIRE:
		case PERMANENTLY_TELEPATHIC:
		case PROTECTION:
		case STONE_HEART:
		case TELEPATHY:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isRemovedByNegationPotion() {
		switch (this) {
		case DASH_COOLDOWN:
		case PERMANENTLY_TELEPATHIC:
		case STONE_HEART:
			return false;
		case BLOOD_LUST:
		case FURY:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PARALYSIS:
		case POISON:
		case PROTECTION:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case TELEPATHY:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean addingResetsDuration() {
		return !stacks();
	}

	public boolean stacks() {
		switch (this) {
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PARALYSIS:
		case PERMANENTLY_TELEPATHIC:
		case POISON:
		case PROTECTION:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
			return false;
		case FURY:
		case MANY_COLORS:
		case TELEPATHY:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public /* @Nullable */ RunicKind toRunicKind() {
		switch (this) {
		case PARALYSIS:
			return RunicKind.PARALYSIS;
		case POISON:
			return RunicKind.POISON;
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case FURY:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PERMANENTLY_TELEPATHIC:
		case PROTECTION:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case TELEPATHY:
			return null;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @param level
	 *            {@code 0} denotes the absence of the effect.
	 */
	public /* @Nullable */ IColor toColor(int level) {
		if (level == 0)
			return null;

		IColor base = null;

		switch (this) {
		case BLOOD_LUST:
		case DASH_COOLDOWN:
			base = RunicKind.FORCE.getColor();
			break;
		case PROTECTION:
			return PROTECTION_COLOR;
		case FURY:
			base = PotionKind.FURY.getIColor();
			break;
		case MANY_COLORS:
			base = PotionKind.MANY_COLORS.getIColor();
			break;
		case MONOCHROMATISM:
			return MONOCHROMATISM_COLOR;
		case ON_FIRE:
			return FIRE_COLOR;
		case PARALYSIS:
			base = RunicKind.PARALYSIS.getColor();
			break;
		case POISON:
			base = RunicKind.POISON.getColor();
			break;
		case PERMANENTLY_TELEPATHIC:
		case TELEPATHY:
			base = PotionKind.TELEPATHY.getIColor();
			break;
		case SLOWNESS:
			base = SLOWNESS_COLOR;
			break;
		case SPECIAL_ATTACK_COOLDOWN:
			base = Colors.MESSAGES_REDISH;
			break;
		case STONE_HEART:
			base = Colors.STONE_HEART;
			break;
		}

		if (base == null)
			throw Utils.newUnmatchedISE(this);

		final int opacity = Math.min(255, 50 + ((stacks() ? level : 1) * 25));
		return ImmutableIColor.setAlpha(base, opacity);
	}

	/**
	 * @return A list without doublons (not a to have allocation-less
	 *         iteration).
	 */
	public static List<EffectKind> getRemovedByNegationPotion() {
		final List<EffectKind> result = new ArrayList<EffectKind>();
		for (EffectKind mk : EffectKind.values())
			if (mk.isRemovedByNegationPotion())
				result.add(mk);
		return result;
	}

	public static final IColor FIRE_COLOR = new ImmutableIColor(255, 63, 0, 125);

	private static final IColor PROTECTION_COLOR = new ImmutableIColor(255, 168, 0);
	private static final IColor MONOCHROMATISM_COLOR = new ImmutableIColor(43, 43, 43);
	private static final IColor SLOWNESS_COLOR = new ImmutableIColor(255, 153, 200);

}