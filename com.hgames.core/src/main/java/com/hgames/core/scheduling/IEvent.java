package com.hgames.core.scheduling;

import java.io.Serializable;

import com.hgames.core.game.Game;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * An event, scheduled by {@link Scheduler}. Some events may occur in levels
 * that aren't being scheduled. It's okay, they can use
 * {@link Game#isBeingScheduled(com.hgames.core.level.Level)} to find out.
 * 
 * @author smelC
 */
public interface IEvent extends Serializable {

	public EventKind getEventKind();

	/**
	 * Except for player events, this method is guaranteed to be called after
	 * {@link #run()} when being scheduled normally (i.e. not when executed asap
	 * with {@link Scheduler#execute(IEvent)}.
	 * 
	 * @return The event to reschedule after this event, or {@code null} if none.
	 */
	public/* @Nullable */IEvent next();

	/**
	 * @return The delay with which this event should be executed, w.r.t to the
	 *         current time. A smaller number means the event will be scheduled
	 *         earlier on. It is also used to rescheduled {@link IEvent#permanent()
	 *         repeteable} events.
	 * 
	 *         <p>
	 *         MUST be greater than 0.
	 *         </p>
	 */
	public int getDelay();

	/**
	 * Execution of this event.
	 */
	public void run();

	/**
	 * Sets the game after deserializing {@code this}.
	 * 
	 * @param game
	 */
	public void setGame(Game<?, ?> game);

	/**
	 * @author smelC
	 */
	public static enum EventKind {
		/** The kind corresponding to {@link NegateStatueEvent}. */
		NEGATE_STATUE,
		/** The kind corresponding to {@link MonsterTurnEvent}. */
		MONSTER_TURN,
		/** The kind corresponding to {@link PlayerTurnEvent}. */
		PLAYER_TURN, BOMB_OR_BARREL_TICK,
		/** The kind corresponding to {@link PoisonousAreaAvent}. */
		POISONOUS_AREA,
		/** The kind corresponding to {@link PotionSpillEvent} */
		POTION_SPILL,
		PRIESTS_INVOCATION,
		RAISE_ENGRAVED_MONSTER, NOP
	}

	/**
	 * A skeletal implementation of {@link IEvent}.
	 * 
	 * @author smelC
	 * 
	 * @param <T>
	 *            The parameter of {@link Game}, i.e. the type of colors.
	 */
	public static abstract class Skeleton<I extends ILevelIdentifier, T> implements IEvent {

		protected transient Game<I, T> game;

		private static final long serialVersionUID = -6245692932348561151L;

		protected Skeleton(Game<I, T> game) {
			this.game = game;
		}

		@SuppressWarnings("unchecked")
		@Override
		public final void setGame(Game<?, ?> game) {
			this.game = (Game<I, T>) game;
		}

	}

}
