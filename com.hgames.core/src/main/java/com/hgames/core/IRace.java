package com.hgames.core;

import java.io.Serializable;
import java.util.EnumSet;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.monster.MKind;
import com.hgames.rhogue.Tags;

/**
 * The race of an {@link IAnimate}.
 * 
 * @author smelC
 */
public interface IRace extends Serializable {

	/**
	 * @return This race's name. Starts with a lower case, but may have upper case
	 *         characters afterwards.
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
	 * @return The dash distance of members of this race.
	 */
	public int getDashDistance();

	/** @return The accuracy to hit. */
	@Deprecated
	public int getAccuracy();

	/**
	 * @return The smartness of members of this race.
	 */
	public Intelligence getIntelligence();

	public/* @Nullable */RunicKind getWeakness();

	/**
	 * Shouldn't you be calling {@link IAnimate#isImmuneTo(RunicKind, boolean)}
	 * instead ? To consider dynamic immunities ?
	 */
	public boolean isImmuneTo(RunicKind kind);

	public boolean isUndead();

	public static final int BASE_ACCURACY = 100;

	public static final int BASE_DELAY = 100;

	public static final double BASE_SIGHT_DISTANCE = 8;

	public static final int BASE_DASH_DISTANCE = 2;

	public static final IRace BAT = new RaceBuilder("bat").setDelay(BASE_DELAY / 2).setIntelligence(Intelligence.DUMB)
			.build();
	public static final IRace DOG = new RaceBuilder("dog").setDelay(BASE_DELAY / 2).setIntelligence(Intelligence.DUMB)
			.build();
	public static final IRace DRAGON = new RaceBuilder("dragon").setIntelligence(Intelligence.SMART)
			.setDelay((BASE_DELAY / 3) * 2).setAccuracy(250).setWeakness(RunicKind.DRAGON_SLAYING).build();
	public static final IRace DUMB_UNDEAD = new RaceBuilder("dumb undead").setIntelligence(Intelligence.DUMB)
			.setUndead().build();
	public static final IRace GIANT_UNDEAD = new RaceBuilder("giant undead").setIntelligence(Intelligence.DUMB)
			.setUndead().setDelay((BASE_DELAY * 2) + 1).build();
	public static final IRace SMART_UNDEAD = new RaceBuilder("smart undead").setIntelligence(Intelligence.SMART)
			.setUndead().build();
	public static final IRace DWARF = new RaceBuilder("dwarf").setDashDistance(BASE_DASH_DISTANCE - 1).build();
	public static final IRace ELF = new RaceBuilder("elf").setDelay(BASE_DELAY - 10)
			.setSightDistance(BASE_SIGHT_DISTANCE + 2).setDashDistance(BASE_DASH_DISTANCE + 1)
			.setIntelligence(Intelligence.SMART).build();
	/**
	 * Immune to {@link RunicKind#POISON} and {@link RunicKind#QUIETUS} by
	 * {@link MKind#isAnimatedPurelyByMagic()}.
	 */
	public static final IRace GARGOYLE = new RaceBuilder("gargoyle").setIntelligence(Intelligence.DUMB)
			.setDelay(BASE_DELAY / 2).build();
	public static final IRace GOBLIN = new RaceBuilder("goblin").setWeakness(RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING)
			.setAccuracy(70).build();
	public static final IRace ORC = new RaceBuilder("orc").setWeakness(RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING).build();
	public static final IRace KOBOLD = new RaceBuilder("kobold").setAccuracy(BASE_ACCURACY - 20).build();
	public static final IRace GOLEM = new RaceBuilder("golem").setDelay(BASE_DELAY * 2)
			.setSightDistance(BASE_SIGHT_DISTANCE - 2).setAccuracy((BASE_ACCURACY * 2) + (BASE_ACCURACY / 4)).build();
	public static final IRace HORSE = new RaceBuilder("horse").setDelay((BASE_DELAY * 2) / 3)
			.setSightDistance(BASE_SIGHT_DISTANCE / 2).setAccuracy(BASE_ACCURACY / 2).build();
	public static final IRace HUMAN = new RaceBuilder("human").build();
	public static final IRace HUMAN_KNIGHT = new RaceBuilder("human").setAccuracy(125).build();
	public static final IRace OGRE = new RaceBuilder("ogre").setAccuracy(125).setDelay(BASE_DELAY).build();
	public static final IRace PLAYER = new RaceBuilder("player").build();
	public static final IRace RAT = new RaceBuilder("rat").setIntelligence(Intelligence.DUMB).setAccuracy(80).build();
	public static final IRace SPIDER = new RaceBuilder("spider").setAccuracy(90).build();
	public static final IRace TROLL = new RaceBuilder("troll").setIntelligence(Intelligence.DUMB)
			.setWeakness(RunicKind.ORC_N_GOBS_N_TROLLS_SLAYING).setAccuracy(125).build();
	public static final IRace UNICORN = new RaceBuilder("unicorn", HORSE).setIntelligence(Intelligence.SMART)
			.setSightDistance(BASE_SIGHT_DISTANCE).build();
	public static final IRace WOLF = new RaceBuilder("wolf").setDelay((BASE_DELAY * 3) / 2).build();
	public static final IRace WORM = new RaceBuilder("worm").setDelay((BASE_DELAY * 3) / 4).build();

