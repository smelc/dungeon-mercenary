package com.hgames.shared.scheduling;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Game;
import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The event corresponding to a player's turn.
 * 
 * @author Clément Hurlin
 */
public abstract class PlayerTurnEvent implements IEvent {

	protected transient IGame<?> game;
	protected final IAnimateElement player;

	private static final long serialVersionUID = -842583274253642366L;

	/**
	 * @param player
	 */
	protected PlayerTurnEvent(IGame<?> game, IAnimateElement player) {
		this.game = game;
		this.player = player;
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
	public @Nullable IEvent next() {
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

	@Override
	public void setGame(Game<?> game) {
		this.game = game;
	}

}
