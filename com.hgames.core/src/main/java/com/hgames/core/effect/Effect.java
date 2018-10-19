package com.hgames.core.effect;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * A temporary effect. This class handles temporary effects that stack, but,
 * contrary to brogue, the stacked effects keep their own durations.
 * 
 * @author smelC
 */
public class Effect implements HEffect, Serializable {

	/* Do not expose me, clients shouldn't need me */
	private final EffectKind kind;

	/**
	 * First int is the remaining turns, second int is the initial duration. When
	 * the first int is 0, it means the effect is active; but it's its last turn.
	 * 
	 * <p>
	 * Only effects that {@link EffectKind#stacks()} can have a list of size > 1.
	 * </p>
	 */
	private final List<Pair<Integer, Integer>> inProgress;

	private static final long serialVersionUID = 2530324338275279071L;

	/**
	 * <p>
	 * Should not be called directly. See existing caller.
	 * </p>
	 * 
	 * @param kind
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 */
	public Effect(EffectKind kind, int duration) {
		this.kind = kind;
		// LinkedList is better for tickTurn's implementation
		this.inProgress = new LinkedList<Pair<Integer, Integer>>();
		final int nbTurns = duration < 0 ? kind.getDuration() : duration;
		if (0 < nbTurns)
			this.inProgress.add(Pair.of(Integer.valueOf(nbTurns), Integer.valueOf(nbTurns)));
	}

	@Override
	public boolean shouldTickTurn(IAnimate holder) {
		return true;
	}

	@Override
	public boolean tickTurn(IRNG detail) {
		final ListIterator<Pair<Integer, Integer>> it = inProgress.listIterator();
		boolean change = false;
		while (it.hasNext()) {
			change |= true;
			final Pair<Integer, Integer> next = it.next();
			it.remove();
			if (next.fst == null)
				assert false;
			else {
				final int ifst = next.fst.intValue();
				if (0 < ifst)
					it.add(Pair.of(Integer.valueOf(ifst - 1), next.snd));
			}
		}
		return change;
	}

	/**
	 * Tick one effect whose remaining time is {@code remaining}
	 * @return Whether something was done
	 */
	public boolean tickOneAt(int remaining) {
		final ListIterator<Pair<Integer, Integer>> it = inProgress.listIterator();
		while (it.hasNext()) {
			final Pair<Integer, Integer> next = it.next();
			if (next.fst.intValue() == remaining) {
				/* A matching one */
				final int novel = remaining - 1;
				it.remove();
				if (0 < novel)
					it.add(Pair.of(Integer.valueOf(novel), next.snd));
				return true;
			}
		}
		return false;
	}

	@Override
	public EffectKind getEffectKind() {
		return kind;
	}

	/**
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link EffectKind#getDuration()} must be used.
	 */
	public void addNewEffect(int duration) {
		final int d = duration < 0 ? kind.getDuration() : duration;
		final Integer od = Integer.valueOf(d);
		if (kind.stacks()) {
			inProgress.add(Pair.of(od, od));
		} else {
			final int sz = inProgress.size();
			if (sz == 0) {
				inProgress.add(Pair.of(od, od));
			} else {
				final Pair<Integer, Integer> pair = inProgress.get(0);
				if (1 < sz) {
					Global.errLog(Tags.GAME,
							"Effect " + kind + " stacked " + sz + " times, whereas it isn't supposed to stack");
				}
				inProgress.clear();
				final int oldDuration = pair.snd.intValue();
				final int newDuration = d;
				final int chosenDuration = Math.max(oldDuration, newDuration);
				inProgress.add(Pair.of(Integer.valueOf(chosenDuration), Integer.valueOf(chosenDuration)));
			}
		}
	}

	/**
	 * @return The number of effects active now in {@code this}.
	 */
	public int nbActive() {
		int result = 0;
		for (Pair<Integer, Integer> p : inProgress) {
			if (p.fst == null || p.fst.intValue() < 0)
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

	/** @return The sum of the remaining durations */
	public int getSumRemainings() {
		int result = 0;
		if (inProgress == null)
			return result;
		final int sz = inProgress.size();
		/*
		 * Not ideal on a LinkedList I know, but better than allocating; because the
		 * list is always small.
		 */
		for (int i = 0; i < sz; i++) {
			final Pair<Integer, ?> pair = inProgress.get(i);
			if (pair.fst == null)
				assert false;
			else
				result += pair.fst.intValue();
		}
		return result;
	}

	@Override
	public boolean shouldBeRemoved() {
		if (inProgress == null || inProgress.isEmpty())
			return true;
		final int sz = inProgress.size();
		for (int i = 0; i < sz; i++) {
			final Pair<Integer, Integer> pair = inProgress.get(i);
			if (pair != null && pair.fst != null && 0 <= pair.fst.intValue())
				return false;
		}
		return true;
	}

	/**
	 * Callback done when this effect is removed. May remove {@code holder} from its
	 * level ({@link HatchingEggEffect}).
	 * 
	 * @param game
	 * @param holder
	 *            The animate to which this effect applies.
	 * @return Whether something was done.
	 */
	public <I extends ILevelIdentifier, T> boolean onRemove(Game<I, T> game, IAnimate holder) {
		return false;
	}
}
