package com.hgames.core.world;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.fov.IFOVCell;
import com.hgames.rhogue.fov.ShadowCastingObjectFOV;
import com.hgames.rhogue.grid.Positioned;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.lighting.ILightSource;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public abstract class WorldMap<I extends ILevelIdentifier> {

	protected final HTitle<I> title;
	protected final WorldSave wsave;

	private final Set<Coord> allowedPath;

	private final WorldMapCell[][] cells;

	private final ShadowCastingObjectFOV<WorldMapLightSource, WorldMapCell> fov;

	/** The player's point of view (in cells) */
	private final WorldMapLightSource pov;
	/** For {@link #fov} */
	private final List<WorldMapLightSource> povs;

	protected final WorldMapUIService<I> ui;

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
	public WorldMap(HTitle<I> title, int width, int height, WorldSave wsave, Set<Coord> allowedPath,
			WorldMapUIService<I> ui) {
		this.title = title;
		this.wsave = wsave;
		this.allowedPath = allowedPath;
		this.ui = ui;
		if (!wsave.isPovInitialized()) {
			final Coord start = getPathStart();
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

			@Override
			protected boolean unionLight(WorldMapLightSource source, WorldMapCell cell, double v, int x, int y) {
				final boolean known = cell.known;
				if (!known && 0.0 < v)
					WorldMap.this.ui.knownCellsExtension(x, y);
				return super.unionLight(source, cell, v, x, y);
			}
		};
		fov.computeFOV(povs); // Initialize it
	}

	public Set<Coord> getAllowedPath() {
		return allowedPath;
	}

	@Deprecated
	public double getLight(int x, int y) {
		return fov.isValid(x, y) ? (cells[x][y] == null ? 0 : cells[x][y].light) : 0;
	}

	/**
	 * @param x
	 *            An absolute number of cells
	 * @param y
	 *            An absolute number of cells
	 * @return A tile or null
	 */
	public abstract /* @Nullable */ WorldTile getAdditionalFG(int x, int y);

	public final int getPovX() {
		return pov.getX();
	}

	public final int getPovY() {
		return pov.getY();
	}

	public boolean isKnown(int x, int y) {
		// No need to inspect #fov because it updates wsave on the fly, and
		// wsave in addition contain cells that were known in the previous session
		return wsave.isKnown(x, y);
	}

	/** @return Whether the move is valid */
	public boolean tryMove(Direction dir, boolean dry) {
		final Coord now = getPov();
		final Coord dest = bottomUpTranslate(now, dir);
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

	protected abstract Coord getPathStart();

	public static Coord bottomUpTranslate(Coord coord, Direction dir) {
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
