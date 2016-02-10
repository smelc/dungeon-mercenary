package com.hgames.shared.item;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;

/**
 * A temporary effect. This class handles that temporary effects can stack, but,
 * contrary to brogue, the stacked effects keep their own durations.
 * 
 * @author smelC
 */
public class TemporaryEffect implements Serializable {

	protected final TemporaryEffectKind kind;

	protected final List<Integer> inProgress;

	private static final long serialVersionUID = 2530324338275279071L;

	/**
	 * @param kind
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link TemporaryEffectKind#getDuration()} must be used.
	 */
	public TemporaryEffect(TemporaryEffectKind kind, int duration) {
		this.kind = kind;
		this.inProgress = new LinkedList<Integer>();
		final int nbTurns = duration < 0 ? kind.getDuration() : duration;
		if (0 < nbTurns)
			this.inProgress.add(nbTurns);
	}

	public void tickTurn() {
		final ListIterator<Integer> it = inProgress.listIterator();
		while (it.hasNext()) {
			final Integer next = it.next();
			it.remove();
			if (1 < next)
				it.add(next - 1);
		}
		assert !inProgress.contains(0);
	}

	/**
	 * @param duration
	 *            The duration to use, or something negative if
	 *            {@link TemporaryEffectKind#getDuration()} must be used.
	 */
	public void addNewEffect(int duration) {
		this.inProgress.add(duration < 0 ? kind.getDuration() : duration);
	}

	/**
	 * @return The number of effects active now in {@code this}.
	 */
	public int nbActive() {
		int result = 0;
		for (Integer i : inProgress) {
			if (i <= 0)
				Global.log(Tags.GAME, "Harmless but unexpected state in " + getClass().getSimpleName());
			else
				result++;
		}
		return result;
	}

	public TemporaryEffectKind getKind() {
		return kind;
	}

	/**
	 * @author smelC
	 */
	public static enum TemporaryEffectKind {
		BLOOD_LUST, FURY, PARALYSIS, PROTECTION, POISON, TELEPATHY;

		public int getDuration() {
			switch (this) {
			case FURY:
				return 10;
			case TELEPATHY:
				return 50;
			case BLOOD_LUST:
			case PROTECTION:
			case PARALYSIS:
			case POISON:
				throw new IllegalStateException("getDuration() should not be called on " + this);
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
