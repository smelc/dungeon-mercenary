package com.hgames.shared;

import java.util.List;
import java.util.Queue;

import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.ThrowableItemSolver;
import com.hgames.shared.level.Level;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class ThrowMode {

	public /* @Nullable */ Coord[] orangePath;

	/** Where the user moved the cursor */
	public /* @Nullable */ Coord orangePathEnd;

	public boolean drawOrangePathEnd = false;

	/* /!\ If you add a field, complete 'clear()' /!\ */

	/**
	 * The last member of {@link #orangePath} that is reachable. It is the
	 * center of the throwing point. It cannot be a wall.
	 */
	public /* @Nullable */ Coord throwEndPoint;

	/** The solver to call when the throwing destination has been chosen */
	public final /* @Nullable */ ThrowableItemSolver<?, ?> solver;

	public ThrowMode(ThrowableItemSolver<?, ?> solver) {
		this.solver = solver;
	}

	/**
	 * @param thrower
	 * @param fullPath
	 *            The path, starting from the player. It is unfiltered (walls
	 *            are in there).
	 */
	public void set(IAnimate thrower, Queue<Coord> fullPath) {
		final int sz = fullPath.size();
		switch (sz) {
		case 0:
			clear();
			return;
		case 1:
			orangePath = null;
			orangePathEnd = fullPath.poll();
			drawOrangePathEnd = true;
			throwEndPoint = orangePathEnd;
			return;
		default: {
			final int throwDistance = thrower.getRace().getThrowDistance();
			/* Remove thrower */
			final Coord first = fullPath.poll();
			assert first.equals(thrower.toCoord());
			final boolean pathGotStripped = throwDistance < fullPath.size();
			orangePath = new Coord[Math.min(fullPath.size(), throwDistance)];
			/* Copy 'fullPath' to 'redPath' */
			for (int i = 0; i < orangePath.length; i++)
				orangePath[i] = fullPath.remove();
			/*
			 * Now delete the end of the path that is blocked by an impassable
			 * element (if any).
			 */
			final Level<?> level = thrower.getLevel();
			if (level != null) {
				int blocker = -1;
				final Team throwerTeam = thrower.getTeam();
				for (int i = 0; blocker < 0 && i < orangePath.length; i++) {
					final Coord c = orangePath[i];
					assert DungeonUtility.inLevel(level.grid.map, c);
					final IMapCell sge = level.grid.map[c.x][c.y];
					switch (sge.getMapCellKind()) {
					case CHASM:
						final IMapCell.ChasmOrFloor chasm = (IMapCell.ChasmOrFloor) sge;
						if (blocker(throwerTeam, chasm.getWalker()))
							/* We'll exit the loop right away */
							/*
							 * We set the blocker to be the next element, as we
							 * want this blocker to be the throw's ending point.
							 */
							blocker = i + 1;
						continue;
					case FLOOR:
						final IMapCell.Floor stack = (IMapCell.Floor) sge;
						if (stack.hasDoor() || stack.getBarrelKind() != null
								|| blocker(throwerTeam, stack.getWalker()))
							/* We'll exit the loop right away */
							/*
							 * We set the blocker to be the next element, as we
							 * want this blocker to be the throw's ending point.
							 */
							blocker = i + 1;
						continue;
					case WALL:
						blocker = i;
						/* We'll exit the loop right away */
						continue;
					}
					throw Utils.newUnmatchedISE(sge.getMapCellKind());
				}
				if (0 <= blocker) {
					/* Throwing path is blocked, strip its end */
					drawOrangePathEnd = true;
					if (blocker < 1) {
						orangePath = null;
						throwEndPoint = null;
						drawOrangePathEnd = false;
					} else {
						/*
						 * 'blocker - 1' is what makes the index valid, despite
						 * that we initialize blocker to 'i + 1' in the loop
						 * above.
						 */
						throwEndPoint = orangePath[blocker - 1];
						assert blocker <= orangePath.length;
						final int bound = blocker == orangePath.length ? blocker - 1 : blocker;
						final Coord[] newOrangePath = new Coord[bound];
						for (int i = 0; i < bound; i++)
							newOrangePath[i] = orangePath[i];
						/* Must be done before changing #orangePath */
						assignOrangePathEnd(fullPath);
						// draw if path doesn't end on blocker
						drawOrangePathEnd = !throwEndPoint.equals(orangePathEnd);
						orangePath = newOrangePath;
					}
				} else {
					/* No blocker */
					throwEndPoint = orangePath.length == 0 ? null : orangePath[orangePath.length - 1];
					orangePathEnd = throwEndPoint;
					drawOrangePathEnd = pathGotStripped;
					assignOrangePathEnd(fullPath);
				}
			}
			/* else level is null: weird O_o */
			return;
		}
		}
		/* Unreachable */
	}

	private void assignOrangePathEnd(Queue<Coord> fullPath) {
		if (fullPath.isEmpty()) {
			if (orangePath != null && 0 < orangePath.length)
				orangePathEnd = orangePath[orangePath.length - 1];
		} else {
			while (1 < fullPath.size())
				fullPath.remove();
			orangePathEnd = fullPath.poll();
		}
	}

	public void getCoveredArea(Level<?> level, List<Coord> acc) {
		if (level == null) {
			Global.errLog(Tags.GAME,
					"Receiving a null level in " + getClass().getSimpleName() + "::getCoveredArea");
			return;
		}
		if (throwEndPoint == null)
			/* Nothing to do */
			return;

		if (DungeonUtility.inLevel(level.grid.map, throwEndPoint)
				&& solver.mayAffect(level.grid.map[throwEndPoint.x][throwEndPoint.y]))
			acc.add(throwEndPoint);

		for (Direction dir : Direction.OUTWARDS) {
			final Coord c = throwEndPoint.translate(dir);
			if (!DungeonUtility.inLevel(level.grid.map, c))
				continue;
			if (solver.mayAffect(level.grid.map[c.x][c.y]))
				acc.add(c);
		}
	}

	private void clear() {
		this.orangePath = null;
		this.orangePathEnd = null;
		this.drawOrangePathEnd = false;
		this.throwEndPoint = null;
	}

	private boolean blocker(Team throwerTeam, /* @Nullable */ IAnimate ae) {
		if (ae == null)
			return false;
		if (throwerTeam.equals(ae.getTeam()))
			return true;
		else
			return !IAnimate.Util.isHidden(ae);
	}

}
