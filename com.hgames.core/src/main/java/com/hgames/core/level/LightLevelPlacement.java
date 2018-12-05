package com.hgames.core.level;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.IGame;
import com.hgames.core.grid.Grid;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.TrapImpl;
import com.hgames.core.gridelement.floor.TrapKind;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.ItemOnRack;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Stair.StairKind;
import com.hgames.core.gridelement.wall.Torch;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.Item;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.core.level.placement.BarrelPlacement;
import com.hgames.core.level.placement.SkeletalPlacement;
import com.hgames.core.level.placement.StatuePlacement;
import com.hgames.core.level.placement.TextNotePlacement;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.iterable.Iterables;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.ForwardingBoundedIterator;
import com.hgames.rhogue.generation.RandomStartMapIterator;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.generation.map.dungeon.Dungeons;
import com.hgames.rhogue.grid.Positioned;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Lighter {@link LevelPlacement}. Methods that use a fallback (such as
 * {@link PlacementFallbackStrategies}) are better placed in
 * {@link LevelPlacement}.
 * 
 * <p>
 * This file can be used both during level construction and later on.
 * </p>
 * 
 * <p>
 * Methods in this file should not make assumptions about the usage of
 * {@link Level#forbiddenPlacement} (i.e. they should not choose to use it or
 * ignore it, they should require a parameter to callers).
 * </p>
 * 
 * @author smelC
 * 
 * @see BarrelPlacement
 * @see StatuePlacement
 * @see TextNotePlacement
 */
/*
 * Prefer adding new code in other files, on the model of StatuePlacement or
 * TextNotePlacement.
 */
public class LightLevelPlacement<I extends ILevelIdentifier> extends SkeletalPlacement<I> {

	protected final int width;
	protected final int height;

	/** Do not access directly */
	private /* @Nullable */ BarrelPlacement<I> barrelPlacement;

	/** Do not access directly */
	private /* @Nullable */ StatuePlacement<I> statuePlacement;

	/** Do not access directly */
	private /* @Nullable */ TextNotePlacement<I> textNotePlacement;

	public LightLevelPlacement(IGame<?, ?> game, Level<I, ?> level) {
		this(level, null, game.getStableRNG(), game.getGlobal().detailRNG);
	}

	public LightLevelPlacement(Level<I, ?> level, ILevelBuildingInstructions instructions, IRNG stable, IRNG detail) {
		super(level, instructions, stable, detail);
		this.width = level.grid.map.length;
		this.height = width == 0 ? 0 : level.grid.map[0].length;
	}

