package com.hgames.core.scheduling;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The event corresponding to a player's turn. It shouldn't occur if the monster
 * is in an unscheduled level.
 * 
 * @author smelC
 */
public abstract class PlayerTurnEvent<I extends ILevelIdentifier, T> extends TurnEvent<I, T> {

	private static final long serialVersionUID = -842583274253642366L;

	/**
	 * @param player
	 */
	protected PlayerTurnEvent(Game<I, T> game, IAnimate player) {
		super(game, player);
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.PLAYER_TURN;
	}
}
