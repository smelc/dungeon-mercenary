package com.hgames.shared.scheduling;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;

import com.hgames.shared.Global;
import com.hgames.shared.IGame;
import com.hgames.shared.IKeysInterpretation;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The event corresponding to a player's turn.
 * 
 * @author Clément Hurlin
 */
public abstract class PlayerTurnEvent<T> implements IEvent {

	protected final IGame<?> game;
	protected final IKeysInterpretation<T> interpretation;
	protected final IAnimateElement player;

	/**
	 * @param player
	 */
	protected PlayerTurnEvent(IGame<?> game, IKeysInterpretation<T> iki, IAnimateElement player) {
		this.game = game;
		this.interpretation = iki;
		this.player = player;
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
	public void run() {
		if (player.isDead())
			/* Nothing to do... */
			return;

		setListening(true);
		try {
			while (true) {
				final T event = pollEvent();
				if (interpretation.isOmniscienceToggle(event)) {
					final Global global = game.getGlobal();
					global.omniscient = !global.omniscient;
					game.updateMaps(true);
					/* Because it doesn't consume a turn: */
					continue;
				} else if (interpretation.isWaiting(event)) {
					/* This is easy */
					break;
				} else if (interpretation.isOpenInventory(event)) {
					if (player.getInventory() != null)
						game.openInventory(player);
				}

				final Direction d = interpretation.getDirection(event);
				if (d != null) {
					final boolean done = game.tryMove(player, d);
					if (done)
						break;
				}
			}
		} finally {
			setListening(false);
		}
	}

	@Override
	public final boolean isPlayPlayerTurn() {
		return true;
	}

	protected abstract void setListening(boolean ON);

	protected abstract void clearEvents();

	protected abstract T pollEvent();

	@Override
	public abstract PlayerTurnEvent<T> clone();

}
