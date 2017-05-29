package com.hgames.core.dm.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.ItemOrTrap;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.game.IGame;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.grid.ILevelColors;
import com.hgames.core.dm.grid.ILevelColors.Layer;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.gridelement.IMapCell.Wall;
import com.hgames.core.dm.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.dm.gridelement.floor.FloorTerrain;
import com.hgames.core.dm.gridelement.wall.Altar;
import com.hgames.core.dm.gridelement.wall.Altar.AltarKind;
import com.hgames.core.dm.gridelement.wall.Bookshelf;
import com.hgames.core.dm.gridelement.wall.Chest;
import com.hgames.core.dm.gridelement.wall.Forge;
import com.hgames.core.dm.gridelement.wall.ForgeKind;
import com.hgames.core.dm.gridelement.wall.ItemOnRack;
import com.hgames.core.dm.gridelement.wall.Stair;
import com.hgames.core.dm.gridelement.wall.Stair.StairKind;
import com.hgames.core.dm.gridelement.wall.Torch;
import com.hgames.core.dm.gridelement.wall.VanillaWall;
import com.hgames.core.dm.item.IItemGenerator;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.MapGenerator.RawMap;
import com.hgames.core.dm.pool.HPool;
import com.hgames.lib.collection.iterable.Iterables;
import com.hgames.rhogue.generation.ForwardingBoundedIterator;
import com.hgames.rhogue.generation.RandomStartMapIterator;
import com.hgames.rhogue.grid.Positioned;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterator;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Lighter {@link LevelPlacement}. Methods that use a fallback (such as
 * {@link PlacementFallbackStrategies}) are better placed in
 * {@link LevelPlacement}.
 * 
 * @author smelC
 */
public class LightLevelPlacement {

	protected final Level<?> level;

	protected final RNG stable;
	protected final RNG detail;

	protected final int width;
	protected final int height;

	public LightLevelPlacement(IGame<?> game, Level<?> level) {
		this(level, game.getStableRNG(), game.getGlobal().detailRNG);
	}

	public LightLevelPlacement(Level<?> level, RNG stable, RNG detail) {
		this.level = level;

		this.stable = stable;
		this.detail = detail;

		this.width = level.grid.map.length;
		this.height = width == 0 ? 0 : level.grid.map[0].length;
	}

	/**
	 * This method can remove torches.
	 */
	@Deprecated
	boolean placeStartingRack(LevelGenerator lg, RNG stable, IItemGenerator iig) {
		if (level.start == null)
			/* Cannot place rack */
			return false;

		final EnumSet<RawMapSymbol> rmss = EnumSet.noneOf(RawMapSymbol.class);
		for (RawMapSymbol rms : RawMapSymbol.values()) {
			switch (rms) {
			case FLOOR:
			case GRASS:
			case HIGH_GRASS:
				rmss.add(rms);
				continue;
			case CHASM:
			case DOOR:
			case SHALLOW_WATER:
			case STAIR_DOWN:
			case STAIR_UP:
			case WALL:
			case DEEP_WATER:
				continue;
			}
			throw Utils.newUnmatchedISE(rms);
		}

		final IMapCell[][] map = level.grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final SquidIterator gi = new SquidIterators.VerticalUp(level.start, width, height);
		int rackSize = 3;
		while (0 < rackSize) {
			if (placeStartingRack0(gi, iig, rmss, rackSize, true))
				return true;
			rackSize--;
		}
		return false;
	}

	@Deprecated
	private boolean placeStartingRack0(Iterator<Coord> it, IItemGenerator iig, EnumSet<RawMapSymbol> rmss,
			int rackSize, boolean tryRight) {
		if (rackSize == 0)
			return false;
		final Coord[] candidates = new Coord[rackSize];

		final IMapCell[][] map = level.grid.map;

		outer: while (it.hasNext()) {
			final Coord next = it.next();
			final IMapCell mc = map[next.x][next.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				continue;
			case WALL:
				/* We found the center of the (candidate) rack */
				candidates[0] = next;
				if (1 < rackSize)
					candidates[1] = next.translate(Direction.RIGHT);
				if (2 < rackSize)
					candidates[2] = next.translate(Direction.LEFT);
				for (int i = 0; i < rackSize; i++) {
					if (!placeStartingRack1(candidates[i], true, rmss, iig)) {
						if (tryRight) {
							if (placeStartingRack0(
									new SquidIterators.Right(candidates[1].x, candidates[1].y, width, height),
									iig, rmss, rackSize, false)) {
								return true;
							}
						}

						continue outer;
					}
				}
				/* Can place */
				for (int i = 0; i < rackSize; i++) {
					boolean placed = placeStartingRack1(candidates[i], false, rmss, iig);
					assert placed;
				}
				return true;
			}
		}

		return false;
	}

