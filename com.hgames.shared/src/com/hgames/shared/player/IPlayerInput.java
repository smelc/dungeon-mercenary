package com.hgames.shared.player;

import com.hgames.shared.Game;
import com.hgames.shared.IRace;

/**
 * Data to create a player, at the {@link Game} level.
 * 
 * @author Clément Hurlin
 */
public interface IPlayerInput {

	/**
	 * @return The player's race.
	 */
	public IRace getRace();

	/**
	 * @return The player's name.
	 */
	public String getName();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IPlayerInput {

		protected final IRace race;
		protected final String name;

		public Impl(IRace race, String name) {
			this.race = race;
			this.name = name;
		}

		@Override
		public IRace getRace() {
			return race;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String toString() {
			return String.format("%s (%s)", name, race);
		}

	}
}
