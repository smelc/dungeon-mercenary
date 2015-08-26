package com.hgames.shared.opensource.player;

import com.hgames.shared.opensource.Game;

/**
 * Data to create a player, at the {@link Game} level.
 * 
 * @author Clément Hurlin
 */
public interface IPlayerInput {

	/**
	 * @return The player's name.
	 */
	public String getName();

	/**
	 * @return The player's sight distance.
	 */
	public double getSightDistance();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IPlayerInput {

		protected final String name;
		protected final double sightDistance;

		public Impl(String name, double sightDistance) {
			this.name = name;
			this.sightDistance = sightDistance;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public double getSightDistance() {
			return sightDistance;
		}

		@Override
		public String toString() {
			return "[name=" + name + ", sightDistance=" + sightDistance + "]";
		}

	}
}
