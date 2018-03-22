package com.hgames.core.level.specialroom.statues;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.CrackStatueEvent;
import com.hgames.core.scheduling.IEvent;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Handler that triggers the cracking of statues.
 * 
 * @author smelC
 * @see CrackStatueEvent
 * @param <T>
 *            The type of colors.
 */
final class CrackStatueEventHandler<T> implements IEventHandler<T> {

	private final List<Coord> statues;
	private final /* @Nullable */ Set<Coord> dist1;
	private final /* @Nullable */ Set<Coord> dist2;

	private boolean shouldBeRemoved = false;

	private static final int DIST1_PROBA = 33;
	private static final int DIST2_PROBA = 50;

	private static final long serialVersionUID = -1260922830063612377L;

	/**
	 * @param statues
	 *            The statues' coordinates. Captured by this constructor.
	 * @param dist1
	 *            Triggers at distance 1 from {@code statue}.
	 * @param dist2
	 *            Triggers at distance 2 from {@code statue}.
	 */
	CrackStatueEventHandler(List<Coord> statues, List<Coord> dist1, List<Coord> dist2) {
		this.statues = statues;
		assert !(dist1 == null && dist2 == null);
		assert (dist1 != null && !dist1.isEmpty()) || (dist2 != null && !dist2.isEmpty());
		assert (dist1 == null || dist2 == null) || Collections.disjoint(dist1, dist2);
		this.dist1 = dist1 == null ? null : new HashSet<Coord>(dist1);
		this.dist2 = dist2 == null ? null : new HashSet<Coord>(dist2);

		if (Global.DEBUG) {
			Global.infoLog(Tags.GENERATION,
					"Creating a " + this.getClass().getSimpleName() + " instance for statue at " + statues);
			if (dist1 != null)
				Global.infoLog(Tags.GENERATION, "Triggers with " + DIST1_PROBA + "% probability: " + dist1);
			if (dist2 != null)
				Global.infoLog(Tags.GENERATION, "Triggers with " + DIST2_PROBA + "% probability: " + dist2);
		}
	}

	@Override
	public void fiddle(Game<T> game, Level<T> level, Coord src, Fiddled fiddled, Coord dest) {
		/* Nothing to do */
	}

	@Override
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
		/* Nothing to do */
	}

	@Override
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (placementOrMove)
			return;
		if (shouldBeRemoved) {
			assert false;
			return;
		}
		@SuppressWarnings("unchecked")
		final Level<T> level = (Level<T>) ae.getLevel();
		if (level == null)
			return;
		switch (ae.getTeam()) {
		case MONSTERS:
		case NEUTRAL:
			/* Those don't trigger cracking */
			return;
		case PLAYER:
		case PLAYER_ALLIES:
			break;

		}
		final int proba = triggerProbability(cdest);
		if (proba == 0)
			return;
		if (isInvalid(level)) {
			shouldBeRemoved = true;
			return;
		}
		final IRNG stable = game.getStableRNG();
		final int roll = stable.nextInt(101);
		if (Global.DEBUG)
			Global.infoLog(Tags.QUESTS, "Rolled " + roll + " against probability " + proba + "% to crack statue");
		final boolean crackIt = roll <= proba;
		if (!crackIt)
			return;
		final /* @Nullable */ Coord statue = getStatueToCrack(stable, level);
		if (statue == null) {
			shouldBeRemoved = true;
			return;
		}
		assert statues.contains(statue);
		final IEvent event = new CrackStatueEvent<T>(game, level, (Statue) level.getMapCellAt(statue), statue,
				CrackStatueTrigger.CELL_TRIGGER, true);
		game.getScheduler().schedule(event);

		// Statue has been processed, remove it
		statues.remove(statue);
		shouldBeRemoved |= isInvalid(level);
	}

	@Override
	public void pickup(Game<T> game, Level<T> pickupLevel, IAnimate animate, Item pickedUp, Coord where) {
		/* Nothing to do */
	}

	@Override
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
		/* Nothing to do */
	}

	@Override
	public boolean shouldBeRemoved() {
		/*
		 * No need to test isInvalid(Level) here. It's tested when this handler would do
		 * something. This means it'll get removed right before it would do something
		 * erroneous. It's too smart but it works.
		 */
		return shouldBeRemoved;
	}

	/**
	 * @param c
	 * @return 0 if {@code c} isn't a trigger, otherwise the probability that
	 *         walking on {@code c} triggers cracking the statue.
	 */
	private int triggerProbability(Coord c) {
		if (dist1 != null && dist1.contains(c))
			return DIST2_PROBA;
		if (dist2 != null && dist2.contains(c))
			return DIST1_PROBA;
		return 0;
	}

	/**
	 * @param level
	 * @return true if this handler became invalid. Either because there's no
	 *         statues registered anymore or because registered statues became
	 *         invalid (happens if the player teleports them, destroys them, etc.)
	 */
	private boolean isInvalid(Level<?> level) {
		final int nbs = statues.size();
		if (nbs == 0)
			/* No more statues to crack */
			return true;
		for (int i = 0; i < nbs; i++) {
			if (!isInvalid(level, statues.get(i)))
				return false;
		}
		return true;
	}

	private /* @Nullable */ Coord getStatueToCrack(IRNG stable, Level<?> level) {
		stable.shuffleInPlace(statues);
		final int nbs = statues.size();
		for (int i = 0; i < nbs; i++) {
			final Coord statue = statues.get(i);
			if (!isInvalid(level, statue))
				return statue;
		}
		return null;
	}

	private boolean isInvalid(Level<?> level, Coord statue) {
		final IMapCell mc = level.getMapCellAt(statue);
		if (mc == null)
			return true;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return true;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case STATUE:
				return false;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TEXT_NOTE:
			case TORCH:
			case VANILLA:
				return true;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}
}
