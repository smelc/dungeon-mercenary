package com.hgames.shared.scheduling;

import java.io.Serializable;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Game;

/**
 * An event, scheduled by {@link Scheduler}.
 * 
 * @author Clément Hurlin
 */
public interface IEvent extends Runnable, Serializable {

	/**
	 * @return {@code true} if this event must be rescheduled after being
	 *         executed.
	 */
	public boolean permanent();

	/**
	 * Except for player events, this method is guaranteed to be called after
	 * {@link #run()}.
	 * 
	 * @return The event to run after this event, or {@code null} if none. Only
	 *         checked if {@link #permanent()} doesn't hold (if it does,
	 *         {@link #duplicate()} is called instead}).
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

	public boolean livesAcrossLevelChange();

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

	public boolean isMonsterTurn();

	/**
	 * @return A clone of this event, ready to be scheduled. Used to schedule
	 *         the successor of a {@link #permanent()} event.
	 */
	public @Nullable IEvent duplicate();

	/**
	 * Sets the game after deserializing {@code this}.
	 * 
	 * @param game
	 */
	public void setGame(Game<?> game);

}
