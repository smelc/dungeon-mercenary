package com.hgames.core.level;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * The implementation of {@link ILevelFovService}.
 * 
 * @author smelC
 */
public class LevelFovService<T> implements ILevelFovService {

	private final Level<T> level;

	/** The last result of the computation of the player's fov */
	private transient double[][] playersFOV;

	LevelFovService(Level<T> level) {
		this.level = level;
	}

	@Override
	public void reinit(/* @Nullable */List<? extends IAnimate> players) {
		playersFOV = fovOf(players);
	}

	@Override
	public Boolean visibleByPlayersFOV(Coord c) {
		return visibleByPlayersFOV(c.x, c.y);
	}

	@Override
	public Boolean visibleByPlayersFOV(int x, int y) {
		return playersFOV == null ? null : (DungeonUtility.inLevel(playersFOV, x, y) ? 0 < playersFOV[x][y] : false);
	}

	@Override
	public double[][] fovOf(List<? extends IAnimate> animates) {
		double[][] result = null;
		final int width = level.getWidth();
		final int height = level.getHeight();

		/*
		 * Because all members of a team see the same thing, we add the FOVs of all
		 * members of 'player's.
		 */
		final int nbe = animates.size();
		for (int i = 0; i < nbe; i++) {
			final IAnimate player = animates.get(i);
			if (player.getLevel() != level)
				/* Not in this level */
				continue;
			final int px = player.getX();
			final int py = player.getY();
			final double sightDistance = player.getSightDistance();
			final boolean monster = !player.isPlayer();
			if (result == null)
				/* First player */
				result = level.grid.calculateFOV(monster, px, py, sightDistance, false);
			else {
				final double[][] nextFOV = level.grid.calculateFOV(monster, px, py, sightDistance, true);
				for (int x = 0; x < width; x++) {
					for (int y = 0; y < height; y++) {
						final double sum = result[x][y] + nextFOV[x][y];
						if (0.0 < sum)
							result[x][y] = Math.min(1.0, sum);
					}
				}
			}
		}

		return result;
	}

	@Override
	public /* @Nullable */ double[][] getPlayersFOV() {
		return playersFOV;
	}

	@Override
	public void computePlayersFOV(/* @Nullable */ List<? extends IAnimate> players) {
		if (players != null)
			playersFOV = fovOf(players);
	}

	@Override
	public void updateLights(HPool pool) {
		assert !level.extras.colorLightingUpToDate : "Useless update of color lighting";
		Global.logIfDebug(Tags.GAME, "Updating color lights", false);

		final ArrayList<HLightSource> sources = pool.obtainALLS();
		try {
			addLightSources(sources);
			level.grid.clearColorLighting();
			level.grid.updateColorLighting(level.colorCenter, sources);
			level.extras.colorLightingUpToDate = true;
		} finally {
			pool.freeALLS(sources);
		}
	}

	@Override
	public void free() {
		/* Fields freed here must be transient */
		playersFOV = null;
	}

	/**
	 * Adds light sources to {@code acc}.
	 * 
	 * @param acc
	 */
	private void addLightSources(List<HLightSource> acc) {
		for (Team team : Team.values()) {
			final Set<Coord> coords = level.getTeamCoords(team);
			if (coords == null)
				continue;
			for (Coord coord : coords) {
				final IMapCell mc = level.getMapCellAt(coord);
				if (mc == null) {
					assert false;
					continue;
				}
				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
					final IAnimate animate = cof.getWalker();
					if (animate != null && animate.getLightColor() != null)
						acc.add(animate);
					continue;
				case WALL:
					continue;
				}
				throw Exceptions.newUnmatchedISE(mc.getMapCellKind());
			}
		}
	}

}
