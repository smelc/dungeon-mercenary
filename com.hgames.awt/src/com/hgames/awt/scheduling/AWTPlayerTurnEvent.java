package com.hgames.awt.scheduling;

import java.awt.event.KeyEvent;

import com.hgames.awt.HGamesKeyListener;
import com.hgames.awt.KeyEventInterpretation;
import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.PlayerTurnEvent;

/**
 * The event corresponding to a player's turn.
 * 
 * @author Clément Hurlin
 */
public class AWTPlayerTurnEvent extends PlayerTurnEvent<KeyEvent> {

	protected final HGamesKeyListener hgkl;

	/**
	 * @param hgkl
	 *            The game's key listener.
	 * @param player
	 */
	public AWTPlayerTurnEvent(IGame<?> game, HGamesKeyListener hgkl, IAnimateElement player) {
		super(game, new KeyEventInterpretation(), player);
		this.hgkl = hgkl;
	}

	@Override
	public PlayerTurnEvent<KeyEvent> clone() {
		return new AWTPlayerTurnEvent(game, hgkl, player);
	}

	@Override
	protected void setListening(boolean ON) {
		hgkl.setListening(ON);
	}

	@Override
	protected void clearEvents() {
		hgkl.clear();
	}

	@Override
	protected KeyEvent pollEvent() {
		return hgkl.take();
	}

}
