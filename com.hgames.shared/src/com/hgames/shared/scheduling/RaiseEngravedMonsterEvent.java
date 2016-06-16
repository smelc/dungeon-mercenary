package com.hgames.shared.scheduling;

import java.util.List;

import com.hgames.shared.Game;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IRace;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.gridelement.StepEffect;
import com.hgames.shared.level.Level;
import com.hgames.shared.scheduling.IEvent.Skeleton;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 * @param <T>
 */
public class RaiseEngravedMonsterEvent<T> extends Skeleton<T> {

	protected final Coord engravedLocation;
	protected final Level<?> level;
	protected final boolean doItNow;

	protected final int delay;

	private static final long serialVersionUID = 3911511741534401820L;

	public RaiseEngravedMonsterEvent(Game<T> game, Level<?> level, Coord engravedLocation) {
		this(game, level, engravedLocation, false, IRace.BASE_DELAY * 2);
	}

	private RaiseEngravedMonsterEvent(Game<T> game, Level<?> level, Coord engravedLocation, boolean doItNow,
			int delay) {
		super(game);
		this.level = level;
		this.engravedLocation = engravedLocation;
		this.doItNow = doItNow;
		this.delay = delay;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.RAISE_ENGRAVED_MONSTER;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public IEvent next() {
		if (doItNow)
			/* We're done */
			return null;
		else
			/* Will raise next */
			return new RaiseEngravedMonsterEvent<T>(game, level, engravedLocation, true, IRace.BASE_DELAY);
	}

	@Override
	public int getDelay() {
		return delay;
	}

	@Override
	public void run() {
		if (!doItNow) {
			/* If player is close, write a message */
			final List<IAnimateElement> players = game.getPlayers(true);
			final int nbp = players.size();
			for (Direction d : Direction.values()) {
				final Coord c = engravedLocation.translate(d);
				for (int i = 0; i < nbp; i++) {
					final IAnimateElement player = players.get(i);
					if (player.getLevel() != level)
						continue;
					if (player.toCoord().equals(c)) {
						game.writeInInfoPanel(
								game.getGlobal().messages.youFeelThatSomethingIsMovingUnderground(), null);
						return;
					}
				}
			}
			return;
		}

		if (!game.isBeingScheduled(level))
			return;

		final IStackedGridElements sge = level.grid.map[engravedLocation.x][engravedLocation.y];
		switch (sge.getKind()) {
		case STACKABLE:
			final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
			final IAnimateElement below = stack.getBelowFloor();
			if (below == null || below.isDead())
				/* Cannot do */
				return;
			Coord done = null;
			/* Try center first */
			if (level.addAnimateElementAt(below, engravedLocation, null, false))
				done = engravedLocation;
			for (Direction dir : Direction.values()) {
				final Coord d = engravedLocation.translate(dir);
				if (level.addAnimateElementAt(below, d, null, false)) {
					done = d;
					break;
				}
			}
			if (done == null)
				/* Could not place the monster */
				return;
			/* Remove element from underground */
			level.grid.set(engravedLocation.x, engravedLocation.y,
					stack.remove(false, false, false, false, true));
			/* Schedule the monster */
			game.getScheduler().schedule(new MonsterTurnEvent<T>(game, below));
			/* Let's tell the player the raise of the monster, if he saws it */
			final List<IAnimateElement> players = game.getPlayers(true);
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimateElement player = players.get(i);
				if (player.getLevel() != level)
					continue;
				if (Boolean.TRUE.equals(level.visibleByPlayersFOV(done))) {
					final HColorCenter<T> hcc = game.getColorCenter();
					final T color = hcc.getColor(below);
					if (color != null)
						/* Record animation */
						game.addAnimation(new IAnimation.Tint(level, 1, done, hcc.toIColor(color)));
					game.writeInInfoPanel(game.getGlobal().messages.aFooArisesFromTheGround(below), null);
					break;
				}
			}
			/* Launch events for nearby engraved monsters (if any) */
			final RNG detail = game.getGlobal().detailRNG;
			for (Direction dir : Direction.values()) {
				if (dir == Direction.NONE)
					continue;
				final Coord d = engravedLocation.translate(dir);
				if (StepEffect.wakeUpMonsterEngravedInCemetery(game, level, d, true) && detail.nextBoolean())
					/* Can do it and probability got a hit, let's do it */
					StepEffect.wakeUpMonsterEngravedInCemetery(game, level, d, false);
			}
			return;
		case WALL:
			/*
			 * Sorry can't do, this wall must have been created since this
			 * event's start
			 */
			return;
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
		return null;
	}

}