	// Please don't rely on this one too much
	public static final IRace VANILLA_MONSTER = new RaceBuilder("vanilla monster").build();

	/**
	 * @author smelC
	 */
	public static final class Impl implements IRace {

		protected final int delay;
		protected final String name;
		protected final double sightDistance;
		protected final int dashDistance;
		protected final Intelligence intelligence;
		protected final/* @Nullable */RunicKind weakness;
		protected final/* @Nullable */EnumSet<RunicKind> immunities;
		protected final boolean undead;
		protected final int accuracy;

		private static final long serialVersionUID = 1946018543836478089L;

		Impl(String name, int delay, double sightDistance, int dashDistance, Intelligence intelligence,
				/* @Nullable */ RunicKind weakness, /* @Nullable */EnumSet<RunicKind> immunities, boolean undead,
				int accuracy) {
			this.delay = delay;
			this.name = name;
			this.sightDistance = sightDistance;
			this.dashDistance = dashDistance;
			this.intelligence = intelligence;
			this.weakness = weakness;
			this.immunities = immunities;
			this.undead = undead;
			this.accuracy = accuracy;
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
		public int getDashDistance() {
			return dashDistance;
		}

		@Override
		public Intelligence getIntelligence() {
			return intelligence;
		}

		@Override
		public int getAccuracy() {
			return accuracy;
		}

		@Override
		public final/* @Nullable */RunicKind getWeakness() {
			return weakness;
		}

		@Override
		public boolean isImmuneTo(RunicKind kind) {
			return immunities != null && immunities.contains(kind);
		}

		@Override
		public final boolean isUndead() {
			return undead;
		}

		@Override
		public String toString() {
			return "Race:" + getName() + ", delay:" + getDelay() + ", sightDistance" + getSightDistance();
		}

	}

	/**
	 * @author smelC
	 */
	static class RaceBuilder {

		protected final String name;

		/* If a field is added, don't forget to update the copy constructor */
		protected int delay = BASE_DELAY;
		protected double sightDistance = BASE_SIGHT_DISTANCE;
		protected int dashDistance = BASE_DASH_DISTANCE;
		protected/* @Nullable */RunicKind weakness = null;
		protected Intelligence intelligence = Intelligence.NORMAL;
		protected/* @Nullable */EnumSet<RunicKind> immunities = null;
		protected boolean undead = false;
		protected int accuracy = BASE_ACCURACY;

		RaceBuilder(String name) {
			this.name = name;
		}

		RaceBuilder(String name, IRace base) {
			this.name = name;
			this.delay = base.getDelay();
			if (delay <= 0)
				Global.errLog(Tags.GAME, "Invalid delay for race \"" + name + "\": " + delay);
			this.sightDistance = base.getSightDistance();
			this.dashDistance = base.getDashDistance();
			this.weakness = base.getWeakness();
			this.intelligence = base.getIntelligence();
			for (RunicKind rk : RunicKind.values()) {
				if (base.isImmuneTo(rk)) {
					if (immunities == null)
						immunities = EnumSet.noneOf(RunicKind.class);
					immunities.add(rk);
				}
			}
			this.undead = base.isUndead();
			this.accuracy = base.getAccuracy();
		}

		RaceBuilder setDelay(int delay) {
			this.delay = delay;
			return this;
		}

		RaceBuilder setSightDistance(double f) {
			this.sightDistance = f;
			return this;
		}

		RaceBuilder setDashDistance(int f) {
			this.dashDistance = f;
			return this;
		}

		RaceBuilder setIntelligence(Intelligence i) {
			this.intelligence = i;
			return this;
		}

		RaceBuilder setWeakness(/* @Nullable */RunicKind rk) {
			this.weakness = rk;
			return this;
		}

		RaceBuilder setUndead() {
			this.undead = true;
			addImmunity(RunicKind.POISON);
			addImmunity(RunicKind.VAMPIRISM);
			setWeakness(RunicKind.UNDEAD_SLAYING);
			return this;
		}

		RaceBuilder setAccuracy(int accuracy) {
			this.accuracy = accuracy;
			return this;
		}

		RaceBuilder addImmunity(RunicKind kind) {
			if (immunities == null)
				immunities = EnumSet.noneOf(RunicKind.class);
			immunities.add(kind);
			return this;
		}

		IRace build() {
			return new IRace.Impl(name, delay, sightDistance, dashDistance, intelligence, weakness, immunities, undead,
					accuracy);
		}

	}

	/**
	 * Whether a monster is smart or not.
	 * 
	 * @author smelC
	 */
	public static enum Intelligence {
		/** Dumb monsters cannot guard stuff */
		DUMB, NORMAL, SMART;

		/**
		 * @return The number of turns that a monster of this intelligence can keep
		 *         hunting a target that it does not see.
		 */
		public int getMemory() {
			switch (this) {
			case DUMB:
				return 4;
			case NORMAL:
				return 6;
			case SMART:
				return 8;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @param other
		 * @return {@code true} if strictly greater than {@code other}.
		 */
		public boolean gt(Intelligence other) {
			switch (this) {
			case DUMB:
				return false;
			case NORMAL:
				return other == DUMB;
			case SMART:
				return other != SMART;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @param other
		 * @return {@code true} if {@code this} is the same or strictly greater than
		 *         {@code other}.
		 */
		public boolean ge(Intelligence other) {
			return this == other || this.gt(other);
		}
	}
}