	@Deprecated
	private boolean placeStartingRack1(Coord c, boolean dry, EnumSet<RawMapSymbol> adjacentMustTo,
			IItemGenerator iig) {
		if (!level.grid.isInGrid(c))
			return false;

		final IMapCell mc = level.grid.map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall w = (IMapCell.Wall) level.grid.map[c.x][c.y];
			if (!isAdjacentTo(level.rawMap, c.x, c.y, adjacentMustTo))
				return false;
			if (!isReachableFromMove(true, c, true, false))
				return false;
			switch (w.getWallKind()) {
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case STAIR:
			case ITEM_ON_RACK:
				return false;
			case VANILLA:
			case TORCH:
				/* Can do */
				if (dry)
					return true;
				else {
					final Collection<Item> weapons = iig.getItemsForRack(stable, level.depth, 1);
					if (weapons.isEmpty())
						return false;
					else {
						final Item first = Utils.getFirst(weapons);
						if (first == null)
							return false;
						else {
							if (Global.DEBUG)
								Global.infoLog(SquidTags.GENERATION,
										"Placed an item on rack: " + first + " (at " + c.x + "," + c.y + ")");
							final IMapCell rack = new ItemOnRack(c.x, c.y, first);
							assert !level.floors.contains(c);
							level.set(c.x, c.y, rack);
							return true;
						}
					}
				}
			}
			throw Utils.newUnmatchedISE(w.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param c
	 * @param dry
	 * @return null if there's a chasm already at {@code c}.
	 */
	public Boolean placeChasm(Coord c, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c.x, c.y);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
			return null;
		case FLOOR:
		case WALL:
			if (!dry)
				level.set(c.x, c.y, new IMapCell.Chasm(null));
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * Also see {@link LevelExtras} and {@link LevelPlacement}.
	 * 
	 * @return Whether the barrel could be placed. <b>It is the caller's
	 *         responsibility to honor {@link PlacementResult#FALLEN}.</b>
	 */
	public PlacementResult placeBarrel(/* @Nullable */ Collection<Coord> mandatoryPath, Coord c,
			BarrelKind bk, boolean allowFalling, boolean dry) {
		assert bk != null;
		if (!DungeonUtility.inLevel(level.grid.map, c))
			return PlacementResult.NOT_PLACED;
		if (mandatoryPath != null && mandatoryPath.contains(c))
			return PlacementResult.NOT_PLACED;
		final IMapCell sge = level.grid.map[c.x][c.y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			if (stack.getOnFloor() != null)
				return PlacementResult.NOT_PLACED;
			assert stack.getWalker() == null;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (stack.hasAttribute(fa)) {
					switch (fa) {
					case BARREL:
					case DOOR:
					case ITEM:
					case ON_FIRE:
						return PlacementResult.NOT_PLACED;
					case TRAP:
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}
			return placeBarrelAt(stack, c, bk, dry) ? PlacementResult.PLACED : PlacementResult.NOT_PLACED;
		case CHASM:
			return allowFalling ? PlacementResult.FALLEN : PlacementResult.NOT_PLACED;
		case WALL:
			return PlacementResult.NOT_PLACED;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	/** Place a barrel, forbidding it to fall. */
	public boolean placeBarrel(/* @Nullable */ Collection<Coord> mandatoryPath, Coord c, BarrelKind bk,
			boolean dry) {
		final PlacementResult res = placeBarrel(mandatoryPath, c, bk, false, dry);
		switch (res) {
		case FALLEN:
			assert false;
			return false;
		case NOT_PLACED:
			return false;
		case PLACED:
			return true;
		}
		throw Utils.newUnmatchedISE(res);
	}

	public int placeBarrels(/* @Nullable */ Collection<Coord> mandatoryPath, Coord center, BarrelKind bk,
			int howMany, boolean dry) {
		int placed = 0;
		placed += placeBarrel(mandatoryPath, center, bk, dry) ? 1 : 0;
		if (placed == 0)
			/* Cannot place center, do not try to place the rest */
			return placed;
		for (int i = 1; i < howMany; i++)
			placed += level.extras.addBarrelCloseTo(stable, detail, bk, center, dry) ? 1 : 0;
		return placed;
	}

	protected boolean placeBarrelAt(IMapCell.Floor f, Coord c, BarrelKind bk, boolean dry) {
		if (isAcceptableForBarrelPlacement(f.getLiquidOrPlant())) {
			if (!dry) {
				assert !f.hasBarrel();
				f.setBarrelKind(bk);
				if (Global.DEBUG)
					Global.log(SquidTags.GENERATION, "Placed a " + bk + " barrel at " + c.x + "," + c.y,
							false);
			}
			return true;
		} else
			return false;
	}

	private boolean isAcceptableForBarrelPlacement(FloorTerrain lop) {
		if (lop == null)
			return true;
		switch (lop.kind) {
		case BENCH:
		case CHASM_NEIGHBOR:
		case GRASS:
		case HIGH_GRASS:
		case GRAVAS:
		case MUD:
			return true;
		case LAVA:
		case SHALLOW_WATER:
		case TOMB:
		case DEEP_WATER:
			return false;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	/**
	 * Also see {@link LevelExtras} and {@link LevelPlacement}.
	 * 
	 * @param item
	 *            The item to put, or {@code null} (only allowed if {@code dry}
	 *            holds).
	 * @return Whether the item could be placed. <b>It is the caller's
	 *         responsibility to honor {@link PlacementResult#FALLEN}.</b>
	 */
	public PlacementResult placeItem(Coord c, /* @Nullable */ Item item, boolean allowFalling, boolean dry) {
		assert item != null || dry;
		final IMapCell[][] map = level.grid.map;
		final IMapCell mc = map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
			return allowFalling ? PlacementResult.FALLEN : PlacementResult.NOT_PLACED;
		case WALL:
			return PlacementResult.NOT_PLACED;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.getOnFloor() != null)
				return PlacementResult.NOT_PLACED;
			if (isAcceptableForItemPlacement(floor.getLiquidOrPlant())) {
				if (!dry) {
					floor.add(null, item, null);
					level.grid.update(c.x, c.y);
					if (item instanceof Positioned) {
						/* For activated bombs */
						final Positioned positioned = (Positioned) item;
						positioned.setX(c.x);
						positioned.setY(c.y);
					}
					Global.logIfDebug(SquidTags.GENERATION, "Placed a " + item + " at " + c, false);
				}
				return PlacementResult.PLACED;
			} else
				return PlacementResult.NOT_PLACED;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/** Place an item, forbidding it to fall. */
	public boolean placeItem(Coord c, /* @Nullable */ Item item, boolean dry) {
		final PlacementResult res = placeItem(c, item, false, dry);
		switch (res) {
		case FALLEN:
			assert false;
			return false;
		case NOT_PLACED:
			return false;
		case PLACED:
			return true;
		}
		throw Utils.newUnmatchedISE(res);
	}

	/**
	 * @param item
	 *            The item to put, or {@code null} (only allowed if {@code dry}
	 *            holds).
	 * @return Whether the item could be placed.
	 */
	public /* @Nullable */ Coord placeItem(Zone zone, /* @Nullable */ Item item, boolean dry) {
		for (Coord c : zone) {
			final PlacementResult res = placeItem(c, item, false, dry);
			switch (res) {
			case FALLEN:
				assert false;
				continue;
			case NOT_PLACED:
				continue;
			case PLACED:
				return c;
			}
			throw Utils.newUnmatchedISE(res);
		}
		return null;
	}

	/** @return Whether the items could be placed. */
	public boolean placeItems(/* @Nullable */ HPool pool, Zone zone, List<? extends Item> items,
			boolean dry) {
		/*
		 * If 'dry' is false, no need to keep track of consumed spots, the Level
		 * does it
		 */
		final HashSet<Coord> consumeds = dry ? (pool == null ? new HashSet<Coord>() : pool.obtainSC()) : null;
		final int nbi = items.size();
		nextItem: for (int i = 0; i < nbi; i++) {
			final Item item = items.get(i);
			for (Coord c : zone) {
				if (consumeds != null && consumeds.contains(c))
					continue;
				final PlacementResult pres = placeItem(c, item, false, dry);
				switch (pres) {
				case FALLEN:
					assert false;
					continue;
				case NOT_PLACED:
					continue;
				case PLACED:
					if (consumeds != null)
						consumeds.add(c);
					continue nextItem;
				}
				throw Utils.newUnmatchedISE(pres);
			}
			return false;
		}
		if (pool != null && consumeds != null)
			pool.freeSC(consumeds);
		return true;
	}

	/**
	 * @param zone
	 *            The zoen to iterate over.
	 * @return The number of items removed.
	 */
	public int removeItems(Zone zone, boolean dry) {
		final List<Coord> all = zone.getAll();
		final int sz = all.size();
		int result = 0;
		for (int i = 0; i < sz; i++) {
			final Coord c = all.get(i);
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final ItemOrTrap iot = floor.getOnFloor();
				if (iot != null && iot.isItem()) {
					if (!dry)
						floor.remove(false, true, false);
					result++;
				}
				continue;
			}
		}
		return result;
	}

	private boolean isAcceptableForItemPlacement(FloorTerrain lop) {
		if (lop == null)
			return true;
		switch (lop.kind) {
		case BENCH:
		case GRASS:
		case HIGH_GRASS:
		case GRAVAS:
		case CHASM_NEIGHBOR:
		case MUD:
			return true;
		case LAVA:
		case SHALLOW_WATER:
		case TOMB:
		case DEEP_WATER:
			return false;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	/**
	 * @param living
	 *            Can only be null when dry is true.
	 * @param c
	 * @param dry
	 */
	public boolean placeCorpse(/* @Nullable */ IAnimate living, Coord c, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		if (!mc.canPutAnimate(true, false, false, true))
			return false;
		/*
		 * It is important to place a living monster, because StepEffect and
		 * RaiseEngravedMonsterEvent relies on that to avoid raising monsters
		 * that aren't in cemeteries.
		 */
		if (!dry) {
			assert living != null;
			if (living == null)
				return false;
			assert !living.isDead();
			level.setWalkerOrEngraved(level.grid, c, living, true, false);
		}
		return true;
	}

	private boolean isReachableFromMove(boolean initial, Coord c, boolean cardinalOnly, boolean flying) {
		for (Direction d : cardinalOnly ? Direction.CARDINALS : Direction.DIAGONALS) {
			final Coord close = c.translate(d);
			if (!level.grid.isInGrid(close))
				continue;
			final IMapCell mc = level.grid.map[close.x][close.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				if (!flying)
					return false;
				//$FALL-THROUGH$
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) mc;
				if (stack.canPutAnimate(initial, false, flying, false))
					return true;
				continue;
			case WALL:
				continue;
			}
		}
		return false;
	}

	/** Don't go crazy on this method. */
	public List<Coord> getAltarsPlacementIterable(AltarAffectedPerlinCells.PatternKind pk, int bound) {
		final Queue<Coord> mandatoryPath = level.getPathBetweenWalls(level.start.x, level.start.y,
				level.exit.x, level.exit.y);
		if (mandatoryPath == null) {
			Global.errLog(Tags.GAME, "Path between stairs cannot be found");
			assert false;
			return Collections.emptyList();
		}
		final Set<Coord> mPathSet = Utils.toHashSet(mandatoryPath);
		final RawMap gmap = new RawMap(level.rawMap, mPathSet);

		List<Coord> result = null;

		int i = 0;

		for (Rectangle room : gmap.getRectangleRooms()) {
			if (bound <= i)
				break;
			i++;

			final Coord center = Rectangle.Utils.center(room);
			if (isValidAltarCenter(gmap, pk, center)) {
				if (result == null)
					result = new ArrayList<Coord>();
				result.add(center);
			}
		}

		return result == null ? Collections.<Coord> emptyList() : result;
	}

	public boolean placeAltar(Coord center, AltarAffectedPerlinCells.PatternKind pk, AltarKind ak,
			boolean active, boolean dry) {
		if (!isValidAltarCenterOrNeighbor(center, true))
			return false;
		for (Direction out : Direction.OUTWARDS) {
			final Coord neighbor = center.translate(out);
			if (!isValidAltarCenterOrNeighbor(neighbor, false))
				return false;
		}

		final Altar altar = new Altar(ak, active);
		final AltarAffectedPerlinCells aapc = new AltarAffectedPerlinCells(pk, center, altar);
		for (AltarAffectedPerlinCells hereAlready : level.altarAffectedPerlinCells) {
			final Set<Coord> cellsAffectedAlready = hereAlready.getAffectedCells();
			for (Coord candidate : aapc.getAffectedCells())
				if (cellsAffectedAlready.contains(candidate))
					/*
					 * Let's try another pattern. This cell is for another altar
					 * already.
					 */
					return false;
		}
		/* We're good to go */
		if (!dry) {
			level.set(center.x, center.y, altar);
			Global.logIfDebug(SquidTags.GENERATION, "Placed altar: " + aapc, false);
			level.altarAffectedPerlinCells.add(aapc);
			level.perlinAffectedCells.addAll(aapc.getAffectedCells());
		}
		return true;
	}

	public Iterable<Coord> getBookshelfPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	public boolean placeBookshelf(int x, int y, /* @Nullable */ Item item, boolean dry) {
		if (!isCardinallyAccessibleAndObstaclesFree(x, y))
			return false;
		return placeBookshelfAt(x, y, item, dry);
	}

	public Iterable<Coord> getChestPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	/**
	 * This method makes {@link Level#floors} shrink when returning true if
	 * {@code dry} isn't set.
	 */
	public boolean placeChest(Coord walkable, /* @Nullable */ Item item, boolean dry) {
		final IMapCell mc = level.grid.map[walkable.x][walkable.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
			return false;
		case FLOOR:
			final Floor f = (Floor) mc;
			if (f.hasAnyAttribute())
				return false;
			final FloorTerrain terrain = f.getLiquidOrPlant();
			if (terrain != null) {
				switch (terrain.kind) {
				case BENCH:
				case CHASM_NEIGHBOR:
				case GRAVAS:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
				case DEEP_WATER:
					return false;
				case HIGH_GRASS:
				case GRASS:
					break;
				}
			}
			break;
		case WALL:
			return false;
		}

		int nbWalls = 0;
		int nbEmpties = 0;

		/* Chests are placed closed to walls */
		/*
		 * This double loop is a bit weird (how could I come up with that
		 * seriously ?), but it works well. Do not change it carelessly.
		 */
		for (Direction d : Direction.CARDINALS) {
			final Coord c = walkable.translate(d);
			if (level.grid.isInGrid(c)
					&& level.grid.map[c.x][c.y].getMapCellKind() == IMapCell.MapCellKind.WALL) {
				for (Direction dir : Direction.values()) {
					final Coord aroundChest = c.translate(dir);
					if (!level.grid.isInGrid(aroundChest))
						continue;
					final IMapCell neighbor = level.grid.map[aroundChest.x][aroundChest.y];
					switch (neighbor.getMapCellKind()) {
					case CHASM:
						/* Do not place chest next to those */
						return false;
					case FLOOR:
						final Floor f = (Floor) neighbor;
						if (f.hasAnyAttribute())
							/* Do not place chest next to those */
							return false;
						final FloorTerrain terrain = f.getLiquidOrPlant();
						if (terrain == null || terrain.kind == FloorTerrain.Kind.GRASS)
							nbEmpties++;
						continue;
					case WALL:
						final Wall w = (Wall) neighbor;
						switch (w.getWallKind()) {
						case ALTAR:
						case BOOKSHELF:
						case CHEST:
						case FORGE:
						case ITEM_ON_RACK:
						case STAIR:
						case TORCH:
							/* Do not place chest next to those */
							return false;
						case VANILLA:
							nbWalls++;
							continue;
						}
						throw Utils.newUnmatchedISE(w.getWallKind());
					}
					assert false;
				}
			}
		}

		if (3 < nbWalls || nbEmpties <= 4) {
			/* We might block some path */
			return false;
		}

		/* Found a spot */
		return placeChest0(walkable.x, walkable.y, item, dry);
	}

	public Iterable<Coord> getStairPlacementIterable(boolean upOrDown, int bound) {
		return getRandomStartMapIterator(bound);
	}

	public boolean placeStair(int x, int y, boolean upOrDown, boolean dry) {
		if (!level.grid.isInGrid(x, y))
			return false;
		final IMapCell where = level.getMapCellAt(x, y);
		switch (where.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) where;
			if (wall.getWallKind() != WallKind.VANILLA)
				return false;
			break;
		}

		if (!isCardinallyAccessibleAndObstaclesFree(x, y))
			return false;

		final Coord other = upOrDown ? level.exit : level.start;
		if (level.getPathBetweenWalls(x, y, other.x, other.y) == null)
			return false;

		if (!dry) {
			final Coord chosen = Coord.get(x, y);
			if (upOrDown)
				level.start = chosen;
			else
				level.exit = chosen;
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION,
						"Placing " + (upOrDown ? "up" : "down") + " stair at " + chosen);
			assert !level.floors.contains(chosen);
			level.set(chosen.x, chosen.y, new Stair(StairKind.of(upOrDown, level.depth)));
		}

		return true;
	}

	public boolean placeForge(ForgeKind fk, /* @Nullable */ Integer nbCharges, boolean dry) {
		int roll = 0;
		for (Coord cell : getForgePlacementIterable(64)) {
			final boolean placed = placeForge(cell.x, cell.y, fk, nbCharges, dry);
			if (placed)
				return true;
			roll++;
		}

		Global.log(SquidTags.GENERATION, "Could not place " + fk + " after " + roll + "trials.", false);
		return false;
	}

	public Iterable<Coord> getForgePlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	/**
	 * @param nbCharges
	 *            The number of charges, or null to use {@code fk}.
	 */
	public boolean placeForge(int x, int y, ForgeKind fk, Integer nbCharges, boolean dry) {
		final IMapCell sge = level.grid.map[x][y];
		switch (sge.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final Wall wall = (Wall) sge;
			switch (wall.getWallKind()) {
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case STAIR:
			case ITEM_ON_RACK:
			case TORCH:
				return false;
			case VANILLA:
				/*
				 * Now check that there's has an easily accessible neighbor cell
				 */
				for (Direction d : Direction.CARDINALS) {
					final Coord neighborc = Coord.get(x + d.deltaX, y + d.deltaY);
					if (!DungeonUtility.inLevel(level.grid.map, neighborc))
						continue;
					final IMapCell neighborge = level.grid.map[neighborc.x][neighborc.y];
					switch (neighborge.getMapCellKind()) {
					case CHASM:
					case WALL:
						continue;
					case FLOOR:
						/* Found an acceptable neighbor */
						final Floor f = (Floor) neighborge;
						if (f.hasAnyAttribute())
							continue;
						if (isAcceptableForgeNeighbor(f.getLiquidOrPlant())) {
							if (!dry) {
								final IMapCell.Wall novel = new Forge(fk, nbCharges);
								final Coord c = Coord.get(x, y);
								assert !level.floors.contains(c);
								level.set(x, y, novel);
							}
							return true;
						} else
							continue;
						/* Inaccessible */
					}
					throw Utils.newUnmatchedMapCellKind(neighborge);
				}
				return false;
			}
			throw Utils.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	public Iterable<Coord> getItemOnRackPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	public boolean placeItemOnRack(int x, int y, /* @Nullable */ Item item, boolean center, boolean dry) {
		final Coord c = Coord.get(x, y);
		if (!isValidItemOnRack(c))
			return false;
		if (center) {
			final Boolean verticalOrHorizontal;
			if (isValidItemOnRack(c.translate(Direction.UP))
					&& isValidItemOnRack(c.translate(Direction.DOWN)))
				verticalOrHorizontal = true;
			else if (isValidItemOnRack(c.translate(Direction.RIGHT))
					&& isValidItemOnRack(c.translate(Direction.LEFT)))
				verticalOrHorizontal = false;
			else
				verticalOrHorizontal = null;
			if (verticalOrHorizontal == null)
				return false;
		}
		if (!dry) {
			final ItemOnRack itemOnRack = new ItemOnRack(x, y, item);
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Placing a rack at " + x + "," + y);
			assert !level.floors.contains(c);
			level.set(x, y, itemOnRack);
		}
		return true;
	}

	public Iterable<Coord> getTorchPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	public boolean placeTorch(int x, int y, boolean isLit, boolean dry) {
		final IMapCell mc = level.getMapCellAt(x, y);
		if (mc == null)
			return false;
		if (!acceptTorch(mc))
			return false;

		/* Not all neighbors must be water, nor walls, nor waters */
		for (Direction dir : Direction.CARDINALS) {
			final IMapCell mc_ = level.getMapCellAt(x + dir.deltaX, y + dir.deltaY);
			if (mc_ == null)
				continue;
			switch (mc_.getMapCellKind()) {
			case WALL:
			case CHASM:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc_;
				final FloorTerrain lop = floor.getLiquidOrPlant();
				if (lop == null) {
					if (!dry)
						placeTorch(x, y, isLit);
					return true;
				} else {
					switch (lop.kind) {
					case SHALLOW_WATER:
					case DEEP_WATER:
						continue;
					case CHASM_NEIGHBOR:
					case BENCH:
					case GRASS:
					case GRAVAS:
					case HIGH_GRASS:
					case LAVA:
					case MUD:
					case TOMB: {
						if (!dry)
							placeTorch(x, y, isLit);
						return true;
					}
					}
					throw Utils.newUnmatchedISE(lop.kind);
				}
			}
			throw Utils.newUnmatchedMapCellKind(mc_);
		}
		return false;
	}

	public Iterable<Coord> getVanillaWallPlacementIterable() {
		return level.floors == null ? level.floors : getRandomStartMapIterator(128);
	}

	public boolean placeVanillaWall(Collection<Coord> mandatoryPath, /* @Nullable */ RNG detail, int x, int y,
			boolean dry) {
		final IMapCell mc = level.getMapCellAt(x, y);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAnyAttribute())
				return false;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null) {
				switch (lop.kind) {
				case DEEP_WATER:
				case LAVA:
				case SHALLOW_WATER:
					return false;
				case BENCH:
				case CHASM_NEIGHBOR:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
				case MUD:
				case TOMB:
					break;
				}
			}
			final Coord c = Coord.get(x, y);
			if (mandatoryPath.contains(c))
				return false;
			if (!dry) {
				if (level.floors != null)
					level.floors.remove(c);
				final HColorCenter<?> hcc = level.colorCenter;
				final ILevelColors<?> ilc = hcc == null ? null : hcc.getLevelColors();
				final int color;
				if (ilc == null || detail == null)
					color = 0;
				else {
					final List<?> walls = ilc.getWalls(Layer.FG);
					color = walls == null ? 0 : detail.nextInt(walls.size());
				}
				level.set(x, y, new VanillaWall(color));
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public boolean adjacentToDoor(Direction[] dirs, Coord c) {
		for (Direction dir : dirs) {
			final IMapCell mc = level.getMapCellAt(c.x + dir.deltaX, c.y + dir.deltaY);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.DOOR))
					return true;
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return false;
	}

	public int removeBarrels(Zone zone, boolean dry) {
		int result = 0;
		for (Coord c : zone) {
			final boolean rmed = removeBarrel(c, dry);
			if (rmed)
				result++;
		}
		return result;
	}

	public boolean removeBarrel(Coord c, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (!floor.hasAttribute(FloorAttribute.BARREL))
				return false;
			if (!dry)
				floor.removeBarrel();
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	protected void placeTorch(int x, int y, boolean isLit) {
		assert !level.floors.contains(Coord.get(x, y));
		level.set(x, y, new Torch(isLit));
	}

	protected boolean isValidItemOnRack(Coord c) {
		final IMapCell mc = level.grid.getCellAt(c);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			if (wall.getWallKind() != WallKind.VANILLA)
				return false;
			return isCardinallyAccessibleAndObstaclesFree(c.x, c.y);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	protected boolean isValidAltarCenter(RawMap gmap, AltarAffectedPerlinCells.PatternKind pk, Coord center) {
		if (!level.grid.isInGrid(center)) {
			assert false;
			return false;
		}

		if (gmap.pathBetweenStairs.contains(center))
			return false;

		return placeAltar(center, pk, /* doesn't matter */ AltarKind.CHAOS,
				/* doesn't matter */ false, true);
	}

	protected boolean placeBookshelfAt(Coord c, /* @Nullable */ Item item, boolean dry) {
		return placeBookshelfAt(c.x, c.y, item, dry);
	}

	protected boolean placeBookshelfAt(int x, int y, /* @Nullable */ Item item, boolean dry) {
		if (!DungeonUtility.inLevel(level.grid.map, x, y))
			return false;

		final IMapCell mc = level.grid.map[x][y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			if (wall.getWallKind() != WallKind.VANILLA)
				return false;
			if (!dry) {
				final IMapCell.Wall bookshelf = new Bookshelf(x, y, item);
				final Coord c = Coord.get(x, y);
				assert !level.floors.contains(c);
				level.set(x, y, bookshelf);
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	protected boolean placeChest0(int x, int y, /* @Nullable */ Item item, boolean dry) {
		{
			final IMapCell mc = level.grid.map[x][y];
			switch (mc.getMapCellKind()) {
			case CHASM:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAnyAttribute() || floor.getWalker() != null)
					return false;
				break;
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				if (wall.getWallKind() != IMapCell.Wall.WallKind.VANILLA)
					return false;
				break;
			}
		}

		if (!dry) {
			final IMapCell.Wall novel = new Chest(x, y, item);
			/* Floor may not be removed when it's a custom map. It's OK. */
			level.set(x, y, novel);
			Global.logIfDebug(SquidTags.GENERATION,
					"Placed a chest at " + x + "," + y + " containing " + (item == null ? "nothing" : item),
					false);
		}

		return true;
	}

	private boolean isValidAltarCenterOrNeighbor(Coord c, boolean centerOrNeighbor) {
		if (!DungeonUtility.inLevel(level.rawMap, c))
			return false;
		final IMapCell mc = level.grid.map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAnyAttribute())
				return false;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null) {
				if (centerOrNeighbor)
					return false;
				else {
					switch (lop.kind) {
					case BENCH:
					case CHASM_NEIGHBOR:
					case DEEP_WATER:
					case LAVA:
					case MUD:
					case SHALLOW_WATER:
					case TOMB:
						return false;
					case GRASS:
					case HIGH_GRASS:
					case GRAVAS:
						break;
					}
				}
			}
		}
		return true;
	}

	private boolean isAcceptableForgeNeighbor(FloorTerrain lop) {
		if (lop == null)
			return true;
		switch (lop.kind) {
		case GRASS:
		case HIGH_GRASS:
		case GRAVAS:
			return true;
		case BENCH:
		case LAVA:
		case CHASM_NEIGHBOR:
		case MUD:
		case SHALLOW_WATER:
		case TOMB:
		case DEEP_WATER:
			return false;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	private boolean isCardinallyAccessibleAndObstaclesFree(int x, int y) {
		boolean cardinallyAccessible = false;
		for (Direction d : Direction.OUTWARDS) {
			final int cx = x + d.deltaX;
			final int cy = y + d.deltaY;
			if (!level.grid.isInGrid(cx, cy))
				/* It is ok, a stair can be on the map's edge */
				continue;
			final IMapCell neighbor = level.getMapCellAt(cx, cy);
			switch (neighbor.getMapCellKind()) {
			case CHASM:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) neighbor;
				final boolean cardinal = d.isCardinal();
				if (!cardinallyAccessible && cardinal) {
					for (FloorAttribute fa : FloorAttribute.values()) {
						switch (fa) {
						case BARREL:
						case DOOR:
						case ON_FIRE:
						case TRAP:
							if (floor.hasAttribute(fa))
								/* This is the "obstacles free" part */
								return false;
							continue;
						case ITEM:
							cardinallyAccessible = true;
							continue;
						}
						throw Utils.newUnmatchedISE(fa);
					}
				}
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(neighbor);
		}
		return cardinallyAccessible;
	}

	private Iterable<Coord> getRandomStartMapIterator(final int bound) {
		final int xstart = stable.nextInt(width);
		final int ystart = stable.nextInt(height);
		return Iterables.ofIterator(new ForwardingBoundedIterator<Coord>(
				new RandomStartMapIterator(xstart, ystart, width, height), bound));
	}

	public static boolean acceptTorch(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall w = (IMapCell.Wall) mc;
			return w.getWallKind() == WallKind.VANILLA;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param rawMap
	 * @param x
	 * @param y
	 * @param rmss
	 * @return Whether {@code (x, y)} is adjacent to a cell whose type is in
	 *         {@code rmss}.
	 */
	static final boolean isAdjacentTo(char[][] rawMap, int x, int y, EnumSet<RawMapSymbol> rmss) {
		final int width = rawMap.length;
		final int height = width == 0 ? 0 : rawMap[0].length;
		for (Direction d : Direction.values()) {
			final int adjacentx = x + d.deltaX;
			final int adjacenty = y + d.deltaY;
			if (0 <= adjacentx && adjacentx < width && 0 <= adjacenty && adjacenty < height
					&& rmss.contains(RawMapSymbol.ofSym(rawMap[adjacentx][adjacenty])))
				return true;
		}
		return false;
	}

	/**
	 * @author smelC
	 */
	public static enum PlacementResult {
		/** Thing was placed */
		PLACED,
		/** Thing was placed on a chasm, i.e. it fell */
		FALLEN,
		/** Thing wasn't placed */
		NOT_PLACED;
	}
}
