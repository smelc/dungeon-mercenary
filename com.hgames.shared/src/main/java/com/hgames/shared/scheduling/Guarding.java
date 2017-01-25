package com.hgames.shared.scheduling;

import java.util.Collection;
import java.util.List;

import com.hgames.shared.IRace.Intelligence;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelUtils;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.monster.MKind;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

public class Guarding {

	final static int GUARDING_DISTANCE = 4;

	/** @return Whether frustration reached its limit */
	static boolean tryGuarding(MonsterTurnEvent<?> mte, AI mas) {
		final boolean increaseFrustration = tryGuarding0(mte, mas);
		if (increaseFrustration) {
			mas.incFrustation(false);
			return mas.tooMuchFrustrated(false);
		} else {
			mas.resetFrustration(false);
			return false;
		}
	}

	static /* @Nullable */Coord chooseFreshGuardingTarget(MonsterTurnEvent<?> mte, Level<?> level) {
		final IAnimate monster = mte.getMonster();
		if (monster.getRace().getIntelligence() == Intelligence.DUMB)
			/* Dumb monsters never guard anything */
			return null;

		final Grid grid = level.grid;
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
				if (guardable == null || !mKind.interestedInGuarding(guardable))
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
	static boolean tryHuntingWhenGuarding(MonsterTurnEvent<?> mte, IAnimate hunted) {
		final IAnimate monster = mte.getMonster();
		/* Should I hunt or should I guard ? */
		if (monster.getLevel() != hunted.getLevel())
			/* I should guard, since target is not in my level */
			return false;
		final AI mas = monster.getAI();
		final Coord guarded = mas.getGuarded();
		final Coord me = monster.toCoord();
		final Coord target = hunted.toCoord();
		final double guardedToMe = guarded.distance(me);
		final double guardedToHunted = guarded.distance(target);
		if (guardedToMe < guardedToHunted) {
			/*
			 * I'm closer to the guarded thing than my target, the guarded thing
			 * is safe.
			 */
			if (mte.attackAtDistance(mte.game.getStableRNG(), hunted))
				/* I'm a spell caster, or range attacker; and I could attack */
				return true;
			else {
				if (me.isAdjacent(target)) {
					/* Hey it looks like I can hit him anyway */
					final Direction toGoTo = me.toGoTo(target);
					final boolean consumed = mte.tryMove(toGoTo);
					if (consumed)
						return true;
					/* weird */
				}
				return !tryGuarding0(mte, mas);
			}
		} else {
			/*
			 * 'hunted' is closer to the guarded thing than me, let's hunt him!
			 */
			mas.setHunting(hunted, false);
			final boolean frustrated = Hunting.huntTarget(mte, mas, false);
			return !frustrated;
		}
	}

	/**
	 * @return Whether frustration should be increased
	 */
	private static boolean tryGuarding0(MonsterTurnEvent<?> mte, AI mas) {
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
		return mte.followPath(mte.getMonster().getLevel(), mas, false);
	}

	private static/* @Nullable */Collection<Coord> findGuardingPath(MonsterTurnEvent<?> mte, AI mas) {
		final Level<?> l = mte.getMonster().getLevel();
		assert l != null;

		final RNG stable = mte.game.getStableRNG();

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
			if (result != null && !result.isEmpty())
				return result;
		}

		return null;
	}

}
