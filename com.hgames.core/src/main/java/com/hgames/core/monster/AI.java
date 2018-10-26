package com.hgames.core.monster;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.ai.AIForAll;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * The """Artificial Intelligence""" of a monster.
 * 
 * @author smelC
 * @see AIForAll
 */
public class AI implements Serializable {

	protected AIState state;

	/**
	 * The target. It is an enemy when hunting but it can also be an ally when
	 * following one.
	 */
	protected/* @Nullable */IAnimate target;

	/**
	 * The zone where the associated animate should wander/hunt/etc. (if any)
	 */
	protected /* @Nullable */ Zone zone;

	/**
	 * The path to follow, it can be holy, meaning that two {@link Coord}s may not
	 * be adjacent, because an alternative path was needed at some point, and it was
	 * impossible to close the gap.
	 */
	protected/* @Nullable */LinkedList<Coord> path;
	protected int frustration = 0;

	protected int huntingFrustration = 0;

	/** Can be non-{@code null} when hunting */
	protected/* @Nullable */Coord guarding;

	protected /* @Nullable */ Direction lastMoveDirection;

	private static final long serialVersionUID = -6167162815894064460L;

	public AI(AIState state) {
		assert state != null;
		this.state = state;
		this.target = null;
	}

	/**
	 * This method is called when there's a hole with the current path and it must
	 * be prepended.
	 * 
	 * @param prefix
	 * @return Whether the prefix was useful.
	 */
	public boolean addPathPrefix(List<? extends Coord> prefix) {
		final int psz = prefix.size();
		if (psz == 0)
			return false;
		if (path == null || path.isEmpty()) {
			path = new LinkedList<Coord>(prefix);
			return true;
		} else {
			final Coord lastNew = prefix.get(psz - 1);
			final Coord firstOld = path.get(0);
			if (lastNew.equals(firstOld))
				/* Prefixing worked beautifully */
				path.removeFirst();
			final List<Coord> save = path;
			path = new LinkedList<Coord>(prefix);
			path.addAll(save);
			return true;
		}
	}

	/**
	 * @param other_
	 * @return Whether the state was {@code other_} already;
	 */
	public boolean ensureStateIs(AIState other_) {
		final boolean result = this.state == other_;
		this.state = other_;
		return result;
	}

	/** @return The monster being followed or {@code null} if none. */
	public/* @Nullable */IAnimate getFollowed() {
		switch (state) {
		case HUNTING: case HUNTING_TO_ANOTHER_LEVEL: case GUARDING: case PRAYING: case SLEEPING:
			assert false;
			return null;
		case WANDERING:
		case WANDERING_TO_ANOTHER_LEVEL:
			return target;
		}
		throw Exceptions.newUnmatchedISE(state);
	}

	public/* @Nullable */Coord getGuarded() {
		return guarding;
	}

	/** @return The monster being hunted or {@code null} if none. */
	public/* @Nullable */IAnimate getHunted() {
		// switch (state) {
		// case GUARDING:
		// case HUNTING:
		// case HUNTING_TO_ANOTHER_LEVEL:
		return target;
		// case SLEEPING:
		// case WANDERING:
		// case WANDERING_TO_ANOTHER_LEVEL:
		// assert false;
		// return null;
		// }
		// throw Exceptions.newUnmatchedISE(state);
	}

	/**
	 * @return The direction of the last successful move (bumps are omitted).
	 */
	public/* @Nullable */Direction getLastMoveDirection() {
		return lastMoveDirection;
	}

	/** @return The underlying path, or null */
	public/* @Nullable */LinkedList<Coord> getPath() {
		return path == null ? null : path;
	}

	/**
	 * @param d
	 *            An index, starting at 0.
	 * @throws IllegalStateException
	 *             If {@code this} has no path set now.
	 * @throws IllegalStateException
	 *             If {@code d < 0}
	 */
	public Coord getPathCoordAtMostAt(int d) {
		if (d < 0)
			throw new IllegalStateException("Retrieving a coordinate at a negative path-index");
		if (path == null)
			throw new IllegalStateException();
		final int i = Math.max(0, Math.min(path.size() - 1, d));
		assert 0 <= i && i < path.size();
		return path.get(i);
	}

