package com.hgames.core.dm.gridelement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.SpellBook;
import com.hgames.core.dm.effect.Effect;
import com.hgames.core.dm.effect.EffectCategory;
import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.effect.LastingEffect;
import com.hgames.core.dm.effect.ManyColorsEffect;
import com.hgames.core.dm.effect.ProtectionEffect;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.mutprimitive.MutableInt;
import com.hgames.lib.Pair;
import com.hgames.rhogue.effect.IEffect;

import squidpony.squidmath.RNG;

/**
 * Specificities of monsters and players.
 * 
 * FIXME CH Remove distinction between temporary and lasting effects.
 * 
 * @author smelC
 */
public final class Attributes implements Serializable {

	public final/* @Nullable */SpellBook spellBook;

	// FIXME CH Remove me
	public final boolean clairvoyant;

	/** A flag that is initially {@code false} for ninjas. */
	public boolean discovered;

	// FIXME CH REduce my visibility
	public/* @Nullable */EnumMap<EffectKind, IEffect> effects;

	private static final long serialVersionUID = 8695496608895037935L;

	public Attributes(MKind mkind, /* @Nullable */SpellBook sb) {
		this(mkind, sb, false);
	}

	public Attributes(MKind mkind, /* @Nullable */SpellBook sb, boolean clairvoyant) {
		this.spellBook = sb;
		this.clairvoyant = clairvoyant;
		this.effects = null;
		this.discovered = !mkind.isNinja();
	}

	public static Attributes newEmpty(MKind mkind) {
		return new Attributes(mkind, null, false);
	}

	/**
	 * Records that a turn is being done.
	 * 
	 * @return If something changed
	 */
	boolean tickTurn(RNG detail, /*@Nullable*/ MutableInt manyColorsContribution) {
		boolean change = false;
		if (spellBook != null) {
			final int manyColorsLevel = getLevel(EffectKind.MANY_COLORS);
			change |= spellBook.tickTurn(manyColorsLevel, manyColorsContribution);
		}
		if (effects != null && !effects.isEmpty()) {
			final Iterator<EffectKind> it = effects.keySet().iterator();
			while (it.hasNext()) {
				final EffectKind k = it.next();
				final IEffect e = effects.get(k);
				final EffectCategory c = k.getCategory();
				switch (c) {
				case LASTING:
					if (e.shouldBeRemoved()) {
						it.remove();
						change |= true;
					}
					continue;
				case TEMPORARY:
					final Effect te = (Effect) e;
					change |= te.tickTurn(detail);
					if (te.shouldBeRemoved()) {
						it.remove();
						change |= true;
					}
					continue;
				}
				throw Utils.newUnmatchedISE(c);
			}
		}
		return change;
	}

	/**
	 * @param k
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 */
	public void addTemporaryEffect(EffectKind k, int duration) {
		switch (k.getCategory()) {
		case LASTING:
			Global.errLog(Tags.GAME, "Cannot add a lasting effect via Attributes::addTemporaryEffect");
			return;
		case TEMPORARY:
			if (effects == null)
				effects = new EnumMap<EffectKind, IEffect>(EffectKind.class);
			Effect te = (Effect) effects.get(k);
			if (te == null) {
				te = buildTemporaryEffect(k, duration);
				effects.put(k, te);
			} else
				te.addNewEffect(duration);
			return;
		}
		throw Utils.newUnmatchedISE(k.getCategory());
	}

	public void addLastingEffect(EffectKind k) {
		switch (k.getCategory()) {
		case LASTING:
			if (effects == null)
				effects = new EnumMap<EffectKind, IEffect>(EffectKind.class);
			effects.put(k, new LastingEffect());
			return;
		case TEMPORARY:
			Global.errLog(Tags.GAME, "Cannot add a temporary effect via Attributes::addLastingEffect");
			return;
		}
		throw Utils.newUnmatchedISE(k.getCategory());
	}

