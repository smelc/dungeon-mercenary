package com.hgames.core.scheduling;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.game.InputService;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.IEvent.EventKind;
import com.hgames.lib.GwtIncompatible;
import com.hgames.rhogue.Tags;

/**
 * The scheduler keeps track of events to perform and repeatedly execute the
 * next event.
 * 
 * @author smelC
 */
public class Scheduler implements Iterable<Scheduler.Bucket>, Serializable {

	protected transient HPool pool;
	protected int time = 0;

	/** A list, ordered by increasing values of {@link Bucket#timestamp}. */
	protected final LinkedList<Bucket> toSchedule;

	protected boolean terminated = false;

	/**
	 * Whether the {@link IEvent#run()} method of an event is being executed.
	 */
	protected transient boolean executing = false;

	protected final LinkedList<IEvent> reentrantSchedules = new LinkedList<IEvent>();

	private static final long serialVersionUID = -7887601594370026769L;

	/**
	 * An empty instance.
	 */
	public Scheduler() {
		this.toSchedule = new LinkedList<>();
	}

	public void clear() {
		toSchedule.clear();
		reentrantSchedules.clear();
		assert isEmpty();
	}

	public void setPool(HPool pool) {
		this.pool = pool;
	}

	/**
	 * Play all events before the player's turn.
	 * 
	 * <b>Callers of this method should honor
	 * {@link InputService#considerScheduling()}.</b>
	 */
	public boolean playBeforePlayerTurn(InputService is) {
		assert !is.isIgnoringScheduling() : "I should not be called while scheduling is ignored";

		if (!hasPlayerTurnEvent())
			return false;

		boolean result = false;
		while (!isPlayerTurnNext() && !is.isIgnoringScheduling()) {
			playFirstBatchBeforePlayerTurn(is);
			result |= true;
		}
		return result;
	}

	/**
	 * Play the first batch of events before the player's turn. This method only
	 * plays the first batch, if you want to do more, you should recall it.
	 */
	private void playFirstBatchBeforePlayerTurn(InputService is) {
		if (toSchedule.isEmpty())
			return;

		final Bucket b = toSchedule.getFirst();

		try {
			final int bound = b.events.size();

			if (bound == 0) {
				/* Consume useless data (should not happen but hey) */
				final Bucket rmed = toSchedule.removeFirst();
				assert rmed == b;
				playFirstBatchBeforePlayerTurn(is);
				return;
			}

			int i = 0;

			boolean interrupted = false;

			loop: while (i < bound) {
				final IEvent e = b.events.get(i);
				/* Right-hand side: an event required to stop the scheduling */
				if (e.getEventKind() == EventKind.PLAYER_TURN || is.isIgnoringScheduling()) {
					/* We stop executing */
					interrupted = true;
					break loop;
				} else {
					run(e);
					i++;
				}
			}

			final Bucket rmed = toSchedule.removeFirst();
			assert rmed == b;

			if (0 < i) {
				/*
				 * Increase time to timestamp of bucket, because one member of that bucket was
				 * executed (else nothing was done).
				 */
				time = b.timestamp;
				assert 0 <= time;
			}

			final List<IEvent> toReschedule;

			if (interrupted) {
				int x = i;
				/*
				 * Put in new bucket the player's turn on which we stopped, and events after it
				 * that were in the same bucket.
				 */
				/* The player's turn */
				final Bucket newFirst = getFreshBucket(time, b.events.get(x));
				assert b.events.get(x).getEventKind() == EventKind.PLAYER_TURN || is.isIgnoringScheduling();
				x++;
				/*
				 * Add events after the player's turn, that were in the same bucket, and that
				 * got chainted too.
				 */
				while (x < bound) {
					newFirst.add(b.events.get(x));
					x++;
				}
				toSchedule.addFirst(newFirst);
				/* And then, reschedule events that were executed */
				toReschedule = b.events.subList(0, i);
			} else {
				/* Then reschedule them all */
				toReschedule = b.events;
			}
			/* Schedule events enqueued by the one we just executed */
			scheduleAll(reentrantSchedules);
			reentrantSchedules.clear();
			/* Reschedule events just executed */
			reschedule(toReschedule);
		} finally {
			pool.freeSchedulerBucket(b);
		}
	}

