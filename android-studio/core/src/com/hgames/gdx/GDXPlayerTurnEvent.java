package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.PlayerTurnEvent;

/**
 * @author smelC
 */
public class GDXPlayerTurnEvent extends PlayerTurnEvent<Color> {

	private static final long serialVersionUID = 6780604861202749961L;

	public GDXPlayerTurnEvent(Game<Color> game, IAnimateElement player) {
		super(game, player);
	}

	@Override
	public void run() {
		throw new IllegalStateException(getClass().getSimpleName() + ".run() should not be called");
	}

	@Override
	public PlayerTurnEvent<Color> duplicate() {
		return new GDXPlayerTurnEvent(game, player);
	}

	@Override
	public final boolean livesAcrossLevelChange() {
		return true;
	}

}
