package com.hgames.core.level.draw;

import static com.hgames.core.gridelement.UnsafeMapCell.hasBuried;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Coords;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.Utils.Adjacency;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.color.IFGColorProvider.FGColorProviderKind;
import com.hgames.core.game.Game;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.team.Team;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 *            The type of colors
 */
public abstract class AbstractLayersDrawer<T> implements ILayersDrawer<T> {

	protected transient IPixelsDrawingConfiguration.Impl cellDrawingConfiguration;
	/** Fogs of war, by decreasing darkness */
	protected transient List<T> fows;
	protected int horizontalVisibleCells;
	protected Level<?, T> level;

	protected int verticalVisibleCells;

	private transient /* @Nullable */ T allyAwareColor;
	private transient /* @Nullable */ T enemyAwareColor;

	/**
	 * The index of the last bottom left cell that got drawn, map-wise. Indexes may
	 * not be valid w.r.t to the map (view port too décalé). Indexes are in SquidLib
	 * coordinates ((0,0) is the top left).
	 */
	private /* @Nullable */Coord lastBotLeftMapCellDrawn;
	/*
	 * A Set shared in-between calls to getLayersToDrawFor, as I suspect it's the
	 * one causing performance problem on gwt with telepathy.
	 */
	private transient Set<Coord> telepathyTriggers;

	/**
	 * @param c
	 * @param clamp
	 *            Whether the result must be clamped if outside the map.
	 * @return {@code c} in libgdx-coordinates i.e. where the bottom left cell is
	 *         (0,0). Still a cell coordinate though, not pixels.
	 */
	public/* @Nullable */Coord absoluteToAbsoluteGdx(Coord c, boolean clamp) {
		if (level == null)
			return null;
		final int width = level.getWidth();
		final int height = level.getHeight();
		int resultx = c.x;
		if (resultx < 0 || width <= resultx) {
			if (clamp)
				resultx = clampXCoordinate(resultx);
			else
				return null;
		}
		int resulty = (height - 1) - c.y;
		if (resultx < 0 || height <= resulty) {
			if (clamp)
				resulty = clampYCoordinate(resulty);
			else
				return null;
		}
		return Coord.get(resultx, resulty);
	}

	/**
	 * @param c
	 * @param clamp
	 *            If (@code c} should be clamped if outside the map.
	 * @return The PIXELS-coordinate corresponding to the SQUID CELL {@code c},
	 *         according to the portion of the map being shown now; in libgdx's
	 *         coordinates ((0,0) is bottom left). It may be negative if it is not
	 *         being shown now.
	 * 
	 *         <p>
	 *         Or {@code null} if unavailable.
	 *         <p>
	 */
	public/* @Nullable */Coord absoluteToGdxViewPort(SizeManager szm, final Coord c, boolean clamp) {
		Coord gdxc = absoluteToAbsoluteGdx(c, clamp);
		if (gdxc == null)
			return null;
		final Coord gdxbl = absoluteToAbsoluteGdx(getLastBotLeftCellMapDrawn(), clamp);
		if (gdxbl == null)
			return null;
		if (level == null)
			return null;

		final int width = level.getWidth();
		final int height = level.getHeight();

		int resultx = gdxc.x - gdxbl.x;
		if (resultx < 0 || width <= resultx) {
			if (clamp)
				resultx = clampXCoordinate(resultx);
			else
				return null;
		}

		int resulty = gdxc.y - gdxbl.y;
		if (resulty < 0 || height <= resulty) {
			if (clamp)
				resulty = clampYCoordinate(resulty);
			else
				return null;
		}

		return Coord.get(resultx * szm.cellPixelsWidth, resulty * szm.cellPixelsHeight);
	}

	/**
	 * @param c
	 * @return The coordinate corresponding to {@code c}, according to the portion
	 *         of the map being shown now; in SquidLib's coordinates ((0,0) is top
	 *         left). It may be negative if it is not being shown now.
	 * 
	 *         <p>
	 *         Or {@code null} if unavailable.
	 *         <p>
	 */
	public/* @Nullable */Coord absoluteToSquidMapViewPort(Coord c) {
		final Coord tl = getLastTopLeftCellMapDrawn();
		if (tl == null)
			return null;
		else {
			final int x = c.x - tl.x;
			final int y = (c.y - tl.y) - 1;
			return Coord.get(x, y);
		}
	}

