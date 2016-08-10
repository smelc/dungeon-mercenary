package com.hgames.shared.player;

import com.hgames.shared.attack.IAttacker;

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
	 * @author smelC
	 */
	public static class Win implements IWinOrLose {

		@Override
		public final boolean isWin() {
			return true;
		}

		@Override
		public IAttacker getKiller() {
			return null;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Lost implements IWinOrLose {

		protected final IAttacker killer;

		public Lost(IAttacker killer) {
			this.killer = killer;
		}

		@Override
		public boolean isWin() {
			return false;
		}

		@Override
		public IAttacker getKiller() {
			return killer;
		}

	}

}
