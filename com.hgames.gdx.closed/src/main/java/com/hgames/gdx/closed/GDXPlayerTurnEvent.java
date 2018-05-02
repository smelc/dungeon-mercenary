package com.hgames.gdx.closed;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.scheduling.PlayerTurnEvent;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class GDXPlayerTurnEvent<I extends ILevelIdentifier> extends PlayerTurnEvent<I, Color> {

	private static final long serialVersionUID = 6780604861202749961L;

	public GDXPlayerTurnEvent(Game<I, Color> game, IAnimate player) {
		super(game, player);
	}

	@Override
	public void run() {
		throw new IllegalStateException(getClass().getSimpleName() + ".run() should not be called");
	}

	@Override
	public PlayerTurnEvent<I, Color> next() {
		return new GDXPlayerTurnEvent<I>(game, animate);
	}

}
