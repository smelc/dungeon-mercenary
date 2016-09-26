package com.hgames.shared.scheduling;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

final class Wandering {

	static void startWander(MonsterTurnEvent<?> mte, Level<?> level) {
		/* Take target from group, if any */
		Coord target = getWanderingTarget(mte.monster.getGroup());
		if (target == null)
			target = chooseWanderingTarget(mte);
		if (target == null)
			return;
		startWander(mte, level, target);
	}

	static void startWander(MonsterTurnEvent<?> mte, Level<?> level, /* @Nullable */Coord target) {
		if (target == null)
			return;
		final Queue<Coord> path = mte.getAStarSearch(level).path(mte.monster.getX(), mte.monster.getY(),
				target.x, target.y);
		if (Global.DEBUG && path != null && !mte.monster.isFlying())
			mte.checkPathIsOnFloorsOnly(true, new ArrayList<Coord>(path));
		// assert pathAvoidWalls(level, path.toArray());
		if (path == null || path.isEmpty()) {
			/* Beuh, stuck */
			return;
		}
		final AI mas = mte.monster.getAIState();
		mas.setWandering(path);

		tryWander(mte, level);
	}

	static void tryWander(MonsterTurnEvent<?> mte, Level<?> level) {
		final AI mas = mte.monster.getAIState();
		final boolean increaseFrustation = mte.followPath(level, mas, false);
		if (increaseFrustation) {
			mas.incFrustation(false);
			if (mas.tooMuchFrustrated(false))
				mas.setWandering(null);
		} else
			mas.resetFrustration(false);
	}

	protected static /* @Nullable */Coord chooseWanderingTarget(MonsterTurnEvent<?> mte) {
		final Level<?> current = mte.monster.getLevel();
		if (current == null)
			/* Weird */
			return null;
		final Coord gtarget = getWanderingTarget(mte.monster.getGroup());
		if (gtarget == null) {
			final AI ai = mte.monster.getAIState();
			final Zone zone = ai.getZone();
			final List<Coord> possibleCells;
			if (zone == null) {
				final boolean waterborn = mte.monster.getMonsterKind().isWaterborn();
				possibleCells = current.getMonstersWalkables(waterborn);
			} else {
				/* Honor the zone */
				possibleCells = zone.getAll();
			}
			return mte.game.getGlobal().detailRNG.getRandomElement(possibleCells);
		} else
			/* Take target from group */
			return gtarget;
	}

	private static /* @Nullable */ Coord getWanderingTarget(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimateElement> members = g.getMembers();
		for (IAnimateElement member : members) {
			if (member.isDead())
				continue;
			final AI ai = member.getAIState();
			final AI.AIState ais = ai.getState();
			assert ais != null;
			if (ais == null)
				continue;
			switch (ais) {
			case GUARDING:
			case HUNTING:
			case SLEEPING:
				continue;
			case WANDERING:
				final Coord end = ai.getPathEnd();
				/* 'rhs': avoid getting stuck in packs */
				if (end != null && !oneOfThemIsAt(members, end)) {
					return end;
				}
				continue;
			}
			throw Utils.newUnmatchedISE(ais);
		}
		return null;
	}

	private static boolean oneOfThemIsAt(Iterable<? extends IAnimateElement> aes, Coord c) {
		for (IAnimateElement ae : aes) {
			if (ae.toCoord().equals(c))
				return true;
		}
		return false;
	}

}
