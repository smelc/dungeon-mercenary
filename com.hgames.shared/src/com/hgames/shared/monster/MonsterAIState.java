package com.hgames.shared.monster;

import java.util.Queue;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.Coord;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The AI state of a monster.
 * 
 * @author Clément Hurlin
 */
public class MonsterAIState {

	protected State state;

	protected int numberOfTurnsSinceSeenTarget = 0;
	protected @Nullable IAnimateElement target;
	protected @Nullable Coord wanderingTarget;
	protected @Nullable Queue<Coord> wanderingPath;

	public MonsterAIState(State state) {
		this.state = state;
		this.target = null;
		this.wanderingTarget = null;
	}

	/**
	 * @return The state of this monster.
	 */
	public MonsterAIState.State getState() {
		return state;
	}

	/**
	 * @param hunted
	 */
	public void setHunting(IAnimateElement hunted) {
		this.state = State.HUNTING;
		this.numberOfTurnsSinceSeenTarget = 0;
		this.target = hunted;

		this.wanderingTarget = null;
		this.wanderingPath = null;
	}

	/**
	 * @return The monster being targeted.
	 */
	public @Nullable IAnimateElement getHunted() {
		return target;
	}

	public int getNumberOfTurnsSinceSeenTarget() {
		return numberOfTurnsSinceSeenTarget;
	}

	public void incNumberOfTurnsSinceSeenTarget() {
		numberOfTurnsSinceSeenTarget++;
	}

	public @Nullable Coord getWanderingTarget() {
		return wanderingTarget;
	}

	public void setWandering(Coord target, Queue<Coord> path) {
		this.numberOfTurnsSinceSeenTarget = 0;
		this.target = null;

		this.state = State.WANDERING;
		this.wanderingTarget = target;
		this.wanderingPath = path;
	}

	/**
	 * @return The next cell to wander to.
	 */
	public @Nullable Coord peekWander() {
		return wanderingPath == null ? null : wanderingPath.peek();
	}

	/**
	 * Consumes the coordinate previously returned by {@link #peekWander()}.
	 */
	public void pollWander() {
		if (wanderingPath == null || wanderingPath.isEmpty()) {
			System.err.println("Unexpected state in MonsterAIState#pollWander()");
			return;
		}
		wanderingPath.poll();
	}

	/**
	 * @return {@code true} if {@link #peekWander()} would return something.
	 */
	public boolean hasNextWander() {
		return wanderingPath != null && !wanderingPath.isEmpty();
	}

	/**
	 * This is a <b>debug</b> method.
	 * 
	 * @return A copy of the current path, or {@code null} if none.
	 */
	public @Nullable Coord[] getPathCopy() {
		if (wanderingPath == null)
			return null;
		final Coord[] result = new Coord[wanderingPath.size()];
		wanderingPath.toArray(result);
		return result;
	}

	/**
	 * The state of a monster.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum State {
		SLEEPING, HUNTING, WANDERING;
	}
}
