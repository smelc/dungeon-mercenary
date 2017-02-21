package com.hgames.gdx.dm;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.scheduling.PlayerTurnEvent;

/**
 * @author smelC
 */
public class GDXPlayerTurnEvent extends PlayerTurnEvent<Color> {

	private static final long serialVersionUID = 6780604861202749961L;

	public GDXPlayerTurnEvent(Game<Color> game, IAnimate player) {
		super(game, player);
	}

	@Override
	public void run() {
		throw new IllegalStateException(getClass().getSimpleName() + ".run() should not be called");
	}

	@Override
	public PlayerTurnEvent<Color> duplicate() {
		return new GDXPlayerTurnEvent(game, animate);
	}

}
