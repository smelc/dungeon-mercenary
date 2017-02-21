package com.hgames.core.dm.game;

import com.hgames.core.dm.IGame;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.scheduling.Scheduler;
import com.hgames.rhogue.game.IPlayerService;

/**
 * @author smelC
 */
public final class PlayerService implements IPlayerService<IAnimate> {

	protected final IGame<?> game;

	public PlayerService(IGame<?> game) {
		this.game = game;
	}

	@Override
	public boolean isPlayerTurn() {
		return game.getScheduler().isPlayerTurnNext();
	}

	@Override
	public IAnimate getPlayerWhoseTurnItIs() {
		final Scheduler scheduler = game.getScheduler();
		return scheduler.isPlayerTurnNext() ? scheduler.getPlayerWhoseTurnIsNext() : null;
	}

}
