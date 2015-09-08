package com.hgames.shared.scheduling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.concurrent.TimeUnit;

import com.hgames.shared.IRace;

/**
 * The scheduler keeps track of events to perform and repeatedly execute the
 * next event.
 * 
 * @author Clément Hurlin
 */
public class Scheduler {

	protected int time = 0;

	/** A list, ordered by increasing values of {@link Bucket#timestamp}. */
	protected final LinkedList<Bucket> toSchedule;

	protected boolean terminated = false;

	/** In milliseconds. */
	private static final int PLAYER_TURN_TIME = 100;

	/**
	 * An empty instance.
	 */
	public Scheduler() {
		this.toSchedule = new LinkedList<>();
	}

	/**
	 * Launches this scheduler.
	 */
	public void run() {
		while (!terminated && !toSchedule.isEmpty()) {
			final Bucket b = toSchedule.poll();

			for (IEvent e : b.events) {
				final long start = System.nanoTime();
				try {
					e.run();
				} catch (Exception exc) {
					exc.printStackTrace(System.err);
					/* We don't want to let it escape, it'd make the game crash */
				}
				final long end = System.nanoTime();
				final long duration = TimeUnit.MILLISECONDS.convert(end - start, TimeUnit.NANOSECONDS);
				// System.out.println("Duration: " + duration);
				final int okVariation = PLAYER_TURN_TIME / 10;
				if (duration < PLAYER_TURN_TIME - okVariation) {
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
			/* Increase time */
			time = b.timestamp;
			assert oldTime < time;

			for (IEvent e : b.events) {
				if (e.permanent()) {
					final IEvent next = e.clone();
					schedule(next);
				} else {
					final IEvent next = e.next();
					if (next != null)
						schedule(next);
				}
			}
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

	protected void schedule0(IEvent e) {
		final ListIterator<Bucket> it = toSchedule.listIterator();
		final int delay;
		{
			final int d = e.getDelay();
			delay = d <= 0 ? IRace.BASE_DELAY : d;
			if (d == 0)
				System.err
						.println(String
								.format("Delay with which to schedule an event should be strictly positive (received: %d). Ignoring fault, but this is a bug.",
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

	/**
	 * An element in the scheduler's list.
	 * 
	 * @author Clément Hurlin
	 */
	protected static class Bucket {

		protected final int timestamp;

		/** The events to do */
		protected final ArrayList<IEvent> events;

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

		void add(IEvent e) {
			events.add(e);
		}

		@Override
		public String toString() {
			final int sz = events.size();
			return String.format("%d event%s at %d", sz, sz == 1 ? "" : "s", timestamp);
		}

	}
}
