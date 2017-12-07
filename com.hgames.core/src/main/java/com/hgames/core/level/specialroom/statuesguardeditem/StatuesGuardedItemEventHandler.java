package com.hgames.core.level.specialroom.statuesguardeditem;

import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.level.specialroom.statues.CrackStatueTrigger;
import com.hgames.core.scheduling.CrackStatueEvent;
import com.hgames.core.scheduling.IEvent;
import com.hgames.core.scheduling.Scheduler;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @see StatuesGuardedItemCreator
 * @param <T>
 *            The type of colors.
 */
final class StatuesGuardedItemEventHandler<T> implements IEventHandler<T> {

	private final List<Statue> statues;
	private final Item reward;

	private boolean shouldBeRemoved = false;

	private static final long serialVersionUID = 6426446322306637169L;

	StatuesGuardedItemEventHandler(List<Statue> statues, Item reward) {
		this.statues = statues;
		this.reward = reward;
	}

	@Override
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
		/* Nothing done */
	}

	@Override
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		/* Nothing done */
	}

	@Override
	public void pickup(Game<T> game, Level<T> pickupLevel, IAnimate trigger, Item pickedUp, Coord where) {
		switch (trigger.getTeam()) {
		case MONSTERS:
			assert false;
			return;
		case PLAYER:
			break;
		case NEUTRAL:
		case PLAYER_ALLIES:
			assert false;
			break;
		}
		if (!pickedUp.equals(reward))
			return;
		if (shouldBeRemoved)
			/* Done already */
			return;
		shouldBeRemoved = true;
		final int nbs = statues.size();
		final Scheduler scheduler = game.getScheduler();
		for (int i = 0; i < nbs; i++) {
			final Statue statue = statues.get(i);
			if (statue == null) {
				assert false;
				continue;
			}
			final IAnimate animate = statue.getAnimate();
			if (animate == null)
				continue;
			if (statue.getAnimate().getLevel() != pickupLevel) {
				/* Weird */
				assert false;
				continue;
			}
			final IEvent event = new CrackStatueEvent<>(game, pickupLevel, statue, statue.toCoord(),
					CrackStatueTrigger.CELL_TRIGGER);
			scheduler.schedule(event);
		}
	}

	@Override
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
		/* Nothing done */
	}

	@Override
	public boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

}