	/**
	 * This is a <b>debug</b> method.
	 * 
	 * @return A copy of the current path, or {@code null} if none.
	 */
	public/* @Nullable */Coord[] getPathCopy() {
		if (path == null)
			return null;
		final Coord[] result = new Coord[path.size()];
		path.toArray(result);
		return result;
	}

	/** @return The path's last cell, or null */
	public/* @Nullable */Coord getPathEnd() {
		return path == null || path.isEmpty() ? null : path.getLast();
	}

	/** @return The state of this monster. */
	public AI.AIState getState() {
		return state;
	}

	public /* @Nullable */ Zone getZone() {
		return zone;
	}

	/**
	 * @return {@code true} if {@link #peekPath()} would return something.
	 */
	public boolean hasNext() {
		return path != null && !path.isEmpty();
	}

	public void incFrustation(boolean hunting) {
		if (hunting)
			huntingFrustration++;
		else
			frustration++;
	}

	public boolean isPathStart(Coord c) {
		return path != null && !path.isEmpty() && path.get(0).equals(c);
	}

	/**
	 * @return The next cell to go to, or {@code null} if none.
	 */
	public/* @Nullable */Coord peekPath() {
		return path == null ? null : path.peek();
	}

	/**
	 * Consumes the coordinate previously returned by {@link #peekPath()}.
	 */
	public void pollPath() {
		if (path == null || path.isEmpty()) {
			Global.errLog(Tags.AI,
					"Unexpected state in " + getClass().getSimpleName() + "::pollPath(). Nothing to poll.");
			return;
		}
		path.poll();
	}

	/**
	 * Consumes the path until {@code c} (included)
	 * 
	 * @return Whether {@code c} was found.
	 */
	public boolean pollPathUntil(/* @Nullable */ Coord c) {
		if (path == null)
			return false;
		boolean found = false;
		while (!path.isEmpty() && !found) {
			final Coord first = path.getFirst();
			final boolean match = first != null && first.equals(c);
			path.removeFirst();
			found |= match;
		}
		return found;
	}

	/**
	 * @param prefix
	 *            A prefix of the current path, meant to replace {@code this}'s
	 *            path.
	 */
	public void replacePathStart(List<Coord> prefix) {
		if (path == null) {
			/* Should not happen */
			System.err.println("Unexpected state in MAS#replacePathStart. Recovering...");
		}

		final int sz = prefix.size();
		for (int i = 0; i < sz; i++)
			path.removeFirst();

		final List<Coord> save = path;
		path = new LinkedList<Coord>();
		path.addAll(prefix);
		path.addAll(save);
	}

	public void resetFrustration(boolean hunting) {
		if (hunting)
			huntingFrustration = 0;
		else
			frustration = 0;
	}

	public void setGuarding(Coord c) {
		this.state = AIState.GUARDING;
		this.guarding = c;
		this.target = null;
		this.path = null;
		this.frustration = 0;
		this.huntingFrustration = 0;
	}

	/**
	 * @param hunted
	 */
	public void setHunting(/* @Nullable */ IAnimate hunted, boolean setStateToHunting, boolean keepPath) {
		if (hunted != null && hunted.getTeam() == Team.NEUTRAL) {
			Global.errLog(Tags.AI, "A neutral monster be shouldn't chosen as a hunting target. Recovering");
			return;
		}
		if (setStateToHunting) {
			if (hunted == null)
				Global.errLog(Tags.AI, "Hunting state should not be set when hunted target is null.");
			else
				this.state = AIState.HUNTING;
		}
		this.target = hunted;
		if (!keepPath)
			this.path = null;
		this.frustration = 0;
		this.huntingFrustration = 0;
	}

	public void setLastMoveDirection(Direction dir) {
		this.lastMoveDirection = dir;
	}

	/**
	 * Sets a path, without changing the state. This method takes ownership of
	 * {@code path}.
	 * 
	 * @param path
	 */
	public void setPath(Collection<Coord> path) {
		if (path == null)
			this.path = null;
		else {
			if (path instanceof LinkedList)
				/* Take ownership */
				this.path = (LinkedList<Coord>) path;
			else
				this.path = new LinkedList<Coord>(path);
		}
	}

