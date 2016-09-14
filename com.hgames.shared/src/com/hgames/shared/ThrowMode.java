package com.hgames.shared;

import java.util.Queue;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.ItemSolver;
import com.hgames.shared.level.Level;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class ThrowMode {

	public /* @Nullable */ Coord[] redPath;

	/** Where the user moved the cursor */
	public /* @Nullable */ Coord greyPathEnd;

	/** The last member of {@link #redPath} that is reachable */
	public /* @Nullable */ Coord throwEndPoint;

	/** The solver to call when the throwing destination has been chosen */
	public final /* @Nullable */ ItemSolver<?, ?> solver;

	public ThrowMode(ItemSolver<?, ?> solver) {
		this.solver = solver;
	}

	/**
	 * @param thrower
	 * @param fullPath
	 *            The path, starting from the player.
	 */
	public void set(IAnimateElement thrower, Queue<Coord> fullPath) {
		final int sz = fullPath.size();
		switch (sz) {
		case 0:
			unset();
			return;
		case 1:
			redPath = null;
			greyPathEnd = fullPath.poll();
			throwEndPoint = greyPathEnd;
			return;
		default: {
			final int throwDistance = thrower.getRace().getThrowDistance();
			/* Remove thrower */
			final Coord first = fullPath.poll();
			assert first.equals(thrower.toCoord());
			/* Pour 'fullPath' into 'redPath', except the last element */
			redPath = new Coord[Math.min(fullPath.size() - 1, throwDistance)];
			Utils.pourInto(fullPath, redPath);
			/*
			 * Now delete the end of the path that is blocked by an impassable
			 * element (if any).
			 */
			final Level<?> level = thrower.getLevel();
			if (level != null) {
				int blocker = -1;
				final Team throwerTeam = thrower.getTeam();
				for (int i = 0; blocker < 0 && i < redPath.length; i++) {
					final Coord c = redPath[i];
					assert DungeonUtility.inLevel(level.grid.map, c);
					final IMapCell sge = level.grid.map[c.x][c.y];
					switch (sge.getKind()) {
					case CHASM:
						final IMapCell.ChasmOrFloor chasm = (IMapCell.ChasmOrFloor) sge;
						if (blocker(throwerTeam, chasm.getWalker()))
							/* We'll exit the loop right away */
							blocker = i;
						continue;
					case FLOOR:
						final IMapCell.Floor stack = (IMapCell.Floor) sge;
						if (stack.getDoorStatus().isDoor() || stack.getBarrelKind() != null
								|| blocker(throwerTeam, stack.getWalker()))
							/* We'll exit the loop right away */
							blocker = i;
						continue;
					case WALL:
						blocker = i;
						/* We'll exit the loop right away */
						continue;
					}
					throw Utils.newUnmatchedISE(sge.getKind());
				}
				if (0 <= blocker) {
					/* Throwing path is blocked, strip its end */
					if (blocker < 1) {
						redPath = null;
						throwEndPoint = null;
					} else {
						throwEndPoint = redPath[blocker - 1];
						final Coord[] newRedPath = new Coord[blocker];
						for (int i = 0; i < blocker; i++)
							newRedPath[i] = redPath[i];
						redPath = newRedPath;
					}
				} else
					throwEndPoint = redPath.length == 0 ? null : redPath[redPath.length - 1];
			}
			/* else level is null: weird O_o */

			while (fullPath.size() != 1)
				fullPath.remove();
			assert !fullPath.isEmpty();
			/* Poll last element */
			greyPathEnd = fullPath.isEmpty() ? null : fullPath.poll();
			return;
		}
		}
		/* Unreachable */
	}

	private void unset() {
		this.redPath = null;
		this.greyPathEnd = null;
	}

	private boolean blocker(Team throwerTeam, /* @Nullable */ IAnimateElement ae) {
		if (ae == null)
			return false;
		if (throwerTeam.equals(ae.getTeam()))
			return true;
		else {
			return !IAnimateElement.Util.isHidden(ae);
		}
	}

}
