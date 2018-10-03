package com.hgames.core.effect;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

/**
 * All possible effects.
 * 
 * @author smelC
 * @see com.hgameS.core.gridelement.Attributes
 */
public enum EffectKind {
	// Do no rename members, names are keys in i18n bundle
	AIMING,
	/** Blood lust (orc witches)(sucks) */
	BLOOD_LUST,
	/** Cooldown of dash move */
	DASH_COOLDOWN,
	/** Fury effect (stacks) */
	FURY,
	/** An egg that is hatching */
	HATCHING,
	/** Mother of spiders laying an egg */
	LAYING_EGG,
	/** Potion of many colors */
	MANY_COLORS,
	/** Spider bite */
	MONOCHROMATISM,
	/** Was poured with liquid of a potion of negation at some point in the past */
	NEGATED,
	/** Unimplemented */
	ON_FIRE,
	/** Paralyzed */
	PARALYSIS,
	/** Telepathic forever */
	PERMANENTLY_TELEPATHIC,
	/** Some protection */
	PROTECTION,
	/** Immune to poison */
	POISON_IMMUNE,
	/** Poisoned */
	POISONED,
	/** Poisonous */
	MASTER_OF_RATS_POISONOUS,
	/** Reloading something */
	RELOADING,
	/** Fury effect from a totem (doesn't stack) */
	TOTEM_FURY,
	/** Regeneration effect from a totem */
	TOTEM_REGENERATION,
	/** Slowness effect from a totem */
	TOTEM_SLOWNESS,
	/** Speed effect from a totem */
	TOTEM_HASTE,
	/** Toughness effect from a totem */
	TOTEM_TOUGHNESS,
	/** Special attack cooldown */
	SPECIAL_ATTACK_COOLDOWN,
	/** Drank stone heart pot */
	STONE_HEART,
	/** Slowed down */
	SLOWNESS,
	/** Telepathy */
	TELEPATHY;

	public static final EffectKind[] LIGHT_INDUCED_EFFECTS;
	public static final IColor FIRE_COLOR = new ImmutableIColor(255, 63, 0, 125);

	private static final IColor MONOCHROMATISM_COLOR = new ImmutableIColor(43, 43, 43);
	private static final IColor PARALYSIS_ACTIVE = RunicKind.PARALYSIS.getColor();
	private static final IColor PARALYSIS_DONE = ImmutableIColor.newOpaque(114, 0, 53);

	static {
		LIGHT_INDUCED_EFFECTS = new EffectKind[6];
		LIGHT_INDUCED_EFFECTS[0] = EffectKind.TOTEM_FURY;
		LIGHT_INDUCED_EFFECTS[1] = EffectKind.TOTEM_REGENERATION;
		LIGHT_INDUCED_EFFECTS[2] = EffectKind.TOTEM_SLOWNESS;
		LIGHT_INDUCED_EFFECTS[3] = EffectKind.TOTEM_HASTE;
		LIGHT_INDUCED_EFFECTS[4] = EffectKind.TOTEM_TOUGHNESS;
		LIGHT_INDUCED_EFFECTS[5] = EffectKind.MASTER_OF_RATS_POISONOUS;
	}

	public boolean addingResetsDuration() {
		return !stacks();
	}

