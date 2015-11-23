package com.hgames.shared.scheduling;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.TimeUnit;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Game;
import com.hgames.shared.IRace;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The scheduler keeps track of events to perform and repeatedly execute the
 * next event.
 * 
 * @author Clément Hurlin
 */
public class Scheduler implements Iterable<Scheduler.Bucket>, Serializable {

	protected int time = 0;

	/** A list, ordered by increasing values of {@link Bucket#timestamp}. */
	protected final LinkedList<Bucket> toSchedule;

	protected boolean terminated = false;

	/** In milliseconds. */
	private static final int PLAYER_TURN_TIME = 100;

	private static final long serialVersionUID = -7887601594370026769L;

	/**
	 * An empty instance.
	 */
	public Scheduler() {
		this.toSchedule = new LinkedList<>();
	}

	/**
	 * This method is appropriate for an event-driven game.
	 * 
	 * <p>
	 * Launches this scheduler, and do not return until all events have been
	 * processed.
	 * </p>
	 */
	public void runUntilDry() {
		while (!terminated && !toSchedule.isEmpty()) {
			final Bucket b = toSchedule.poll();

			for (IEvent e : b.events) {
				final long start = System.nanoTime();
				try {
					e.run();
				} catch (Exception exc) {
					exc.printStackTrace(System.err);
					/*
					 * We don't want to let it escape, it'd make the game crash
					 */
				}
				final long end = System.nanoTime();
				final long duration = TimeUnit.MILLISECONDS.convert(end - start, TimeUnit.NANOSECONDS);
				final int okVariation = PLAYER_TURN_TIME / 10;
				if (e.isPlayPlayerTurn() && duration < PLAYER_TURN_TIME - okVariation) {
					/*
					 * Make it take the expected duration, to smooth experience
					 * when key is pressed for a long time.
					 */
					try {
						Thread.sleep(PLAYER_TURN_TIME - duration);
					} catch (InterruptedException __) {
						/* We really don't care */
					}
				}
			}

			final int oldTime = time;
			/* Increase time to time of event just popped */
			time = b.timestamp;
			assert oldTime < time;

			for (IEvent e : b.events) {
				final IEvent next = e.permanent() ? e.duplicate() : e.next();
				if (next != null)
					schedule(next);
			}
		}
	}

	/**
	 * @return {@code true} if an event was executed.
	 */
	public boolean runNextThenStop() {
		if (toSchedule.isEmpty())
			return false;

		final Bucket b = toSchedule.removeFirst();

		final int bound = b.events.size();

		for (int i = 0; i < bound; i++) {
			final IEvent e = b.events.get(i);
			try {
				e.run();
			} catch (Exception exc) {
				exc.printStackTrace(System.err);
				/* We don't want to let it escape, it'd make the game crash */
			}
		}

		final int oldTime = time;
		/* Increase time to time of event just popped */
		time = b.timestamp;
		assert oldTime < time;

		for (int i = 0; i < bound; i++) {
			final IEvent e = b.events.get(i);
			final IEvent next = e.permanent() ? e.duplicate() : e.next();
			if (next != null)
				schedule(next);
		}

		return true;
	}

	/**
	 * Play the first batch of events before the player's turn. This method only
	 * plays the first batch, if you want to do more, you should recall it.
	 */
	public void playBeforePlayerTurn() {
		if (toSchedule.isEmpty())
			return;

		final Bucket b = toSchedule.getFirst();

		final int bound = b.events.size();

		if (bound == 0) {
			/* Consume useless data (should not happen but hey) */
			toSchedule.removeFirst();
			playBeforePlayerTurn();
			return;
		}

		int i = 0;

		boolean interrupted = false;

		while (i < bound) {
			final IEvent e = b.events.get(i);
			if (e.isPlayPlayerTurn()) {
				interrupted = true;
				/* We stop executing */
				break;
			} else
				e.run();
			i++;
		}

		final Bucket rmed = toSchedule.removeFirst();
		assert rmed == b;

		if (0 < i) {
			/*
			 * Increase time to timestamp of bucket, because one member of that
			 * bucket was executed (else nothing was done).
			 */
			time = b.timestamp;
		}

		if (interrupted) {
			int x = i;
			/*
			 * Put in new bucket the player's turn on which we stopped, and
			 * events after it that were in the same bucket.
			 */
			/* The player's turn */
			final Bucket newFirst = new Bucket(time, b.events.get(x));
			assert b.events.get(x).isPlayPlayerTurn();
			x++;
			/*
			 * Add events after the player's turn, that were in the same bucket,
			 * and that got chainted too.
			 */
			while (x < bound) {
				newFirst.add(b.events.get(x));
				x++;
			}
			toSchedule.addFirst(newFirst);
			/* And then, reschedule events that were executed */
			reschedule(b.events.subList(0, i));
		} else {
			/* Then reschedule them all */
			reschedule(b.events);
		}
	}

	/**
	 * Enqueues {@code e} for scheduling.
	 * 
	 * @param e
	 */
	public final void schedule(IEvent e) {
		schedule0(e);
		assert checkInvariant();
	}

