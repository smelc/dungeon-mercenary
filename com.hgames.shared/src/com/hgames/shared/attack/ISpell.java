package com.hgames.shared.attack;

import java.io.Serializable;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.CurseAffectedAction;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunic.SlayingKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.item.ThrowableItemSolver.ThrowableOrSpellTarget;
import com.hgames.shared.item.ThrowableOrSpellItem;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface ISpell extends Item, ItemWithRunics, ThrowableOrSpellItem, Serializable {

	public SpellKind getSpellKind();

	/** @return The level showed to the user */
	public int getDisplayedLevel();

	/** @return The level used to solve the spell */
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

	public ISpell boost();

	public boolean isReady();

	public boolean isBlank();

	/**
	 * @return If something changed.
	 */
	public boolean tickTurn();

	public IColor toOffensiveColor();

	/**
	 * @author smelC
	 */
	public enum SpellKind {
		/** Fury without the decrease of damages taken */
		BLOOD_LUST, DRAGON_BREATH, DRAGON_SLAYING, FIREBOLT, FORCE, HEALTH, LIGHTNING, PARALYSIS, POISON, PROTECTION, ORC_N_GOBS_N_TROLLS_SLAYING, QUIETUS, RAISE_SKELETON, SLOWNESS, UNDEAD_SLAYING, TELEPORTATION, VAMPIRISM;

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
					Global.errLog(Tags.GAME,
							"Unexpected number of boost variation for " + sk + ": " + nbVariation);
			}
		}

		public int getCooldown() {
			switch (this) {
			case BLOOD_LUST:
			case DRAGON_BREATH:
			case FIREBOLT:
			case HEALTH:
			case PROTECTION:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
				return 5 + 4;
			case VAMPIRISM:
				return 5 + 4;
			case DRAGON_SLAYING:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case POISON:
			case UNDEAD_SLAYING:
				return 5 + 4;
			case PARALYSIS:
				return 10 + 4;
			case QUIETUS:
				return 20 + 4;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/* FIXME CHECK ME for baby dragon + breath */
		public int getCastDistance(boolean casterIsPlayer) {
			if (casterIsPlayer)
				return 4;

			switch (this) {
			case DRAGON_BREATH:
				return 4;
			case BLOOD_LUST:
			case RAISE_SKELETON:
				return 5 + 4;
			case FIREBOLT:
			case DRAGON_SLAYING:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case UNDEAD_SLAYING:
				return 6 + 4;
			case HEALTH:
			case PROTECTION:
			case SLOWNESS:
			case TELEPORTATION:
			case VAMPIRISM:
				return 8 + 4;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getDuration() {
			switch (this) {
			case BLOOD_LUST:
			case PROTECTION:
			case SLOWNESS:
			case PARALYSIS:
			case POISON:
				return 5;
			case DRAGON_BREATH:
			case HEALTH:
			case FIREBOLT:
			case RAISE_SKELETON:
			case TELEPORTATION:
			case DRAGON_SLAYING:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case QUIETUS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				throw new IllegalStateException("getDuration() should not be called on " + this);
			}
			throw Utils.newUnmatchedISE(this);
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
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case SLOWNESS:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return false;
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
			case PROTECTION:
			case SLOWNESS:
				return true;
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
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
			case PARALYSIS:
			case POISON:
			case PROTECTION:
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
				/* Kind of for these last three */
			case VAMPIRISM:
			case FORCE:
			case HEALTH:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/** The spell's radius or anything negative if irrelevant */
		public int getRadius() {
			switch (this) {
			case BLOOD_LUST:
			case DRAGON_BREATH:
			case HEALTH:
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

		/**
		 * @return Whether this spell needs a line of sight to be cast.
		 */
		public boolean needLOS() {
			return toBeamSpellKind() != null || toProjectileSpellKind() != null;
		}

		public boolean isRemovedByNegationPotion(boolean ownerIsPlayer) {
			switch (this) {
			case DRAGON_BREATH:
				/*
				 * Because it is implemented as a spell for monsters, but it
				 * isn't one
				 */
				return ownerIsPlayer;
			case BLOOD_LUST:
			case FIREBOLT:
			case HEALTH:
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

		public BeamSpellKind toBeamSpellKind() {
			switch (this) {
			case DRAGON_BREATH:
			case BLOOD_LUST:
			case FIREBOLT:
			case HEALTH:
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
			case DRAGON_BREATH:
			case BLOOD_LUST:
			case HEALTH:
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

		public IColor getIColor() {
			switch (this) {
			case BLOOD_LUST:
				return IColor.Impl.WHITE;
			case DRAGON_BREATH:
			case FIREBOLT:
				return IColor.Impl.RED;
			case HEALTH:
				return PotionKind.HEALTH.getIColor();
			case PROTECTION:
				return TemporaryEffectKind.PROTECTION.toColor(1);
			case SLOWNESS:
				return TemporaryEffectKind.SLOWNESS.toColor(1);
			case RAISE_SKELETON:
				return RunicKind.ofSpellKind(SpellKind.UNDEAD_SLAYING).getColor();
			case TELEPORTATION:
				return IColor.Impl.BLUE;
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

		public boolean canBeGenerated() {
			switch (this) {
			case BLOOD_LUST:
			case DRAGON_BREATH:
				return false;
			case DRAGON_SLAYING:
			case FIREBOLT:
			case FORCE:
			case HEALTH:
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
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean canBeCastOnItself() {
			switch (this) {
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case QUIETUS:
			case RAISE_SKELETON:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return false;
			case BLOOD_LUST:
			case FORCE:
			case HEALTH:
			case PARALYSIS:
			case POISON:
			case PROTECTION:
			case SLOWNESS:
			case TELEPORTATION:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static int getHealthAmount(int level) {
			return getFireboltOrSlayingDamage(true, level);
		}

		public static int getDamages(SpellKind sk, int level) {
			switch (sk) {
			case BLOOD_LUST:
			case FORCE:
			case PARALYSIS:
			case PROTECTION:
			case QUIETUS:
			case RAISE_SKELETON:
			case SLOWNESS:
			case TELEPORTATION:
				return 0;
			case LIGHTNING:
				return 0;
				// return LightningSolver.getLightningDamages(level);
			case DRAGON_BREATH:
				return getVanillaBreathDamagae(level);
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
			case VAMPIRISM:
				return getVampirismAmount(level);
			}
			throw Utils.newUnmatchedISE(sk);
		}

		private static int getVampirismAmount(int level) {
			return getFireboltOrSlayingDamage(true, level);
		}

		private static int getFireboltOrSlayingDamage(boolean firebolt, int level) {
			return getFireboltOrSlayingDamage(firebolt) + (3 * level * (1 + (firebolt ? 0 : 3)));
		}

		private static int getVanillaBreathDamagae(int level) {
			return getFireboltOrSlayingDamage(true, level);
		}

		private static int getPoisonCumulativeDamage(int duration) {
			int result = 0;
			int i = duration;
			while (0 < i) {
				result += i;
				i--;
			}
			return result;
		}

		private static int getFireboltOrSlayingDamage(boolean firebolt) {
			return 10 * (1 + (firebolt ? 0 : 3));
		}

		public ThrowableOrSpellTarget getTargetKind() {
			switch (this) {
			case BLOOD_LUST:
			case HEALTH:
			case PROTECTION:
				return ThrowableOrSpellTarget.ALLY_OR_ITSELF;
			case DRAGON_BREATH:
			case DRAGON_SLAYING:
			case FIREBOLT:
			case FORCE:
			case LIGHTNING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case SLOWNESS:
			case TELEPORTATION:
			case UNDEAD_SLAYING:
			case VAMPIRISM:
				return ThrowableOrSpellTarget.ENEMY;
			case RAISE_SKELETON:
				return ThrowableOrSpellTarget.BURIED;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static enum BeamSpellKind {
		FORCE, LIGHTNING, PARALYSIS, POISON, QUIETUS, SLOWNESS, VAMPIRISM;

		public boolean isBeamUnstoppable() {
			switch (this) {
			case LIGHTNING:
				return true;
			case FORCE:
			case PARALYSIS:
			case POISON:
			case QUIETUS:
			case SLOWNESS:
			case VAMPIRISM:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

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
	}

	public static enum SpellActionKind implements CurseAffectedAction {
		CAST, DROP;

		@Override
		public boolean forbiddenWhenCursed() {
			switch (this) {
			case CAST:
				return false;
			case DROP:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Impl extends Item.SkeletonWithBoostRunics implements ISpell {

		// Null for a blank spell book
		protected final /* @Nullable */ SpellKind spellKind;

		private static final long serialVersionUID = -128994758663031937L;

		/** The cooldown until which the spell can be used */
		protected int cooldown;

		private static final IColor YELLOW_COLOR = new IColor.Impl(238, 213, 25);
		private static final IColor ORANGE_COLOR = new IColor.Impl(238, 126, 25);
		private static final IColor RED_COLOR = new IColor.Impl(238, 25, 60);

		public Impl(int level, /* @Nullable */ SpellKind spellKind, boolean cursed) {
			super(level, cursed);
			this.spellKind = spellKind;
			this.cooldown = 0;
		}

		public static ISpell createMonsterSpell(int level, SpellKind spellKind) {
			return new Impl(0, spellKind, false);
		}

		@Override
		public char toDraw() {
			if (spellKind == null)
				return Constants.BLANK_SPELL;
			else {
				switch (spellKind) {
				case BLOOD_LUST:
					return Constants.NON_GENERATED_SPELL;
				case DRAGON_BREATH:
				case RAISE_SKELETON:
				case FIREBOLT:
					// return 'ƒ';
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
			return rk == RunicKind.VANILLA || spellKind == null;
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg) {
			final IColoredString<IColor> result = IColoredString.Impl.create();
			result.append(toDraw(), cc.toIColor(cc.getFGColor(this)));
			result.append(" ", null);
			result.append(msg.someSpellKind(spellKind, getDisplayedLevel()), null);
			return result;
		}

		@Override
		public final ItemKind getItemKind() {
			return ItemKind.SPELL;
		}

		@Override
		public final boolean isMetallic() {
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
		public Object toFGColorProvider() {
			return this;
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.ITEM;
		}

		@Override
		public ISpell addToRunicKindLevel(RunicKind rk, int variation) {
			if (spellKind == null) {
				if (variation < 0) {
					Global.errLog(Tags.GAME,
							"Unexpected runic variation in ISpell.Impl::addToRunicKindLevel: " + variation);
					return this;
				}
				if (variation == 0)
					return this;
				else
					return new Impl(variation, /* @Nullable */ rk.toSpellKind(), cursed);
			} else {
				if (rk == RunicKind.VANILLA)
					return new Impl(boost + variation, spellKind, cursed);
				else {
					if (rk.toSpellKind() != spellKind) {
						Global.errLog(Tags.GAME,
								"Cannot boost a " + spellKind + " spell with a " + rk + " rune");
						return this;
					}
					return new Impl(boost + variation, spellKind, cursed);
				}
			}
		}

		@Override
		public ItemWithRunics addRunics(IRunics runics) {
			final IRunic vanillaRunic = runics.getVanillaRunic();
			final List<IRunic> nonVanillaRunics_ = runics.getNonVanillaRunics_();
			if (vanillaRunic == null == nonVanillaRunics_.isEmpty()) {
				Global.errLog(Tags.GAME, "Cannot boost a " + spellKind + " spell with: " + runics);
				return this;
			}
			if (vanillaRunic == null) {
				if (1 < nonVanillaRunics_.size()) {
					Global.errLog(Tags.GAME, "Ignoring " + String.valueOf(nonVanillaRunics_.size() - 1)
							+ " branded runes when boosting a " + spellKind + " spell");
				}
				final IRunic fst = nonVanillaRunics_.get(0);
				return addToRunicKindLevel(fst.getRunicKind(), fst.getLevel());
			} else {
				return addToRunicKindLevel(RunicKind.VANILLA, vanillaRunic.getLevel());
			}
		}

		@Override
		public ISpell setRunics(IRunics runics) {
			final IRunic vanillaRunic = runics.getVanillaRunic();
			final List<IRunic> nonVanillaRunics_ = runics.getNonVanillaRunics_();
			if (vanillaRunic == null == nonVanillaRunics_.isEmpty()) {
				Global.errLog(Tags.GAME, "Cannot set " + runics + " in spell " + spellKind);
				return this;
			}
			if (vanillaRunic == null) {
				if (1 < nonVanillaRunics_.size()) {
					Global.errLog(Tags.GAME, "Ignoring " + String.valueOf(nonVanillaRunics_.size() - 1)
							+ " branded runes when boosting a " + spellKind + " spell");
				}
				final IRunic fst = nonVanillaRunics_.get(0);
				return new Impl(fst.getLevel(), fst.getRunicKind().toSpellKind(), cursed);
			} else {
				return new Impl(vanillaRunic.getLevel(), null, cursed);
			}
		}

		@Override
		public ISpell curse() {
			return new Impl(boost, spellKind, cursed);
		}

		@Override
		public ItemWithRunicKind getIWRKind() {
			return ItemWithRunicKind.SPELL;
		}

		@Override
		public boolean isReady() {
			return cooldown <= 0;
		}

		@Override
		public boolean isBlank() {
			assert 0 <= boost;
			return boost == 0;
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
			return spellKind.getDuration() + getDurationModifier();
		}

		@Override
		public int getActualCooldown() {
			return cooldown;
		}

		@Override
		public int getFormalCooldown() {
			return Math.max(0, spellKind.getCooldown() + getCooldownModifier());
		}

		@Override
		public int getRadius() {
			return spellKind.getRadius() + getRadiusModifier();
		}

		@Override
		public ISpell boost() {
			return addToRunicKindLevel(RunicKind.VANILLA, 1);
		}

		@Override
		public ToSIKind getThrowableItemKind() {
			return ToSIKind.SPELL;
		}

		private int getCooldownModifier() {
			return spellKind.cooldownVaries() ? -boost : 0;
		}

		private int getCastDistanceModifier() {
			return 0;
		}

		private int getDurationModifier() {
			return spellKind.durationVaries() ? boost : 0;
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
			Impl other = (Impl) obj;
			if (spellKind != other.spellKind)
				return false;
			return true;
		}

		@Override
		public String toString() {
			final StringBuilder buf = new StringBuilder();
			buf.append(spellKind);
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

}
