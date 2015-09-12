package com.hgames.shared.scheduling;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimateElement;

/**
 * The event that makes a monster take its turn.
 * 
 * @author Clément Hurlin
 */
public class MonsterTurnEvent implements IEvent {

	protected final Game game;
	protected final IAnimateElement monster;

	public MonsterTurnEvent(Game game, IAnimateElement monster) {
		this.game = game;
		this.monster = monster;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public @Nullable IEvent next() {
		return monster.isDead() ? null : clone();
	}

	@Override
	public int getDelay() {
		return monster.getDelay();
	}

	@Override
	public void run() {
		/* FIXME CH IMPLEMENT ME */
	}

	@Override
	public final boolean isPlayPlayerTurn() {
		return false;
	}

	@Override
	public MonsterTurnEvent clone() {
		return new MonsterTurnEvent(game, monster);
	}

}
