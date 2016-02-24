package com.hgames.shared.scheduling;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The event corresponding to a player's turn.
 * 
 * @author smelC
 */
public abstract class PlayerTurnEvent<T> extends IEvent.Skeleton<T> {

	protected final IAnimateElement player;

	private static final long serialVersionUID = -842583274253642366L;

	/**
	 * @param player
	 */
	protected PlayerTurnEvent(Game<T> game, IAnimateElement player) {
		super(game);
		this.player = player;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.PLAYER_TURN;
	}

	/**
	 * @return The player that {@code this} contains.
	 */
	public IAnimateElement getPlayer() {
		return player;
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

	@Override
	public int getDelay() {
		return player.getDelay();
	}

	@Override
	public final boolean isPlayPlayerTurn() {
		return true;
	}

	@Override
	public final boolean isMonsterTurn() {
		return false;
	}
}
