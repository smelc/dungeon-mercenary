package com.hgames.shared.scheduling;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Coords;
import com.hgames.shared.Directions;
import com.hgames.shared.IGame;
import com.hgames.shared.IRace.Intelligence;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.team.ITeam;

import squidpony.squidai.DijkstraMap;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.Radius;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;

/**
 * The event that makes a monster take its turn.
 * 
 * @author Clément Hurlin
 */
public class MonsterTurnEvent implements IEvent {

	protected final IGame<?> game;
	public final IAnimateElement monster;

	public MonsterTurnEvent(IGame<?> game, IAnimateElement monster) {
		this.game = game;
		this.monster = monster;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public @Nullable IEvent next() {
		return monster.isDead() ? null : duplicate();
	}

	@Override
	public int getDelay() {
		return monster.getDelay();
	}

	@Override
	public void run() {
		if (monster.isDead())
			/* Monster was killed since its last turn */
			return;

		final Level<?> level = game.getCurrentLevel();
		if (level == null)
			return;

		final MonsterAIState mas = (MonsterAIState) monster.getAIState();

		switch (mas.getState()) {
		case SLEEPING:
			/* Nothing to do */
			return;
		case HUNTING: {
			final IAnimateElement hunted = mas.getHunted();
			if (hunted != null)
				tryHunting(level, mas);
			else
				/* FIXME CH doh ? */
				;
			return;
		}
		case WANDERING: {
			final IAnimateElement hunted = chooseFreshHuntingTarget(level);
			if (hunted == null) {
				@Nullable
				Coord target = mas.getPathEnd();
				final boolean novel = target == null || target.equals(monster.toCoord());
				if (novel)
					/*
					 * Monster has no target, or reached its existing target.
					 * Choose a new one.
					 */
					target = chooseWanderingTarget();
				/* Wander */
				if (novel)
					startWander(level, mas, target);
				else
					tryWander(level, mas, false);
			} else
				startHunting(level, mas, hunted);
			return;
		}
		}
		throw new IllegalStateException("Unmatched value: " + mas.getState());
	}

	@Override
	public final boolean isPlayPlayerTurn() {
		return false;
	}

	@Override
	public final boolean isMonsterTurn() {
		return true;
	}

	@Override
	public final boolean livesAcrossLevelChange() {
		return false;
	}

	@Override
	public MonsterTurnEvent duplicate() {
		return new MonsterTurnEvent(game, monster);
	}

	protected void startWander(Level<?> level, MonsterAIState mas, @Nullable Coord target) {
		if (target == null)
			return;
		final Queue<Coord> path = getAStarSearch(level).path(monster.getX(), monster.getY(), target.x,
				target.y);
		// assert pathAvoidWalls(level, path.toArray());
		if (path == null || path.isEmpty())
			/* Beuh, stuck */
			return;
		mas.setWandering(path);

		tryWander(level, mas, true);
	}

	protected void tryWander(Level<?> level, MonsterAIState mas, boolean initial) {
		final boolean increaseFrustation = tryWander0(level, mas, true, false);
		if (increaseFrustation) {
			mas.incFrustation();
			if (mas.tooMuchFrustrated())
				mas.setWandering(null);
		} else
			mas.resetFrustration();
	}

	/**
	 * @param initial
	 *            Whether the monster started wandering now.
	 * @return Whether frustation must be increased.
	 */
	private boolean tryWander0(Level<?> level, MonsterAIState mas, boolean initial, boolean rec) {
		final Coord start = monster.toCoord();
		Coord next = mas.peekPath();
		if (next == null)
			return true;

		if (!Coords.isAdjacent(start, next)) {
			/* The path has a hole */
			final List<Coord> path = findPathLarge(level, next, null);
			if (path == null || path.isEmpty())
				return true;
			mas.addPathPrefix(path);
			next = path.get(0);
		}

		assert Coords.isAdjacent(start, next);

		final Direction[] ds = getDirection(monster, next);
		int roll = 0;
		/*
		 * We do not need to check whether diagonal movements are possible,
		 * because if a diagonal move isn't possible, 'ds' contains the
		 * alternatives.
		 */
		for (Direction d : ds) {
			final boolean success = game.tryMove(monster, d);
			if (success) {
				if (roll == 0)
					mas.pollPath();
				/* else: 'next' wasn't reached, hence it should not be popped */
				return false;
			}
			roll++;
		}

		if (rec)
			/* Do not loop forever */
			return true;

		final int d = Math.min(getRecoveryDistance(), mas.getPath().size() - 1);
		final List<Coord> path = findPathLarge(level, mas.getPath().get(d), d + 1);
		if (path == null || path.isEmpty())
			/* This sucks */
			return false;
		mas.replacePathStart(path);
		return tryWander0(level, mas, initial, true);
	}

	protected void startHunting(Level<?> level, MonsterAIState mas, IAnimateElement target) {
		mas.setHunting(target);
		tryHunting(level, mas);
	}

	protected void tryHunting(Level<?> level, MonsterAIState mas) {
		final boolean increaseFrustration = tryHunting0(level, mas);
		if (increaseFrustration) {
			mas.incFrustation();
			if (mas.tooMuchFrustrated())
				mas.setWandering(null);
		} else
			mas.resetFrustration();
	}

	/**
	 * @return Whether frustration must be increased.
	 */
	private boolean tryHunting0(Level<?> level, MonsterAIState mas) {
		final Coord mpos = monster.toCoord();
		final IAnimateElement hunted = mas.getHunted();
		if (hunted == null) {
			/* Should not happen */
			System.out.println(String.format("Unexpected but harmless state in %s.tryHunting",
					getClass().getSimpleName()));
			return true;
		}

		final Coord target = hunted.toCoord();
		if (mpos.isAdjacent(target)) {
			/* Nothing to do, let's hit 'target' */
			final Direction d = mpos.toGoTo(target);
			game.tryMove(monster, d);
			return false;
		}

		final LinkedList<Coord> path;

		final boolean los = hasLOS(level, monster, hunted);
		if (!los) {
			mas.incNumberOfTurnsSinceSeenTarget();
			final int memory = monster.getRace().getIntelligence().getMemory();
			if (memory < mas.getNumberOfTurnsSinceSeenTarget()) {
				/* For next turn */
				mas.setWandering(null);
				return false;
			} else
				/* Use cached path, makes sense since target is out of sight */
				path = mas.getPath();
			if (path == null || path.isEmpty()) {
				/* Cached path doesn't give any info. Not hunting */
				/* For next turn */
				mas.setWandering(null);
				return false;
			}
		} else
			/*
			 * else, compute a fresh attack path. We do not use a previous
			 * result, since the target can move.
			 */
			path = toLL(findAttackPath(level, hunted.toCoord(), null));

		if (path == null || path.isEmpty())
			return true;
		/* Give path's ownership to 'mas' */
		mas.setHuntingPath(path);
		final Coord next = path.get(0);

		final Direction[] ds = getDirection(monster, next);
		/*
		 * We do not need to check whether diagonal movements are possible,
		 * because if a diagonal move isn't possible, 'ds' contains the
		 * alternatives.
		 */
		for (Direction d : ds) {
			if (game.tryMove(monster, d)) {
				mas.pollPath();
				return false;
			}
		}

		return true;
	}

	protected @Nullable Coord chooseWanderingTarget() {
		final Level<?> current = game.getCurrentLevel();
		if (current == null)
			/* Weird */
			return null;
		return game.getGlobal().detailRNG.getRandomElement(current.getWalkables());
	}

	protected @Nullable IAnimateElement chooseFreshHuntingTarget0(Level<?> level) {
		final Coord start = monster.toCoord();
		final Intelligence intel = monster.getRace().getIntelligence();
		switch (intel) {
		case DUMB: {
			final List<IAnimateElement> players = game.getPlayers(true);
			return players.isEmpty() ? null : game.getGlobal().detailRNG.getRandomElement(players);
		}
		case NORMAL:
		case SMART: {
			final PriorityQueue<TargetAndDistance> queue = new PriorityQueue<TargetAndDistance>(1,
					TargetAndDistance.COMP);
			for (IAnimateElement player : game.getPlayers(true))
				queue.add(new TargetAndDistance(player, distance(start, player.toCoord())));
			final TargetAndDistance td = queue.poll();
			return td == null ? null : td.target;
		}
		}
		throw new IllegalStateException("Unmatched value: " + intel);
	}

	protected List<Coord> findPathLarge(Level<?> level, Coord target, @Nullable Integer length) {
		final DijkstraMap dMap = getDijkstraMap(level);
		final ITeam team = monster.getTeam();
		final List<Coord> path = dMap.findPathLarge(1, length == null ? 16 : length, level.getEnemiesOf(team),
				level.getTeamCoords(team), monster.toCoord(), target);
		return path;
	}

	protected List<Coord> findAttackPath(Level<?> level, Coord target, @Nullable Integer length) {
		final DijkstraMap dMap = getDijkstraMap(level);
		final ITeam team = monster.getTeam();
		assert target != null;
		final int preferredRange = 1;
		final List<Coord> path = dMap.findAttackPath((int) Math.round(monster.getRace().getSightDistance()),
				preferredRange, (LOS) null, level.getEnemiesOf(team), level.getTeamCoords(team),
				monster.toCoord(), target);
		return path;
	}

	protected AStarSearch getAStarSearch(Level<?> level) {
		return new AStarSearch(level.getGrid().getAStarSearchMap(), AStarSearch.SearchType.CHEBYSHEV);
	}

	protected DijkstraMap getDijkstraMap(Level<?> level) {
		final char[][] rawMap = level.getRawMap();
		final DijkstraMap result = new DijkstraMap(rawMap, DijkstraMap.Measurement.EUCLIDEAN);
		return result;
	}

	protected int getRecoveryDistance() {
		return 8;
	}

	private @Nullable IAnimateElement chooseFreshHuntingTarget(Level<?> level) {
		final IAnimateElement chosen = chooseFreshHuntingTarget0(level);
		if (chosen == null)
			return null;
		return hasLOS(level, monster, chosen) ? chosen : null;
	}

	@Override
	public String toString() {
		return "Turn of " + monster;
	}

	private static boolean hasLOS(Level<?> level, IAnimateElement viewer, IAnimateElement target) {
		final double sightDistance = viewer.getRace().getSightDistance();
		if (!viewer.getAttributes().clairvoyant
				&& sightDistance < distance(viewer.toCoord(), target.toCoord()))
			/* Too far */
			return false;

		final Grid grid = level.getGrid();
		return grid.calculateLOS(viewer, target.toCoord());
	}

	/**
	 * @return The directions (by order of bestness) for {@code e} to go to
	 *         {@code next}.
	 */
	private static Direction[] getDirection(IAnimateElement e, Coord next) {
		final int startx = e.getX();
		final int starty = e.getY();
		Direction[] result = Directions.toGoTo(startx, starty, next.getX(), next.getY());
		if (result == null)
			result = new Direction[0];
		return result;
	}

	private static <T> LinkedList<T> toLL(List<T> l) {
		if (l instanceof LinkedList)
			return (LinkedList<T>) l;
		else {
			final LinkedList<T> result = new LinkedList<T>(l);
			return result;
		}
	}

	static class TargetAndDistance {
		final IAnimateElement target;
		final double distance;

		static final Comparator<TargetAndDistance> COMP = new Comparator<TargetAndDistance>() {
			@Override
			public int compare(TargetAndDistance o1, TargetAndDistance o2) {
				return Double.compare(o1.distance, o2.distance);
			}
		};

		TargetAndDistance(IAnimateElement target, double distance) {
			this.target = target;
			this.distance = distance;
		}
	}

	@SuppressWarnings("unused")
	private boolean pathAvoidWalls(Level<?> current, Object[] path) {
		final Grid g = current.getGrid();
		final IStackedGridElements[][] map = g.getMap();
		for (Object o : path) {
			final Coord c = (Coord) o;
			if (map[c.x][c.y].isWall())
				return false;
		}
		return true;
	}

	private static double distance(Coord c1, Coord c2) {
		return Radius.SPHERE.radius(c1.getX(), c1.getY(), c2.getX(), c2.getY());
	}
}
