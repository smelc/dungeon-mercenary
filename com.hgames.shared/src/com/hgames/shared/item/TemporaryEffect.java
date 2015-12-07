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

	public TemporaryEffect(TemporaryEffectKind kind) {
		this.kind = kind;
		this.inProgress = new LinkedList<Integer>();
		final int nbTurns = kind.getDuration();
		if (0 < nbTurns)
			this.inProgress.add(nbTurns);
	}

	public void tickTurn() {
		final ListIterator<Integer> it = inProgress.listIterator();
		while (it.hasNext()) {
			final Integer next = it.next();
			it.remove();
			if (0 < next)
				it.add(next - 1);
		}
	}

	public void addNewEffect() {
		this.inProgress.add(kind.getDuration());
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
		FURY;

		public int getDuration() {
			switch (this) {
			case FURY:
				return 10;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