	public void setSleeping() {
		this.state = AIState.SLEEPING;
		this.target = null;
		this.path = null;
		this.guarding = null;
		this.frustration = 0;
		this.huntingFrustration = 0;
	}

	/**
	 * This method takes ownership of {@code path}.
	 * 
	 * <p>
	 * This method can be called to change the monster's state to
	 * {@link AIState#WANDERING}.
	 * </p>
	 * 
	 * @param path
	 *            The path to use, or {@code null} if wandering should start in the
	 *            next turn.
	 */
	public void setWandering(Collection<Coord> path) {
		/* If this method is changed, so should setWanderingToAnotherLevel */
		this.target = null;
		this.state = AIState.WANDERING;
		this.guarding = null;
		this.frustration = 0;
		this.huntingFrustration = 0;

		if (path == null)
			this.path = null;
		else {
			if (path instanceof LinkedList)
				/* Take ownership */
				this.path = (LinkedList<Coord>) path;
			else
				this.path = new LinkedList<Coord>(path);
		}
	}

	/**
	 * This method takes ownership of {@code path}.
	 * 
	 * <p>
	 * This method can be called to change the monster's state to
	 * {@link AIState#WANDERING_TO_ANOTHER_LEVEL}.
	 * </p>
	 * 
	 * @param path
	 *            The path to use.
	 * @param followed
	 *            The player being followed to another level
	 */
	public void setWanderingToAnotherLevel(Collection<Coord> path, /* @Nullable */ IAnimate followed) {
		/* If this method is changed, so should setWandering */
		this.target = followed;
		this.state = AIState.WANDERING_TO_ANOTHER_LEVEL;
		this.guarding = null;
		this.frustration = 0;
		this.huntingFrustration = 0;

		if (path == null) {
			assert false;
			this.path = null;
		} else {
			if (path instanceof LinkedList)
				/* Take ownership */
				this.path = (LinkedList<Coord>) path;
			else
				this.path = new LinkedList<Coord>(path);
		}
	}

	public void setZone(/* @Nullable */ Zone zone) {
		this.zone = zone;
	}

	/**
	 * @param hunted_
	 * @param setStateToHunting
	 */
	public void startHunting(/* @Nullable */ IAnimate hunted_, boolean setStateToHunting) {
		setHunting(hunted_, setStateToHunting, false);
	}

	public boolean tooMuchFrustrated(IAnimate this_) {
		switch (state) {
		case WANDERING:
		case WANDERING_TO_ANOTHER_LEVEL:
			return 3 < frustration;
		case GUARDING:
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL:
			return this_.getRace().getIntelligence().getMemory() < huntingFrustration;
		case PRAYING: case SLEEPING:
			return false;
		}
		throw com.hgames.core.Utils.newUnmatchedISE(state);
	}

	@Override
	public String toString() {
		final StringBuilder buf = new StringBuilder(state.toString().toLowerCase());
		switch (state) {
		case GUARDING:
			final Coord guarded = getGuarded();
			buf.append(" " + guarded.x + "," + guarded.y);
			break;
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL:
			final IAnimate h = getHunted();
			if (h != null) {
				final Coord coord = h.toCoord();
				buf.append(" " + coord.x + "," + coord.y);
			}
			break;
		case PRAYING: case SLEEPING:
			break;
		case WANDERING:
		case WANDERING_TO_ANOTHER_LEVEL:
			final Coord end = getPathEnd();
			if (end != null)
				buf.append(" to " + (state == AIState.WANDERING_TO_ANOTHER_LEVEL ? "(another level) " : "") + end.x
						+ "," + end.y);
			break;
		}
		return buf.toString();
	}

	/**
	 * The state of a monster.
	 * 
	 * @author smelC
	 */
	public static enum AIState {
		/**
		 * When in this state, {@link AI#guarding} should not be null. There can be a
		 * path to wander, as well a target.
		 */
		GUARDING,
		/** There should be a target */
		HUNTING,
		/** Following a path to reach a target in a different level */
		HUNTING_TO_ANOTHER_LEVEL, SLEEPING,
		PRAYING,
		WANDERING,
		/**
		 * Following a path to go to a different level (only allies use that for now). A
		 * target is set (the player being followed).
		 */
		WANDERING_TO_ANOTHER_LEVEL;
	}
}
