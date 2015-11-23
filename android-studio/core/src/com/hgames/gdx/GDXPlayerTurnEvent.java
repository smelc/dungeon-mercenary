package com.hgames.gdx;

import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.PlayerTurnEvent;

/**
 * @author Clément Hurlin
 */
public class GDXPlayerTurnEvent extends PlayerTurnEvent {

	private static final long serialVersionUID = 6780604861202749961L;

	public GDXPlayerTurnEvent(IGame<?> game, IAnimateElement player) {
		super(game, player);
	}

	@Override
	public void run() {
		throw new IllegalStateException(
				String.format("%s.run() should not be called", getClass().getSimpleName()));
	}

	@Override
	public PlayerTurnEvent duplicate() {
		return new GDXPlayerTurnEvent(game, player);
	}

	@Override
	public final boolean livesAcrossLevelChange() {
		return true;
	}

}