	/**
	 * Enqueues {@code e} for scheduling.
	 * 
	 * @param e
	 */
	public final void schedule(IEvent e) {
		if (executing) {
			reentrantSchedules.add(e);
		} else {
			schedule0(e);
			assert checkInvariant();
		}
	}

	/**
	 * Schedules all members of {@code es}.
	 * 
	 * @param es
	 */
	public final void scheduleAll(/* @Nullable */Iterable<IEvent> es) {
		if (es == null)
			return;

		for (IEvent e : es) {
			if (e != null)
				schedule(e);
		}
	}

	/**
	 * Executes a single event, before the currently enqueued events, no matter the
	 * event's delay.
	 * 
	 * @param e
	 */
	public void execute(IEvent e) {
		run(e);
	}

	public boolean isEmpty() {
		for (Bucket bucket : toSchedule) {
			if (!bucket.isEmpty())
				return false;
		}
		return reentrantSchedules.isEmpty();
	}

	public boolean isPlayerTurnNext() {
		if (toSchedule.isEmpty())
			return false;

		final Bucket first = toSchedule.getFirst();

		if (first.events.isEmpty()) {
			/* Cleanup */
			toSchedule.removeFirst();
			/* Continue */
			return isPlayerTurnNext();
		} else {
			final EventKind ek = first.events.get(0).getEventKind();
			return ek == EventKind.PLAYER_TURN;
		}
	}

	public boolean isBeingScheduled(IAnimate animate) {
		for (Scheduler.Bucket b : toSchedule) {
			if (b.containsTurnOf(animate))
				return true;
		}
		return false;
	}

	/**
	 * This method must be called only when it is the turn of a player.
	 * 
	 * @return The player whose turn it is.
	 */
	public IAnimate getPlayerWhoseTurnIsNext() {
		if (toSchedule.isEmpty())
			throw new IllegalStateException("It isn't the turn of a player");
		final Bucket first = toSchedule.getFirst();
		if (first.events.isEmpty() || first.events.get(0).getEventKind() != EventKind.PLAYER_TURN)
			throw new IllegalStateException("It isn't the turn of a player");
		return ((PlayerTurnEvent<?, ?>) first.events.get(0)).getAnimate();
	}

	/**
	 * Removes the first event, that must be a player turn event, and reschedules
	 * it.
	 */
	public void popAndReschedulePlayerTurn() {
		if (toSchedule.isEmpty()) {
			Global.errLog(Tags.GAME, "It isn't the turn of a player");
			return;
		}

		final Bucket first = toSchedule.getFirst();
		final int sz = first.events.size();
		if (sz == 0 || first.events.get(0).getEventKind() != EventKind.PLAYER_TURN) {
			Global.errLog(Tags.GAME, "It isn't the turn of a player");
			return;
		}

		final IEvent toReschedule;

		if (sz == 1) {
			/* Easy */
			/* Remove the bucket from #toSchedule, because it becomes empty */
			toSchedule.removeFirst();
			/* Hence increase time */
			time = first.timestamp;
			assert 0 <= time;
			toReschedule = first.events.get(0);
		} else {
			/* Remove the player turn event */
			final IEvent rmed = first.events.remove(0);
			assert !first.events.isEmpty();
			/* Update time to this bucket's time */
			time = first.timestamp;
			/* And reschedule it */
			toReschedule = rmed;
		}

		/* Schedule events created by the player */
		scheduleAll(reentrantSchedules);
		reentrantSchedules.clear();
		/* Reschedule */
		schedule(toReschedule);
	}

	@Override
	public Iterator<Bucket> iterator() {
		return toSchedule.listIterator();
	}

	/**
	 * Do not call during an event. This method only strip turn events of monsters.
	 * Other events are fine running in not being scheduled levels.
	 * 
	 * @param level
	 *            The level being unscheduled
	 */
	public void unschedule(Level<?, ?> level) {
		final Iterator<Bucket> it = toSchedule.listIterator();
		while (it.hasNext()) {
			final Bucket bucket = it.next();
			bucket.unschedule(level);
		}
	}

	/**
	 * Removes the {@link MonsterTurnEvent} of {@code animate}, if any.
	 * 
	 * <p>
	 * Contrary to {@link #unschedule(Set)}, this method is safe for being
	 * called during an event.
	 * </p>
	 * 
	 * @param monster
	 */
	public void stripMonster(IAnimate monster) {
		final ListIterator<Bucket> it = toSchedule.listIterator();
		while (it.hasNext())
			it.next().stripMonster(monster);
	}

