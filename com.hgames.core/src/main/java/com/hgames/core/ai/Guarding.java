package com.hgames.core.ai;

import java.util.Collection;
import java.util.List;

import com.hgames.core.IRace.Intelligence;
import com.hgames.core.grid.Grid;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MKind;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

public class Guarding {

	public final static int GUARDING_DISTANCE = 4;

	/** @return Whether frustration reached its limit */
	static <I extends ILevelIdentifier, T> boolean tryGuarding(AIForAll<I, T> mte, AI mas) {
		final boolean increaseFrustration = tryGuarding0(mte, mas);
		if (increaseFrustration) {
			mas.incFrustation(false);
			return mte.tooMuchFrustrated();
		} else {
			mas.resetFrustration(false);
			return false;
		}
	}

	static /* @Nullable */Coord chooseFreshGuardingTarget(AIForAll<?, ?> mte, Level<?, ?> level) {
		final IAnimate monster = mte.getAnimate();
		if (monster.getRace().getIntelligence() == Intelligence.DUMB)
			/* Dumb monsters never guard anything */
			return null;

		final Grid<?> grid = level.grid;
		final IMapCell[][] map = grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final MKind mKind = monster.getMonsterKind();

		final Coord cm = monster.toCoord();
		/* Let's look around */
		for (int xdiff = -GUARDING_DISTANCE; xdiff <= GUARDING_DISTANCE; xdiff++) {
			for (int ydiff = -GUARDING_DISTANCE; ydiff <= GUARDING_DISTANCE; ydiff++) {
				final int x = cm.x + xdiff;
				final int y = cm.y + ydiff;
				if (x < 0 || width <= x || y < 0 || height <= y)
					/* off grid */
					continue;
				final IGuardable guardable = map[x][y].getGuardable();
				if (guardable == null || !mKind.isInterestedInGuarding(guardable))
					continue;
				final Coord xy = Coord.get(x, y);
				if (level.hasGuardian(xy))
					/* Some other monster is guarding it */
					continue;
				if (!LevelUtils.hasLOS(level, monster, xy))
					/* I don't see it :-( */
					continue;
				/* Hey I can guard it! */
				return xy;
			}
		}

		return null;
	}

	/** @return Whether something was done */
	static boolean tryHuntingWhenGuarding(AIForAll<?, ?> aif, IAnimate hunted) {
		final IAnimate monster = aif.getAnimate();
		/* Should I hunt or should I guard ? */
		if (monster.getLevel() != hunted.getLevel())
			/* I should guard, since target is not in my level */
			return false;
		final AI ai = monster.getAI();
		final Coord guarded = ai.getGuarded();
		final Coord me = monster.toCoord();
		final Coord target = hunted.toCoord();
		final double guardedToMe = guarded.distance(me);
		final double guardedToHunted = guarded.distance(target);
		if (guardedToMe < guardedToHunted) {
			/* I'm closer to the guarded thing than my target, the guarded thing is safe. */
			if (aif.attackAtDistance(hunted))
				/* I'm a spell caster, or range attacker; and I could attack */
				return true;
			else {
				if (me.isAdjacent(target)) {
					/* Hey it looks like I can hit him anyway */
					final Direction toGoTo = me.toGoTo(target);
					final boolean consumed = aif.tryMove(toGoTo);
					if (consumed)
						return true;
					/* weird */
				}
				return !tryGuarding0(aif, ai);
			}
		} else {
			/*
			 * 'hunted' is closer to the guarded thing than me, let's hunt him!
			 */
			ai.startHunting(hunted, false);
			final boolean frustrated = Hunting.huntTarget(aif, ai.getHunted());
			return !frustrated;
		}
	}

	/** @return Whether frustration should be increased */
	private static boolean tryGuarding0(AIForAll<?, ?> mte, AI mas) {
		assert mas.getGuarded() != null;
		Coord peek = mas.peekPath();
		if (peek == null || peek.isAdjacent(mas.getGuarded()))
			/* No path, or path reached 'guarded' */
			mas.setPath(findGuardingPath(mte, mas));
		peek = mas.peekPath();
		if (peek == null) {
			mte.doRandomMove();
			return true;
		}
		return mte.followPath(mte.getAnimate().getLevel(), mas, false);
	}

	private static <T> /* @Nullable */Collection<Coord> findGuardingPath(AIForAll<?, T> mte, AI mas) {
		final Level<?, ?> l = mte.getAnimate().getLevel();
		assert l != null;

		final IRNG stable = mte.game.getStableRNG();

		final Coord guarded = mas.getGuarded();
		assert guarded != null;

		int frustration = 0;

		while (frustration < 16) {
			frustration++;

			final int xdiff = stable.between(-GUARDING_DISTANCE, GUARDING_DISTANCE + 1);
			final int ydiff = stable.between(-GUARDING_DISTANCE, GUARDING_DISTANCE + 1);

			final int x = guarded.x + xdiff;
			final int y = guarded.y + ydiff;

			if (!l.grid.isInGrid(x, y))
				continue;

			List<Coord> result = mte.findPathLarge(l, Coord.get(x, y), GUARDING_DISTANCE * 2, null);
			if (result != null)
				return result;
		}

		return null;
	}

}
