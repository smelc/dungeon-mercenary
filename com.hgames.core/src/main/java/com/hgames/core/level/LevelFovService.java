package com.hgames.core.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.effect.Effects;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.lighting.FOV;
import com.hgames.core.lighting.FOVCell;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.monster.MKind;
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
	public void updateTotemSensitiveData(/* @Nullable */ List<IAnimate> players, boolean monsters) {
		if (players == null && !monsters) {
			/* Nothing to do */
			assert false;
			return;
		}

		final /* @Nullable */ FOV<T> colorFOV = level.grid.getColorFOV();
		if (colorFOV == null) {
			assert false;
			return;
		}

		final FOVCell[][] fov = colorFOV.getFOV();
		if (fov == null) {
			// Happens when initializing (GDXGame.go). It's okay.
			return;
		}

		/*
		 * Every time an IAnimate is moved, its totem data is cleared; thanks to
		 * StepEffect. Hence this method only takes care of putting totem data.
		 */

		final Collection<Coord> totemAffectedCells = colorFOV.getTotemAffectedCells();
		if (totemAffectedCells == null)
			return;

		for (Coord tac : totemAffectedCells) {
			final IMapCell mc = level.getMapCellAt(tac);
			if (mc == null) {
				assert false;
				continue;
			}
			final IAnimate walker = UnsafeMapCell.getWalker(mc);
			if (walker != null && ((walker.isPlayer() && players != null) || (!walker.isPlayer() && monsters)))
				updateTotemEffect(fov, tac, walker);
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

	/**
	 * Updates the effect of the totem affecting {@code tac}, where {@code walker}
	 * stands.
	 * 
	 * @param fov
	 * @param tac
	 *            A cell affected by a totem.
	 * @param walker
	 */
	private void updateTotemEffect(FOVCell[][] fov, Coord tac, IAnimate walker) {
		assert walker != null : "Useless call to updateTotemEffect";

		final FOVCell[] ys = fov[tac.x];
		final FOVCell cell = ys == null ? null : ys[tac.y];
		if (cell == null) {
			/*
			 * Because, if the cell is affected; the color fov must have been computed here.
			 */
			assert false;
			return;
		}

		final HLightSource hsource = cell.getSource();
		switch (hsource.getLightSourceKind()) {
		case ANIMATE:
			final IAnimate source = (IAnimate) hsource;
			final MKind smk = source.getMonsterKind();
			switch (smk) {
			case TOTEM_FURY:
				walker.getAttributes().addContextualEffect(Effects.TOTEM_FURY_EFFECT);
				return;
			case TOTEM_SPEED:
			case TOTEM_TOUGHNESS:
				return;
			case BLACK_DRAGON:
			case BLACK_SPIDER:
			case BLUE_BABY_DRAGON:
			case BLUE_DRAGON:
			case CHAOS_DANCER:
			case CHAOS_DOG:
			case CHAOS_FAIRY:
			case GOBLIN:
			case GOBLIN_ASSASSIN:
			case GOBLIN_KING:
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GOBLIN_QUEEN:
			case GOLD_DRAGON:
			case GREEN_BABY_DRAGON:
			case GREEN_DRAGON:
			case KNIGHT:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case MOUNTAIN_TROLL:
			case MUD_GOLEM:
			case OGRE:
			case OGRE_SHAMAN:
			case ORC:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PINK_SPIDER:
			case PLAYER:
			case RAT:
			case RAT_LEADER:
			case RED_DRAGON:
			case SKELETON:
			case TROLL:
			case URUK_HAI:
			case WHITE_GHOST:
			case WHITE_SPIDER:
			case YOUNG_VAMPIRE:
				assert false : "Source of light on a totem-affecte cell isn't a totem: " + smk;
				return;
			}
			throw Exceptions.newUnmatchedISE(smk);
		}
		throw Exceptions.newUnmatchedISE(hsource.getLightSourceKind());
	}

}
