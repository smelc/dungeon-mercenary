package com.hgames.core.level;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.StepEffect;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.item.Item;
import com.hgames.core.sound.Sounds;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Dispatcher to a list of handlers.
 * 
 * @author smelC
 */
public final class LevelEventHandler<I extends ILevelIdentifier, T> implements IEventHandler<I, T> {

	private final Level<I, T> backer;

	private final List<IEventHandler<I, T>> delegates;
	private boolean on = true;
	private transient /* @Nullable */ BitSet toRemove;

	private static final long serialVersionUID = -3748832816008207200L;

	LevelEventHandler(Level<I, T> backer) {
		this.backer = backer;
		this.delegates = new ArrayList<IEventHandler<I, T>>();
		delegates.add(new StepEffect<I, T>(backer));
	}

	void add(IEventHandler<I, T> handler) {
		assert !delegates.contains(handler);
		delegates.add(handler);
	}

	@Override
	public void fiddle(Game<I, T> game, Level<I, T> level, Coord src, Fiddled fiddled, Coord dest) {
		if (!on)
			return;
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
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
	public void preMove(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (!on)
			return;
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
			handler.preMove(game, ae, cdest, placementOrMove);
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
	public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
			boolean placementOrMove) {
		if (!on)
			return;
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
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
	public void pickup(Game<I, T> game, Level<I, T> pickupLevel, IAnimate animate,
			Item pickedUp, Coord where) {
		if (!on)
			return;
		assert pickupLevel.equals(backer);
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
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
	public void removeAnimate(Game<I, T> game, IAnimate ae, boolean kill) {
		if (!on)
			return;
		Item drop = kill ? ae.getDrop() : null;
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null) toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
			handler.removeAnimate(game, ae, kill);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null) toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);
		if (drop != null && ae.hasLevel()) {
			final Level<?, ?> level = ae.getLevel();
			final IRNG stable = game.getStableRNG();
			final IRNG detail = game.getDetailRNG();
			level.getAddService().addItemCloseTo(stable, detail, drop, ae.toCoord(), false);
			game.getScreen().playSound(Sounds.completetask_0);
		}
	}

	@Override
	public void revealed(Game<I, T> game, IMapCell mc, int mapx, int mapy) {
		if (!on) return;
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null) toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
			handler.revealed(game, mc, mapx, mapy);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null) toRemove = new BitSet();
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

	@Override
	public void unlocked(Game<I, T> game, IAnimate element, Coord coord, IDoor door) {
		if (!on)
			return;
		final List<IEventHandler<I, T>> handlers = delegates;
		final int nbh = handlers.size();
		if (toRemove != null)
			toRemove.clear();
		for (int i = 0; i < nbh; i++) {
			final IEventHandler<I, T> handler = handlers.get(i);
			handler.unlocked(game, element, coord, door);
			if (handler.shouldBeRemoved()) {
				if (toRemove == null)
					toRemove = new BitSet();
				toRemove.set(i);
			}
		}
		if (toRemove != null && !toRemove.isEmpty())
			Lists.removeByIndexes(handlers, toRemove);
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
