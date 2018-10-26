package com.hgames.core.ai;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @see AlliesAI
 */
public final class MonstersAI<I extends ILevelIdentifier, T> extends AIForAll<I, T> {

	public MonstersAI(MonsterTurnEvent<I, T> caller) {
		super(caller.getAnimate(), caller.getGame());
	}

	@Override
	protected void run0() {
		final AI ai = animate.getAI();

		switch (animate.getTeam()) {
		case PLAYER:
			assert false;
			break;
		case PLAYER_ALLIES:
			Global.errLog(Tags.AI, animate.getTeam() + " should not execute via class " + getClass().getSimpleName());
			return;
		case MONSTERS:
			break;
		case NEUTRAL:
			final AIState state = ai.getState();
			switch (ai.getState()) {
			case GUARDING:
			case HUNTING:
			case HUNTING_TO_ANOTHER_LEVEL:
				Global.errLog(Tags.AI, "A neutral monster is " + state + ". Recovering.");
				Wandering.startWander(this);
				return;
			case PRAYING:
			case SLEEPING:
			case WANDERING:
			case WANDERING_TO_ANOTHER_LEVEL:
				break;
			}
			break;
		}

		if (!Animates.canMove(animate)) {
			/* Should have been handled in MonsterTurnEvent */
			assert false;
			return;
		}

		final Level<?, ?> level = animate.getLevel();

		switch (ai.getState()) {
		case PRAYING:
			if (game.getDetailRNG().nextBoolean()) {
				final Coord coord = animate.toCoord();
				if (level != null && level.getFovService().visibleByPlayersFOV(coord))
					game.getMessageService().write(coord, game.getMessages().bundle_get("Praying"), null);
			}
			//$FALL-THROUGH$
		case SLEEPING:
			/* Nothing to do */
			return;
		case GUARDING: {
			final Coord guarded = ai.getGuarded();
			final IGuardable ig = guarded == null ? null : level.getMapCellAt(guarded).getGuardable();
			if (ig == null) {
				/* Happens if guarding becomes uninteresting */
				Wandering.startWander(this);
			} else {
				IAnimate hunted = ai.getHunted();
				if (hunted == null)
					hunted = Hunting.chooseFreshHuntingTarget(this);
				if (hunted == null) {
					/* Continue guarding */
					final boolean tooMuchFrustrated = Guarding.tryGuarding(this, ai);
					if (tooMuchFrustrated) {
						/* Stop guarding */
						ai.setWandering(null);
					}
				} else {
					if (!Guarding.tryHuntingWhenGuarding(this, hunted))
						/* Looks like I should guard after all */
						Guarding.tryGuarding(this, ai);
					/* else I hunted */
				}
			}
			return;
		}
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL: {
			if (animate.getTeam() == Team.NEUTRAL) {
				Global.errLog(Tags.AI, "A neutral monster is hunting. Recovering.");
				Wandering.startWander(this);
				return;
			} else {
				final HuntResult hr = hunt(false);
				switch (hr) {
				case FRUSTRATED:
					if (ai.tooMuchFrustrated(animate)) {
						/* I'll wander next turn */
						ai.setWandering(null);
					}
					return;
				case HUNTED:
				case WANDERED:
					return;
				}
				throw Exceptions.newUnmatchedISE(hr);
			}
		}
		case WANDERING_TO_ANOTHER_LEVEL:
			Global.errLog(Tags.AI, "Monster (" + animate + ") shouldn't be " + ai.getState() + ". Correcting it.");
			ai.ensureStateIs(AIState.WANDERING);
			//$FALL-THROUGH$
		case WANDERING: {
			final boolean neutral = animate.getTeam() == Team.NEUTRAL;
			final IAnimate hunted = neutral ? null : Hunting.chooseFreshHuntingTarget(this);
			if (hunted == null) {
				/* Let's see if this monster could guard something */
				final Coord g = neutral ? null : Guarding.chooseFreshGuardingTarget(this, level);
				if (g == null) {
					/* Cannot hunt, cannot guard; let's keep wandering */
					final Coord target = ai.getPathEnd();
					if (target == null || animate.isAt(target))
						/*
						 * Monster has no target, or reached its existing target. Choose a new one.
						 */
						Wandering.startWander(this);
					else
						Wandering.tryWander(this, true);
				} else {
					/* Monster starts guarding g */
					/* Let's reach 'g' first */
					ai.setGuarding(g);
					final List<Coord> path = findPathLarge(level, g, Guarding.GUARDING_DISTANCE, null);
					if (path != null) {
						ai.setPath(path);
						followPath(level, ai, false);
					}
				}
			} else {
				if (animate == hunted) {
					Global.errLog(Tags.GAME, animate + " cannot hunt itself");
					assert false;
				} else
					Hunting.startHunting(this, hunted);
			}
			return;
		}
		}
		throw Utils.newUnmatchedISE(ai.getState());
	}

	@Override
	public String toString() {
		return "Turn of " + animate;
	}

}
