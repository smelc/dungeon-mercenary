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

	public boolean isUndead();

	public static final int BASE_DELAY = 100;

	public static final double BASE_SIGHT_DISTANCE = 8;

	public static final IRace DOG = new RaceBuilder("dog").setDelay(BASE_DELAY / 2)
			.setIntelligence(Intelligence.DUMB).build();
	public static final IRace DUMB_UNDEAD = new RaceBuilder("dumb undead").setIntelligence(Intelligence.DUMB)
			.setUndead().build();
	public static final IRace DWARF = new RaceBuilder("dwarf").build();
	public static final IRace ELF = new RaceBuilder("elf").setDelay(BASE_DELAY - 10)
			.setSightDistance(BASE_SIGHT_DISTANCE + 2).setIntelligence(Intelligence.SMART).build();
	public static final IRace GOBLIN_OR_ORC = new RaceBuilder("goblin").setIntelligence(Intelligence.SMART).build();
	public static final IRace HUMAN = new RaceBuilder("human").build();
	public static final IRace RAT = new RaceBuilder("rat").setIntelligence(Intelligence.DUMB).build();
	/** The race for most monsters */
	public static final IRace VANILLA_MONSTER = new RaceBuilder("vanilla monster").build();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IRace {

		protected final int delay;
		protected final String name;
		protected final double sightDistance;
		protected final Intelligence intelligence;
		protected final boolean undead;

		private static final long serialVersionUID = 1946018543836478089L;

		Impl(String name, int delay, double sightDistance, Intelligence intelligence, boolean undead) {
			this.delay = delay;
			this.name = name;
			this.sightDistance = sightDistance;
			this.intelligence = intelligence;
			this.undead = undead;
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
		public final boolean isUndead() {
			return undead;
		}

		@Override
		public String toString() {
			return String.format("Race:%s, delay:%d, sightDistance:%d", getName(), getDelay(),
					getSightDistance());
		}

	}

	/**
	 * @author smelC
	 */
	static class RaceBuilder {

		protected final String name;

		protected int delay = BASE_DELAY;
		protected double sightDistance = BASE_SIGHT_DISTANCE;
		protected Intelligence intelligence = Intelligence.NORMAL;

		protected boolean undead = false;

		RaceBuilder(String name) {
			this.name = name;
		}

		RaceBuilder setDelay(int delay) {
			this.delay = delay;
			return this;
		}

		RaceBuilder setSightDistance(double f) {
			this.sightDistance = f;
			return this;
		}

		RaceBuilder setIntelligence(Intelligence i) {
			this.intelligence = i;
			return this;
		}

		RaceBuilder setUndead() {
			this.undead = true;
			return this;
		}

		IRace build() {
			return new IRace.Impl(name, delay, sightDistance, intelligence, undead);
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
