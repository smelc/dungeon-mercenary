package com.hgames.core.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.Effects;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.AnimateLightSourceKind;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.lighting.FOV;
import com.hgames.core.lighting.FOVCell;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.TotemKind;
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
public final class LevelFovService<T> implements ILevelFovService {

	private final Level<?, T> level;

	/** The last result of the computation of the player's fov */
	private transient double[][] playersFOV;

	LevelFovService(Level<?, T> level) {
		this.level = level;
	}

	@Override
	public void reinit(/* @Nullable */List<? extends IAnimate> players) {
		playersFOV = fovOf(players);
	}

	@Override
	public final boolean visibleByPlayersFOV(Coord c) {
		return visibleByPlayersFOV(c.x, c.y);
	}

	@Override
	public final boolean visibleByPlayersFOV(int x, int y) {
		if (playersFOV == null)
			/* No player in this level */
			return false;
		else
			return DungeonUtility.inLevel(playersFOV, x, y) ? 0 < playersFOV[x][y] : false;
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
	public void refreshLightConsequences(IAnimate animate, Coord dest) {
		clearLightConsequences(animate);
		updateLightConsequences(dest, animate);
	}

	@Override
	public void requestColorLightsUpdate(IGame<?, ?> game, IAnimate ae) {
		level.extras.colorLightingUpToDate &= false;
		/* Update color lighting */
		updateLights(game.getGlobal().getPool());

		/* Update consequences of color lighting */
		clearAndUpdateLightConsequences(game.getPlayerService().getPlayers(true));
		clearAndUpdateLightConsequences(level.getMonsters());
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
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}
	}

	private void clearAndUpdateLightConsequences(Collection<? extends IAnimate> aes) {
		if (aes.isEmpty())
			/* Avoid allocating the iterator */
			return;
		for (IAnimate ae : aes) {
			clearLightConsequences(ae);
			updateLightConsequences(ae.toCoord(), ae);
		}
	}

	private void clearLightConsequences(IAnimate ae) {
		final Attributes attrs = ae.getAttributes();
		if (attrs == null)
			/* Nothing to do */
			return;
		for (EffectKind kind : EffectKind.LIGHT_INDUCED_EFFECTS)
			attrs.removeEffect(kind);
	}

	/**
	 * Updates the effect of totems on {@code dest}, where {@code walker} goes.
	 * 
	 * @param dest
	 *            The cell where {@code walker} is going.
	 * @param walker
	 */
	private void updateLightConsequences(Coord dest, IAnimate walker) {
		assert walker != null : "Useless call to updateTotemConsequences";

		final FOV<?> colorFOV = level.grid.getColorFOV();
		if (colorFOV == null) {
			assert false;
			return;
		}
		final FOVCell[][] fov = colorFOV.getFOV();
		if (fov == null)
			return;
		if (fov.length <= dest.x) {
			assert false;
			return;
		}
		final FOVCell[] ys = fov[dest.x];
		if (ys == null)
			return;
		if (ys.length <= dest.y) {
			assert false;
			return;
		}
		final FOVCell cell = ys[dest.y];
		if (cell == null)
			return;

		/* Source lighting up the cell where {@code walker} is going. */
		final HLightSource hsource = cell.getSource();
		if (hsource == null)
			return;

		switch (hsource.getLightSourceKind()) {
		case ANIMATE:
			final IAnimate source = (IAnimate) hsource;
			final MKind smk = source.getMonsterKind();
			final AnimateLightSourceKind alsk = smk.getLightSourceKind();
			if (alsk == null) {
				Global.errLog(Tags.GAME,
						"Expected " + smk + " to have an associated " + AnimateLightSourceKind.class.getSimpleName());
				return;
			}
			switch (alsk) {
			case PINK_ARCHER:
			case LICH:
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
				TotemKind tk = smk.toTotemKind();
				if (tk == null) {
					assert alsk == AnimateLightSourceKind.PINK_ARCHER || alsk == AnimateLightSourceKind.LICH;
					tk = TotemKind.SLOWNESS;
				}
				assert tk != null;
				final boolean positive = tk.isPositive();
				if (positive && source.getTeam().adversaries(walker.getTeam()))
					/* To be affected by a positive totem, you need to be in its team */
					return;
				if (!positive && source.getTeam().allies(walker.getTeam(), true))
					/* To be affected by a negative totem, you need to be its enemy */
					return;
				final MKind mk = walker.getMonsterKind();
				if ((mk.toTotemKind() == tk) || (mk == MKind.PINK_ARCHER && tk == TotemKind.SLOWNESS))
					/* A totem is unaffected by its own kind of effect */
					return;
				switch (tk) {
				case FURY:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_FURY_EFFECT);
					return;
				case REGENERATION:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_REGENERATION_EFFECT);
					return;
				case SLOWNESS:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_SLOWNESS_EFFECT);
					return;
				case HASTE:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_HASTE_EFFECT);
					return;
				case TOUGHNESS:
					walker.getAttributes().addContextualEffect(Effects.TOTEM_TOUGHNESS_EFFECT);
					return;
				}
				throw Exceptions.newUnmatchedISE(tk);
			case MASTER_OF_RATS:
				if (source.getTeam().allies(walker.getTeam(), true))
					walker.getAttributes().addContextualEffect(Effects.MASTER_OF_RATS_POISONOUS_EFFECT);
				return;
			}
			throw Exceptions.newUnmatchedISE(smk);
		}
		throw Exceptions.newUnmatchedISE(hsource.getLightSourceKind());
	}

}