	/** @return Whether the {@code absolute*} methods return something non null */
	public boolean canTranslateCoords() {
		return level != null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public final boolean draw(Game<?, T> game, DrawOptions opts, double perlinCounter) {
		if (level == null)
			return false;

		final ILevelFovService fovService = level.getFovService();
		final double[][] playersFOV = fovService == null ? null : fovService.getPlayersFOV();

		if (playersFOV == null) {
			Global.infoLog(Tags.RENDER, "Cannot put layers when FOV hasn't been computed yet. This is not a bug.");
			/* Sorry cannot do */
			return false;
		}

		final HColorCenter<T> colorCenter = level.getColorCenter();

		if (fows == null)
			fows = computeFows(colorCenter);

		final int width = horizontalVisibleCells;
		final int height = verticalVisibleCells;

		final int playerX = opts.pov.x;
		final int playerY = opts.pov.y;

		/* The most topLeft cell that is drawn */
		final int leftX = level.computeLeftX(playerX, horizontalVisibleCells);
		final int topY = level.computeTopY(playerY, verticalVisibleCells);

		assert 0 <= leftX && leftX + width <= level.getWidth();
		assert 0 <= topY && topY + height <= level.getHeight();

		final Coord lblSave = lastBotLeftMapCellDrawn;
		final Coord lbl = Coord.get(leftX, (topY + height) - 1);
		lastBotLeftMapCellDrawn = lbl;

		if (lblSave != null) {
			/* When an element is shifted to the right, deltax > 0 */
			final int deltax = lblSave.x - lbl.x;
			/* When an element is shifted to the top, deltay > 0 */
			final int deltay = lbl.y - lblSave.y;
			if (deltax != 0 || deltay != 0)
				notifyOfMapViewPortChange(game, deltax, deltay);
		}

		final IMapCell[][] stackedElements = level.grid.map;

		final Global global = game.getGlobal();

		final boolean omniscient = Global.OMNISCIENT;
		final boolean telepathic = opts.telepathic;
		// showBurieds turns awareness OFF
		final boolean aware = !opts.showBurieds && 0 < opts.awareness;

		final T transparent = colorCenter.getTransparent();
		final T knownUnseenFow = colorCenter.get(0, 0, 0, 220);

		T light;
		{
			/* @Nullable */
			IColor c = opts.getLighting(colorCenter, perlinCounter);
			light = c == null ? transparent : colorCenter.get(c);
		}

		if (telepathyTriggers != null)
			telepathyTriggers.clear();

		if (telepathic) {
			telepathyTriggers = new HashSet<>(16);
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					final int mapx = x + leftX;
					final int mapy = y + topY;
					if (stackedElements[mapx][mapy].telepathyTrigger() != null)
						telepathyTriggers.add(Coord.get(mapx, mapy));
				}
			}
		}

		if (cellDrawingConfiguration == null)
			cellDrawingConfiguration = new IPixelsDrawingConfiguration.Impl();
		cellDrawingConfiguration.blevel = game.getPlatformHandler().getPreferredBloodSpatterLevel();
		cellDrawingConfiguration.config = level.grid.config;
		cellDrawingConfiguration.phantom = level.phantom;
		cellDrawingConfiguration.showBurieds = opts.showBurieds;

