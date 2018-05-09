package com.hgames.core.scheduling;

import java.util.List;

import com.hgames.core.IRace;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.StepEffect;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Event to raise a buried monster. Can happen in levels that aren't being
 * scheduled.
 * 
 * @author smelC
 * @param <T>
 */
public class RaiseEngravedMonsterEvent<I extends ILevelIdentifier, T> extends IEvent.Skeleton<I, T> {

	protected final Coord engravedLocation;
	protected final Level<I, T> level;
	protected final boolean doItNow;

	protected final int delay;

	private static final long serialVersionUID = 3911511741534401820L;

	public RaiseEngravedMonsterEvent(Game<I, T> game, Level<I, T> level, Coord engravedLocation) {
		this(game, level, engravedLocation, false, IRace.BASE_DELAY * 2);
	}

	private RaiseEngravedMonsterEvent(Game<I, T> game, Level<I, T> level, Coord engravedLocation, boolean doItNow,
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
	public IEvent next() {
		if (doItNow)
			/* We're done */
			return null;
		else
			/* Will raise next */
			return new RaiseEngravedMonsterEvent<I, T>(game, level, engravedLocation, true, IRace.BASE_DELAY);
	}

	@Override
	public int getDelay() {
		return delay;
	}

	@Override
	public void run() {
		if (!doItNow) {
			/* If player is close, write a message */
			final List<IAnimate> players = game.getPlayerService().getPlayers(true);
			final int nbp = players.size();
			for (Direction d : Direction.values()) {
				final Coord c = engravedLocation.translate(d);
				for (int i = 0; i < nbp; i++) {
					final IAnimate player = players.get(i);
					if (player.getLevel() != level)
						continue;
					if (c.equals(player.toCoord())) {
						game.getMessageService()
								.write(game.getGlobal().messages.youFeelThatSomethingIsMovingUnderground());
						return;
					}
				}
			}
			return;
		}

		if (!game.isBeingScheduled(level))
			return;

		final IMapCell sge = level.grid.map[engravedLocation.x][engravedLocation.y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) sge;
			final IAnimate below = floor.getBuried();
			if (below == null || below.isDead())
				/* Cannot do */
				return;
			if (level.getAddService().addAnimateElementAt(game, true, below, engravedLocation, Direction.OUTWARDS,
					false) == null)
				/* Cannot do */
				return;
			final Coord done = below.toCoord();
			/*
			 * 'done' may not be 'engravedLocation', if 'addAnimateElementAt' used a
			 * fallback
			 */
			assert below.toCoord().equals(done);
			/* Remove element from underground */
			floor.remove(false, false, true);
			/* Schedule the monster */
			game.getScheduler().schedule(new MonsterTurnEvent<I, T>(game, below));
			/* Let's tell the player the raise of the monster, if he saws it */
			final List<IAnimate> players = game.getPlayerService().getPlayers(true);
			final int nbp = players.size();
			final ILevelFovService fov = level.getFovService();
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				if (player.getLevel() != level)
					continue;
				if (fov.visibleByPlayersFOV(done)) {
					final HColorCenter<T> hcc = game.getColorCenter();
					final T color = hcc.getFGColor(below);
					if (color != null)
						/* Record animation */
						game.getAnimationsPerformer()
								.enqueueAnimation(new IAnimation.Tint(level, done, hcc.toIColor(color), Boolean.FALSE));
					game.getMessageService().write(game.getGlobal().messages.aFooArisesFromTheGround(below));
					break;
				}
			}
			/* Launch events for nearby engraved monsters (if any) */
			final IRNG detail = game.getGlobal().detailRNG;
			for (Direction dir : Direction.values()) {
				if (dir == Direction.NONE)
					continue;
				final Coord d = engravedLocation.translate(dir);
				if (StepEffect.wakeUpMonsterEngravedInCemetery(game, level, d, true) && detail.nextBoolean())
					/* Can do it and probability got a hit, let's do it */
					StepEffect.wakeUpMonsterEngravedInCemetery(game, level, d, false);
			}
			return;
		case CHASM:
		case WALL:
			/*
			 * Sorry can't do, this cell must have been created since this event's start.
			 */
			return;
		}
	}

}