	/**
	 * Sets the {@link Game} after deserializing.
	 * 
	 * @param game
	 */
	public void reinit(Game<?, ?> game) {
		for (Bucket b : toSchedule)
			b.setGame(game);
	}

	protected void schedule0(IEvent e) {
		final ListIterator<Bucket> it = toSchedule.listIterator();
		final int delay;
		{
			final int d = e.getDelay();
			if (d == 0)
				Global.errLog(Tags.GAME,
						"Delay with which to schedule " + e.getClass().getSimpleName()
								+ " event should be strictly positive (received: " + d + "). Ignoring fault by using "
								+ IRace.BASE_DELAY + " instead, but this is a bug.");
			delay = d == 0 ? /* Ignoring wrong data */ IRace.BASE_DELAY : d;
		}
		final int timestamp = time + delay;
		while (it.hasNext()) {
			final Bucket next = it.next();
			if (next.timestamp == timestamp) {
				/* Mute the bucket */
				next.add(e);
				return;
			} else if (timestamp < next.timestamp) {
				/* Add before */
				it.previous();
				it.add(getFreshBucket(timestamp, e));
				it.next();
				return;
			}
			/* else next.timestamp < timestamp, we continue */
		}
		/* Add last */
		toSchedule.add(getFreshBucket(timestamp, e));
	}

	protected void reschedule(Iterable<? extends IEvent> es) {
		if (es instanceof List && (!(es instanceof LinkedList))) {
			/* Avoid allocating the iterator */
			final List<? extends IEvent> l = (List<? extends IEvent>) es;
			final int bound = l.size();
			for (int i = 0; i < bound; i++)
				reschedule(l.get(i));
		} else {
			for (IEvent e : es)
				reschedule(e);
		}
	}

	protected void reschedule(IEvent e) {
		final IEvent next = e.next();
		if (next != null)
			schedule(next);
	}

	public void terminate() {
		terminated = true;
	}

	/**
	 * To be called in an assertion.
	 * 
	 * @return {@code true} if the invariant holds.
	 * @throws IllegalStateException
	 *             If the assertion is violated
	 */
	protected boolean checkInvariant() {
		int prev = -1;
		final Iterator<Bucket> it = toSchedule.iterator();
		while (it.hasNext()) {
			final Bucket next = it.next();
			assert 0 <= next.timestamp;
			if (prev == -1) {
				prev = next.timestamp;
				if (prev < time)
					throw new IllegalStateException("Scheduler has event in the past");
			} else {
				if (prev == next.timestamp)
					/* Events should be in the same bucket */
					throw new IllegalStateException(
							"Scheduler has event with the same timestamps in different buckets");
				else if (next.timestamp < prev)
					throw new IllegalStateException("The scheduler's events aren't sorted");

				prev = next.timestamp;

				if (prev < time)
					throw new IllegalStateException("Scheduler has event in the past");
			}
		}
		return true;
	}

	private void run(IEvent e) {
		executing |= true;
		try {
			e.run();
		} finally {
			executing &= false;
		}
	}

	private boolean hasPlayerTurnEvent() {
		for (Bucket bucket : toSchedule) {
			if (bucket.hasPlayerTurnEvent())
				return true;
		}
		return false;
	}

	private Scheduler.Bucket getFreshBucket(int timestamp, IEvent e) {
		final Scheduler.Bucket bucket = pool.obtainSchedulerBucket();
		assert bucket.getEvents().isEmpty();
		bucket.timestamp = timestamp;
		bucket.add(e);
		return bucket;
	}

	@GwtIncompatible
	@Override
	public String toString() {
		final StringBuilder builder = new StringBuilder();
		builder.append("timestamp: " + time + ", buckets:");
		final String EOL = System.getProperty("line.separator");
		for (Bucket bucket : toSchedule) {
			builder.append(EOL);
			builder.append(bucket.toString());
		}
		return builder.toString();
	}

	/**
	 * An element in the scheduler's list.
	 * 
	 * @author smelC
	 */
	public static class Bucket implements Serializable {

		public int timestamp;

		/** The events to do */
		protected final ArrayList<IEvent> events;

		private static final long serialVersionUID = -6490054557963874884L;