	public EffectCategory getCategory() {
		switch (this) {
		case MASTER_OF_RATS_POISONOUS:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_HASTE:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return EffectCategory.CONTEXTUAL;
		case NEGATED:
		case STONE_HEART:
		case PERMANENTLY_TELEPATHIC:
		case PROTECTION:
			return EffectCategory.LASTING;
		case AIMING:
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case FURY:
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PARALYSIS:
		case POISON_IMMUNE:
		case POISONED:
		case RELOADING:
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
		case HATCHING:
			return 4;
		case LAYING_EGG:
			return 3;
		case MONOCHROMATISM:
			return 20;
		case DASH_COOLDOWN:
		case SPECIAL_ATTACK_COOLDOWN:
			return 8;
		case MANY_COLORS:
		case TELEPATHY:
			return 50;
		case POISON_IMMUNE:
			return PotionSolver.POISON_IMMUNITY_DURATION;
		case AIMING: // duration should be specified by adder of effect
		case BLOOD_LUST:
		case NEGATED:
		case ON_FIRE:
		case PROTECTION:
		case PARALYSIS:
		case PERMANENTLY_TELEPATHIC:
		case MASTER_OF_RATS_POISONOUS:
		case RELOADING:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_HASTE:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case POISONED:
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
		case POISONED:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
			return true;
		case AIMING:
		case BLOOD_LUST:
		case FURY:
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case NEGATED:
		case ON_FIRE:
		case PERMANENTLY_TELEPATHIC:
		case MASTER_OF_RATS_POISONOUS:
		case POISON_IMMUNE:
		case PROTECTION:
		case RELOADING:
		case STONE_HEART:
		case TELEPATHY:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_HASTE:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @param description
	 *            Whether the result is used to describe the potion's effect.
	 */
	public boolean isRemovedByNegationPotion(boolean description) {
		switch (this) {
		case AIMING:
		case DASH_COOLDOWN:
		case LAYING_EGG:
		case NEGATED:
		case PERMANENTLY_TELEPATHIC:
		case POISON_IMMUNE:
		case RELOADING:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case MASTER_OF_RATS_POISONOUS:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_HASTE:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return false;
		case BLOOD_LUST:
		case FURY:
		case HATCHING:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PARALYSIS:
		case POISONED:
		case PROTECTION:
		case SLOWNESS:
		case TELEPATHY:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean stacks() {
		switch (this) {
		case AIMING:
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case HATCHING:
		case LAYING_EGG:
		case MONOCHROMATISM:
		case NEGATED:
		case ON_FIRE:
		case PARALYSIS:
		case PERMANENTLY_TELEPATHIC:
		case POISONED:
		case MASTER_OF_RATS_POISONOUS:
		case PROTECTION:
		case POISON_IMMUNE:
		case RELOADING:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_HASTE:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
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
		case POISON_IMMUNE:
		case POISONED:
		case MASTER_OF_RATS_POISONOUS:
			return RunicKind.POISON;
		case AIMING:
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case FURY:
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case NEGATED:
		case ON_FIRE:
		case PERMANENTLY_TELEPATHIC:
		case PROTECTION:
		case RELOADING:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case TELEPATHY:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_HASTE:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			return null;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @param level
	 *            {@code 0} denotes the absence of the effect.
	 */
	public /* @Nullable */ IColor toColor(int level, /* @Nullable */ EffectColorClient client) {
		switch (this) {
		case AIMING:
		case RELOADING:
			switch (client) {
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				return Colors.SHOOTER;
			case MAP_OVERLAY:
			case ORIGINAL:
			case STATUS_PANEL_BAR_LEFT:
			case STATUS_PANEL_BAR_RIGHT:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
			case TINT:
				assert false;
				return Colors.SHOOTER;
			}
			throw Exceptions.newUnmatchedISE(client);
		case DASH_COOLDOWN:
			switch (client) {
			case DESCRIPTION_TEXT:
			case TINT:
				return Colors.FORCE;
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case ORIGINAL:
			case STATUS_PANEL_BAR_LEFT:
				return Colors.FORCE;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.FORCE_DARKER;
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				assert false;
				return com.hgames.lib.color.Colors.WHITE;
			case MAP_OVERLAY:
				assert false;
				break;
			}
			break;
		case FURY:
			switch (client) {
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case STATUS_PANEL_BAR_LEFT:
				return Colors.FURY_LIGHTER;
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				return Colors.FURY_LOT_LIGHTER;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.FURY;
			case MAP_OVERLAY:
				if (level == 0)
					return null;
				else if (level == 1)
					return Colors.FURY_OVERLAY_1;
				else if (level == 2)
					return Colors.FURY_OVERLAY_2;
				else
					return Colors.FURY_OVERLAY_3;
			case TINT:
				assert false;
				break;
			case ORIGINAL:
				break;
			}
			break;
		case HATCHING:
		case LAYING_EGG:
			switch (client) {
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_LEFT:
				return Colors.HATCHING_LAYING_EGG_LEFT;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.HATCHING_LAYING_EGG_RIGHT;
			case STATUS_PANEL_BAR_TEXT_MONSTER:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				// Case PLAYER can happen when effect of monster is shown
				// exactly like the players ones (when status panel is vertical)
				// See StatusPanel::getEffectColor
				return SpellKind.LAY_EGG.getIColor(SpellColorClient.TEXT);
			case ORIGINAL:
				break;
			case MAP_OVERLAY:
			case TINT:
				assert false;
				break;
			}
			break;
		case MANY_COLORS:
			switch (client) {
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_LEFT:
			case STATUS_PANEL_BAR_TEXT_MONSTER: // on red background
				return com.hgames.lib.color.Colors.WHITE;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.MANY_COLORS_RIGHT;
			case STATUS_PANEL_BAR_TEXT_PLAYER: // on white background
				return com.hgames.lib.color.Colors.BLACK;
			case MAP_OVERLAY:
			case TINT:
				assert false;
				break;
			case ORIGINAL:
				break;
			}
			break;
		case NEGATED:
			switch (client) {
			case MAP_OVERLAY:
			case ORIGINAL:
			case STATUS_PANEL_BAR_LEFT:
			case STATUS_PANEL_BAR_RIGHT:
			case STATUS_PANEL_BAR_TEXT_MONSTER:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
			case TINT:
				assert false;
				return Potion.NEGATION.getIColor();
			case DESCRIPTION_TEXT:
				return Potion.NEGATION.getIColor();
			}
			break;
		case PARALYSIS:
			switch (client) {
			case DESCRIPTION_TEXT:
			case TINT:
				return RunicKind.PARALYSIS.getColor();
			case STATUS_PANEL_BAR_LEFT:
				return PARALYSIS_ACTIVE;
			case STATUS_PANEL_BAR_RIGHT:
				return PARALYSIS_DONE;
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				return Colors.PARALYSIS_MONSTER_TEXT; // on red background
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE; // on pinkish background
			case MAP_OVERLAY:
			case ORIGINAL:
				break;
			}
			break;
		case POISONED:
		case POISON_IMMUNE:
			switch (client) {
			case MAP_OVERLAY:
				if (level <= 0)
					return null;
				else if (level == 1)
					return Colors.POISON_OVERLAY_1;
				else if (level == 2)
					return Colors.POISON_OVERLAY_2;
				else
					return Colors.POISON_OVERLAY_3;
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_LEFT:
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				return Colors.POISON_FG;
			case STATUS_PANEL_BAR_RIGHT:
			case TINT:
				return Colors.POISON;
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case ORIGINAL:
				break;
			}
			break;
		case PROTECTION:
			switch (client) {
			case DESCRIPTION_TEXT:
			case TINT:
				return Colors.PROTECTION;
			case STATUS_PANEL_BAR_TEXT_MONSTER:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case STATUS_PANEL_BAR_LEFT:
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.PROTECTION;
			case MAP_OVERLAY:
				assert false;
				break;
			case ORIGINAL:
				break;
			}
			break;
		case SLOWNESS:
		case TOTEM_SLOWNESS:
			switch (client) {
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_TEXT_MONSTER:
			case TINT:
				return Colors.SLOWNESS;
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case MAP_OVERLAY:
				assert false;
				break;
			case STATUS_PANEL_BAR_LEFT:
				return Colors.SLOWNESS_LEFT;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.SLOWNESS_RIGHT;
			case ORIGINAL:
				break;
			}
			break;
		case TELEPATHY:
			switch (client) {
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case STATUS_PANEL_BAR_LEFT:
				return Colors.TELEPATHY_LEFT;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.TELEPATHY_RIGHT;
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				return Colors.TELEPATHY;
			case MAP_OVERLAY:
			case ORIGINAL:
			case TINT:
				assert false;
				break;
			}
			break;
		case SPECIAL_ATTACK_COOLDOWN:
			switch (client) {
			case STATUS_PANEL_BAR_TEXT_MONSTER:
				assert false;
				//$FALL-THROUGH$
			case DESCRIPTION_TEXT:
			case STATUS_PANEL_BAR_TEXT_PLAYER:
				return com.hgames.lib.color.Colors.WHITE;
			case STATUS_PANEL_BAR_LEFT:
				return Colors.SPECIAL_ATTACK_LEFT;
			case STATUS_PANEL_BAR_RIGHT:
				return Colors.SPECIAL_ATTACK_RIGHT;
			case MAP_OVERLAY:
			case ORIGINAL:
			case TINT:
				assert false;
				break;
			}
			break;
		case BLOOD_LUST:
		case MASTER_OF_RATS_POISONOUS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PERMANENTLY_TELEPATHIC:
		case STONE_HEART:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_TOUGHNESS:
			break;
		}

		IColor result = toColor(level);

		switch (client) {
		case MAP_OVERLAY:
		case ORIGINAL:
		case STATUS_PANEL_BAR_LEFT:
		case STATUS_PANEL_BAR_RIGHT:
		case TINT: // <- could this one go below ?
			/* No change */
			return result;
		case DESCRIPTION_TEXT:
		case STATUS_PANEL_BAR_TEXT_MONSTER:
		case STATUS_PANEL_BAR_TEXT_PLAYER:
			/* Delete alpha */
			if (result == null)
				return result;
			else {
				final int alpha = result.getAlpha();
				return alpha < 255 ? ImmutableIColor.setAlpha(result, 255) : result;
			}
		}
		throw Exceptions.newUnmatchedISE(client);
	}

	/**
	 * The implementation of {@link #toColor} before introducing
	 * {@link EffectColorClient}.
	 * 
	 * @param level
	 * @return
	 */
	private /* @Nullable */ IColor toColor(int level) {
		if (level == 0)
			return null;

		IColor base = null;

		switch (this) {
		case AIMING:
		case RELOADING:
			assert false;
			return Colors.SHOOTER;
		case BLOOD_LUST:
		case DASH_COOLDOWN:
			base = RunicKind.FORCE.getColor();
			break;
		case HATCHING:
		case LAYING_EGG:
			base = com.hgames.lib.color.Colors.WHITE;
			break;
		case NEGATED:
			base = Potion.NEGATION.getIColor();
			break;
		case PROTECTION:
			return Colors.PROTECTION;
		case FURY:
		case TOTEM_FURY:
			base = Potion.FURY.getIColor();
			break;
		case MANY_COLORS:
			base = Potion.MANY_COLORS.getIColor();
			break;
		case MONOCHROMATISM:
			return MONOCHROMATISM_COLOR;
		case ON_FIRE:
			return FIRE_COLOR;
		case PARALYSIS:
			base = RunicKind.PARALYSIS.getColor();
			break;
		case POISON_IMMUNE:
		case POISONED:
		case MASTER_OF_RATS_POISONOUS:
			base = RunicKind.POISON.getColor();
			break;
		case PERMANENTLY_TELEPATHIC:
		case TELEPATHY:
			base = Potion.TELEPATHY.getIColor();
			break;
		case SLOWNESS:
		case TOTEM_SLOWNESS:
			base = Colors.SLOWNESS;
			break;
		case SPECIAL_ATTACK_COOLDOWN:
			base = Colors.MESSAGES_REDISH;
			break;
		case STONE_HEART:
			base = Colors.STONE_HEART;
			break;
		case TOTEM_REGENERATION:
			base = Colors.REGENERATION;
			break;
		case TOTEM_HASTE:
			base = Colors.HASTE;
			break;
		case TOTEM_TOUGHNESS:
			base = Colors.TOTEM_TOUGHNESS;
			break;
		}

		if (base == null)
			throw Utils.newUnmatchedISE(this);

		final int opacity = Math.min(255, 50 + ((stacks() ? level : 1) * 25));
		return ImmutableIColor.setAlpha(base, opacity);
	}

	/**
	 * @param description
	 *            Whether the result is used to describe the potion's effect.
	 * @return A list without doublons (not a set to have allocation-less
	 *         iteration).
	 */
	public static List<EffectKind> getRemovedByNegationPotion(boolean description) {
		final List<EffectKind> result = new ArrayList<EffectKind>();
		for (EffectKind mk : EffectKind.values()) {
			if (mk.isRemovedByNegationPotion(description))
				result.add(mk);
		}
		return result;
	}

}