package com.hgames.core.player;

import com.hgames.core.attack.attacker.IAttacker;

/**
 * State produced when the game ends.
 * 
 * @author smelC
 */
public interface IWinOrLose {

	public boolean isWin();

	/**
	 * @return The cause of death, if {@link #isWin()} doesn't hold. Otherwise
	 *         null.
	 */
	public IAttacker getKiller();

	/**
	 * @return The score, or anything negative if unavailable.
	 */
	public int getScore();

	/**
	 * @author smelC
	 */
	public static class Win implements IWinOrLose {

		protected final int score;

		public Win(int score) {
			this.score = score;
		}

		@Override
		public final boolean isWin() {
			return true;
		}

		@Override
		public IAttacker getKiller() {
			return null;
		}

		@Override
		public int getScore() {
			return score;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Lost implements IWinOrLose {

		protected final IAttacker killer;
		protected final int score;

		public Lost(IAttacker killer, int score) {
			this.killer = killer;
			this.score = score;
		}

		@Override
		public boolean isWin() {
			return false;
		}

		@Override
		public IAttacker getKiller() {
			return killer;
		}

		@Override
		public int getScore() {
			return score;
		}
	}

}
