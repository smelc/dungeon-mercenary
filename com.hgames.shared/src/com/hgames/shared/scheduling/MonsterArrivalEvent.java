package com.hgames.shared.scheduling;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors
 */
public class MonsterArrivalEvent<T> implements IEvent {

	protected transient Game<T> game;

	protected final int delay;
	protected final IAnimateElement ae;
	protected final boolean down;

	protected boolean next = false;

	private static final long serialVersionUID = -534026536451253369L;

	/**
	 * @param game
	 * @param delay
	 *            The delay to put
	 * @param ae
	 *            The monster.
	 * @param down
	 *            Whether the player is going down (hence the monster too).
	 */
	public MonsterArrivalEvent(Game<T> game, int delay, IAnimateElement ae, boolean down) {
		this.game = game;
		this.delay = delay;
		this.ae = ae;
		this.down = down;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public @Nullable IEvent next() {
		return next ? new MonsterTurnEvent<T>(game, ae) : null;
	}

	@Override
	public int getDelay() {
		return delay;
	}

	@Override
	public boolean livesAcrossLevelChange() {
		return true;
	}

	@Override
	public void run() {
		final Level<?> current = game.getCurrentLevel();
		if (current == null) {
			/* Weird */
			System.err.println("Unexpected in MonsterArrivalEvent#run()");
			return;
		}

		final Global global = game.getGlobal();

		/* 'ae' should not be a player, but let's be safe */
		final boolean added = current.addAnimateElementAtOrFallback(ae, down ? current.start : current.exit,
				ae.isPlayer() ? game.getStableRNG() : global.detailRNG);
		if (added && current.visibleByPlayers(ae.toCoord())) {
			game.writeInInfoPanel(global.messages.comesFromTheStair(ae, down), null);
			/* Recall that this monster must play afterwards (see 'next()') */
			next = true;
		}
	}

	@Override
	public boolean isPlayPlayerTurn() {
		return false;
	}

	@Override
	public boolean isMonsterTurn() {
		return false;
	}

	@Override
	public IEvent duplicate() {
		/* Should not be called */
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void setGame(Game<?> game) {
		this.game = (Game<T>) game;
	}

}
