package com.hgames.gdx;

import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.PlayerTurnEvent;

/**
 * @author Clément Hurlin
 */
public class GDXPlayerTurnEvent extends PlayerTurnEvent {

	public GDXPlayerTurnEvent(IGame<?> game, IAnimateElement player) {
		super(game, player);
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
	}

	@Override
	public PlayerTurnEvent clone() {
		return new GDXPlayerTurnEvent(game, player);
	}

}
