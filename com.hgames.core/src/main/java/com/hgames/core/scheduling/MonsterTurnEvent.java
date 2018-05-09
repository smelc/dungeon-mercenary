package com.hgames.core.scheduling;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.ai.AIForAll;
import com.hgames.core.ai.AlliesAI;
import com.hgames.core.ai.MonstersAI;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.monster.MoverKind;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * The event that makes a monster take its turn. It shouldn't occur if the
 * monster is in an unscheduled level.
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 */
public final class MonsterTurnEvent<I extends ILevelIdentifier, T> extends TurnEvent<I, T> {

	private boolean unschedule = false;

	public static boolean debug = false;

	private static final long serialVersionUID = -6172926692433671861L;

	public MonsterTurnEvent(Game<I, T> game, IAnimate monster) {
		super(game, monster);
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.MONSTER_TURN;
	}

	@Override
	public/* @Nullable */IEvent next() {
		final boolean dead = animate.isDead();
		if (unschedule || dead) {
			if (Global.DEBUG && unschedule)
				Global.infoLog(Tags.GAME, "Unscheduling " + this);
			return null;
		}

		return new MonsterTurnEvent<I, T>(game, animate);
	}

	@Override
	public void run() {
		final long start = debug ? System.currentTimeMillis() : 0;

		/*
		 * Can happen if monster was put on a chasm by something else (for example by
		 * being pushed by a weapon of force)
		 */
		if (handlePossibleFall())
			return;

		// System.out.println(animate + " is playing");

		run0();

		handlePossibleFall();

		final long end = debug ? System.currentTimeMillis() : 0;
		final long duration = end - start;
		if (10 < duration)
			System.out.println(animate.toString() + " played in " + duration + "ms");
	}

	private void run0() {
		// if (Global.DEBUG)
		// Global.log(Tags.GAME, "Turn of " + monster);

		if (animate.isDead())
			/* Monster was killed since its last turn */
			return;

		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) animate.getLevel();
		if (level == null)
			return;

		if (!game.isBeingScheduled(level)) {
			Global.errLog(Tags.SCHEDULING, "Witnessing a " + getClass().getSimpleName()
					+ " being run whose Level isn't being scheduled. This is a bug, but I'll circumvent it.");
			assert false;
			unschedule = true;
			return;
		}

		/*
		 * We tick the monster's turn before its turn, like players (see
		 * Game#prePlayerTurn)
		 */
		final boolean change = Animates.tickTurn(game, animate);
		assert change || animate.hasLevel();
		if (change) {
			game.requestRendering();
			if (animate.isDead()) {
				if (animate.hasLevel()) {
					/* Make Level invariants hold asap */
					level.remove(game, animate, true, null, false);
				} else {
					/* else level got removed by tickTurn, removal was done already */
					/* Required to make the monster disappear */
					return;
				}
				game.putMapsForPlayersOnScreen();
				// FIXME This is brittle if a death cause is added in tickTurn, that is NOT
				// poisoning
				if (level.getFovService().visibleByPlayersFOV(animate.toCoord()))
					game.getMessageService().write(game.getGlobal().messages.theFooDiesOfPoisoning(animate));
				return;
			}
		}

		if (!Animates.canMove(animate))
			/* Easy */
			return;

		AIForAll<I, T> ai = null;

		switch (animate.getTeam()) {
		case PLAYER:
			Global.errLog(Tags.AI, "A player shouldn't use the monsters AI!");
			assert false;
			return;
		case MONSTERS:
		case NEUTRAL:
			ai = new MonstersAI<I, T>(this);
			break;
		case PLAYER_ALLIES:
			ai = new AlliesAI<I, T>(this);
			break;
		}

		if (ai == null)
			throw Utils.newUnmatchedISE(animate.getTeam());

		ai.run();

		unschedule = ai.getUnschedule();
	}

	public Game<I, T> getGame() {
		return game;
	}

	/**
	 * If monster isn't flying and is on a chasm, make him fall
	 * 
	 * @return Whether the monster fell
	 */
	private boolean handlePossibleFall() {
		final Level<?, ?> level = animate.getLevel();
		if (level != null) {
			final Coord finalPosition = animate.toCoord();
			final IMapCell mc = level.grid.map[finalPosition.x][finalPosition.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				final MoverKind movek = animate.getMonsterKind().toMoverKind();
				switch (movek) {
				case FLYER:
					return false;
				case WALKER:
				case WATERBORN:
					/* Make him fall */
					game.getMoveService().makeMonsterFallToNextLevel(animate, false);
					return true;
				}
				throw Exceptions.newUnmatchedISE(movek);
			case FLOOR:
				return false;
			case WALL:
				assert false;
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		} else
			return false;
	}

	@Override
	public String toString() {
		return "Turn of " + animate;
	}
}
