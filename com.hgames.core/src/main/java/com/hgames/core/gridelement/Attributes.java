package com.hgames.core.gridelement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.effect.ContextualEffect;
import com.hgames.core.effect.Effect;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.HEffect;
import com.hgames.core.effect.HatchingEggEffect;
import com.hgames.core.effect.LastingEffect;
import com.hgames.core.effect.LayingEggEffect;
import com.hgames.core.effect.ManyColorsEffect;
import com.hgames.core.effect.ProtectionEffect;
import com.hgames.core.game.Game;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.monster.MKind;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.core.player.Skill;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.effect.IEffect;

import squidpony.squidmath.IRNG;

/**
 * Specificities of monsters and players. Don't try to remove the difference
 * between temporary and lasting effects. I thought it was doable at some point,
 * but I finally don't see how to workaround the invariant that temporary
 * effects are attached to instances of {@link Effect}.
 * 
 * @author smelC
 */
public final class Attributes implements Serializable {

	public final/* @Nullable */SpellBook spellBook;

	/** A flag that is initially {@code false} for ninjas. */
	public boolean discovered;

	public boolean seenWhiteGhost = false;

	private /* @Nullable */EnumMap<EffectKind, HEffect> effects;

	private /*@Nullable*/ EnumSet<Skill> skills;

	private static final long serialVersionUID = 8695496608895037935L;

	public Attributes(MKind mkind, /* @Nullable */SpellBook sb) {
		this.spellBook = sb;
		this.effects = null;
		this.discovered = !mkind.isNinja();
	}

	public static Attributes create(MKind mkind, /* @Nullable */ SpellBook sb) {
		return new Attributes(mkind, sb);
	}

	public static Attributes newEmpty(MKind mkind) {
		return new Attributes(mkind, null);
	}

	/**
	 * @param k
	 *            The effect to add. Can be a lasting or a temporary effect. If a
	 *            temporary effect is used, its duration will be taken from
	 *            {@link EffectKind#getDuration()}.
	 */
	public final void addEffect(EffectKind k) {
		addEffect0(k, -1);
	}

	/**
	 * @param effect
	 * @return The effect previously attached to {@code effect.getKind()}.
	 */
	public final ContextualEffect addContextualEffect(ContextualEffect effect) {
		if (effects == null)
			effects = new EnumMap<EffectKind, HEffect>(EffectKind.class);
		final IEffect inThere = effects.put(effect.getEffectKind(), effect);
		if (inThere == null)
			return null;
		if (inThere instanceof ContextualEffect)
			return (ContextualEffect) inThere;
		else {
			Utils.logUnexpectedType(Tags.GAME, inThere, ContextualEffect.class);
			return null;
		}
	}

	/**
	 * @param k
	 */
	public final void addLastingEffect(EffectKind k) {
		addEffect(k);
	}

	/** @return Whether something changed */
	public boolean addSkill(Skill skill) {
		if (skills == null)
			skills = EnumSet.noneOf(Skill.class);
		return skills.add(skill);
	}

	/**
	 * @param k
	 *            The effect to add. Must be a temporary effect, otherwise nothing
	 *            will be done.
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 *            @return The effect to which duration was added. Maybe fresh maybe not.
	 */
	public HEffect addTemporaryEffect(EffectKind k, int duration) {
		switch (k.getCategory()) {
		case CONTEXTUAL:
		case LASTING:
			Global.errLog(Tags.GAME, "Not adding a " + k.getCategory() + " effect via "
					+ Attributes.class.getSimpleName() + "::addTemporaryEffect");
			return null;
		case TEMPORARY:
			final HEffect result = addEffect0(k, duration);
			return result;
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
			Global.errLog(Tags.GAME,
					"Receiving a request to diminish protection effect (by " + absorb + ", but there's no such effect");
			return;
		}
		final ProtectionEffect fresh = new ProtectionEffect(absorb);
		if (effects == null)
			effects = new EnumMap<EffectKind, HEffect>(EffectKind.class);
		effects.put(key, fresh);
	}

	public void removeAllEffects() {
		this.effects = null;
	}

