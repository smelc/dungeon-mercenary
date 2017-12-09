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

import squidpony.squidmath.Coord;

/**
 * Dispatcher to a list of handlers.
 * 
 * @author smelC
 */
final class LevelEventHandler<T> implements IEventHandler<T> {

	private final Level<T> backer;

	private final List<IEventHandler<T>> delegates;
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
	public void fiddle(Game<T> game, Level<T> level, Coord src, Fiddled fiddled, Coord dest) {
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
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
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
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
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
	public void pickup(Game<T> game, Level<T> pickupLevel, IAnimate animate, Item pickedUp, Coord where) {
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
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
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

}
