package com.hgames.core.world;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.lib.collection.set.Sets;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.fov.IFOVCell;
import com.hgames.rhogue.fov.ShadowCastingObjectFOV;
import com.hgames.rhogue.grid.Positioned;
import com.hgames.rhogue.lighting.ILightSource;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class WorldMap {

	private final Set<Coord> allowedPath;

	private final WorldMapCell[][] cells;

	private final ShadowCastingObjectFOV<WorldMapLightSource, WorldMapCell> fov;

	/** The player's point of view (in cells) */
	private final WorldMapLightSource pov;
	/** For {@link #fov} */
	private final List<WorldMapLightSource> povs;

	private static final int VIEW_DISTANCE = 4;

	/**
	 * @param allowedPath
	 *            Where the point of view is allowed to go
	 * @param width
	 *            The map's width
	 * @param height
	 *            The map's height
	 * @param wsave
	 */
	public WorldMap(HTitle<?> title, int width, int height, WorldSave wsave) {
		this.allowedPath = buildAllowedPath(title);
		if (!wsave.isPovInitialized()) {
			final Coord start = getPathStart(title);
			wsave.posx = start.x;
			wsave.posy = start.y;
		}
		assert wsave.isPovInitialized();
		final int povx = wsave.posx;
		final int povy = wsave.posy;
		if (allowedPath.contains(Coord.get(povx, povy))) {
			this.pov = new WorldMapLightSource(povx, povy);
		} else {
			Global.errLog(Tags.GAME,
					"Initial position (" + povx + "," + povy + ") should be in the allowed path (" + allowedPath + ")");
			if (allowedPath.isEmpty()) {
				Global.errLog(Tags.GAME, "Allowed path is empty, defaulting pov to (0,0)");
				this.pov = new WorldMapLightSource(0, 0);
			} else {
				final Coord fst = allowedPath.iterator().next();
				this.pov = new WorldMapLightSource(fst.x, fst.y);
			}
			assert false;
		}
		this.povs = Collections.singletonList(pov);
		this.cells = new WorldMapCell[width][height]; // not shallow
		/* Instances of WorldMapCell are built lazily */
		this.fov = new ShadowCastingObjectFOV<WorldMap.WorldMapLightSource, WorldMap.WorldMapCell>(createArrayBuilder(),
				cells) {
			@Override
			protected WorldMapCell buildCell() {
				return new WorldMapCell();
			}

			@Override
			protected double getResistance(int x, int y) {
				return 0.1;
			}
		};
		fov.computeFOV(povs); // Initialize it
	}

	public double getLight(int x, int y) {
		return fov.isValid(x, y) ? (cells[x][y] == null ? 0 : cells[x][y].light) : 0;
	}

	public final int getPovX() {
		return pov.getX();
	}

	public final int getPovY() {
		return pov.getY();
	}

	public boolean isKnown(int x, int y) {
		return fov.isValid(x, y) && cells[x][y] != null && cells[x][y].known;
	}

	/** @return Whether the move is valid */
	public boolean tryMove(Direction dir, boolean dry) {
		final Coord now = getPov();
		final Coord dest = translate(now, dir);
		if (allowedPath.contains(dest)) {
			if (!dry) {
				pov.povx = dest.x;
				pov.povy = dest.y;
				fov.computeFOV(povs);
			}
			return true;
		} else
			return false;
	}

	protected final Coord getPov() {
		return Coord.get(pov.getX(), pov.getY());
	}

	protected static Set<Coord> buildAllowedPath(HTitle<?> title) {
		switch (title.getKind()) {
		case DM:
			assert false;
			return Collections.emptySet();
		case RVE:
			final Set<Coord> result = Sets.newHashSet();
			Coord now = getPathStart(title);
			result.add(now);
			/* World map is bottom up (contrary to SquidLib) */
			now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
			result.add(now);
			now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
			result.add(now);
			now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
			result.add(now);
			/* At a crossroad */
			/* Left path */
			result.add(now.translate(Direction.LEFT));
			/* Right path */
			now = now.translate(Direction.RIGHT);
			result.add(now);
			now = now.translate(Direction.UP.deltaX, -Direction.UP.deltaY);
			result.add(now); // The first castle
			return result;
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

	protected static Coord getPathStart(HTitle<?> title) {
		switch (title.getKind()) {
		case DM:
			assert false;
			return null;
		case RVE:
			return Coord.get(11, 0);
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

	protected static Coord translate(Coord coord, Direction dir) {
		final int deltay = -dir.deltaY; /* World map is bottom up (contrary to SquidLib) */
		return coord.translate(dir.deltaX, deltay);
	}

	private static ArrayBuilder<WorldMapCell> createArrayBuilder() {
		return new ArrayBuilder<WorldMapCell>() {
			@Override
			public WorldMapCell[] build(int length) {
				return new WorldMapCell[length];
			}

			@Override
			public WorldMapCell[][] build(int w, int h, boolean shallow) {
				return shallow ? new WorldMapCell[w][] : new WorldMapCell[w][h];
			}

		};
	}

	private static final class WorldMapCell implements IFOVCell<WorldMapLightSource> {

		private boolean known = false;
		private double light = 0;

		@Override
		public void clear() {
			light = 0;
		}

		@Override
		public double getLighting() {
			return light;
		}

		@Override
		public boolean unionLight(WorldMapLightSource source, double v) {
			if (0 < v)
				this.known = true;
			if (light < v) {
				/* Take strongest source */
				this.light = v;
				return true;
			} else
				return false;
		}

	}

	private static final class WorldMapLightSource implements ILightSource, Positioned {

		protected int povx;
		protected int povy;

		protected WorldMapLightSource(int x, int y) {
			this.povx = x;
			this.povy = y;
		}

		@Override
		public boolean ensureCoord(int x, int y) {
			setX(x);
			setY(y);
			return true;
		}

		@Override
		public IColor getLightColor() {
			return Colors.WHITE;
		}

		@Override
		public int getLightIntensity() {
			return VIEW_DISTANCE;
		}

		@Override
		public int getX() {
			return povx;
		}

		@Override
		public int getY() {
			return povy;
		}

		@Override
		public boolean setX(int x) {
			this.povx = x;
			return true;
		}

		@Override
		public boolean setY(int y) {
			this.povy = y;
			return true;
		}

	}

}