	public void removeEffectsBeforeNextDungeon() {
		for (EffectKind kind : EffectKind.values()) {
			switch (kind) {
			case STONE_HEART:
			case PERMANENTLY_TELEPATHIC:
				/* Keep them */
				continue;
			case AIMING:
			case BLOOD_LUST:
			case DASH_COOLDOWN:
			case FURY:
			case HATCHING:
			case LAYING_EGG:
			case MANY_COLORS:
			case MASTER_OF_RATS_POISONOUS:
			case MONOCHROMATISM:
			case NEGATED:
			case ON_FIRE:
			case PARALYSIS:
			case POISONED: case POISON_IMMUNE:
			case PROTECTION:
			case RELOADING:
			case SLOWNESS:
			case SPECIAL_ATTACK_COOLDOWN:
			case TELEPATHY:
			case TOTEM_FURY: case TOTEM_HASTE: case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS: case TOTEM_TOUGHNESS:
				/* Remove */
				removeEffect(kind);
				continue;
			}
		}
	}

	/**  @return Whether something was removed */
	public boolean removeEffect(EffectKind tek) {
		if (effects == null)
			return false;
		final HEffect effect = effects.remove(tek);
		return effect != null;
	}

	public /* @Nullable */ Effect getTemporaryEffect(EffectKind tek) {
		switch (tek.getCategory()) {
		case CONTEXTUAL:
		case LASTING:
			Global.errLog(Tags.GAME, tek.getCategory() + " effect should not be retrieved via "
					+ getClass().getSimpleName() + "::getTemporaryEffect");
			return null;
		case TEMPORARY:
			if (effects == null)
				return null;
			else {
				final IEffect e = effects.get(tek);
				if (e == null || e instanceof Effect)
					return (Effect) e;
				else {
					Utils.logUnexpectedType(Tags.GAME, e, Effect.class);
					return null;
				}
			}
		}
		throw Utils.newUnmatchedISE(tek.getCategory());
	}

