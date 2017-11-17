package com.hgames.core.scheduling;

import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.lib.Exceptions;

import squidpony.squidmath.Coord;

/**
 * Event when a statue melts because it was covered with a negation potion. Can
 * happen in a level that is not being scheduled.
 * 
 * @author smelC
 * @param <T>
 *            The parameter of {@link Game}, i.e. the type of colors.
 */
public final class NegateStatueEvent<T> extends IEvent.NonPermanentEvent<T> {

	/** 4, 3, 2, 1; or 3, 2, 1; or 2, 1. */
	private final int delay;

	private final Level<T> level;
	private final Statue statue;
	private final Coord coord;

	private static final int MIN_DELAY = 1;

	private static final long serialVersionUID = 5341123223076996593L;

	public NegateStatueEvent(Game<T> game, Level<T> level, Statue statue, Coord coord) {
		this(game, level, statue, coord, game.getStableRNG().between(2, 5));

		if (Boolean.TRUE.equals(level.getFovService().visibleByPlayersFOV(coord))) {
			/*
			 * So that message appears right when potion is thrown, not after one run of the
			 * delay.
			 */
			game.getMessageService().write(game.getMessages().theNegationPotionLiquidSplahesTheStatue(statue, true));
		}
	}

	private NegateStatueEvent(Game<T> game, Level<T> level, Statue statue, Coord coord, int delay) {
		super(game);
		assert MIN_DELAY <= delay;
		this.delay = Math.max(MIN_DELAY, delay); // Math.max is a defense
		this.level = level;
		this.statue = statue;
		this.coord = coord;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.NEGATE_STATUE;
	}

	@Override
	public /* @Nullable */ IEvent next() {
		return (!isValid() || doItNow()) ? null : new NegateStatueEvent<T>(game, level, statue, coord, delay - 1);
	}

	@Override
	public int getDelay() {
		return delay * IRace.BASE_DELAY;
	}

	@Override
	public void run() {
		if (!isValid())
			/* Map changed, it's okay */
			return;

		/* We do not need to check if the level is being scheduled */

		if (doItNow()) {
			level.destroy(game.getDetailRNG(), DestroyKind.WALL, coord.x, coord.y, FloorTerrain.GRAVAS);
			Statue.crackStatue(game, level, statue, coord, null);
		} else if (Boolean.TRUE.equals(level.getFovService().visibleByPlayersFOV(coord))) {
			game.getMessageService().write(game.getMessages().theNegationPotionLiquidSplahesTheStatue(statue, false));
		}
	}

	private boolean doItNow() {
		/* Not using 0, Scheduler doens't like a 0 delay */
		return delay == MIN_DELAY;
	}

	private boolean isValid() {
		final IMapCell mc = level.getMapCellAt(coord);
		if (mc == null) {
			/* Levels don't change size */
			assert false;
			return false;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			/* The map changed, it's okay */
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case STATUE:
				final Statue s = (Statue) wall;
				return s == statue;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TORCH:
			case VANILLA:
				/* The map changed, it's okay */
				return false;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}
}
