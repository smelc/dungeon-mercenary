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
import com.hgames.core.dm.attack.ISpell;
import com.hgames.core.dm.attack.SpellBook;
import com.hgames.core.dm.attack.ISpell.SpellKind;
import com.hgames.core.dm.effect.Effect;
import com.hgames.core.dm.effect.EffectCategory;
import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.effect.ProtectionEffect;
import com.hgames.core.dm.monster.MKind;
import com.hgames.lib.Pair;
import com.hgames.rhogue.effect.IEffect;

/**
 * Specificities of monsters and players.
 * 
 * @author smelC
 */
public final class Attributes implements Serializable {

	public final/* @Nullable */SpellBook spellBook;
	public final boolean clairvoyant;

	/** A flag that is initially {@code false} for ninjas. */
	public boolean discovered;

	/** Whether player is permanently telepathic */
	public boolean telepathic = false;

	/** Whether player is seeing a monochromoatic fashion */
	public boolean monochromatic = false;

	public/* @Nullable */EnumMap<EffectKind, IEffect<EffectKind>> effects;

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
	boolean tickTurn() {
		boolean change = false;
		if (spellBook != null)
			change |= spellBook.tickTurn();
		if (effects != null && !effects.isEmpty()) {
			final Iterator<EffectKind> it = effects.keySet().iterator();
			while (it.hasNext()) {
				final EffectKind k = it.next();
				final IEffect<EffectKind> e = effects.get(k);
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
					change |= te.tickTurn();
					continue;
				}
				throw Utils.newUnmatchedISE(c);
			}
		}
		return change;
	}

	/**
	 * @param tek
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 */
	public void addTemporaryEffect(EffectKind tek, int duration) {
		switch (tek.getCategory()) {
		case LASTING:
			Global.errLog(Tags.GAME, "Cannot add a lasting effect with addTemporaryEffect");
			return;
		case TEMPORARY:
			break;
		}
		if (effects == null)
			effects = new EnumMap<EffectKind, IEffect<EffectKind>>(
					EffectKind.class);
		Effect te = (Effect) effects.get(tek);
		if (te == null) {
			te = new Effect(tek, duration);
			effects.put(tek, te);
		} else
			te.addNewEffect(duration);
	}

	/**
	 * @param absorb
	 *            A possibly negative value
	 */
	public void addToProtectionEffect(int absorb) {
		final EffectKind key = EffectKind.PROTECTION;
		IEffect<?> inThere = effects.get(key);
		if (inThere != null) {
			if (!(inThere instanceof ProtectionEffect)) {
				Global.errLog(Tags.GAME,
						"Seeing an instance of " + inThere.getClass().getSimpleName() + " associated to "
								+ key + ", whereas " + ProtectionEffect.class.getSimpleName()
								+ " is expected. Recovering.");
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
			final IEffect<EffectKind> e = effects.get(tek);
			if (e == null)
				return 0;
			else {
				switch (e.getKind().getCategory()) {
				case LASTING:
					return e.shouldBeRemoved() ? 0 : 1;
				case TEMPORARY:
					final Effect te = (Effect) e;
					return te == null ? 0 : te.nbActive();
				}
				throw Utils.newUnmatchedISE(e.getKind().getCategory());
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

	public boolean hasBloodLust() {
		return 0 < getLevel(EffectKind.BLOOD_LUST);
	}

	public boolean isTelepathic() {
		if (telepathic)
			return true;
		else
			return 0 < getLevel(EffectKind.TELEPATHY);
	}

	public boolean isOnFire() {
		return 0 < getLevel(EffectKind.ON_FIRE);
	}

	public boolean hasSpellReady(SpellKind sk) {
		if (spellBook == null)
			return false;
		else {
			final ISpell spell = spellBook.getSpell(sk);
			return spell != null && spell.isReady();
		}
	}

	public ISpell getSpell(SpellKind sk) {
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

	public final List<EffectForUI> toEffects() {
		if (effects == null)
			return Collections.emptyList();
		else {
			List<EffectForUI> result = null;
			for (IEffect<EffectKind> value : effects.values()) {
				final EffectKind k = value.getKind();
				switch (k.getCategory()) {
				case LASTING:
					continue;
				case TEMPORARY:
					final Effect e = (Effect) value;
					if (result == null)
						result = new ArrayList<EffectForUI>();
					for (Pair<Integer, Integer> pair : e.getInProgress())
						result.add(new EffectForUI(k, pair.fst, pair.snd));
					continue;
				}
				throw Utils.newUnmatchedISE(k.getCategory());
			}
			return result == null ? Collections.<EffectForUI> emptyList() : result;
		}
	}

	public int getNbSpells() {
		return spellBook == null ? 0 : spellBook.getNbSpells();
	}

	public /* @Nullable */ SpellBook getSpellBook() {
		return spellBook;
	}

	private /* @Nullable */ Effect getTemporaryEffect(EffectKind tek) {
		switch (tek.getCategory()) {
		case LASTING:
			Global.errLog(Tags.GAME,
					"Instances of " + Effect.class
							+ " should not be retrieved via getTemporaryEffect("
							+ EffectKind.class.getSimpleName() + ")");
			return null;
		case TEMPORARY:
			if (effects == null)
				return null;
			else {
				final IEffect<EffectKind> e = effects.get(tek);
				if (e == null)
					return null;
				else {
					if (e instanceof Effect) {
						return (Effect) e;
					} else {
						Global.errLog(Tags.GAME,
								"Seeing an instance of " + e.getClass().getSimpleName() + " attached to "
										+ tek + ", whereas an instance of "
										+ Effect.class.getSimpleName() + " is expected");
						return null;
					}
				}
			}
		}
		throw Utils.newUnmatchedISE(tek.getCategory());
	}

	/**
	 * @author smelC
	 */
	public class EffectForUI {

		public final EffectKind tek;
		public final int remaining;
		public final int duration;

		public EffectForUI(EffectKind tek, int remaining, int duration) {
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