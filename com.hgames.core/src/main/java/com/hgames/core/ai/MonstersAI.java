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
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @see AlliesAI
 */
public final class MonstersAI<T> extends AIForAll<T> {

	public MonstersAI(MonsterTurnEvent<T> caller) {
		super(caller.getAnimate(), caller.getGame());
	}

	@Override
	protected void run0() {
		final Level<?> level = animate.getLevel();
		final AI mas = animate.getAI();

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
			final AIState state = mas.getState();
			switch (mas.getState()) {
			case GUARDING:
			case HUNTING:
				Global.errLog(Tags.AI, "A neutral monster is " + state + ". Recovering.");
				Wandering.startWander(this, level);
				return;
			case SLEEPING:
			case WANDERING:
				break;
			}
			break;
		}

		if (!Animates.canMove(animate)) {
			/* Should have been handled in MonsterTurnEvent */
			assert false;
			return;
		}

		switch (mas.getState())

		{
		case SLEEPING:
			/* Nothing to do */
			return;
		case GUARDING: {
			final Coord guarded = mas.getGuarded();
			final IGuardable ig = guarded == null ? null : level.grid.map[guarded.x][guarded.y].getGuardable();
			if (ig == null) {
				/* Happens if guarding becomes uninteresting */
				Wandering.startWander(this, level);
			} else {
				IAnimate hunted = mas.getHunted();
				if (hunted == null)
					hunted = Hunting.chooseFreshHuntingTarget(this);
				if (hunted == null) {
					/* Continue guarding */
					final boolean tooMuchFrustrated = Guarding.tryGuarding(this, mas);
					if (tooMuchFrustrated) {
						/* Stop guarding */
						mas.setWandering(null);
					}
				} else {
					if (!Guarding.tryHuntingWhenGuarding(this, hunted))
						/* Looks like I should guard after all */
						Guarding.tryGuarding(this, mas);
					/* else I hunted */
				}
			}
			return;
		}
		case HUNTING: {
			if (animate.getTeam() == Team.NEUTRAL) {
				Global.errLog(Tags.AI, "A neutral monster is hunting. Recovering.");
				Wandering.startWander(this, level);
			} else
				Hunting.tryHunting(this, mas);
			return;
		}
		case WANDERING: {
			final boolean neutral = animate.getTeam() == Team.NEUTRAL;
			final IAnimate hunted = neutral ? null : Hunting.chooseFreshHuntingTarget(this);
			if (hunted == null) {
				/* Let's see if this monster could guard something */
				final Coord g = neutral ? null : Guarding.chooseFreshGuardingTarget(this, level);
				if (g == null) {
					/* Cannot hunt, cannot guard; let's keep wandering */
					final Coord target = mas.getPathEnd();
					if (target == null || animate.isAt(target))
						/*
						 * Monster has no target, or reached its existing target. Choose a new one.
						 */
						Wandering.startWander(this, level);
					else
						Wandering.tryWander(this, level, true);
				} else {
					/* Monster starts guarding g */
					/* Let's reach 'g' first */
					mas.setGuarding(g);
					final List<Coord> path = findPathLarge(level, g, Guarding.GUARDING_DISTANCE, null);
					if (path != null && !path.isEmpty()) {
						mas.setPath(path);
						followPath(level, mas, false);
					}
				}
			} else {
				if (animate == hunted)
					Global.errLog(Tags.GAME, animate + " cannot hunt itself");
				else
					Hunting.startHunting(this, mas, hunted);
			}
			return;
		}
		}
		throw Utils.newUnmatchedISE(mas.getState());
	}

	@Override
	public String toString() {
		return "Turn of " + animate;
	}

}