	/**
	 * @param absorb
	 *            A possibly negative value
	 */
	public void addToProtectionEffect(int absorb) {
		final EffectKind key = EffectKind.PROTECTION;
		IEffect inThere = effects == null ? null : effects.get(key);
		if (inThere != null) {
			if (!(inThere instanceof ProtectionEffect)) {
				Utils.logUnexpectedType(Tags.GAME, inThere, ProtectionEffect.class);
				/* Recover */
				inThere = null;
			}
			if (inThere != null) {
				assert inThere instanceof ProtectionEffect;
				final ProtectionEffect protEffect = (ProtectionEffect) inThere;
				protEffect.addToAbsorb(absorb);
				if (protEffect.shouldBeRemoved()) {
					/* Clean it up */
					assert effects != null;
					effects.remove(key);
				}
				return;
			}
			/* else fallback below: intended */
		}

		if (absorb < 0) {
			Global.errLog(Tags.GAME, "Receiving a request to diminish protection effect (by " + absorb
					+ ", but there's no such effect");
			return;
		}
		final ProtectionEffect fresh = new ProtectionEffect(absorb);
		if (effects == null)
			effects = new EnumMap<EffectKind, IEffect>(EffectKind.class);
		effects.put(key, fresh);
	}

	public int getFuryLevel() {
		final Effect te = getTemporaryEffect(EffectKind.FURY);
		return te == null ? 0 : te.nbActive();
	}

	public boolean isParalyzed() {
		return 0 < getLevel(EffectKind.PARALYSIS);
	}

	public int getLevel(EffectKind tek) {
		if (effects == null)
			return 0;
		else {
			final IEffect e = effects.get(tek);
			if (e == null)
				return 0;
			else {
				switch (tek.getCategory()) {
				case LASTING:
					return e.shouldBeRemoved() ? 0 : 1;
				case TEMPORARY:
					final Effect te = (Effect) e;
					return te == null ? 0 : te.nbActive();
				}
				throw Utils.newUnmatchedISE(tek.getCategory());
			}
		}
	}

	public int getParalysisLevel() {
		return getLevel(EffectKind.PARALYSIS);
	}

	public int getPoisoningLevel() {
		return getLevel(EffectKind.POISON);
	}

	public int getPoisoningDuration() {
		final Effect te = getTemporaryEffect(EffectKind.POISON);
		if (te == null)
			return 0;
		else {
			final List<Pair<Integer, Integer>> poisonings = te.getInProgress();
			final int sz = poisonings == null ? 0 : poisonings.size();
			if (sz == 0)
				return 0;
			else {
				if (1 < sz)
					Global.errLog(Tags.GAME,
							"Seeing " + sz + " simultaneous poisonings. But poison shouldn't stack!");
				return poisonings.get(0).fst;
			}
		}
	}

	public /* @Nullable */ ProtectionEffect getProtectionEffect() {
		if (effects == null)
			return null;
		final IEffect effect = effects.get(EffectKind.PROTECTION);
		if (effect == null)
			return null;
		if (!(effect instanceof ProtectionEffect)) {
			Utils.logUnexpectedType(Tags.GAME, effect, ProtectionEffect.class);
			return null;
		}
		return (ProtectionEffect) effect;
	}

	public boolean hasBloodLust() {
		return 0 < getLevel(EffectKind.BLOOD_LUST);
	}

	public boolean isTelepathic() {
		return 0 < getLevel(EffectKind.TELEPATHY) || 0 < getLevel(EffectKind.PERMANENTLY_TELEPATHIC);
	}

	public boolean isOnFire() {
		return 0 < getLevel(EffectKind.ON_FIRE);
	}

	public boolean hasSpellReady(SpellKind sk) {
		if (spellBook == null)
			return false;
		else {
			final Spell spell = spellBook.getSpell(sk);
			return spell != null && spell.isReady();
		}
	}

	public Spell getSpell(SpellKind sk) {
		return spellBook == null ? null : spellBook.getSpell(sk);
	}

	public boolean hasEffect(EffectKind tek) {
		return 0 < getLevel(tek);
	}

	public boolean justAdded(EffectKind tek) {
		final Effect te = getTemporaryEffect(tek);
		final List<Pair<Integer, Integer>> inProgress = te.getInProgress();
		final int sz = inProgress.size();
		if (sz == 0)
			return false;
		else {
			for (int i = 0; i < sz; i++) {
				final Pair<Integer, Integer> p = inProgress.get(i);
				if (p.fst != p.snd)
					return false;
			}
			return true;
		}
	}

