package com.hgames.shared.scheduling;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.AI;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

final class Wandering {

	static void startWander(MonsterTurnEvent<?> mte, Level<?> level) {
		/* Take target from group, if any */
		Coord target = getWanderingTarget(mte.getMonster().getGroup());
		if (target == null)
			target = chooseWanderingTarget(mte);
		if (target == null)
			return;
		startWander(mte, level, target);
	}

	static void startWander(MonsterTurnEvent<?> mte, Level<?> level, /* @Nullable */Coord target) {
		if (target == null)
			return;
		final IAnimate monster = mte.getMonster();
		final Queue<Coord> path = mte.getAStarSearch(level).path(monster.getX(), monster.getY(), target.x,
				target.y);
		if (Global.DEBUG && path != null && !monster.isFlying())
			mte.checkPathIsOnFloorsOnly(true, new ArrayList<Coord>(path));
		// assert pathAvoidWalls(level, path.toArray());
		if (path == null || path.isEmpty()) {
			/* Beuh, stuck */
			return;
		}
		final AI mas = monster.getAI();
		mas.setWandering(path);

		tryWander(mte, level, true);
	}

	/** @return true if frustration peaked and nothing was done about it */
	static boolean tryWander(MonsterTurnEvent<?> mte, Level<?> level,
			boolean wanderAnywhereIfTooMuchFrustrated) {
		final AI mas = mte.getMonster().getAI();
		final boolean increaseFrustation = mte.followPath(level, mas, false);
		if (increaseFrustation) {
			mas.incFrustation(false);
			final boolean tooMuchFrustrated = mas.tooMuchFrustrated(false);
			if (tooMuchFrustrated) {
				if (wanderAnywhereIfTooMuchFrustrated) {
					mas.setWandering(null);
					/* Because solution was resolved */
					return false;
				} else
					return true;
			} else
				return false;
		} else {
			mas.resetFrustration(false);
			return false;
		}
	}

	protected static /* @Nullable */Coord chooseWanderingTarget(MonsterTurnEvent<?> mte) {
		final IAnimate monster = mte.getMonster();
		final Level<?> current = monster.getLevel();
		if (current == null)
			/* Weird */
			return null;
		final Coord gtarget = getWanderingTarget(monster.getGroup());
		if (gtarget != null)
			/* Take target from group */
			return gtarget;

		final AI ai = monster.getAI();
		final Zone zone = ai.getZone();
		final Team team = monster.getTeam();
		int frustration = 0;
		final Global global = mte.game.getGlobal();
		final boolean waterborn = monster.getMonsterKind().isWaterborn();
		final List<Coord> possibleCells;
		if (zone == null) {
			possibleCells = current.getWalkables(waterborn);
		} else {
			/* Honor the zone */
			possibleCells = zone.getAll();
		}

		while (frustration < 32) {
			final Coord candidate = global.detailRNG.getRandomElement(possibleCells);
			if (!current.extras.hasWalkerOfTeamAt(team, candidate.x, candidate.y))
				return candidate;
			frustration++;
		}

		/* Not found */
		return null;
	}

	private static /* @Nullable */ Coord getWanderingTarget(/* @Nullable */ IGroup g) {
		if (g == null)
			return null;
		final Set<IAnimate> members = g.getMembers();
		for (IAnimate member : members) {
			if (member.isDead())
				continue;
			final AI ai = member.getAI();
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

	private static boolean oneOfThemIsAt(Iterable<? extends IAnimate> aes, Coord c) {
		for (IAnimate ae : aes) {
			if (ae.toCoord().equals(c))
				return true;
		}
		return false;
	}

}
