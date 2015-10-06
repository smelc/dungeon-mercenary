package com.hgames.awt.scheduling;

import java.awt.event.KeyEvent;

import squidpony.squidgrid.Direction;

import com.hgames.awt.HGamesKeyListener;
import com.hgames.awt.KeyEventInterpretation;
import com.hgames.shared.Global;
import com.hgames.shared.IGame;
import com.hgames.shared.IKeysInterpretation;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.PlayerTurnEvent;

/**
 * The event corresponding to a player's turn.
 * 
 * @author Clément Hurlin
 */
public class AWTPlayerTurnEvent extends PlayerTurnEvent {

	protected final HGamesKeyListener hgkl;
	protected final IKeysInterpretation<KeyEvent> interpretation = new KeyEventInterpretation();

	/**
	 * @param hgkl
	 *            The game's key listener.
	 * @param player
	 */
	public AWTPlayerTurnEvent(IGame<?> game, HGamesKeyListener hgkl, IAnimateElement player) {
		super(game, player);
		this.hgkl = hgkl;
	}

	@Override
	public void run() {
		if (player.isDead())
			/* Nothing to do... */
			return;

		setListening(true);
		try {
			while (true) {
				final KeyEvent event = pollEvent();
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
	public PlayerTurnEvent clone() {
		return new AWTPlayerTurnEvent(game, hgkl, player);
	}

	protected void setListening(boolean ON) {
		hgkl.setListening(ON);
	}

	protected void clearEvents() {
		hgkl.clear();
	}

	protected KeyEvent pollEvent() {
		return hgkl.take();
	}

}