	public boolean placeBench(Coord c, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) return false;
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null)
				return false;
			for (FloorAttribute fa : FloorAttribute.values()) {
				switch (fa) {
				case ITEM:
				default:
					/* Acceptable */
					continue;
				case BARREL: case DECAL: case DOOR: case ON_FIRE: case PASSIVE_TRAP: case TRAP:
					/* Not acceptable */
					if (floor.hasAttribute(fa)) return false;
					continue;
				}
			}
			if (!dry) floor.setStackTerrain(FloorTerrain.BENCH);
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param c
	 * @param dry
	 * @return null if there's a chasm already at {@code c}.
	 */
	public Boolean placeChasm(Coord c, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return Boolean.FALSE;
		switch (mc.getMapCellKind()) {
		case CHASM:
			return null;
		case FLOOR:
		case WALL:
			if (!dry)
				level.set(c.x, c.y, new IMapCell.Chasm(null));
			return Boolean.TRUE;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * Also see {@link LevelExtras} and {@link LevelPlacement}.
	 * 
	 * @return Whether the barrel could be placed. <b>It is the caller's
	 *         responsibility to honor {@link PlacementResult#FALLEN}.</b>
	 */
	public PlacementResult placeBarrel(/* @Nullable */ Collection<Coord> mandatoryPath, Coord c, BarrelKind bk,
			boolean allowFalling, boolean dry) {
		assert bk != null;
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return PlacementResult.NOT_PLACED;
		if (mandatoryPath != null && mandatoryPath.contains(c))
			return PlacementResult.NOT_PLACED;
		switch (mc.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (stack.hasAttribute(fa)) {
					switch (fa) {
					case BARREL: case DOOR: case ITEM: case ON_FIRE:
						/* Forbidden for barrel */
						return PlacementResult.NOT_PLACED;
					case DECAL: case PASSIVE_TRAP: case TRAP: default:
						/* Allowed for barrel */
						continue;
					}
				}
			}
			return placeBarrelAt(stack, c, bk, dry) ? PlacementResult.PLACED : PlacementResult.NOT_PLACED;
		case CHASM:
			return allowFalling ? PlacementResult.FALLEN : PlacementResult.NOT_PLACED;
		case WALL:
			return PlacementResult.NOT_PLACED;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/** Place a barrel, forbidding it to fall. */
	public boolean placeBarrel(/* @Nullable */ Collection<Coord> mandatoryPath, Coord c, BarrelKind bk, boolean dry) {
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
		throw Exceptions.newUnmatchedISE(res);
	}

	public int placeBarrels(/* @Nullable */ Collection<Coord> mandatoryPath, Coord center, BarrelKind bk, int howMany,
			boolean dry) {
		int placed = 0;
		placed += placeBarrel(mandatoryPath, center, bk, dry) ? 1 : 0;
		if (placed == 0)
			/* Cannot place center, do not try to place the rest */
			return placed;
		final ILevelAddService<I, ?> addService = level.getAddService();
		for (int i = 1; i < howMany; i++)
			placed += addService.addBarrelCloseTo(stable, detail, bk, center, dry) ? 1 : 0;
		return placed;
	}

	protected boolean placeBarrelAt(IMapCell.Floor f, @SuppressWarnings("unused") Coord c, BarrelKind bk, boolean dry) {
		if (isAcceptableForBarrelPlacement(f.getLiquidOrPlant())) {
			if (!dry) {
				assert !f.hasAttribute(FloorAttribute.BARREL);
				f.setBarrelKind(bk);
			}
			return true;
		} else
			return false;
	}

	private boolean isAcceptableForBarrelPlacement(FloorTerrain lop) {
		if (lop == null)
			return true;
		switch (lop.kind) {
		case CHASM_NEIGHBOR:
		case GRASS:
		case HIGH_GRASS:
		case GRAVAS:
		case MUD:
			return true;
		case BENCH:
		case LAVA:
		case SHALLOW_WATER:
		case TOMB:
		case DEEP_WATER:
			return false;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	public boolean placeCandle(Coord c, boolean dry) {
		if (c == null) { assert false; return false; }
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) { assert false; return false; }
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAnyAttribute() || floor.hasLiquidOrPlant()) return false;
			if (!dry) floor.decal = detail.nextBoolean() ? Tile.CANDLES_0_4 : Tile.CANDLES_1_3;
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public boolean placeGravas(Coord c, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) return false;
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: default: return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null) return false;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (!floor.hasAttribute(fa)) continue;
				switch (fa) {
				case BARREL: case DECAL: case ITEM: case ON_FIRE: case TRAP: case PASSIVE_TRAP:
					/* Allowed */
					continue;
				case DOOR:
					/* Forbidden */
					return false;
				}
			}
			if (!dry) floor.setStackTerrain(FloorTerrain.GRAVAS);
			return true;
		}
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
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) {
			assert false;
			return PlacementResult.NOT_PLACED;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
			return allowFalling ? PlacementResult.FALLEN : PlacementResult.NOT_PLACED;
		case WALL:
			return PlacementResult.NOT_PLACED;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				switch (fa) {
				case DOOR: case ITEM: case ON_FIRE: case TRAP:
					/* Forbidden */
					if (floor.hasAttribute(fa)) return PlacementResult.NOT_PLACED;
					continue;
				case BARREL: case DECAL: case PASSIVE_TRAP:
					/* Those are OK */
					continue;
				}
			}
			if (isAcceptableForItemPlacement(floor.getLiquidOrPlant())) {
				if (!dry) {
					floor.addItem(item);
					level.grid.update(c.x, c.y);
					if (item instanceof Positioned) {
						/* For activated bombs */
						final Positioned positioned = (Positioned) item;
						positioned.setX(c.x);
						positioned.setY(c.y);
					}
					Global.logIfDebug(Tags.GENERATION, "Placed a " + item + " at " + c, false);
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
		default:
		case FALLEN: assert false; return false;
		case NOT_PLACED: 	       return false;
		case PLACED:               return true;
		}
	}

	/**
	 * @param item
	 *            The item to put, or {@code null} (only allowed if {@code dry}
	 *            holds).
	 * @return Whether the item could be placed.
	 */
	public /* @Nullable */ Coord placeItem(Zone zone, /* @Nullable */ Item item, boolean dry) {
		for (Coord c : zone) { // Use the Zone's Iterator, to maybe avoid allocating the underlying List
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
	public boolean placeItems(/* @Nullable */ HPool pool, Zone zone, List<? extends Item> items, boolean dry) {
		/*
		 * If 'dry' is false, no need to keep track of consumed spots, the Level does it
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
		final List<Coord> all = zone.getAll(false);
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
				final Item item = floor.getItem();
				if (item != null) {
					if (!dry) floor.removeItem();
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
		case CHASM_NEIGHBOR:
		case GRASS:
		case GRAVAS:
		case HIGH_GRASS:
		case MUD:
		case SHALLOW_WATER:
		case TOMB:
			return true;
		case LAVA:
		case DEEP_WATER:
			return false;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	/**
	 * @param living
	 *            Can only be null when dry is true.
	 * @param movek
	 *            The mover's kind if {@code living} is null.
	 * @param c
	 * @param dry
	 */
	public boolean placeCorpse(/* @Nullable */ IAnimate living, /* @Nullable */ MoverKind movek, Coord c, boolean dry) {
		assert living == null || movek == null || living.getMonsterKind().moverKind == movek;
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		if (!mc.canPutAnimate(true, movek, true))
			return false;
		/*
		 * It is important to place a living monster, because StepEffect and
		 * RaiseEngravedMonsterEvent relies on that to avoid raising monsters that
		 * aren't in cemeteries.
		 */
		if (!dry) {
			assert living != null;
			if (living == null)
				return false;
			assert !living.isDead();
			/* No IEventHandler notification. Intended. */
			level.setWalkerOrEngraved(level.grid, c, living, true, false);
		}
		return true;
	}

	/** Don't go crazy on this method. */
	public List<Coord> getAltarsPlacementIterable(AltarAffectedPerlinCells.PatternKind pk, int bound) {
		final HashSet<Coord> mandatoryPath = level.mandatoryPath;
		if (mandatoryPath == null) {
			Global.errLog(Tags.GAME, "Path between stairs cannot be found");
			assert false;
			return Collections.emptyList();
		}
		final DungeonPrepper gmap = level.dprepper;

		List<Coord> result = null;

		int i = 0;

		final AvailableZones availables = gmap.getAvailables();
		final List<Zone> rooms = availables.getAvailableRooms(stable, -1);
		final int nbr = rooms.size();
		for (int j = 0; j < nbr; j++) {
			final Zone room_ = rooms.get(j).getDelegate();
			if (!(room_ instanceof Rectangle))
				continue;
			final Rectangle room = (Rectangle) room_;
			if (bound <= i)
				break;
			i++;

			final Coord center = room.getCenter();
			if (isValidAltarCenter(gmap, pk, center)) {
				if (result == null)
					result = Lists.newArrayList();
				result.add(center);
			}
		}

		return result == null ? Collections.<Coord>emptyList() : result;
	}

	public boolean placeAltar(Coord center, AltarAffectedPerlinCells.PatternKind pk, AltarKind ak, boolean active,
			boolean dry) {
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
					 * Let's try another pattern. This cell is for another altar already.
					 */
					return false;
		}
		/* We're good to go */
		if (!dry) {
			level.set(center.x, center.y, altar);
			Global.logIfDebug(Tags.GENERATION, "Placed altar: " + aapc, false);
			level.altarAffectedPerlinCells.add(aapc);
			level.perlinAffectedCells.addAll(aapc.getAffectedCells());
		}
		return true;
	}

	public BarrelPlacement<I> getBarrels() {
		if (barrelPlacement == null)
			barrelPlacement = new BarrelPlacement<I>(level, instructions, stable, detail);
		return barrelPlacement;
	}

	public Iterable<Coord> getBookshelfPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	public Iterable<Coord> getChestPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	/**
	 * This method makes {@link Level#floors} shrink when returning true if
	 * {@code dry} isn't set.
	 */
	public boolean placeChest(Coord walkable, boolean checkForbiddenPlacement, /* @Nullable */ Item item, boolean dry) {
		final IMapCell mc = level.getMapCellAt(walkable);
		if (mc == null)
			return false;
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
		 * This double loop is a bit weird (how could I come up with that seriously ?),
		 * but it works well. Do not change it carelessly.
		 */
		for (Direction d : Direction.CARDINALS) {
			final Coord c = walkable.translate(d);
			if (level.grid.isInGrid(c) && level.grid.map[c.x][c.y].getMapCellKind() == IMapCell.MapCellKind.WALL) {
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
						case STATUE:
						case TEXT_NOTE:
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
		return placeChest0(walkable.x, walkable.y, checkForbiddenPlacement, item, dry);
	}

	public Iterable<Coord> getStairPlacementIterable(@SuppressWarnings("unused") boolean upOrDown, int bound) {
		return getRandomStartMapIterator(bound);
	}

	public boolean placeStair(HTitle<I> title, int x, int y, boolean upOrDown, boolean dry) {
		final IMapCell where = level.getMapCellAt(x, y);
		if (where == null)
			return false;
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

		if (!isSafelyAccessibleVia(x, y, Direction.CARDINALS))
			return false;

		final Coord other = upOrDown ? level.exit : level.start;
		final Queue<Coord> path = level.getMapService().getPathBetweenWalls(x, y, other.x, other.y, true);
		if (path == null)
			return false;

		if (!dry) {
			final Coord chosen = Coord.get(x, y);
			if (upOrDown)
				level.start = chosen;
			else
				level.exit = chosen;
			level.mandatoryPath = Utils.toHashSet(path);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Placing " + (upOrDown ? "up" : "down") + " stair at " + chosen);
			assert !level.floors.contains(chosen);
			level.set(chosen.x, chosen.y, new Stair(StairKind.of(title, upOrDown, level.getIdentifier())));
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

		Global.log(Tags.GENERATION, "Could not place " + fk + " after " + roll + "trials.", false);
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
			case ITEM_ON_RACK:
			case STAIR:
			case STATUE:
			case TEXT_NOTE:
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
			if (isValidItemOnRack(c.translate(Direction.UP)) && isValidItemOnRack(c.translate(Direction.DOWN)))
				verticalOrHorizontal = Boolean.TRUE;
			else if (isValidItemOnRack(c.translate(Direction.RIGHT)) && isValidItemOnRack(c.translate(Direction.LEFT)))
				verticalOrHorizontal = Boolean.FALSE;
			else
				verticalOrHorizontal = null;
			if (verticalOrHorizontal == null)
				return false;
		}
		if (!dry) {
			final ItemOnRack itemOnRack = new ItemOnRack(x, y, item);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Placing a rack at " + x + "," + y);
			assert !level.floors.contains(c);
			level.set(x, y, itemOnRack);
		}
		return true;
	}

	/**
	 * @param c
	 * @param requiresGrass
	 *            Whether the caller requires that the tomb replaces grass.
	 * @param dry
	 * @return Whether the tomb could be placed.
	 */
	public boolean placeTomb(Coord c, boolean requiresGrass, boolean dry) {
		final IMapCell mc = level.getMapCellAt(c);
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
			final FloorTerrain terrain = floor.getLiquidOrPlant();
			if (terrain == null) {
				if (requiresGrass)
					return false;
			} else {
				switch (terrain.kind) {
				case BENCH:
				case DEEP_WATER:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					return false;
				case GRASS:
				case HIGH_GRASS:
					break;
				case CHASM_NEIGHBOR:
				case GRAVAS:
					if (requiresGrass)
						return false;
					break;
				}
			}
			if (!dry)
				floor.setStackTerrain(FloorTerrain.TOMB);
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public StatuePlacement<I> getStatues() {
		if (statuePlacement == null)
			statuePlacement = new StatuePlacement<I>(level, getInstructions(), stable, detail);
		return statuePlacement;
	}

	public TextNotePlacement<I> getTextNotes() {
		if (textNotePlacement == null)
			textNotePlacement = new TextNotePlacement<I>(level, getInstructions(), stable, detail);
		return textNotePlacement;
	}

	public Iterable<Coord> getTorchPlacementIterable(final int bound) {
		return getRandomStartMapIterator(bound);
	}

	public void placeTableCommit(List<Coord> table) {
		if (table == null) { assert false; return; }
		final int tsz = table.size();
		if (tsz == 0) { assert false; return; }
		assert 1 <= tsz && tsz <= 3;
		final boolean dry = false;
		for (int i = 0; i < tsz; i++) {
			final Coord coord = table.get(i);
			final boolean placed = placeBench(coord, dry);
			assert placed;
			final Tile terrain;
			if (tsz == 1) terrain = Tile.TABLE_STANDALONE;
			else if (tsz == 2) {
				if (i == 0) terrain = detail.nextBoolean() ? Tile.TABLE_LEFT_0 : Tile.TABLE_LEFT_1;
				else { assert i == 1; terrain = detail.nextBoolean() ? Tile.TABLE_RIGHT_0 : Tile.TABLE_RIGHT_1; }
			} else {
				assert tsz == 3;
				if (i == 0)           terrain = detail.nextBoolean() ? Tile.TABLE_LEFT_0   : Tile.TABLE_LEFT_1;
				else if (i == 1) 	  terrain = detail.nextBoolean() ? Tile.TABLE_MIDDLE_0 : Tile.TABLE_MIDDLE_1;
				else { assert i == 2; terrain = detail.nextBoolean() ? Tile.TABLE_RIGHT_0  : Tile.TABLE_RIGHT_1; }
			}
			final IMapCell.Floor floor = (IMapCell.Floor) level.getMapCellAt(coord);
			floor.terrainOverride = terrain;
		}
	}

	/**
	 * Call {@link #placeTableCommit} to commit {@code table}
	 * 
	 * @param room
	 * @param table Where to record the table
	 * @param msz The table's maximum size (must be in [1, 3])
	 * @return Whether a table can be put (coords stored in {@code table})
	 */
	public boolean placeTableInRoomDry(Zone room, List<Coord> table, int msz) {
		assert 1 <= msz && msz <= 3;
		final int initial = table.size();
		/* first shrink: To avoid being on the border of the room */
		/* second shrink: To avoid having to check whether left/right of center is on border of room */
		final List<Coord> shrink = room.shrink().shrink().getAll(true);
		stable.shuffleInPlace(shrink);
		/* Try size 3 table, then size 2, then size 1 */
		for (int i = msz; 1 <= i; i--) {
			assert table.isEmpty();
			if (placeTableDry(shrink, i, table)) {
				assert table.size() == (initial + i);
				return true;
			}
		}
		assert table.size() == initial;
		return false;
	}

	/**
	 * @param coords Possible centers of the table
	 * @param tsz The table's desired size, must be in [1, 3]
	 * @param table Where to store the table's coordinates, or null
	 */
	public boolean placeTableDry(List<Coord> coords, int tsz, /*@Nullable*/ List<Coord> table) {
		final int sz = coords.size();
		final boolean dry = true;
		for (int i = 0; i < sz; i++) {
			final Coord c = coords.get(i);
			if (!placeBench(c, dry)) continue;
			if (tsz == 1) { /* Success */ if (table != null) table.add(c); return true; }
			final Coord left = c.translate(Direction.LEFT);
			final boolean lplaced = placeBench(left, dry);
			final Coord right = c.translate(Direction.RIGHT);
			final boolean rplaced = placeBench(right, dry);
			if ((lplaced || rplaced && (tsz == 2)) || (lplaced && rplaced && tsz == 3)) {
				/* Success */
				if (table != null) {
					final int initial = table.size();
					if (lplaced) table.add(left);
					table.add(c);
					if (rplaced) table.add(right);
					assert (initial + 2) <= table.size() && table.size() <= (initial + 3);
				}
				return true;
			}
		}
		return false;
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

	public boolean placeTrap(Coord coord, TrapKind trap, int knownProbability, boolean dry) {
		final IMapCell mc = level.getMapCellAt(coord);
		if (mc == null) { assert false; return false; }
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasWalker()) return false;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (floor.hasAttribute(fa)) {
					switch (fa) {
					case BARREL: case DECAL: case DOOR: case ITEM: case ON_FIRE:
						/* Do not mix things up */
						return false;
					case TRAP:
						/* Do not put two traps */
						return false;
					case PASSIVE_TRAP:
						/* OK with a trap */
						continue;
					}
				}
			}
			if (!dry) {
				final boolean known;
				switch (knownProbability) {
					case 0 :  known = false; break;
					case 100: known = true; break;
					default:  known = stable.nextInt(101) <= knownProbability; break;
				}
				floor.addTrap(new TrapImpl(trap, known));
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public Iterable<Coord> getVanillaWallPlacementIterable() {
		return level.floors == null ? level.floors : getRandomStartMapIterator(128);
	}

	public boolean placeVanillaWall(Collection<Coord> mandatoryPath, int x, int y, boolean dry) {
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
				final short color;
				if (ilc == null || detail == null)
					color = 0;
				else {
					final List<?> walls = ilc.getWalls(Layer.FG);
					color = (short) (walls == null ? 0 : detail.nextInt(walls.size()));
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
			return isSafelyAccessibleVia(c.x, c.y, Direction.CARDINALS);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	protected boolean isValidAltarCenter(DungeonPrepper gmap, AltarAffectedPerlinCells.PatternKind pk, Coord center) {
		if (!level.grid.isInGrid(center)) {
			assert false;
			return false;
		}

		if (gmap.hasMandatoryPath() && gmap.getMandatoryPath().contains(center))
			return false;

		return placeAltar(center, pk, /* doesn't matter */ AltarKind.CHAOS, /* doesn't matter */ false, true);
	}

	/**
	 * @param acc
	 * 			Where to record cells used, or null.
	 */
	public boolean placeBookshelfAround(Coord center, boolean left, boolean right,
			/* @Nullable */ Iterator<Item> items, /*@Nullable*/ List<Coord> acc, boolean dry) {
		int ok = 0;
		int expected = 1 + (left ? 1 : 0) + (right ? 1 : 0);
		final boolean checkForbiddenPlacement = true;
		if (placeBookshelfAt(center, checkForbiddenPlacement, null, true))
			ok++;
		else
			return false;
		if (left) {
			if (placeBookshelfAt(center.translate(Direction.LEFT), checkForbiddenPlacement, null, true))
				ok++;
			else
				return false;
		}
		if (right) {
			if (placeBookshelfAt(center.translate(Direction.RIGHT), checkForbiddenPlacement, null, true))
				ok++;
			else
				return false;
		}
		if (acc != null) {
			acc.add(center);
			if (left) acc.add(center.translate(Direction.LEFT));
			if (right) acc.add(center.translate(Direction.RIGHT));
		}
		assert ok == expected;
		if (!dry) {
			placeBookshelfAt(center, checkForbiddenPlacement, items != null && items.hasNext() ? items.next() : null,
					false);
			if (left)
				placeBookshelfAt(center.translate(Direction.LEFT), checkForbiddenPlacement,
						items != null && items.hasNext() ? items.next() : null, false);
			if (right)
				placeBookshelfAt(center.translate(Direction.RIGHT), checkForbiddenPlacement,
						items != null && items.hasNext() ? items.next() : null, false);
		}
		return true;
	}


	protected boolean placeBookshelfAt(Coord c, boolean checkForbiddenPlacement, /* @Nullable */ Item item,
			boolean dry) {
		if (checkForbiddenPlacement && Zones.anyContains(level.forbiddenPlacement, c))
			return false;
		return placeBookshelfAt(c.x, c.y, item, dry);
	}

	public boolean placeBookshelfAt(int x, int y, /* @Nullable */ Item item, boolean dry) {
		if (!DungeonUtility.inLevel(level.grid.map, x, y))
			return false;
		if (!isSafelyAccessibleVia(x, y, Direction.CARDINALS))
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

	protected boolean placeChest0(int x, int y, boolean checkForbiddenPlacement, /* @Nullable */ Item item,
			boolean dry) {
		final IMapCell mc = level.getMapCellAt(x, y);
		if (mc == null)
			return false;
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

		final Coord coord = Coord.get(x, y);
		// TODO Do not give 'null' here
		if (adjacentToAnotherZone(null, coord, Direction.CARDINALS))
			return false;

		if (checkForbiddenPlacement && Zones.anyContains(level.forbiddenPlacement, coord))
			return false;

		if (!dry) {
			final IMapCell.Wall novel = new Chest(x, y, item);
			/* Floor may not be removed when it's a custom map. It's OK. */
			level.set(x, y, novel);
			Global.logIfDebug(Tags.GENERATION,
					"Placed a chest at " + x + "," + y + " containing " + (item == null ? "nothing" : item), false);
		}

		return true;
	}

	protected /* @Nullable */ ILevelBuildingInstructions getInstructions() {
		return null;
	}

	private boolean isValidAltarCenterOrNeighbor(Coord c, boolean centerOrNeighbor) {
		if (!level.dungeon.isValid(c))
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

	/**
	 * {@code (x, y)} is likely a wall cell.
	 * 
	 * @return Whether a neighbor of (x, y) can be accessed in a safe manner
	 */
	private boolean isSafelyAccessibleVia(int x, int y, Direction[] dirs) {
		for (Direction d : dirs) {
			final int cx = x + d.deltaX;
			final int cy = y + d.deltaY;
			final IMapCell neighbor = level.getMapCellAt(cx, cy);
			if (neighbor != null && Grid.isValidDestinationForWalker(neighbor, true))
				return true;
		}
		return false;
	}

	private Iterable<Coord> getRandomStartMapIterator(final int bound) {
		final int xstart = stable.nextInt(width);
		final int ystart = stable.nextInt(height);
		return Iterables.ofIterator(
				new ForwardingBoundedIterator<Coord>(new RandomStartMapIterator(xstart, ystart, width, height), bound));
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
	static final boolean adjacentToOneIn(Dungeon dungeon, int x, int y, EnumSet<DungeonSymbol> rmss) {
		final EnumMultiset<DungeonSymbol> neighbors = Dungeons.getNeighbors(dungeon, x, y, true);
		/* Coded like this to minimize allocations */
		for (DungeonSymbol sym : DungeonSymbol.values()) {
			if (neighbors.contains(sym) && rmss.contains(sym))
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
