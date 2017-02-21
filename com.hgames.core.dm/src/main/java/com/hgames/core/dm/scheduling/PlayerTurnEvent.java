package com.hgames.core.dm.scheduling;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;

/**
 * The event corresponding to a player's turn.
 * 
 * @author smelC
 */
public abstract class PlayerTurnEvent<T> extends TurnEvent<T> {

	private static final long serialVersionUID = -842583274253642366L;

	/**
	 * @param player
	 */
	protected PlayerTurnEvent(Game<T> game, IAnimate player) {
		super(game, player);
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.PLAYER_TURN;
	}

	/**
	 * @return The player that {@code this} contains.
	 */
	public IAnimate getPlayer() {
		return animate;
	}

	@Override
	public boolean permanent() {
		/*
		 * In case a player could resuscitate another player, this would be
		 * useful
		 */
		return true;
	}

	@Override
	public/* @Nullable */IEvent next() {
		throw new IllegalStateException("I'm a permenant event, next() should not be called");
	}
}
