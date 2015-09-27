package com.hgames.shared.ui.scheduling;

import java.awt.event.KeyEvent;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;

import com.hgames.shared.Global;
import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.ui.HGamesKeyListener;
import com.hgames.shared.ui.KeyEventInterpretation;

/**
 * The event corresponding to a player's turn.
 * 
 * @author Clément Hurlin
 */
public class PlayerTurnEvent implements IEvent {

	protected final IGame<?> game;
	protected final KeyEventInterpretation interpretation;
	protected final HGamesKeyListener hgkl;
	protected final IAnimateElement player;

	/**
	 * @param hgkl
	 *            The game's key listener.
	 * @param player
	 */
	public PlayerTurnEvent(IGame<?> game, HGamesKeyListener hgkl, IAnimateElement player) {
		this.game = game;
		this.interpretation = new KeyEventInterpretation();
		this.hgkl = hgkl;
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

		hgkl.clear();
		hgkl.setListening(true);
		try {
			while (true) {
				final KeyEvent ke = hgkl.take();
				if (interpretation.isOmniscienceToggle(ke)) {
					final Global global = game.getGlobal();
					global.omniscient = !global.omniscient;
					game.updateMaps(true);
					/* Because it doesn't consume a turn: */
					continue;
				} else if (interpretation.isWaiting(ke)) {
					/* This is easy */
					break;
				} else if (interpretation.isOpenInventory(ke)) {
					if (player.getInventory() != null)
						game.openInventory(player);
				}

				final Direction d = interpretation.getDirection(ke);
				if (d != null) {
					final boolean done = game.tryMove(player, d);
					if (done)
						break;
				}
			}
		} finally {
			hgkl.setListening(false);
		}
	}

	@Override
	public final boolean isPlayPlayerTurn() {
		return true;
	}

	@Override
	public IEvent clone() {
		return new PlayerTurnEvent(game, hgkl, player);
	}

}
