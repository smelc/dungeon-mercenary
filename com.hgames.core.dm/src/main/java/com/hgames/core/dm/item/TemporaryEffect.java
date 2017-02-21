package com.hgames.core.dm.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import com.hgames.core.dm.Colors;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.ISpell.SpellKind;
import com.hgames.core.dm.effect.EffectCategory;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Potion.PotionKind;
import com.hgames.lib.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

/**
 * A temporary effect. This class handles temporary effects that stack, but,
 * contrary to brogue, the stacked effects keep their own durations.
 * 
 * @author smelC
 */
// FIXME Move me to 'effect' package
public class TemporaryEffect implements
		com.hgames.rhogue.effect.IEffect<com.hgames.core.dm.item.TemporaryEffect.TemporaryEffectKind>,
		Serializable {

	protected final TemporaryEffectKind kind;

	/** First int is the remaining turns, second int is the initial duration */
	protected final List<Pair<Integer, Integer>> inProgress;

	private static final long serialVersionUID = 2530324338275279071L;

	/**
	 * @param kind
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link TemporaryEffectKind#getDuration()} must be used.
	 */
	public TemporaryEffect(TemporaryEffectKind kind, int duration) {
		this.kind = kind;
		this.inProgress = new LinkedList<>();
		final int nbTurns = duration < 0 ? kind.getDuration() : duration;
		if (0 < nbTurns)
			this.inProgress.add(Pair.of(nbTurns, nbTurns));
	}

	/**
	 * @return Whether something changed.
	 */
	public boolean tickTurn() {
		final ListIterator<Pair<Integer, Integer>> it = inProgress.listIterator();
		boolean change = false;
		while (it.hasNext()) {
			change |= true;
			final Pair<Integer, Integer> next = it.next();
			it.remove();
			if (1 < next.fst)
				it.add(Pair.of(next.fst - 1, next.snd));
		}
		assert !inProgress.contains(0);
		return change;
	}

	/**
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link TemporaryEffectKind#getDuration()} must be used.
	 */
	public void addNewEffect(int duration) {
		final int d = duration < 0 ? kind.getDuration() : duration;
		if (kind.addingResetsDuration()) {
			final int sz = inProgress.size();
			if (sz == 0) {
				inProgress.add(Pair.of(d, d));
			} else {
				final Pair<Integer, Integer> pair = inProgress.get(0);
				if (1 < sz) {
					Global.errLog(Tags.GAME, "Effect " + kind + " stacked " + sz
							+ " times, whereas it isn't supposed to stack");
				}
				inProgress.clear();
				final int oldDuration = pair.snd;
				final int newDuration = d;
				final int chosenDuration = Math.max(oldDuration, newDuration);
				inProgress.add(Pair.of(chosenDuration, chosenDuration));
			}
		} else {
			this.inProgress.add(Pair.of(d, d));
		}
	}

	/**
	 * @return The number of effects active now in {@code this}.
	 */
	public int nbActive() {
		int result = 0;
		for (Pair<Integer, Integer> p : inProgress) {
			if (p.fst <= 0)
				Global.errLog(Tags.GAME, "Harmless but unexpected state in " + getClass().getSimpleName());
			else
				result++;
		}
		return result;
	}

	/**
	 * @return A list that should not be modified by the caller.
	 */
	public List<Pair<Integer, Integer>> getInProgress() {
		return inProgress;
	}

	@Override
	public boolean shouldBeRemoved() {
		if (inProgress == null || inProgress.isEmpty())
			return true;
		final int sz = inProgress.size();
		for (int i = 0; i < sz; i++) {
			final Pair<Integer, Integer> pair = inProgress.get(i);
			if (pair != null && 0 < pair.fst)
				return false;
		}
		return true;
	}

	@Override
	public TemporaryEffectKind getKind() {
		return kind;
	}

	/**
	 * @author smelC
	 */
	// FIXME Rename into EffectKind and move to 'effect' package
	public static enum TemporaryEffectKind {
		BLOOD_LUST, DASH_COOLDOWN, FURY, MONOCHROMATISM, ON_FIRE, PARALYSIS, PROTECTION, POISON, SPECIAL_ATTACK_COOLDOWN, SLOWNESS, TELEPATHY;

		public EffectCategory getCategory() {
			switch (this) {
			case PROTECTION:
				return EffectCategory.LASTING;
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
			case SLOWNESS:
				return SpellKind.SLOWNESS.getDuration();
			case TELEPATHY:
				return 50;
			case BLOOD_LUST:
			case ON_FIRE:
			case PROTECTION:
			case PARALYSIS:
			case POISON:
				throw new IllegalStateException("getDuration() should not be called on " + this);
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isRemovedByLifePotion() {
			switch (this) {
			case DASH_COOLDOWN:
			case PARALYSIS:
			case POISON:
			case MONOCHROMATISM:
			case SLOWNESS:
			case SPECIAL_ATTACK_COOLDOWN:
				return true;
			case BLOOD_LUST:
			case FURY:
			case TELEPATHY:
			case ON_FIRE:
			case PROTECTION:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isRemovedByNegationPotion() {
			switch (this) {
			case DASH_COOLDOWN:
				return false;
			case BLOOD_LUST:
			case FURY:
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
			switch (this) {
			case BLOOD_LUST:
			case DASH_COOLDOWN:
			case MONOCHROMATISM:
			case ON_FIRE:
			case PARALYSIS:
			case POISON:
			case SLOWNESS:
			case SPECIAL_ATTACK_COOLDOWN:
				return true;
			case FURY:
			case TELEPATHY:
			case PROTECTION:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static final IColor FIRE_COLOR = new ImmutableIColor(255, 63, 0, 125);

		private static final IColor PROTECTION_COLOR = new ImmutableIColor(255, 168, 0);
		private static final IColor MONOCHROMATISM_COLOR = new ImmutableIColor(43, 43, 43);
		private static final IColor SLOWNESS_COLOR = new ImmutableIColor(255, 153, 200);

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
				base = PROTECTION_COLOR;
				break;
			case FURY:
				base = PotionKind.FURY.getIColor();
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
			case TELEPATHY:
				base = PotionKind.TELEPATHY.getIColor();
				break;
			case SLOWNESS:
				base = SLOWNESS_COLOR;
				break;
			case SPECIAL_ATTACK_COOLDOWN:
				base = Colors.MESSAGES_REDISH;
				break;
			}

			if (base == null)
				throw Utils.newUnmatchedISE(this);

			final int opacity = Math.min(255, 50 + (level * 25));
			return ImmutableIColor.setAlpha(base, opacity);
		}

		/**
		 * @return A list without doublons (not a to have allocation-less
		 *         iteration).
		 */
		public static List<TemporaryEffectKind> getRemovedByNegationPotion() {
			final List<TemporaryEffectKind> result = new ArrayList<TemporaryEffectKind>();
			for (TemporaryEffectKind mk : TemporaryEffectKind.values())
				if (mk.isRemovedByNegationPotion())
					result.add(mk);
			return result;
		}

	}

}
