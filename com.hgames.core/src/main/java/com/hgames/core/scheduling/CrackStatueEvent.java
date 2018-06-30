package com.hgames.core.scheduling;

import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.level.specialroom.statues.CrackStatueTrigger;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * Event when a statue melts because it was covered with a negation potion. Can
 * happen in a level that is not being scheduled.
 * 
 * @author smelC
 * @param <T>
 *            The parameter of {@link Game}, i.e. the type of colors.
 */
public final class CrackStatueEvent<I extends ILevelIdentifier, T> extends IEvent.Skeleton<I, T> {

	/** 4, 3, 2, 1; or 3, 2, 1; or 2, 1. */
	private final int delay;

	private final Level<I, T> level;
	private final Statue statue;
	private final CrackStatueTrigger trigger;
	private final Coord coord;

	/** The number of crack messages written so far */
	private int crackMessagesSoFar;

	private static final int MIN_DELAY = 1;

	private static final long serialVersionUID = 5341123223076996593L;

	public CrackStatueEvent(Game<I, T> game, Level<I, T> level, Statue statue, Coord coord, CrackStatueTrigger trigger,
			boolean msgRightAway) {
		this(game, level, statue, coord, game.getStableRNG().between(2, 5), trigger, 0);

		if (msgRightAway && level.getFovService().visibleByPlayersFOV(coord))
			writeMessage();
	}

	private CrackStatueEvent(Game<I, T> game, Level<I, T> level, Statue statue, Coord coord, int delay,
			CrackStatueTrigger trigger, int crackMessagesSoFar) {
		super(game);
		assert MIN_DELAY <= delay;
		this.delay = Math.max(MIN_DELAY, delay); // Math.max is a defense
		this.level = level;
		this.statue = statue;
		this.coord = coord;
		this.trigger = trigger;
		this.crackMessagesSoFar = crackMessagesSoFar;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.NEGATE_STATUE;
	}

	@Override
	public /* @Nullable */ IEvent next() {
		return (!isValid() || doItNow()) ? null
				: new CrackStatueEvent<I, T>(game, level, statue, coord, delay - 1, trigger, crackMessagesSoFar);
	}

	@Override
	public int getDelay() {
		return IRace.BASE_DELAY;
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
		} else if (level.getFovService().visibleByPlayersFOV(coord)) {
			writeMessage();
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
			case TEXT_NOTE:
			case TORCH:
			case VANILLA:
				/* The map changed, it's okay */
				return false;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void writeMessage() {
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		final boolean initial = crackMessagesSoFar == 0;
		final Coord where = statue.toCoord();
		switch (trigger) {
		case CELL_TRIGGER:
			/* Nothing done */
			ms.write(msgs.cracksAppearOnTheStatue(where, statue, initial));
			break;
		case NEGATION:
			ms.write(msgs.thePotionLiquidSplahesTheWhat(where, Potion.NEGATION, statue, initial));
			break;
		}
		crackMessagesSoFar++;
	}
}
