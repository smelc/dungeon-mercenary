package com.hgames.shared;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The race of an {@link IAnimateElement}.
 * 
 * @author Clément Hurlin
 */
public interface IRace {

	/**
	 * @return This race's name. Starts with a lower case, but may have upper
	 *         case characters afterwards.
	 */
	public String getName();

	/**
	 * @return The delay with which to schedule a creature of this race. A small
	 *         delay means a faster player.
	 */
	public int getDelay();

	/**
	 * @return The sight distance of members of this race.
	 */
	public double getSightDistance();

	public static final int BASE_DELAY = 100;

	public static final double BASE_SIGHT_DISTANCE = 8;

	public static final IRace DWARF = new IRace.Impl("dwarf", BASE_DELAY, BASE_SIGHT_DISTANCE);
	public static final IRace ELF = new IRace.Impl("elf", BASE_DELAY - 10, BASE_SIGHT_DISTANCE + 2);
	public static final IRace HUMAN = new IRace.Impl("human", BASE_DELAY, BASE_SIGHT_DISTANCE);
	/** The race for most monsters */
	public static final IRace VANILLA_MONSTER = new IRace.Impl("vanilla monster", BASE_DELAY,
			BASE_SIGHT_DISTANCE);

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IRace {

		protected final int delay;

		protected final String name;

		protected final double sightDistance;

		public Impl(String name, int delay, double sightDistance) {
			this.delay = delay;
			this.name = name;
			this.sightDistance = sightDistance;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public int getDelay() {
			return delay;
		}

		@Override
		public double getSightDistance() {
			return sightDistance;
		}

		@Override
		public String toString() {
			return String.format("Race:%s, delay:%d, sightDistance:%d", getName(), getDelay(),
					getSightDistance());
		}

	}
}
