package com.hgames.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameExtras;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.item.ThrowableItemSolver;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.Arrays;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class PathChoosingMode {

	/** The beam, as it is considered by solvers */
	public /* @Nullable */ Coord[] completePath;
	public Coord[] orangePath = EMPTY;

	/**
	 * Where the user moved the cursor. It cannot be included in
	 * {@link #orangePath}.
	 */
	public /* @Nullable */ Coord userCursor;

	/* /!\ If you add a field, complete 'clear()' /!\ */

	/**
	 * The last member of {@link #orangePath} that is reachable. It is the center of
	 * the throwing point. It can be equals to {@link #userCursor}.
	 */
	public /* @Nullable */ Coord impactPoint;

	/** The solver to call when the throwing destination has been chosen */
	private final PathChoosingSolver solver;

	public PathChoosingMode(PathChoosingSolver solver) {
		this.solver = solver;
	}

	public <I extends ILevelIdentifier, T> void set(Game<I, T> game, IAnimate thrower, Queue<Coord> fullPath) {
		final GameExtras<?> gextras = game.getExtras();
		gextras.clearHighlights();
		/* Here's the main call */
		set(thrower, fullPath);
		final Level<?, T> level = game.getCurrentLevel();
		if (level == null)
			return;
		final HColorCenter<T> hcc = game.getColorCenter();
		final HPool pool = game.getGlobal().getPool();
		final ArrayList<Coord> buf = pool.obtainALC();
		pourCoveredArea(level, buf);
		final int bsz = buf.size();
		for (int i = 0; i < bsz; i++) {
			final Coord c = buf.get(i);
			gextras.addHighLight(GameExtras.rightPartElementOf(hcc, level, level.getMapCellAt(c), c, true));
		}
		for (Coord c : orangePath) {
			if (!buf.contains(c))
				gextras.addHighLight(GameExtras.rightPartElementOf(hcc, level, level.getMapCellAt(c), c, true));
		}
		final boolean addUserCursor = userCursor != null && !buf.contains(userCursor);
		if (addUserCursor)
			gextras.addHighLight(
					GameExtras.rightPartElementOf(hcc, level, level.getMapCellAt(userCursor), userCursor, true));
		final boolean addImpactPoint = impactPoint != null && !buf.contains(impactPoint)
				&& (userCursor == null || !userCursor.equals(impactPoint));
		if (addImpactPoint)
			gextras.addHighLight(
					GameExtras.rightPartElementOf(hcc, level, level.getMapCellAt(impactPoint), impactPoint, true));
		pool.freeALC(buf);
	}

	/**
	 * @param thrower
	 * @param fullPath
	 *            The path, starting from the player. It is unfiltered (walls are in
	 *            there).
	 */
	private void set(IAnimate thrower, Queue<Coord> fullPath) {
		clear();
		final int sz = fullPath.size();
		switch (sz) {
		case 0:
			return;
		case 1:
			completePath = new Coord[1];
			orangePath = EMPTY;
			userCursor = fullPath.poll();
			completePath[0] = userCursor;
			impactPoint = userCursor;
			return;
		default: {
			final int throwDistance = solver.getMaxDistance();
			/* Remove thrower */
			final Coord first = fullPath.poll();
			assert first.equals(thrower.toCoord());
			completePath = new Coord[fullPath.size()];
			for (int i = 0; i < completePath.length; i++)
				completePath[i] = fullPath.remove();
			userCursor = completePath[completePath.length - 1];
			orangePath = new Coord[Math.min(completePath.length, throwDistance)];
			assert orangePath.length <= completePath.length;
			/* Copy 'fullPath' to 'orangePath' */
			for (int i = 0; i < orangePath.length; i++)
				orangePath[i] = completePath[i];
			/*
			 * Now delete the end of the path that is blocked by an impassable element (if
			 * any).
			 */
			final boolean unstoppableBeam = solver.rayIsOnlyStoppedByWalls();
			final Level<?, ?> level = thrower.getLevel();
			if (level == null)
				/* Weird */
				return;
			int blocker = -1;
			final Team throwerTeam = thrower.getTeam();
			for (int i = 0; i < orangePath.length; i++) {
				final Coord c = orangePath[i];
				assert DungeonUtility.inLevel(level.grid.map, c);
				if (!unstoppableBeam && isBeamBlocker(throwerTeam, level.getMapCellAt(c), true, true)) {
					blocker = i;
					break;
				}
			}
			if (0 <= blocker) {
				/* Throwing path is blocked, strip its end */
				impactPoint = orangePath[blocker];
				assert blocker <= orangePath.length;
				orangePath = java.util.Arrays.copyOfRange(orangePath, 0, blocker);
				assert !Arrays.contains(orangePath, userCursor, false);
				assert !Arrays.contains(orangePath, impactPoint, false);
			} else {
				/*
				 * No blocker, yet orangePath can be shorter than completePath if throwDistance
				 * was limiting
				 */
				impactPoint = orangePath.length == 0 ? null : orangePath[orangePath.length - 1];
				if (orangePath.length == completePath.length) {
					assert orangePath[orangePath.length - 1].equals(userCursor);
					/*
					 * To maintain the invariant that orangePath doesn't contain userCursor.
					 */
					orangePath = java.util.Arrays.copyOfRange(orangePath, 0, orangePath.length - 1);
				}
				assert !Arrays.contains(orangePath, userCursor, false);
			}
			return;
		}
		}
		/* Unreachable */
	}

	public final PathChoosingSolver getSolver() {
		return solver;
	}

	public final boolean showPath() {
		return solver != null && solver.showPath();
	}

	public void pourCoveredArea(Level<?, ?> level, List<Coord> acc) {
		if (level == null) {
			Global.errLog(Tags.GAME, "Receiving a null level in " + getClass().getSimpleName() + "::getCoveredArea");
			return;
		}
		if (impactPoint == null)
			/* Nothing to do */
			return;

		final IAnimate thrower = solver.getDoer();
		/* false coz impact point is always shown anyway */
		addToCoveredArea(level, thrower, impactPoint, true, acc);

		if (solver instanceof ThrowableItemSolver) {
			final ThrowableItemSolver<?, ?, ?> tis = (ThrowableItemSolver<?, ?, ?>) solver;
			final Set<Coord> area = tis.getAffectedArea(impactPoint);
			if (area == null) {
				/* Must use 'getAffectedDirections' */
				final Direction[] dirs = tis.getAffectedDirections();

				if (dirs != null) {
					for (Direction dir : dirs) {
						final Coord c = impactPoint.translate(dir);
						addToCoveredArea(level, thrower, c, true, acc);
					}
				}
			} else {
				for (Coord c : area) {
					if (!c.equals(impactPoint)) {
						/* 'false', because this is an area of effect spell */
						addToCoveredArea(level, thrower, c, false, acc);
					}
				}
			}
		}
	}

	private void addToCoveredArea(final Level<?, ?> level, IAnimate thrower, Coord c, boolean checkAffect,
			List<Coord> acc) {
		if (c.equals(userCursor))
			return;
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return;
		if (checkAffect && !solver.mayAffect(mc, c))
			return;
		if (!LevelUtils.hasLOS(level, thrower, c))
			return;
		acc.add(c);
	}

	private void clear() {
		completePath = null;
		orangePath = EMPTY;
		userCursor = null;
		impactPoint = null;
	}

	/**
	 * @param throwerTeam
	 * @param sge
	 * @param forPreview
	 *            Whether this call is for computing a preview. If for a preview,
	 *            hidden animates are not considered blocking.
	 * @param considerWalker
	 */
	public static boolean isBeamBlocker(Team throwerTeam, IMapCell sge, boolean forPreview, boolean considerWalker) {
		switch (sge.getMapCellKind()) {
		case CHASM:
			final IMapCell.ChasmOrFloor chasm = (IMapCell.ChasmOrFloor) sge;
			if (considerWalker && isBeamBlocker(throwerTeam, chasm.getWalker(), forPreview))
				return true;
			return false;
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			for (FloorAttribute fa : IMapCell.Floor.FloorAttribute.values()) {
				if (stack.hasAttribute(fa)) {
					switch (fa) {
					case BARREL: case DOOR: /* Blocker */     return true;
					case DECAL: case ITEM: case ON_FIRE: case PASSIVE_TRAP: case TRAP:
						                    /* Not blocker */ continue;
					default: continue;
					}
				}
			}
			if (considerWalker && isBeamBlocker(throwerTeam, stack.getWalker(), forPreview))
				return true;
			return false;
		case WALL:
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(sge);
	}

	/**
	 * @param firer
	 * @param target
	 * @param line
	 *            The line from {@code firer} to {@code target} if computed already,
	 *            or null
	 * @return null if the computation could not be done.
	 */
	public static Boolean isBeamThrowBlocked(IAnimate firer, Coord target, /* @Nullable */ Coord[] line_,
			boolean forPreview) {
		final Level<?, ?> level = firer.getLevel();
		if (level == null)
			return null;
		final Coord src = firer.toCoord();
		if (src == null)
			return null;
		final Team throwerTeam = firer.getTeam();
		final Coord[] line = line_ == null ? Bresenham.line2D_(src, target) : line_;
		for (int i = 0; i < line.length; i++) {
			if (i == 0 || i == line.length - 1)
				/* Do not consider firer and target */
				continue;
			final Coord c = line[i];
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null)
				return null;
			if (isBeamBlocker(throwerTeam, mc, forPreview, true))
				return Boolean.TRUE;
		}
		return Boolean.FALSE;
	}

	private static boolean isBeamBlocker(Team throwerTeam, /* @Nullable */ IAnimate ae, boolean forPreview) {
		if (ae == null)
			return false;
		if (throwerTeam.allies(ae.getTeam(), true))
			return true;
		else
			return !forPreview || !Animates.isHidden(ae);
	}

	private static final Coord[] EMPTY = new Coord[0];

}