		/** DO NOT CALL DIRECTLY, obtain from the POOL */
		public Bucket() {
			this.timestamp = -1;
			this.events = new ArrayList<IEvent>();
		}

		public boolean isEmpty() {
			return events == null || events.isEmpty();
		}

		public ArrayList<IEvent> getEvents() {
			return events;
		}

		void add(IEvent e) {
			events.add(e);
		}

		/**
		 * Strip {@code this} of events that concern {@code level} and that shouldn't be
		 * executed on an unscheduled level.
		 * 
		 * @param level
		 *            The level being removed
		 */
		void unschedule(Level<?, ?> level) {
			final Collection<IAnimate> monsters = level.getMonsters();
			final Iterator<IEvent> it = events.iterator();
			while (it.hasNext()) {
				final IEvent e = it.next();
				switch (e.getEventKind()) {
				case MONSTER_TURN:
					// FIXME CH Would it be possible not to do this and simply
					// to unschedule monsters whose Level isn't being scheduled
					// in MonsterTurnEvent ?
					final MonsterTurnEvent<?, ?> mt = (MonsterTurnEvent<?, ?>) e;
					final IAnimate monster = mt.getAnimate();
					if (level.equals(/* @Nullable */ monster.getLevel())) {
						it.remove();
						continue;
					}
					if (monsters.contains(monster)) {
						Global.errLog(Tags.SCHEDULING, "Level " + level.getIdentifier()
								+ " contains the following monster (Level#monsters) but the monster doesn't have the Level in its reference: "
								+ monster + ". Deleting its event.");
						it.remove();
					}
					continue;
				case POISONOUS_AREA:
					final PoisonousAreaEvent<?, ?> pae = (PoisonousAreaEvent<?, ?>) e;
					if (level.equals(pae.getLevel()))
						it.remove();
					continue;
				case BOMB_OR_BARREL_TICK:
				case NEGATE_STATUE:
				case NOP:
				case PLAYER_TURN:
				case POTION_SPILL:
				case RAISE_ENGRAVED_MONSTER:
					/* Nothing to do, unrelated or will work fine on an unscheduled Level */
					continue;
				}
				throw Utils.newUnmatchedISE(e.getEventKind());
			}
		}

		/** Remove {@code monster}'s turn */
		void stripMonster(IAnimate monster) {
			ListIterator<IEvent> it = events.listIterator();
			while (it.hasNext()) {
				final IEvent e = it.next();
				switch (e.getEventKind()) {
				case BOMB_OR_BARREL_TICK:
				case NEGATE_STATUE:
				case NOP:
				case PLAYER_TURN:
				case RAISE_ENGRAVED_MONSTER:
				case POISONOUS_AREA:
				case POTION_SPILL:
					continue;
				case MONSTER_TURN:
					final TurnEvent<?, ?> mte = (TurnEvent<?, ?>) e;
					if (mte.getAnimate() == monster) {
						it.remove();
						it.add(new NopEvent(mte.getDelay()));
						return;
					}
				}
			}
		}

		protected boolean hasPlayerTurnEvent() {
			final int sz = events.size();
			for (int i = 0; i < sz; i++) {
				final IEvent e = events.get(i);
				if (e.getEventKind() == EventKind.PLAYER_TURN)
					return true;
			}
			return false;
		}

		protected boolean containsTurnOf(IAnimate animate) {
			for (IEvent e : events) {
				switch (e.getEventKind()) {
				case PLAYER_TURN:
				case MONSTER_TURN:
					final TurnEvent<?, ?> pte = (TurnEvent<?, ?>) e;
					if (pte.getAnimate().equals(animate))
						return true;
					continue;
				case BOMB_OR_BARREL_TICK:
				case NEGATE_STATUE:
				case NOP:
				case RAISE_ENGRAVED_MONSTER:
				case POISONOUS_AREA:
				case POTION_SPILL:
					continue;
				}
				throw Utils.newUnmatchedISE(e.getEventKind());
			}
			return false;
		}

		protected void setGame(Game<?, ?> game) {
			for (IEvent event : events)
				event.setGame(game);
		}

		@GwtIncompatible
		@Override
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append(events.size() + " event" + (1 == events.size() ? "" : "s"));
			final String EOL = System.getProperty("line.separator");
			for (IEvent event : events) {
				result.append(EOL);
				result.append("  " + timestamp + ": ");
				result.append(event.toString());
			}
			return result.toString();
		}

	}
}