	public void removeAllEffects() {
		this.effects = null;
	}

	public void removeEffect(EffectKind tek) {
		if (effects == null)
			return;
		effects.remove(tek);
	}

	public final List<TemporaryEffect> toTemporaryEffects() {
		if (effects == null)
			return Collections.emptyList();
		else {
			List<TemporaryEffect> result = null;
			for (EffectKind k : effects.keySet()) {
				final IEffect value = effects.get(k);
				if (value == null)
					/* Should not happen */
					continue;
				switch (k.getCategory()) {
				case LASTING:
					continue;
				case TEMPORARY:
					final Effect e = (Effect) value;
					if (result == null)
						result = new ArrayList<TemporaryEffect>();
					for (Pair<Integer, Integer> pair : e.getInProgress())
						result.add(new TemporaryEffect(k, pair.fst, pair.snd));
					continue;
				}
				throw Utils.newUnmatchedISE(k.getCategory());
			}
			return result == null ? Collections.<TemporaryEffect> emptyList() : result;
		}
	}

	public int getNbSpells() {
		return spellBook == null ? 0 : spellBook.getNbSpells();
	}

	public boolean hasSpellBook() {
		return spellBook != null;
	}

	public /* @Nullable */ SpellBook getSpellBook() {
		return spellBook;
	}

	public /* @Nullable */ Effect getTemporaryEffect(EffectKind tek) {
		switch (tek.getCategory()) {
		case LASTING:
			Global.errLog(Tags.GAME,
					"Instances of " + Effect.class + " should not be retrieved via getTemporaryEffect("
							+ EffectKind.class.getSimpleName() + ")");
			return null;
		case TEMPORARY:
			if (effects == null)
				return null;
			else {
				final IEffect e = effects.get(tek);
				if (e == null)
					return null;
				else {
					if (e instanceof Effect) {
						return (Effect) e;
					} else {
						Global.errLog(Tags.GAME,
								"Seeing an instance of " + e.getClass().getSimpleName() + " attached to "
										+ tek + ", whereas an instance of " + Effect.class.getSimpleName()
										+ " is expected");
						return null;
					}
				}
			}
		}
		throw Utils.newUnmatchedISE(tek.getCategory());
	}

	/*
	 * This method works for temporary effects to, despite its name; hence this
	 * code:
	 */
	public IEffect getLastingEffect(EffectKind k) {
		return effects == null ? null : effects.get(k);
	}

	/**
	 * @author smelC
	 */
	public class TemporaryEffect {

		public final EffectKind tek;
		public final int remaining;
		public final int duration;

		public TemporaryEffect(EffectKind tek, int remaining, int duration) {
			this.tek = tek;
			this.remaining = remaining;
			assert remaining <= duration;
			this.duration = duration;
		}

		@Override
		public String toString() {
			return tek + ": " + remaining + "/" + duration;
		}

	}

	/**
	 * @param k
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 */
	private static Effect buildTemporaryEffect(EffectKind k, int duration) {
		switch (k.getCategory()) {
		case LASTING:
			assert false;
			Global.errLog(Tags.GAME, "EffectKind " + k + " is lasting. Cannot create a temporary instance");
			return new Effect(k, 0);
		case TEMPORARY:
			switch (k) {
			case STONE_HEART:
			case PERMANENTLY_TELEPATHIC:
			case PROTECTION:
				assert false;
				return new Effect(k, 0);
			case BLOOD_LUST:
			case DASH_COOLDOWN:
			case FURY:
			case MONOCHROMATISM:
			case ON_FIRE:
			case PARALYSIS:
			case POISON:
			case SLOWNESS:
			case SPECIAL_ATTACK_COOLDOWN:
			case TELEPATHY:
				return new Effect(k, duration);
			case MANY_COLORS:
				return new ManyColorsEffect(duration);
			}
			throw Utils.newUnmatchedISE(k);
		}
		throw Utils.newUnmatchedISE(k.getCategory());
	}
}