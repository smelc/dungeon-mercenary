package com.hgames.shared;

import java.io.Serializable;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The race of an {@link IAnimateElement}.
 * 
 * @author Clément Hurlin
 */
public interface IRace extends Serializable {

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

	/**
	 * @return The accuracy to hit.
	 */
	public int getAccuracy();

	/**
	 * @return The smartness of members of this race.
	 */
	public Intelligence getIntelligence();

	public static final int BASE_DELAY = 100;

	public static final double BASE_SIGHT_DISTANCE = 8;

	public static final IRace DOG = new IRace.Impl("dog", BASE_DELAY / 2, BASE_SIGHT_DISTANCE,
			Intelligence.DUMB);
	public static final IRace DWARF = new IRace.Impl("dwarf", BASE_DELAY, BASE_SIGHT_DISTANCE,
			Intelligence.NORMAL);
	public static final IRace ELF = new IRace.Impl("elf", BASE_DELAY - 10, BASE_SIGHT_DISTANCE + 2,
			Intelligence.SMART);
	public static final IRace GOBLIN = new IRace.Impl("goblin", BASE_DELAY, BASE_SIGHT_DISTANCE,
			Intelligence.SMART);
	public static final IRace HUMAN = new IRace.Impl("human", BASE_DELAY, BASE_SIGHT_DISTANCE,
			Intelligence.NORMAL);
	public static final IRace RAT = new IRace.Impl("goblin", BASE_DELAY, BASE_SIGHT_DISTANCE,
			Intelligence.DUMB);
	/** The race for most monsters */
	public static final IRace VANILLA_MONSTER = new IRace.Impl("vanilla monster", BASE_DELAY,
			BASE_SIGHT_DISTANCE, Intelligence.NORMAL);

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IRace {

		protected final int delay;
		protected final String name;
		protected final double sightDistance;
		protected final Intelligence intelligence;

		private static final long serialVersionUID = 1946018543836478089L;

		public Impl(String name, int delay, double sightDistance, Intelligence intelligence) {
			this.delay = delay;
			this.name = name;
			this.sightDistance = sightDistance;
			this.intelligence = intelligence;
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
		public Intelligence getIntelligence() {
			return intelligence;
		}

		@Override
		public int getAccuracy() {
			return 100;
		}

		@Override
		public String toString() {
			return String.format("Race:%s, delay:%d, sightDistance:%d", getName(), getDelay(),
					getSightDistance());
		}

	}

	/**
	 * Whether a monster is smart or not.
	 * 
	 * @author Clément Hurlin
	 */
	public static enum Intelligence {
		/** Dumb monsters cannot guard stuff */
		DUMB, NORMAL, SMART;

		/**
		 * @return The number of turns that a monster of this intelligence can
		 *         keep hunting a target that it does not see.
		 */
		public int getMemory() {
			switch (this) {
			case DUMB:
				return 3;
			case NORMAL:
				return 6;
			case SMART:
				return 12;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