	public HEffect getEffect(EffectKind k) {
		return effects == null ? null : effects.get(k);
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
				case CONTEXTUAL:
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

	public int getFuryLevel(boolean countFury, boolean countTotem) {
		if (effects == null)
			return 0;
		else
			return (countFury ? getLevel(EffectKind.FURY) : 0) + (countTotem ? getLevel(EffectKind.TOTEM_FURY) : 0);
	}

	/** @return The remaining duration of poisoning, or 0 if not poisoned. */
	public int getPoisoningDuration() {
		final Effect te = getTemporaryEffect(EffectKind.POISONED);
		if (te == null)
			return 0;
		else {
			final List<Pair<Integer, Integer>> poisonings = te.getInProgress();
			final int sz = poisonings == null ? 0 : poisonings.size();
			if (sz == 0)
				return 0;
			else {
				if (1 < sz)
					Global.errLog(Tags.GAME, "Seeing " + sz + " simultaneous poisonings. But poison shouldn't stack!");
				final Integer duration = poisonings.get(0).fst;
				assert duration != null;
				return duration == null ? 0 : duration.intValue();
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

	public int getNbSpells() {
		return spellBook == null ? 0 : spellBook.getNbSpells();
	}

	public Spell getSpell(SpellKind sk) {
		return spellBook == null ? null : spellBook.getSpell(sk);
	}

	public /* @Nullable */ SpellBook getSpellBook() {
		return spellBook;
	}

	public boolean hasBloodLust() {
		return 0 < getLevel(EffectKind.BLOOD_LUST);
	}

	public boolean hasSpellBook() {
		return spellBook != null;
	}

	public boolean hasSpellReady(SpellKind sk) {
		if (spellBook == null)
			return false;
		else {
			final Spell spell = spellBook.getSpell(sk);
			return spell != null && spell.isReady();
		}
	}

	public boolean isTelepathic() {
		return 0 < getLevel(EffectKind.TELEPATHY) || 0 < getLevel(EffectKind.PERMANENTLY_TELEPATHIC);
	}

	public boolean hasEffect(EffectKind tek) {
		return 0 < getLevel(tek);
	}

	public boolean hasSkill(Skill skill) {
		return skills != null && skills.contains(skill);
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
				case CONTEXTUAL:
				case LASTING:
					continue;
				case TEMPORARY:
					final Effect e = (Effect) value;
					if (result == null)
						result = new ArrayList<TemporaryEffect>();
					for (Pair<Integer, Integer> pair : e.getInProgress())
						result.add(new TemporaryEffect(k, pair.fst.intValue(), pair.snd.intValue()));
					continue;
				}
				throw Utils.newUnmatchedISE(k.getCategory());
			}
			return result == null ? Collections.<TemporaryEffect>emptyList() : result;
		}
	}

	/**
	 * Beware, this call may remove {@code ae} from its level
	 * ({@link HatchingEggEffect}).
	 * 
	 * @return If something changed
	 */
	boolean tickTurn(Game<?, ?> game, IAnimate animate, /* @Nullable */ MutableInt manyColorsContribution) {
		assert animate.hasLevel();
		boolean change = false;
		if (spellBook != null) {
			final int manyColorsLevel = getLevel(EffectKind.MANY_COLORS);
			change |= spellBook.tickTurn(manyColorsLevel, manyColorsContribution);
		}
		if (effects != null && !effects.isEmpty()) {
			final Iterator<EffectKind> it = effects.keySet().iterator();
			final IRNG detail = game.getDetailRNG();
			while (it.hasNext()) {
				final EffectKind k = it.next();
				final HEffect e = effects.get(k);
				if (!e.shouldTickTurn(animate))
					continue;
				change |= e.tickTurn(detail);
				if (e.shouldBeRemoved()) {
					it.remove();
					if (e instanceof Effect)
						change |= ((Effect) e).onRemove(game, animate);
					change |= true;
				}
				if (change) {
					if (!animate.hasLevel())
						/* Animate got removed */
						break;
				} else
					assert animate.hasLevel();
			}
		}
		assert change || animate.hasLevel();
		return change;
	}

	private HEffect addEffect0(EffectKind k, int duration) {
		switch (k.getCategory()) {
		case CONTEXTUAL:
			assert false;
			return null;
		case LASTING: {
			if (effects == null)
				effects = new EnumMap<EffectKind, HEffect>(EffectKind.class);
			final LastingEffect heffect = new LastingEffect(k);
			effects.put(k, heffect);
			return heffect;
		}
		case TEMPORARY:
			if (effects == null)
				effects = new EnumMap<EffectKind, HEffect>(EffectKind.class);
			Effect te = (Effect) effects.get(k);
			if (te == null) {
				te = buildTemporaryEffect(k, duration);
				effects.put(k, te);
			} else
				te.addNewEffect(duration);
			return te;
		}
		throw Utils.newUnmatchedISE(k.getCategory());
	}

	/**
	 * @param k
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 */
	private static Effect buildTemporaryEffect(EffectKind k, int duration) {
		switch (k.getCategory()) {
		case CONTEXTUAL:
		case LASTING:
			assert false;
			Global.errLog(Tags.GAME, "EffectKind " + k + " is " + k.getCategory() + ". Cannot create it with "
					+ Attributes.class.getSimpleName() + "::buildTemporaryEffect");
			return new Effect(k, 0);
		case TEMPORARY:
			switch (k) {
			/* CONTEXTUAL and LASTING effects */
			case MASTER_OF_RATS_POISONOUS:
			case NEGATED:
			case PERMANENTLY_TELEPATHIC:
			case PROTECTION: // <- Shows that it should be CONTEXTUAL effect */
			case STONE_HEART:
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
				assert false;
				return new Effect(k, 0);
			/* Temporary effects */
			case AIMING:
			case BLOOD_LUST:
			case DASH_COOLDOWN:
			case FURY:
			case MONOCHROMATISM:
			case ON_FIRE:
			case PARALYSIS:
			case POISON_IMMUNE:
			case POISONED:
			case RELOADING:
			case SLOWNESS:
			case SPECIAL_ATTACK_COOLDOWN:
			case TELEPATHY:
				return new Effect(k, duration);
			case HATCHING:
				return new HatchingEggEffect(duration);
			case LAYING_EGG:
				return new LayingEggEffect(duration);
			case MANY_COLORS:
				return new ManyColorsEffect(duration);
			}
			throw Utils.newUnmatchedISE(k);
		}
		throw Utils.newUnmatchedISE(k.getCategory());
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
}