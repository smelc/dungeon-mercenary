package com.hgames.shared.scheduling;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.SquidLibCandidate;

/**
 * An event, scheduled by {@link Scheduler}.
 * 
 * @author Clément Hurlin
 */
@SquidLibCandidate
public interface IEvent extends Runnable {

	/**
	 * @return {@code true} if this event must be rescheduled after being
	 *         executed.
	 */
	public boolean permanent();

	/**
	 * @return The event to run after this event, or {@code null} if none. Only
	 *         checked if {@link #permanent()} doesn't hold.
	 */
	public @Nullable IEvent next();

	/**
	 * @return The delay with which this event should be executed, w.r.t to the
	 *         current time. A smaller number means the event will be scheduled
	 *         earlier on. It is also used to rescheduled
	 *         {@link IEvent#permanent() repeteable} events.
	 * 
	 *         <p>
	 *         MUST be greater than 0.
	 *         </p>
	 */
	public int getDelay();

	/**
	 * Execution of this event.
	 */
	@Override
	public void run();

	/**
	 * @return Whether this event is the turn of a player. If yes, the scheduler
	 *         will try to smooth its execution time.
	 */
	public boolean isPlayPlayerTurn();

	/**
	 * @return A clone of this event, ready to be scheduled. Used to schedule
	 *         the successor of a {@link #permanent()} event.
	 */
	public IEvent clone();

}