		final boolean ascii = isAsciiOrTile();

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				cellDrawingConfiguration.ignoreWalker = false;
				final int mapx = x + leftX;
				assert mapx < level.getWidth();
				final int mapy = y + topY;
				assert mapy < level.getHeight();
				final boolean visible = 0 < playersFOV[mapx][mapy] || omniscient;
				assert opts.team == Team.PLAYER;
				final IMapCell mc = stackedElements[mapx][mapy];
				final boolean known = mc.seenByPlayer();
				final /* @Nullable */ Adjacency adjacency = telepathic
						? Utils.isAdjacent(telepathyTriggers, mapx, mapy, true)
						: null;
				final boolean telepathyVisible = adjacency != null;
				final boolean corpseVisible = opts.showBurieds && hasBuried(mc);
				/* @Nullable */IFGColorProvider icp = mc.getFGColorProvider(cellDrawingConfiguration);
				// In ascii only animates are aware visible. In pixels a lot more stuff is aware
				// affected as defined by the second argument of TileMachine::push(Tile, boolean)
				/**
				 * The call to Math.floor allows awareness 2 to apply in this scenario:
				 * 
				 * <code>
				 * ..#S
				 * .@#.
				 * </code>
				 */
				boolean awareVisible = aware && 
								       (int) Math.floor(Coords.distance(mapx, mapy, opts.pov.x, opts.pov.y))
								         <= opts.awareness;
				final boolean awareEnemyOrAlly = awareVisible && icp instanceof IAnimate &&
											     Team.PLAYER.adversaries(((IAnimate) icp).getTeam());
				// opts.showBurieds => !awareVisible
				assert !opts.showBurieds || !awareVisible;
				cellDrawingConfiguration.awareVisible = awareVisible;
				cellDrawingConfiguration.corpseVisible = corpseVisible;
				cellDrawingConfiguration.known = known;
				cellDrawingConfiguration.telepathyVisible = telepathyVisible;
				cellDrawingConfiguration.visible = visible;
				if (visible || known || telepathyVisible || awareVisible || corpseVisible) {
					cellDrawingConfiguration.ignoreWalker = !(visible || awareVisible || telepathyVisible);
					if (ascii) {
						icp = mc.getFGColorProvider(cellDrawingConfiguration);
						final T fow = visible ? chooseFOW(opts, mapx, mapy, playersFOV[mapx][mapy])
								: ((telepathyVisible || corpseVisible || awareVisible) ? transparent
										: (isStair(mapx, mapy) ? fows.get(fows.size() / 2) : knownUnseenFow));
						setLightsUnderFow(icp, global, mapx, mapy, x, y, visible, telepathyVisible, awareVisible,
								adjacency, transparent, opts, awareEnemyOrAlly);
						setForeground(cellDrawingConfiguration, mc, icp, x, y, visible, telepathyVisible, awareVisible,
								perlinCounter);
						setFow(x, y, fow);
						/* The background color */
						setBackground(x, y, level.backgroundColors[mapx][mapy]);
					} else {
						final boolean highlightIsOnButNotOnThisCell = opts.highlight != null
								&& !(opts.highlight.x == mapx && opts.highlight.y == mapy);
						setCell(x, y, mc, visible, telepathyVisible, awareVisible, corpseVisible,
								highlightIsOnButNotOnThisCell);
					}
					if (!omniscient && visible || known || telepathyVisible) {
						final boolean beforehand = stackedElements[mapx][mapy].recordSeenByPlayer();
						if (!beforehand) {
							game.getExtras().incrementScore(1);
							@SuppressWarnings("rawtypes")
							final Game g = game;
							level.getEventHandler().revealed(g, mc, mapx, mapy);
						}
					}
				} else {
					/* neither known nor seen element */
					setNeitherKnownNorSeen(x, y, awareVisible, awareEnemyOrAlly);
				}
				setLight(x, y, light);
			}
		}

		showPathDebug(game, opts);
		return true;
	}

	/**
	 * The index of the last bottom left cell that got drawn, map-wise. Indexes may
	 * not be valid w.r.t to the map (view port too décalé).
	 */
	public/* @Nullable */Coord getLastBotLeftCellMapDrawn() {
		return lastBotLeftMapCellDrawn;
	}

	public Coord getLastBotLeftMapCellDrawn() {
		return lastBotLeftMapCellDrawn;
	}

	/**
	 * The index of the last top left cell that got drawn, map-wise. Indexes may not
	 * be valid w.r.t to the map (view port too décalé).
	 */
	public/* @Nullable */Coord getLastTopLeftCellMapDrawn() {
		if (lastBotLeftMapCellDrawn == null)
			return null;
		else
			return Coord.get(lastBotLeftMapCellDrawn.x, lastBotLeftMapCellDrawn.y - verticalVisibleCells);
	}

	/**
	 * Method to call to erase colors computed before, that become erroneous when a
	 * filter becomes applied globally.
	 */
	@Override
	public void handleColorCenterChange() {
		this.enemyAwareColor = null;
		this.allyAwareColor = null;
	}

	/** @return Whether this is the ascii or tiles backend */
	public abstract boolean isAsciiOrTile();

	/** @param absolute A map coordinate
	 *  @return Whether it is shown now
	 */
	public boolean isVisible(Coord absolute) {
		final Coord vp = absoluteToSquidMapViewPort(absolute);
		return 0 <= vp.x && vp.x < horizontalVisibleCells
		    && 0 <= vp.y && vp.y < verticalVisibleCells;
	}

	@Override
	public void setLevelAndViewport(Level<?, T> level, int horizontalVisibleCells, int verticalVisibleCells) {
		if (this.level != level) notifyOfLevelChange();
		this.level = level;
		this.horizontalVisibleCells = horizontalVisibleCells;
		this.verticalVisibleCells = verticalVisibleCells;
	}

	protected T getAwarenessColor(boolean enemyOrAlly) {
		if (enemyOrAlly) {
			if (enemyAwareColor == null) {
				final int r = com.hgames.core.Colors.MESSAGES_REDISH.getRed();
				final int g = com.hgames.core.Colors.MESSAGES_REDISH.getGreen();
				final int b = com.hgames.core.Colors.MESSAGES_REDISH.getBlue();
				enemyAwareColor = level.getColorCenter().get(r, g, b, 110);
			}
			return enemyAwareColor;
		} else {
			if (allyAwareColor == null)
				allyAwareColor = level.getColorCenter().get(95, 195, 0, 100);
			return allyAwareColor;
		}
	}

	/** Method called when the level changes */
	protected void notifyOfLevelChange() {
		/* Subclassers may do something */
	}

	protected void notifyOfMapViewPortChange(Game<?, T> game, int deltax, int deltay) {
		game.notifyOfMapViewPortChange(deltax, deltay);
	}

	protected abstract void setBackground(int x, int y, T t);

	protected abstract void setCell(int x, int y, IMapCell mc, boolean visible, boolean telepathyVisible,
			boolean awareVisible, boolean corpseVisible, boolean highlightIsOnButNotOnThisCell);

	protected abstract void setFow(int x, int y, T t);

	protected abstract void setLight(int x, int y, T light);

	protected abstract void setLightUnderFow(int x, int y, T light);

	protected abstract void setLightUnderFowMean(Coord abs, T t);

	protected abstract void setNeitherKnownNorSeen(int x, int y, boolean awareVisible, boolean awareEnemyOrAlly);

	protected abstract void setSymbol(int x, int y, char sym, T t);

	// Only used for ASCII backend
	private T chooseFOW(DrawOptions opts, int x, int y, double d) {
		if (opts.highlight == null) {
			assert 0 <= d && d <= 1.0;
			if (d == 0.0) {
				/* No fog of war */
				return level.getColorCenter().getTransparent();
			} else {
				final int base = (int) Math.ceil(d * 10) - 1;
				final int[][] staticLights = level.grid.getStaticLighting();
				/* This computation is a key part of the vision */
				final int staticLight = staticLights[x][y] * 3;
				final double correction = staticLight;
				final int corrected = (int) Math.ceil(Math.min(9, base + correction));
				return fows.get(corrected);
			}
		} else {
			if (opts.highlight.x == x && opts.highlight.y == y)
				return level.getColorCenter().getTransparent();
			else {
				return fows.get(Math.min(fows.size() - 1, 2));
			}
		}
	}

	private int clampXCoordinate(int x) {
		assert level != null;

		final int width = level.getWidth();
		if (x < 0)
			return 0;
		else if (width <= x)
			return width - 1;
		else
			return x;
	}

	private int clampYCoordinate(int y) {
		assert level != null;

		final int height = level.getHeight();
		if (y < 0)
			return 0;
		else if (height <= y)
			return height - 1;
		else
			return y;
	}

	/** @return The color lighting at {@code (x, y)}, or null. */
	private /* @Nullable */ T getColorLighting(int mapx, int mapy) {
		final /* @Nullable */ T[][] colorLighting = level.grid.getColorLighting();
		if (colorLighting == null) {
			return null;
		} else {
			final T[] ys = colorLighting[mapx];
			if (ys == null)
				return null;
			else {
				final T dyn = ys[mapy];
				return dyn;
			}
		}
	}

	/** @return The light to use or null if it shouldn't be changed */
	private /* @Nullable */ T getLightsUnderFow(IFGColorProvider icp, Global global, boolean visible,
			boolean telepathyVisible, boolean awareVisible, Adjacency adjacency, T transparent, DrawOptions opts,
			boolean awareEnemyOrAlly) {
		if (!visible && (telepathyVisible || opts.showBurieds || awareVisible)) {
			assert adjacency != null || opts.showBurieds || awareVisible;
			if (!opts.perlin) {
				if (!telepathyVisible && awareVisible) {
					return getAwarenessColor(awareEnemyOrAlly);
				} else {
					final List<T> tlights = level.getColorCenter().getTelepathyLights();
					final int tlightsIdx;
					if (adjacency == Adjacency.EXACT || opts.showBurieds)
						tlightsIdx = 0;
					else
						tlightsIdx = 1 + global.detailRNG.nextInt(tlights.size() - 1);
					return tlights.get(tlightsIdx);
				}
			}
			/* else do not change it, otherwise it'd flicker */
			return null;
		} else {
			if (icp instanceof IAnimate) {
				final IColor luf = Animates.getLightUnderFow((IAnimate) icp);
				return luf == null ? transparent : level.getColorCenter().get(luf);
			} else
				return transparent;
		}
	}

	private boolean isStair(int x, int y) {
		if (level.exit.x == x && level.exit.y == y)
			return true;
		if (level.start.x == x && level.start.y == y)
			return true;
		return false;
	}

	private void setForeground(CellDrawingConfiguration cdc, IMapCell mc, /* @Nullable */ IFGColorProvider icp, int x,
			int y, boolean visible, boolean telepathyVisible, boolean awareVisible, double perlinCounter) {
		/*
		 * That's the element to draw if the player is seeing it. If he doesn't, we
		 * display if it is something that doesn't move, like a wall, a door, a tomb;
		 * etc. Hence the rogue does not remember the position of monsters under the
		 * fow, but he does for items, doors, tombs, etc.
		 * 
		 * We don't need to change the color accordingly, because if the element isn't
		 * visible, we use ' ' as the character hence the color won't show up.
		 */
		final char fgSym;
		if (visible || telepathyVisible || (mc.getMapCellKind() == MapCellKind.WALL && !awareVisible)) {
			cdc.ignoreWalker &= false;
			fgSym = mc.toDraw(cdc);
		} else if (awareVisible) {
			fgSym = ' ';
		} else {
			cdc.ignoreWalker |= true;
			fgSym = mc.toDraw(cdc);
		}
		final HColorCenter<T> colorCenter = level.getColorCenter();
		T symColor = colorCenter.getFGColor(icp);
		boolean perlin = false;
		if (icp != null) {
			final FGColorProviderKind fgck = icp.getFGColorProviderKind();
			if (fgck == FGColorProviderKind.FIRE)
				perlin |= true;
			else if (fgck == FGColorProviderKind.LIQUID_OR_PLANT) {
				if (mc instanceof IMapCell.Floor) {
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					assert floor.hasLiquidOrPlant();
					perlin |= floor.getLiquidOrPlant().kind == FloorTerrain.Kind.SHALLOW_WATER;
				} else
					assert false;
			}
		}
		if (perlin)
			/* Apply perlin noise */
			symColor = Utils.applyNoise(colorCenter, symColor, x, y, perlinCounter);
		setSymbol(x, y, fgSym, symColor);
	}

	/**
	 * @param icp
	 * @param global
	 * @param mapx
	 *            The absolute coordinate
	 * @param mapy
	 *            The absolute coordinate
	 * @param x
	 *            The viewport relative coordinate
	 * @param y
	 *            The viewport relative coordinate
	 * @param visible
	 * @param telepathyVisible
	 * @param awareVisible
	 * @param adjacency
	 * @param transparent
	 * @param opts
	 * @param awareEnemyOrAlly
	 */
	private void setLightsUnderFow(IFGColorProvider icp, Global global, int mapx, int mapy, int x, int y,
			boolean visible, boolean telepathyVisible, boolean awareVisible, Adjacency adjacency, T transparent,
			DrawOptions opts, boolean awareEnemyOrAlly) {
		final T color = getLightsUnderFow(icp, global, visible, telepathyVisible, awareVisible, adjacency, transparent,
				opts, awareEnemyOrAlly);
		if (color == null)
			/* Do not change it */
			return;

		final HColorCenter<T> hcc = level.getColorCenter();
		final T dyn = getColorLighting(mapx, mapy);
		final T toSet = dyn == null ? color : hcc.mean(color, dyn);
		setLightUnderFow(x, y, toSet);
	}

	private void showPathDebug(Game<?, T> game, DrawOptions opts) {
		if (!isAsciiOrTile())
			/* setLightUnderFowMean is not supported in pixels backend */
			return;
		if (opts.highlight == null)
			return;
		if (!Global.DEBUG)
			return;
		final IMapCell mc = level.getMapCellAt(opts.highlight);
		if (mc == null)
			return;
		final Object x = LevelUtils.getToDescribe(mc);
		if (!(x instanceof IAnimate))
			return;
		final IAnimate animate = (IAnimate) x;
		final Coord[] path = animate.getAI().getPathCopy();
		if (path == null)
			return;
		final HColorCenter<T> hcc = game.getColorCenter();
		if (hcc == null)
			return;
		for (Coord c : path) {
			final Coord abs = absoluteToSquidMapViewPort(c);
			if (abs == null)
				continue;
			setLightUnderFowMean(abs, hcc.get(0, 255, 0, 200));
		}
	}

	private static <T> List<T> computeFows(HColorCenter<T> hcc) {
		final List<T> result = new ArrayList<T>(10);
		{
			final int decrease = 20;
			final int r = 0;
			final int g = 0;
			final int b = 0;
			T prev = hcc.get(r, g, b, 200);
			result.add(prev);
			for (int i = 1; i < 10; i++) {
				final T next = hcc.get(r, g, b, hcc.getAlpha(prev) - decrease);
				result.add(next);
				prev = next;
			}
		}
		return result;
	}

}
