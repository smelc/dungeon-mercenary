package com.hgames.core.level;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.StepEffect;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.item.Item;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * Dispatcher to a list of handlers.
 * 
 * @author smelC
 */
public final class LevelEventHandler<T> implements IEventHandler<T> {

	private final Level<T> backer;

	private final List<IEventHandler<T>> delegates;
	private boolean on = true;
	private transient /* @Nullable */ BitSet toRemove;

	private static final long serialVersionUID = -3748832816008207200L;

	LevelEventHandler(Level<T> backer) {
		this.backer = backer;
		this.delegates = new ArrayList<IEventHandler<T>>();
		delegates.add(new StepEffect<T>(backer));
	}

	void add(IEventHandler<T> handler) {
		assert !delegates.contains(handler);
		delegates.add(handler);
	}

	@Override
	public <I extends ILevelIdentifier>void fiddle(Game<I, T> game, Level<T> level, Coord src, Fiddled fiddled, Coord dest) {
		if (!on)
			return;
		final List<IEventHandler<T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<T> handler = handlers.get(i);
			handler.fiddle(game, level, src, fiddled, dest);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null)
					toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);
	}

	@Override
	public <I extends ILevelIdentifier> void preMove(IGame<I, T> game, IAnimate ae, Coord cdest) {
		if (!on)
			return;
		final List<IEventHandler<T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<T> handler = handlers.get(i);
			handler.preMove(game, ae, cdest);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null)
					toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);
	}

	@Override
	public <I extends ILevelIdentifier> void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
			boolean placementOrMove) {
		if (!on)
			return;
		final List<IEventHandler<T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<T> handler = handlers.get(i);
			handler.postPlacement(game, ae, cdest, placementOrMove);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null)
					toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);

	}

	@Override
	public <I extends ILevelIdentifier> void pickup(Game<I, T> game, Level<T> pickupLevel, IAnimate animate,
			Item pickedUp, Coord where) {
		if (!on)
			return;
		assert pickupLevel.equals(backer);
		final List<IEventHandler<T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<T> handler = handlers.get(i);
			handler.pickup(game, pickupLevel, animate, pickedUp, where);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null)
					toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);

	}

	@Override
	public <I extends ILevelIdentifier> void removeAnimate(Game<I, T> game, IAnimate ae, boolean kill) {
		if (!on)
			return;
		final List<IEventHandler<T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<T> handler = handlers.get(i);
			handler.removeAnimate(game, ae, kill);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null)
					toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);
	}

	@Override
	public boolean shouldBeRemoved() {
		assert false;
		return false;
	}

	/**
	 * Makes methods implementing {@link IEventHandler} do nothing until
	 * {@link #turnON()} is called.
	 */
	public void turnOFF() {
		this.on = false;
	}

	/**
	 * Makes methods implementing {@link IEventHandler} do something.
	 */
	public void turnON() {
		this.on = true;
	}
}