	/**
	 * Schedules all members of {@code es}.
	 * 
	 * @param es
	 */
	public final void scheduleAll(@Nullable Iterable<IEvent> es) {
		if (es == null)
			return;

		for (IEvent e : es) {
			if (e != null)
				schedule(e);
		}
	}

	public boolean isPlayerTurnNext() {
		if (toSchedule.isEmpty())
			return false;

		final Bucket first = toSchedule.getFirst();

		if (first.events.isEmpty()) {
			toSchedule.removeFirst();
			return isPlayerTurnNext();
		}

		return first.events.get(0).isPlayPlayerTurn();
	}

	/**
	 * This method must be called only when it is the turn of a player.
	 * 
	 * @return The player whose turn it is.
	 */
	public IAnimateElement getPlayerWhoseTurnIsNext() {
		if (toSchedule.isEmpty())
			throw new IllegalStateException("It isn't the turn of a player");
		final Bucket first = toSchedule.getFirst();
		if (first.events.isEmpty() || !first.events.get(0).isPlayPlayerTurn())
			throw new IllegalStateException("It isn't the turn of a player");
		return ((PlayerTurnEvent) first.events.get(0)).getPlayer();
	}

	/**
	 * Removes the first event, that must be a player turn event, and
	 * reschedules it.
	 */
	public void popAndReschedulePlayerTurn() {
		if (toSchedule.isEmpty()) {
			System.err.println("It isn't the turn of a player");
			return;
		}

		final Bucket first = toSchedule.getFirst();
		final int sz = first.events.size();
		if (sz == 0 || !first.events.get(0).isPlayPlayerTurn()) {
			System.err.println("It isn't the turn of a player");
			return;
		}

		if (sz == 1) {
			/* Easy */
			/* Remove the bucket from #toSchedule, because it becomes empty */
			toSchedule.removeFirst();
			/* Hence increase time */
			time = first.timestamp;
			reschedule(first.events.get(0));
		} else {
			/* Remove the player turn event */
			final IEvent rmed = first.events.remove(0);
			assert !first.events.isEmpty();
			/* And reschedule it */
			reschedule(rmed);
		}
	}

	@Override
	public Iterator<Bucket> iterator() {
		return toSchedule.listIterator();
	}

	/**
	 * Removes all events that does not go through a level change.
	 */
	public void changeLevel() {
		final ListIterator<Bucket> it = toSchedule.listIterator();
		while (it.hasNext()) {
			final Bucket next = it.next();
			final Bucket novel = next.changeLevel();
			it.remove();
			if (novel != null)
				it.add(novel);
		}
	}

	/**
	 * Sets the {@link Game} after deserializing.
	 * 
	 * @param game
	 */
	public void reinit(Game<?> game) {
		for (Bucket b : toSchedule)
			b.setGame(game);
	}

	protected void schedule0(IEvent e) {
		final ListIterator<Bucket> it = toSchedule.listIterator();
		final int delay;
		{
			final int d = e.getDelay();
			delay = d <= 0 ? IRace.BASE_DELAY : d;
			if (d == 0)
				System.err.println(String.format(
						"Delay with which to schedule an event should be strictly positive (received: %d). Ignoring fault, but this is a bug.",
						delay));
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
				it.add(new Bucket(timestamp, e));
				it.next();
				return;
			}
			/* else next.timestamp < timestamp, we continue */
		}
		/* Add last */
		toSchedule.add(new Bucket(timestamp, e));
	}

	protected void reschedule(Iterable<? extends IEvent> es) {
		if (es instanceof ArrayList) {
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
		final IEvent next = e.permanent() ? e.duplicate() : e.next();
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

	@Override
	public String toString() {
		return String.format("time:%d, events:%s", time, toSchedule);
	}

	/**
	 * An element in the scheduler's list.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Bucket implements Serializable {

		public final int timestamp;

		/** The events to do */
		public final ArrayList<IEvent> events;

		private static final long serialVersionUID = -6490054557963874884L;

		Bucket(int timestamp, IEvent event) {
			this.timestamp = timestamp;
			/*
			 * We do not specify a size of one, because this constructor is used
			 * to schedule monsters, that mostly end up in the same bucket, i.e.
			 * in this list (via #add(IEvent)).
			 */
			this.events = new ArrayList<>();
			this.events.add(event);
		}

		/**
		 * @param events
		 *            A reference forgotten by the caller.
		 */
		private Bucket(int timestamp, ArrayList<IEvent> events) {
			this.timestamp = timestamp;
			this.events = events;
		}

		void add(IEvent e) {
			events.add(e);
		}

		@Nullable
		Bucket changeLevel() {
			final ArrayList<IEvent> copy = new ArrayList<IEvent>();
			for (IEvent e : events) {
				if (e.livesAcrossLevelChange())
					copy.add(e);
			}

			return copy.isEmpty() ? null : new Bucket(timestamp, copy);
		}

		protected void setGame(Game<?> game) {
			for (IEvent event : events)
				event.setGame(game);
		}

		@Override
		public String toString() {
			final int sz = events.size();
			return String.format("%d event%s at %d", sz, sz == 1 ? "" : "s", timestamp);
		}

	}
}