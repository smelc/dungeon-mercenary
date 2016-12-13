package com.hgames.shared.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;

import com.hgames.shared.ByRef;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.gridelement.IMapCell.Floor;
import com.hgames.shared.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.shared.gridelement.IMapCell.Wall;
import com.hgames.shared.gridelement.floor.FloorTerrain;
import com.hgames.shared.gridelement.floor.FloorTerrain.Kind;
import com.hgames.shared.gridelement.wall.Altar;
import com.hgames.shared.gridelement.wall.Altar.AltarKind;
import com.hgames.shared.gridelement.wall.Bookshelf;
import com.hgames.shared.gridelement.wall.Chest;
import com.hgames.shared.gridelement.wall.Forge;
import com.hgames.shared.gridelement.wall.ForgeKind;
import com.hgames.shared.gridelement.wall.ItemOnRack;
import com.hgames.shared.gridelement.wall.VanillaWall;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.group.IGroup.GroupKind;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.AltarAffectedPerlinCells.PatternKind;
import com.hgames.shared.level.IQuest.QuestKind;
import com.hgames.shared.level.MapGenerator.RawMap;
import com.hgames.shared.level.PlacementFallbackStrategy.FallbackStrategyKind;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.MKind.FMKind;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.pool.HPool;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterator;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.zone.ListZone;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Placement in instances of {@link Level}
 * 
 * @author smelC
 */
public class LevelPlacement {

	protected final Level<?> level;
	protected final /* @Nullable */ ILevelBuildingInstructions instructions;

	protected final RNG stable;
	protected final RNG detail;

	protected final int width;
	protected final int height;

	/** Do not access directly */
	private /* @Nullable */ MonstersFactory monstersFactory;

	protected static Direction[] BUFFER = new Direction[9];

	LevelPlacement(Level<?> level, /* @Nullable */ ILevelBuildingInstructions instructions, RNG stable,
			RNG detail) {
		this.level = level;
		this.instructions = instructions;

		this.stable = stable;
		this.detail = detail;

		this.width = level.grid.map.length;
		this.height = width == 0 ? 0 : level.grid.map[0].length;
	}

	/**
	 * This method can remove torches.
	 */
	boolean placeStartingRack(LevelGenerator lg, RNG stable, IItemGenerator iig) {
		/* Doesn't depend on #instructions */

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
			if (!isReachableFromMove(c, true, false))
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
					final Collection<Item> weapons = iig.getItemsForRack(stable, 1);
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
							level.grid.set(c.x, c.y, rack);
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
	 * This method mutes {@link Level#floors} and
	 * {@link Level#altarAffectedPerlinCells}. It requires {@link Level#chests}
	 * to be initialized.
	 */
	void placeAltars(EnumMap<AltarKind, Integer> map, RawMap gmap) {
		if (instructions != null && instructions.getAltars() != null) {
			placeAltarsAsInstructed();
			return;
		}

		{
			int nb = 0;
			for (Integer i : map.values()) {
				if (i != null)
					nb += i;
			}

			if (nb == 0)
				/* Nothing to do */
				return;
		}

		final List<Rectangle> availables = gmap.getRectangleRooms();

		/* Using only PatternKind.SQUARE. Others look bad */
		// final PatternKind[] pks = PatternKind.values();
		// final PatternKind[] shuffle = new PatternKind[pks.length];
		final PatternKind pk = PatternKind.SQUARE;

		final IMapCell[][] sges = level.grid.map;

		for (Map.Entry<AltarKind, Integer> entry : map.entrySet()) {
			Integer nb = entry.getValue();
			if (nb == null || nb == 0)
				continue;
			final AltarKind ak = entry.getKey();
			nextAltar: while (0 < nb && !availables.isEmpty()) {
				for (Rectangle room : availables) {
					final Coord center = Rectangle.Utils.center(room);

					if (!DungeonUtility.inLevel(sges, center)) {
						assert false;
						continue;
					}

					if (gmap.pathBetweenStairs.contains(center))
						continue;

					if (placeAltar(center, pk, ak)) {
						/* does 'availables'.remove(room): */
						gmap.removeRectangleRoom(room);
						nb -= 1;
						continue nextAltar;
					}
				}
			}
			if (0 < nb)
				Global.log(SquidTags.GENERATION,
						"Could not place " + nb + " altar" + (nb == 1 ? "" : "s") + " of " + ak.toString(),
						false);
		}
	}

	private void placeAltarsAsInstructed() {
		if (instructions == null)
			return;

		final Map<Coord, AltarKind> altars = instructions.getAltars();
		for (Map.Entry<Coord, AltarKind> entry : altars.entrySet()) {
			final Coord c = entry.getKey();
			final AltarKind ak = entry.getValue();
			final boolean placed = placeAltar(entry.getKey(), PatternKind.SQUARE, entry.getValue());
			if (!placed)
				Global.infoLog(Tags.CUSTOM_MAP,
						"Cannot place " + ak + " altar in custom map at " + c.x + "," + c.y);
		}
	}

	private boolean placeAltar(Coord center, PatternKind pk, AltarKind ak) {
		assert DungeonUtility.inLevel(level.rawMap, center);
		switch (RawMapSymbol.ofSym(level.rawMap[center.x][center.y])) {
		case CHASM:
		case DOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
		case DEEP_WATER:
			return false;
		case FLOOR:
			break;
		}
		if (level.chests.contains(center))
			return false;
		if (!AltarAffectedPerlinCells.validForAltar(level.rawMap[center.x][center.y]))
			return false;

		final Altar altar = new Altar(ak);
		final AltarAffectedPerlinCells aapc = new AltarAffectedPerlinCells(pk, center, altar);
		if (!aapc.affectedsAreValidIn(level.rawMap))
			/* Let's try another pattern */
			return false;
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
		final int x = center.x;
		final int y = center.y;
		level.floors.remove(center);
		level.rawMap[x][y] = RawMapSymbol.WALL.getSym();
		level.grid.set(x, y, altar);
		Global.logIfDebug(SquidTags.GENERATION, "Placed altar: " + aapc, false);
		level.altarAffectedPerlinCells.add(aapc);
		level.perlinAffectedCells.addAll(aapc.getAffectedCells());
		return true;
	}

	/** This method mutes {@link Level#floors} */
	void placeChests(int nbChests, ArrayList<Item> items, Set<Coord> pathBetweenStairs) {
		final List<Coord> ochests = instructions == null ? null : instructions.getChests(true);
		final List<Coord> cchests = instructions == null ? null : instructions.getChests(true);

		final Iterator<Item> iit = items.iterator();

		if (ochests == null && cchests == null) {
			/* Chests must be auto generated */
			Iterator<Coord> wit = stable.getRandomStartIterable(level.floors).iterator();

			nextChest: for (int i = 0; i < nbChests && wit.hasNext(); i++) {
				while (wit.hasNext()) {
					final Coord walkable = wit.next();
					if (pathBetweenStairs.contains(walkable))
						continue;
					if (placeChest(walkable, iit)) {
						/*
						 * Placed. It shrinked level.floors, we must hereby
						 * recreate the Iterator
						 */
						wit = stable.getRandomStartIterable(level.floors).iterator();
						continue nextChest;
					}
				}
			}
		} else {
			placeChests0(ochests, true, iit);
			placeChests0(ochests, false, iit);
		}
	}

	private void placeChests0(/* @Nullable */ List<Coord> coords, boolean openedOrCloseds,
			Iterator<Item> items) {
		if (coords == null)
			/* Nothing to do */
			return;
		final int nbc = coords.size();
		for (int i = 0; i < nbc; i++) {
			final Coord c = coords.get(i);
			if (c == null)
				/* Should not happen */
				continue;
			if (!DungeonUtility.inLevel(level.rawMap, c)) {
				Global.errLog(Tags.CUSTOM_MAP, "Seeing an oob chest: " + c);
				continue;
			}
			placeChest0(c, items);
		}
	}

	/**
	 * This method makes {@link Level#floors} shrink when returning true and
	 * makes {@link Level#chests} grow.
	 */
	private boolean placeChest(Coord walkable, Iterator<Item> items) {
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
						if (terrain == null || terrain.kind == Kind.GRASS)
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
		return placeChest0(walkable, items);
	}

	boolean placeChest0(Coord c, Iterator<Item> items) {
		final int x = c.x;
		final int y = c.y;
		{
			/* Please avoid relying on these checks */
			final IMapCell mc = level.grid.map[x][y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final IAnimate walker = floor.getWalker();
				if (walker != null) {
					Global.errLog(SquidTags.GENERATION,
							"Not placing a chest at " + x + "," + y + " where there's an animate: " + walker);
					return false;
				}
				break;
			}
		}
		/* Can do nothing when it's a custom map. It's OK. */
		level.floors.remove(c);
		level.rawMap[x][y] = level.grid.config.getWall();
		final/* @Nullable */Item item;
		if (items.hasNext()) {
			if (Level.WhatDepth.triggers(stable, level.depth)) {
				item = items.next();
				items.remove();
			} else
				item = null;
		} else
			item = null;

		final IMapCell.Wall novel = new Chest(x, y, item);
		level.grid.set(x, y, novel);
		level.chests.add(c);
		Global.logIfDebug(SquidTags.GENERATION,
				"Placed a chest at " + x + "," + y + " containing " + (item == null ? "nothing" : item),
				false);
		return true;
	}

	void placeBarrels(LevelGenerator lg, RawMap gmap) {
		final Map<Coord, BarrelKind> barrels = instructions.getBarrels();
		if (barrels != null) {
			placeBarrelsAsInstructed(barrels);
			return;
		}

		/* Auto generate barrels */

		final int nbBarrelsSpots = lg.getNumberOfBarrelsSpots(level.depth);
		if (nbBarrelsSpots == 0)
			/* Nothing to do */
			return;

		final List<Rectangle> rooms = stable.shuffle(gmap.getRectangleRooms());
		final int nbr = rooms.size();

		int spotToPlace = 0;

		final int[] nbBarrelsInSpot = new int[nbBarrelsSpots];
		for (int i = 0; i < nbBarrelsSpots; i++)
			nbBarrelsInSpot[i] = 1 + stable.nextInt(4);

		final BarrelKind[] barrelKind = new BarrelKind[nbBarrelsSpots];
		final Coord[] corners = new Coord[4];

		for (int roomIndex = 0; roomIndex < nbr && spotToPlace < nbBarrelsSpots; roomIndex++) {
			final Rectangle room = rooms.get(roomIndex);
			final int howManyBarrels = nbBarrelsInSpot[spotToPlace];
			BarrelKind bk = barrelKind[spotToPlace];
			if (bk == null) {
				/* Initialize it */
				bk = lg.getBarrelKind();
				barrelKind[spotToPlace] = bk;
			}
			assert bk != null;
			/* Dry trial */
			if (placeBarrelsIn(gmap, room, howManyBarrels, bk, true, corners)) {
				/* Place */
				final boolean success = placeBarrelsIn(gmap, room, howManyBarrels, bk, false, corners);
				assert success;
				spotToPlace++;
			} else {
				if (Global.DEBUG) {
					Global.log(SquidTags.GENERATION,
							"Could not place barrels spot of size " + howManyBarrels + " in room: " + room,
							false);
				}
			}
		}

		final int missing = (nbBarrelsSpots - spotToPlace);
		if (0 < missing)
			Global.log(SquidTags.GENERATION,
					"Could not place " + missing + " barrel spot" + (missing == 1 ? "" : "s"), false);
	}

	private void placeBarrelsAsInstructed(Map<Coord, BarrelKind> barrels) {
		if (barrels == null || barrels.isEmpty())
			/* Nothing to do */
			return;

		for (Map.Entry<Coord, BarrelKind> entry : barrels.entrySet()) {
			final Coord c = entry.getKey();
			final BarrelKind bk = entry.getValue();
			if (c == null || bk == null)
				/* Should not happen */
				continue;
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				Global.errLog(Tags.CUSTOM_MAP, "Cannot place barrel on " + mc.getMapCellKind());
				continue;
			case FLOOR:
				placeBarrelAt((IMapCell.Floor) mc, c, bk, false);
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	boolean placeBarrel(/* @Nullable */ HPool pool, /* @Nullable */ Collection<Coord> mandatoryPath,
			BarrelKind bk, Coord c, /* @Nullable */ PlacementFallbackStrategy strategy, boolean dry) {
		boolean placed = placeBarrelAt(mandatoryPath, c, bk, dry);
		if (placed || strategy == null)
			return true;
		final FallbackStrategyKind fsk = strategy.getFSKind();
		switch (fsk) {
		case CARDINALS:
		case OUTWARDS:
			final Direction[] alts = fsk == FallbackStrategyKind.CARDINALS ? Direction.CARDINALS
					: Direction.OUTWARDS;
			for (int i = 0; i < alts.length && !placed; i++)
				placed |= placeBarrelAt(mandatoryPath, c.translate(alts[i]), bk, dry);
			return placed;
		case RADIUS:
			final ArrayList<Coord> circle = (ArrayList<Coord>) DungeonUtility.circle(c.x, c.y, 3,
					pool == null ? null : pool.obtainALC());
			final int bound = circle.size();
			for (int i = 0; i < bound && !placed; i++)
				placed |= placeBarrelAt(mandatoryPath, circle.get(i), bk, dry);
			if (pool != null)
				pool.freeALC(circle);
			return placed;
		}
		throw Utils.newUnmatchedISE(fsk);
	}

	/**
	 * @param gmap
	 * @param room
	 *            Where to place the barrels
	 * @param howMany
	 *            How many barrels to place
	 * @param bk
	 * @param dry
	 *            Whether this is a dry run.
	 * @param corners_
	 *            A shared buffer of size 4.
	 * @return {@code true} if the barrel spot could be placed
	 */
	private boolean placeBarrelsIn(RawMap gmap, Rectangle room, int howMany, BarrelKind bk, boolean dry,
			Coord[] corners_) {
		assert bk != null;
		final Coord[] corners = Rectangle.Utils.getAll4Corners(room, corners_);
		assert 4 <= corners.length;
		for (int i = 0; i < 4; i++) {
			prepareDirectionsBuffer(i);
			if (placeBarrelsAround(gmap, corners[i], howMany, bk, dry)) {
				if (!dry && Global.DEBUG)
					Global.log(SquidTags.GENERATION, "Placed a barrel spot of size " + howMany
							+ " in corner #" + i + " of " + room.toString().toLowerCase(), false);
				return true;
			}
		}
		return true;
	}

	private void prepareDirectionsBuffer(int i) {
		assert 0 <= i && i < 4;
		/* Must be consistent with code in Rectangle.Util.getAll4Corners */
		if (BUFFER == null)
			BUFFER = new Direction[9];
		BUFFER[0] = Direction.NONE;
		// i == 0 <=> DOWN_LEFT corner;
		// i == 1 <=> DOWN_RIGHT corner;
		// i == 2 <=> UP_RIGHT corner;
		// i == 3 <=> UP_LEFT corner;
		switch (i) {
		case 0:
			BUFFER[1] = Direction.RIGHT;
			break;
		case 1:
			BUFFER[1] = Direction.UP;
			break;
		case 2:
			BUFFER[1] = Direction.LEFT;
			break;
		case 3:
			BUFFER[1] = Direction.DOWN;
			break;
		default:
			Global.log(SquidTags.GENERATION, "Unrecognized corner index: " + i, true);
			/* Do something nevertheless */
			prepareDirectionsBuffer(0);
		}

		for (int j = 2; j < BUFFER.length; j++)
			BUFFER[j] = BUFFER[j - 1].counterClockwise();
	}

	private boolean placeBarrelsAround(RawMap gmap, Coord walkable, int howMany, BarrelKind bk, boolean dry) {
		assert bk != null;
		if (level.waterPerlinAffectedCells == null) {
			if (Global.DEBUG)
				Global.errLog(SquidTags.GENERATION, "Perlin cells must be set before calling 'placeBarrels'");
			return false;
		} else {
			if (level.waterPerlinAffectedCells.contains(walkable))
				/*
				 * This rules out shallow water, that is perlin affected; but
				 * also monsters-walkable. This is also required for the
				 * creation of Walls to be correct; because shallow water is
				 * walkable meaning we cast cells to Stackable when we see it.
				 */
				return false;
		}

		int placeds = 0;
		int dir = 0;
		while (placeds < howMany && dir < BUFFER.length) {
			final Direction d = BUFFER[dir];
			placeds += placeBarrelAt(gmap.pathBetweenStairs, walkable.translate(d), bk, dry) ? 1 : 0;
			dir++;
		}
		final boolean result = placeds == howMany;
		return result;
	}

	/** @return Whether the barrel could be placed */
	private boolean placeBarrelAt(/* @Nullable */ Collection<Coord> mandatoryPath, Coord c, BarrelKind bk,
			boolean dry) {
		assert bk != null;
		if (!DungeonUtility.inLevel(level.grid.map, c))
			return false;
		if (mandatoryPath != null && mandatoryPath.contains(c))
			return false;
		final IMapCell sge = level.grid.map[c.x][c.y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			if (stack.getOnFloor() != null)
				return false;
			assert stack.getWalker() == null;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (stack.hasAttribute(fa)) {
					switch (fa) {
					case BARREL:
					case DOOR:
					case ITEM:
					case ON_FIRE:
						return false;
					case TRAP:
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}
			return placeBarrelAt(stack, c, bk, dry);
		case CHASM:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	private boolean placeBarrelAt(IMapCell.Floor f, Coord c, BarrelKind bk, boolean dry) {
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

	void placeForges(LevelGenerator lg) {
		if (instructions != null && instructions.getForges() != null) {
			placeForgesAsInstructed();
			return;
		}

		final EnumMap<ForgeKind, Integer> forges = lg.getForges(level.depth);
		int requested = 0;
		int placed = 0;
		for (ForgeKind fk : ForgeKind.values()) {
			Integer nb = forges.get(fk);
			if (nb == null || nb == 0)
				continue;
			requested += nb;
			while (1 <= nb) {
				if (placeForge(fk))
					placed += 1;
				nb--;
			}
		}
		if (0 < requested && Global.DEBUG) {
			Global.log(SquidTags.GENERATION, "Placed " + placed + " forge" + (placed == 1 ? "" : "s") + " ("
					+ requested + " requested)", false);
		}
	}

	private void placeForgesAsInstructed() {
		if (instructions == null)
			return;
		final Map<Coord, ForgeKind> forges = instructions.getForges();
		if (forges == null || forges.isEmpty())
			return;
		for (Map.Entry<Coord, ForgeKind> entry : forges.entrySet()) {
			final Coord c = entry.getKey();
			final ForgeKind fk = entry.getValue();
			if (c == null || fk == null || !DungeonUtility.inLevel(level.rawMap, c)) {
				Global.infoLog(Tags.CUSTOM_MAP, "Unexpected case in forge placement in custom map creation");
				continue;
			}
			if (!placeForge(c.x, c.y, fk)) {
				Global.infoLog(Tags.CUSTOM_MAP, "Could not place forge at " + c.x + "," + c.y
						+ ". Is a neighbor cell cardinally accessible ?");
			}
		}
	}

	private boolean placeForge(ForgeKind fk) {
		int roll = 0;
		final int width = level.grid.map.length;
		final int length = width == 0 ? 0 : level.grid.map[0].length;
		if (width == 0 || length == 0)
			return false;
		final int bound = 64;

		while (roll < bound) {
			roll++;

			final boolean placed = placeForge(stable.nextInt(width), stable.nextInt(length), fk);
			if (placed)
				return true;
		}

		Global.log(SquidTags.GENERATION, "Could not place " + fk + " after " + bound + "trials.", false);
		return false;
	}

	private boolean placeForge(int x, int y, ForgeKind fk) {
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
					final Coord neighborc = Coord.get(x, y).translate(d);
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
							final IMapCell.Wall novel = new Forge(fk);
							level.grid.set(x, y, novel);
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
	 * @param p
	 * @param nb
	 *            The group's size.
	 * @return Whether a group can be placed around {@code p}.
	 */
	private boolean canPlaceGroupAround(Coord p, int nb, boolean waterborn, boolean flying) {
		final int width = level.rawMap.length;
		final int height = width == 0 ? 0 : level.rawMap[0].length;
		int remains = nb;
		final IMapCell[][] map = level.grid.map;
		final Direction[] dirs = Direction.values();
		for (int i = 0; i < dirs.length && 0 < remains; i++) {
			final Direction dir = dirs[i];
			if (dir == Direction.NONE)
				continue;
			final Coord q = p.translate(dir);
			if (q.x < 0 || q.y < 0 || width <= q.x || height <= q.y)
				continue;
			if (map[q.x][q.y].canPutAnimate(waterborn, flying, false))
				remains--;
		}
		return remains == 0;
	}

	private boolean canPutFire(List<Coord> cs) {
		final int sz = cs.size();
		for (int i = 0; i < sz; i++) {
			final Coord c = cs.get(i);
			if (canPutFire(c.x, c.y))
				return true;
		}
		return false;
	}

	private boolean canPutFire(int x, int y) {
		final IMapCell[][] map = level.grid.map;
		if (!DungeonUtility.inLevel(map, x, y))
			return false;
		final IMapCell sge = map[x][y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			if (stack.getWalker() != null)
				return false;
			if (stack.getOnFloor() != null)
				return false;
			if (stack.hasAnyAttribute() || stack.hasAnyFeature())
				return false;
			final FloorTerrain lop = stack.getLiquidOrPlant();
			if (lop != null) {
				switch (lop.kind) {
				case LAVA:
				case TOMB:
				case SHALLOW_WATER:
				case DEEP_WATER:
					return false;
				case BENCH:
				case CHASM_NEIGHBOR:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
				case MUD:
					break;
				}
			}
			return true;
		case CHASM:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	private boolean placeFire(Coord desired, List<Coord> fallback) {
		if (placeFire(desired.x, desired.y))
			return true;
		final int sz = fallback.size();
		for (int i = 0; i < sz; i++) {
			final Coord c = fallback.get(i);
			if (placeFire(c.x, c.y))
				return true;
		}
		return false;
	}

	private boolean placeFire(int x, int y) {
		if (canPutFire(x, y)) {
			final IMapCell sge = level.grid.map[x][y];
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			stack.turnFire(true);
			return true;
		} else
			return false;
	}

	/**
	 * @param acc
	 *            Where to record the monster if placed.
	 * @return Whether the monster could be placed
	 */
	boolean placeDangerousMonster(IItemGenerator iig, RawMap gmap, ZOIComputer zoi, IAnimate dangerous,
			Collection<IAnimate> acc) {
		final MKind mkind = dangerous.getMonsterKind();
		final boolean waterborn = mkind.isWaterborn();
		final boolean flying = dangerous.isFlying();
		/* Place in a room that isn't on the mandatory path */
		int inspected = 0;
		for (Rectangle rectangle : stable.getRandomStartIterable(gmap.getRectangleRooms())) {
			inspected++;
			if (Rectangle.Utils.containsAny(rectangle, gmap.pathBetweenStairs))
				/* Room is on mandatory path. Skip it. */
				continue;
			if (!canPlaceWalkersIn(1, Rectangle.Utils.cellsList(rectangle), waterborn, flying))
				continue;
			/* Let's do it */
			final Collection<IAnimate> monsters = new ArrayList<>(1);
			monsters.add(dangerous);
			final AI mas = dangerous.getAI();
			/* Dangerous monsters are always sleeping */
			mas.setSleeping();
			final Iterator<Coord> places = stable.shuffle(rectangle.getAll()).iterator();
			placeMonstersIn(monsters, places, acc);
			level.putRedCarpet(zoi, detail, rectangle);
			level.redCarpetRooms.add(gmap.getIndex(rectangle));
			/* Book the room */
			gmap.removeRectangleRoom(rectangle);
			/* Put a reward in the room */
			placeItem(iig.getReward(stable), Rectangle.Utils.cells(rectangle));
			return true;
		}
		Global.logIfDebug(SquidTags.GENERATION, "Could not place dangerous monster: " + dangerous + " ("
				+ inspected + " room" + (inspected == 1 ? " was" : "s were") + " inspected)", false);
		return false;
	}

	/**
	 * @param lg
	 * @param gmap
	 * @param monster
	 * @param group_
	 * @param candidate
	 *            Where to place {@code monster}, and hereby the group around
	 *            him.
	 * @param result
	 *            Where to add monsters that have been placed
	 * @return Whether 'monster' could be placed.
	 */
	boolean placeMonstersGroup(LevelGenerator lg, RawMap gmap, IAnimate monster, IGroup group_,
			Coord candidate, Collection<IAnimate> result) {
		final Set<IAnimate> members = group_.getMembers();
		final MKind mkind = monster.getMonsterKind();
		final boolean waterborn = mkind.isWaterborn();
		final boolean flying = monster.isFlying();

		final boolean bustCampQuest = false;
		/* FIXME CH Until fire is ready */
		// if
		// (QuestUtil.acceptedGroupKindForBustCampQuest(mkind.getGroupKind())) {
		// if (lg.forceOneQuest(level.depth, QuestKind.FIRECAMP))
		// bustCampQuest = true;
		// else {
		// final int probaBound = lg.questProbability(level.depth,
		// QuestKind.FIRECAMP);
		// bustCampQuest = 0 < probaBound && (stable.nextInt(probaBound) == 0);
		// }
		// } else
		// bustCampQuest = false;
		// }

		if (bustCampQuest) {
			/* Let's do a camp */
			final boolean done = placeFireCamp(group_, gmap, result);
			if (done)
				return true;
		}

		if (!level.grid.map[candidate.x][candidate.y].canPutAnimate(waterborn, flying, false))
			/* Cannot place 'candidate' */
			return false;

		final int nbToPlaceAround = members.size() - 1;
		if (!canPlaceGroupAround(candidate, nbToPlaceAround, waterborn, flying))
			/* Cannot place group around */
			return false;

		/* We're good to go */
		/* Place 'monster' at 'candidate' */
		level.setWalkerOrEngraved(level.grid, candidate, monster, false, false);
		final boolean added = result.add(monster);
		assert added : "Monster got placed twice";
		/* Then place the rest of the group */
		int placedsAround = 0;
		final Iterator<Coord> gi = new SquidIterators.AroundCounterClockWise(width, height, candidate);
		final List<IAnimate> membersl = new ArrayList<IAnimate>(members);
		final ListIterator<IAnimate> mit = membersl.listIterator();
		while (gi.hasNext() && mit.hasNext()) {
			final IAnimate member = mit.next();
			if (member == monster)
				/* Placed already */
				continue;
			if (result.contains(member)) {
				Global.errLog(SquidTags.GENERATION, "Avoiding to place a monster twice in a group: " + member
						+ ". This is a bug that should be corrected, despite that I can circumvent it.");
				continue;
			}
			final Coord q = gi.next();
			if (level.grid.map[q.x][q.y].canPutAnimate(waterborn, flying, false)) {
				level.setWalkerOrEngraved(level.grid, q, member, false, false);
				final boolean added_ = result.add(member);
				assert added_ : "Monster got placed twice";
				placedsAround++;
			} else {
				mit.previous();
			}
		}
		final boolean allPlaceds = placedsAround == nbToPlaceAround;
		if (!allPlaceds) {
			Global.errLog(SquidTags.GENERATION,
					"Could place only " + placedsAround + " group member" + (placedsAround == 1 ? "" : "s")
							+ " around center, whereas it seemed possible before to place " + nbToPlaceAround
							+ " member" + (nbToPlaceAround == 1 ? "" : "s") + " around.");
		}
		/* Because 'candidate' has been placed */
		return true;
	}

	/**
	 * @param group_
	 * @param gmap
	 * @param acc
	 *            Where to record placed monsters.
	 */
	private boolean placeFireCamp(IGroup group_, RawMap gmap, Collection<IAnimate> acc) {
		final Set<IAnimate> members = group_.getMembers();
		final int nbMonsters = members.size();
		if (nbMonsters == 0)
			return false;
		final boolean waterborn;
		final boolean flying;
		{
			final IAnimate fst = members.iterator().next();
			waterborn = fst.getMonsterKind().isWaterborn();
			flying = fst.isFlying();
		}
		/* Let's do a camp */
		for (Rectangle rectangle : stable.getRandomStartIterable(gmap.getRectangleRooms())) {
			/* *2 to be able to place monsters not packed */
			final int rsz = Rectangle.Utils.size(rectangle);
			if (rsz < nbMonsters * 2)
				/* Too small */
				continue;
			final List<Coord> cells = Rectangle.Utils.cellsList(rectangle);
			if (!canPlaceWalkersIn(nbMonsters, cells, waterborn, flying) || !canPutFire(cells))
				continue;
			final List<Coord> shuffle = stable.shuffle(cells);
			final Coord center = Rectangle.Utils.center(rectangle);
			placeFire(center, shuffle);
			final boolean allPut = placeMonstersIn(members, shuffle.iterator(), acc);
			if (!allPut)
				Global.infoLog(SquidTags.GENERATION,
						"Could not place all monsters of a Group into a Rectangle. This is a harmless bug.");
			/* Half of the monsters of a camp are sleeping */
			for (IAnimate member : members) {
				if (stable.nextBoolean())
					member.getAI().setSleeping();
			}
			/* Book the room */
			gmap.removeRectangleRoom(rectangle);
			Global.logIfDebug(SquidTags.GENERATION, "Placed a fire camp with " + members.size()
					+ " members around " + center.x + "," + center.y, false);
			return true;
		}
		Global.logIfDebug(SquidTags.GENERATION,
				"Could not honor request for " + QuestKind.FIRECAMP + " quest", false);
		return false;
	}

	/* We don't need to record monsters, because they are engraved */
	void placeCemetery(Global global, LevelGenerator lg, RawMap gmap) {
		if (instructions != null && instructions.getTombs() != null) {
			placeTombsAsInstructed();
			return;
		}

		final boolean doIt;
		if (lg.forceOneQuest(level.depth, QuestKind.CEMETERY))
			doIt = true;
		else {
			final int proba = lg.questProbability(level.depth, QuestKind.CEMETERY);
			if (proba < 0)
				doIt = false;
			else
				doIt = stable.nextInt(proba) == 0;
		}

		if (!doIt)
			return;

		final List<Coord[]> grasses = gmap.getGrasses(level.grid.config);
		if (grasses.isEmpty()) {
			Global.infoLog(SquidTags.GENERATION,
					"Could not honor request to place a " + QuestKind.CEMETERY + " quest");
			return;
		}

		final MonstersFactory mf = getMonstersFactory(global);

		final int min = GroupKind.SKELETON_GROUP.getMinSize();
		final int max = GroupKind.SKELETON_GROUP.getMaxSize();
		/* We want a monsterless cemetery at depth 1, just for the demo */
		final int nbMonsters = level.depth == 1 ? 0 : stable.between(min, max + 1);

		for (Coord[] grass : grasses) {
			if (placeCemetery0(grass, nbMonsters, mf)) {
				lg.generatedQuestCallback(QuestKind.CEMETERY);
				return;
			}
		}

		/* Retry with the minimum number of monsters */

		for (Coord[] grass : grasses) {
			if (placeCemetery0(grass, min, mf)) {
				lg.generatedQuestCallback(QuestKind.CEMETERY);
				return;
			}
		}

		Global.infoLog(SquidTags.GENERATION, "Could not honor request to place a " + QuestKind.CEMETERY
				+ " quest, because patchs of grasses where too small");
	}

	private void placeTombsAsInstructed() {
		if (instructions == null)
			return;
		final List<Coord> tombs = instructions.getTombs();
		if (tombs == null || tombs.isEmpty())
			return;
		final int bound = tombs.size();
		for (int i = 0; i < bound; i++) {
			final Coord c = tombs.get(i);
			if (!DungeonUtility.inLevel(level.rawMap, c)) {
				/* Because should have been detected earlier */
				Global.infoLog(Tags.CUSTOM_MAP,
						"Cannot place tomb at " + c.x + "," + c.y + ". This is an internal bug.");
				continue;
			}
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				/* Because should have been detected earlier */
				Global.infoLog(Tags.CUSTOM_MAP,
						"Cannot place tomb at " + c.x + "," + c.y + ". This is an internal bug.");
				continue;
			case FLOOR:
				final IMapCell.Floor f = (IMapCell.Floor) mc;
				if (f.hasAnyAttribute()) {
					Global.infoLog(Tags.CUSTOM_MAP, "Not putting a tomb on a floor with a feature");
					continue;
				}
				final FloorTerrain lop = f.getLiquidOrPlant();
				if (f.getLiquidOrPlant() != null) {
					Global.infoLog(Tags.CUSTOM_MAP, "Not putting a tomb on a floor with a lop: " + lop);
					continue;
				}
				f.setStackTerrain(FloorTerrain.TOMB);
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

	}

	private boolean placeCemetery0(Coord[] grass, int nbMonsters, MonstersFactory mf) {
		if (grass.length * 2 < nbMonsters)
			/* Not large enough */
			return false;

		final List<Coord> availables = Utils.toArrayList(grass);

		int nbm = 0;

		int remaining = nbMonsters;
		/* Place monsters */
		nextMonster: while (0 < remaining) {
			for (Coord c : stable.getRandomStartIterable(availables)) {
				/* Valid cast, because grass cannot be on a wall */
				final IMapCell.Floor s = (IMapCell.Floor) level.grid.map[c.x][c.y];
				if (s.canPutAnimate(false, false, true)) {
					final IAnimate fresh = mf.createMonster(MKind.SKELETON);
					/*
					 * It is important to place a living monster, because
					 * StepEffect and RaiseEngravedMonsterEvent relies on that
					 * to avoid raising monsters that aren't in cemeteries.
					 */
					level.setWalkerOrEngraved(level.grid, c, fresh, true, false);
					/*
					 * No need to fill level#monsters, coz it's an engraved
					 * monster.
					 */
					remaining--;
					nbm++;
					continue nextMonster;
				}
			}
			/*
			 * Could not place the monster, there's no point trying the next
			 * ones
			 */
			break;
		}

		/*
		 * Now place tomb symbols. They are placed randomly, but we make sure
		 * that there are no two tombs adjacent.
		 */

		/* As many tombs as monsters */
		int nbTombs = nbMonsters == 0 ? /* We're at depth 1 */ 3 : (nbMonsters - remaining);

		final Set<Coord> tombs = new HashSet<>(nbTombs);

		nextTomb: while (0 < nbTombs) {
			for (Coord c : stable.getRandomStartIterable(availables)) {
				final IMapCell.Floor s = (IMapCell.Floor) level.grid.map[c.x][c.y];
				assert s.getLiquidOrPlant() != null && s.getLiquidOrPlant().kind == Kind.GRASS;
				/* 'true' or 'false' should not matter */
				if (Utils.isAdjacent(tombs, c.x, c.y, true) == null) {
					s.setStackTerrain(FloorTerrain.TOMB);
					tombs.add(c);
					nbTombs--;
					availables.remove(c);
					continue nextTomb;
				}
			}
			/* Could not place the requested number of tombs */
			break;
		}

		if (Global.DEBUG) {
			final int nbt = tombs.size();
			Global.infoLog(SquidTags.GENERATION, "Placed a cemetary with " + nbm + " monster"
					+ (nbm == 1 ? "" : "s") + " and " + nbt + " tomb" + (nbt == 1 ? "" : "s"));
		}

		/* No monsters were required, or monsters were placed */
		return nbMonsters == 0 || 0 < nbm;
	}

	private boolean canPlaceWalkersIn(int nb, List<Coord> cells, boolean waterborn, boolean flying) {
		final int csz = cells.size();
		if (csz < nb)
			/* Allocation less quick check */
			return false;
		final IMapCell[][] map = level.grid.map;
		int remains = nb;
		for (int i = 0; i < csz && 0 < remains; i++) {
			final Coord next = cells.get(i);
			if (!DungeonUtility.inLevel(level.rawMap, next))
				continue;
			if (map[next.x][next.y].canPutAnimate(waterborn, flying, false))
				remains--;
		}
		return remains == 0;
	}

	private boolean isReachableFromMove(Coord c, boolean cardinalOnly, boolean flying) {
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
				if (stack.canPutAnimate(false, flying, false))
					return true;
				continue;
			case WALL:
				continue;
			}
		}
		return false;
	}

	private boolean placeMonstersIn(Collection<IAnimate> group, Iterator<Coord> possibles,
			Collection<IAnimate> acc) {
		final Iterator<IAnimate> monsters = group.iterator();
		while (monsters.hasNext() && possibles.hasNext()) {
			final IAnimate monster = monsters.next();
			final boolean waterborn = monster.getMonsterKind().isWaterborn();
			final boolean flying = monster.isFlying();
			final Coord c = possibles.next();
			if (level.grid.map[c.x][c.y].canPutAnimate(waterborn, flying, false)) {
				assert !level.hasInCache(monster) : "Monster is being placed twice: " + monster;
				final boolean placed = level.setWalkerOrEngraved(level.grid, c, monster, false, false);
				assert placed;
				if (placed)
					acc.add(monster);
			}
		}
		if (monsters.hasNext()) {
			Global.infoLog(SquidTags.GENERATION,
					"Could not place all monsters into the given area. This is a harmless bug.");
			return false;
		} else
			return true;
	}

	/**
	 * @param item
	 * @param possibilities
	 *            Where {@code item} can be placed.
	 * @return Whether the item could be placed.
	 */
	private boolean placeItem(Item item, Iterator<Coord> possibilities) {
		if (item == null)
			return false;
		while (possibilities.hasNext()) {
			if (placeItem(possibilities.next(), item))
				return true;
		}
		return false;
	}

	/**
	 * @param items
	 * @return The items that have been placed
	 */
	List<Item> placeItems(Collection<? extends Item> items) {
		final List<Item> result = new ArrayList<>(items.size());

		final Iterator<? extends Item> it = items.iterator();
		nextItem: while (it.hasNext()) {
			final Item item = it.next();
			if (item == null)
				continue;
			int frustration = 0;
			while (frustration < 32) {
				final boolean placed = placeItem(stable.getRandomElement(level.floors), item);
				if (placed) {
					result.add(item);
					continue nextItem;
				} else
					frustration++;
			}
		}

		return result;
	}

	/**
	 * @return Whether the item could be placed.
	 */
	private boolean placeItem(Coord c, Item item) {
		final IMapCell[][] map = level.grid.map;
		final IMapCell mc = map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final Floor floor = (Floor) mc;
			if (floor.getOnFloor() != null)
				return false;
			if (isAcceptableForItemPlacement(floor.getLiquidOrPlant())) {
				floor.add(null, item, null);
				level.grid.update(c.x, c.y);
				Global.logIfDebug(SquidTags.GENERATION, "Placed a " + item + " at " + c, false);
				return true;
			} else
				return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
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
	 * When this method is called, players haven't been placed yet, but the
	 * starting arch/incoming stairs have been. This method books rooms in
	 * {@code gmap}.
	 * 
	 * @param lg
	 * @param iig
	 * @param gmap
	 * @return Monsters that have been placed.
	 */
	HashSet<IAnimate> placeMonsters(Global global, LevelGenerator lg, IItemGenerator iig, RawMap gmap) {
		if (instructions != null && instructions.getAnimates() != null) {
			return placeMonstersAsInstructed(global);
		}

		/* The longest sight distance, to be safe for all players */
		final double sightDistance = IRace.ELF.getSightDistance();

		final ZOIComputer zoi = new ZOIComputer(level, gmap);

		final IMonsterGenerator monsterGenerator = lg.getMonsterGenerator(level.depth);
		final Set<IAnimate> monstersToPut = new HashSet<>(
				monsterGenerator.getMonsters(stable, lg.getNumberOfMonsters(level.depth)));
		monsterGenerator.groupify(stable, monstersToPut);
		assert LevelPlacement.disjointGroups(monstersToPut);
		final HashSet<IAnimate> result = new HashSet<>(monstersToPut.size());
		final int nbTodos = monstersToPut.size();
		/*
		 * I don't cache the grid's map, because it is muted within the loop.
		 * Even if it should work, it would be brittle.
		 */
		/* Shared in between rolls */
		final List<Zone> possibleZones = new ArrayList<Zone>();
		nextMonster: for (IAnimate monster : monstersToPut) {
			if (result.contains(monster))
				/* Done already, happens if 'monster' is part of a group */
				continue;

			possibleZones.clear();

			final MKind monsterKind = monster.getMonsterKind();
			final boolean waterborn = monsterKind.isWaterborn();
			final boolean flying = monster.isFlying();
			final boolean recordZone;
			/* Possible zones where to put the monster, or null if none */
			if (waterborn) {
				possibleZones.add(new ListZone(level.deepWaters));
				recordZone = false;
			} else if (monsterKind.isFlying()) {
				final FMKind fkind = monsterKind.toFlyingKind();
				if (fkind != null && fkind.mustBeOnChasmInitially()) {
					possibleZones.addAll(gmap.getChasms());
					recordZone = !fkind.canLeaveInitialChasm();
				} else {
					possibleZones.add(new ListZone(stable.nextBoolean() ? level.chasms : level.floors));
					recordZone = false;
				}
			} else {
				possibleZones.add(new ListZone(level.floors));
				recordZone = false;
			}

			final boolean dangerous = lg.isDangerous(level.depth, monster.getMonsterKind());
			if (dangerous) {
				/* Zones not yet supported for dangerous monsters */
				placeDangerousMonster(iig, gmap, zoi, monster, result);
				continue nextMonster;
			}

			final int nbz = possibleZones.size();
			for (int z = 0; z < nbz; z++) {
				final Zone zone = possibleZones.get(z);
				final List<Coord> cells = zone.getAll();
				for (Coord p : stable.getRandomStartIterable(cells)) {
					final IMapCell sge = level.grid.map[p.x][p.y];
					if (!sge.canPutAnimate(waterborn, flying, false))
						continue;

					if (level.start != null && level.start.distance(p) <= sightDistance)
						/*
						 * Let's skip cells that are visible from the player's
						 * initial location. We don't compute the FOV, just use
						 * a distance.
						 */
						continue;

					final IGroup group_ = monster.getGroup();
					final boolean placed;
					if (group_ == null) {
						/* Single monster placement */
						level.setWalkerOrEngraved(level.grid, p, monster, false, false);
						if (recordZone)
							monster.getAI().setZone(zone);
						result.add(monster);
						placed = true;
					} else {
						placed = placeMonstersGroup(lg, gmap, monster, group_, p, result);
						if (placed && recordZone) {
							for (IAnimate member : group_.getMembers())
								member.getAI().setZone(zone);
						}
					}

					if (placed)
						continue nextMonster;
					/* else loop on possible positions */
				}
			}
			/* Loop on next monster */
		}

		if (result.size() < nbTodos) {
			Global.logIfDebug(SquidTags.GENERATION,
					"I had " + nbTodos + " monsters to put, but only " + result.size() + " have been put",
					false);
		}

		return result;
	}

	private HashSet<IAnimate> placeMonstersAsInstructed(Global global) {
		if (instructions == null)
			return new HashSet<IAnimate>();
		final Map<Coord, MKind> animates = instructions.getAnimates();
		if (animates == null)
			return new HashSet<IAnimate>();
		final HashSet<IAnimate> result = new HashSet<IAnimate>(animates.size());
		final MonstersFactory mf = getMonstersFactory(global);
		for (Map.Entry<Coord, MKind> entry : animates.entrySet()) {
			final Coord c = entry.getKey();
			final MKind mk = entry.getValue();
			if (!DungeonUtility.inLevel(level.rawMap, c)) {
				assert false;
				continue;
			}
			final IMapCell mc = level.grid.map[c.x][c.y];
			if (mc.canPutAnimate(mk.isWaterborn(), mk.isFlying(), false)) {
				final IAnimate animate = mf.createMonster(mk);
				final boolean added = level.setWalkerOrEngraved(level.grid, c, animate, false, false);
				if (added)
					result.add(animate);
			}
		}
		return result;
	}

	private MonstersFactory getMonstersFactory(Global global) {
		if (monstersFactory == null)
			monstersFactory = new MonstersFactory(global);
		return monstersFactory;
	}

	void placeGravas() {
		if (instructions == null)
			return;
		final List<Coord> gravas = instructions.getGravas();
		if (gravas == null)
			/* Nothing to do, as gravas aren't autogenerated */
			return;
		final int bound = gravas.size();
		int dones = 0;
		nextCoord: for (int i = 0; i < bound; i++) {
			final Coord c = gravas.get(i);
			if (c == null) {
				Global.errLog(Tags.CUSTOM_MAP, "Skipping null grava coord.");
				continue;
			}
			if (!DungeonUtility.inLevel(level.rawMap, c)) {
				Global.errLog(Tags.CUSTOM_MAP, "Skipping oob grava: " + c);
				continue;
			}
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				Global.errLog(Tags.CUSTOM_MAP, "Skipping grava on " + mc.getMapCellKind());
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final FloorTerrain lop = floor.getLiquidOrPlant();
				if (lop != null) {
					Global.infoLog(Tags.CUSTOM_MAP,
							"Not replacing lop: " + lop + " by grava. This is unexpected.");
					continue;
				}
				for (FloorAttribute fa : FloorAttribute.values()) {
					switch (fa) {
					case BARREL:
					case ITEM:
					case ON_FIRE:
					case TRAP:
						continue;
					case DOOR:
						if (floor.hasAttribute(fa)) {
							Global.infoLog(Tags.CUSTOM_MAP, "Not placing grava on door. This is unexpected.");
							continue nextCoord;
						}
					}
				}
				floor.setStackTerrain(FloorTerrain.GRAVAS);
				dones++;
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		if (dones != bound)
			Global.infoLog(Tags.CUSTOM_MAP, "Could not honor placement of " + bound + ". Placed " + dones);
	}

	void placeBookshelfs() {
		if (instructions == null)
			return;
		final List<Coord> bookshelfs = instructions.getBookshelfs();
		if (bookshelfs == null)
			return;
		int dones = 0;
		final int bound = bookshelfs.size();
		for (int i = 0; i < bound; i++) {
			final Coord c = bookshelfs.get(i);
			if (c == null) {
				Global.errLog(Tags.CUSTOM_MAP, "Skipping null bookshelf coord.");
				continue;
			}
			if (!DungeonUtility.inLevel(level.rawMap, c)) {
				Global.errLog(Tags.CUSTOM_MAP, "Skipping oob bookshelf : " + c);
				continue;
			}
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				Global.errLog(Tags.CUSTOM_MAP, "Skipping bookshelf on " + mc.getMapCellKind());
				continue;
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				switch (wall.getWallKind()) {
				case ALTAR:
				case CHEST:
				case FORGE:
				case ITEM_ON_RACK:
				case STAIR:
				case TORCH:
					Global.errLog(Tags.CUSTOM_MAP, "Skipping grava on " + wall.getWallKind());
					continue;
				case BOOKSHELF:
					continue;
				case VANILLA:
					final IMapCell.Wall bookshelf = new Bookshelf(c.x, c.y, null);
					level.grid.set(c.x, c.y, bookshelf);
					dones++;
					continue;
				}
				throw Utils.newUnmatchedISE(wall.getWallKind());
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		if (dones != bound)
			Global.infoLog(Tags.CUSTOM_MAP,
					"Could not honor placement of " + bound + " bookshelfs. Placed " + dones + ".");
	}

	void placeBenchs() {
		if (instructions == null)
			return;
		final List<Coord> benchs = instructions.getBenchs();
		if (benchs == null)
			return;
		int dones = 0;
		final int bound = benchs.size();
		nextCoord: for (int i = 0; i < bound; i++) {
			final Coord c = benchs.get(i);
			if (c == null) {
				Global.errLog(Tags.CUSTOM_MAP, "Skipping null bench coord.");
				continue;
			}
			if (!DungeonUtility.inLevel(level.rawMap, c)) {
				Global.errLog(Tags.CUSTOM_MAP, "Skipping oob bench: " + c);
				continue;
			}
			final IMapCell mc = level.grid.map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				Global.errLog(Tags.CUSTOM_MAP, "Skipping bookshelf on " + mc.getMapCellKind());
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final FloorTerrain lop = floor.getLiquidOrPlant();
				if (lop != null) {
					Global.infoLog(Tags.CUSTOM_MAP,
							"Not replacing lop: " + lop + " by bench. This is unexpected.");
					continue;
				}
				for (FloorAttribute fa : FloorAttribute.values()) {
					switch (fa) {
					case ITEM:
						continue;
					case TRAP:
					case ON_FIRE:
					case BARREL:
					case DOOR:
						if (floor.hasAttribute(fa)) {
							Global.infoLog(Tags.CUSTOM_MAP,
									"Not placing grava on floor with " + fa + ". This is unexpected.");
							continue nextCoord;
						}
					}
				}
				floor.setStackTerrain(FloorTerrain.BENCH);
				dones++;
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		if (dones != bound)
			Global.infoLog(Tags.CUSTOM_MAP,
					"Could not honor placement of " + bound + " benchs. Placed " + dones + ".");
	}

	/**
	 * @param acc
	 *            Where to record created monsters.
	 */
	boolean placeGoblinThroneRoom(Global global, LevelGenerator lg, IItemGenerator ig, RawMap rmap,
			Collection<IAnimate> acc) {
		final int d = level.depth;
		final int queenProba = lg.questProbability(d, QuestKind.GOBLIN_QUEEN);
		final int kingProba = lg.questProbability(d, QuestKind.GOBLIN_KING);
		final boolean queen = lg.forceOneQuest(d, QuestKind.GOBLIN_QUEEN)
				|| (0 < queenProba && stable.nextInt(queenProba) == 0);
		final boolean king = queen ? false
				: lg.forceOneQuest(d, QuestKind.GOBLIN_KING)
						|| (0 < kingProba && stable.nextInt(kingProba) == 0);
		final boolean mustBeAbandoned;
		if (!queen && !king) {
			if (0 < lg.numberDoneAlready(QuestKind.ABANDONED_THRONE_ROOM))
				/* Done already */
				return false;
			mustBeAbandoned = lg.forceOneQuest(level.depth, QuestKind.ABANDONED_THRONE_ROOM)
					|| stable.nextBoolean();
			if (!mustBeAbandoned)
				return false;
		} else
			mustBeAbandoned = false;
		assert !(queen && king);
		final List<Rectangle> rectRooms = rmap.getRectangleRooms();
		final int nbRectRooms = rectRooms.size();
		if (nbRectRooms == 0)
			/* Cannot do */
			return false;
		final ByRef<Zone> redCarpetZone = ByRef.make(null);
		for (Rectangle rectRoom : rectRooms) {
			final int width = rectRoom.getWidth();
			if (width < 5)
				continue;
			final int height = rectRoom.getHeight();
			if (height < 5)
				continue;
			/* The default */
			redCarpetZone.set(rectRoom);
			if (buildGoblinThroneRoom(global, lg, ig, rmap, rectRoom, queen, mustBeAbandoned, redCarpetZone,
					acc)) {
				/* Book the room */
				rmap.removeRectangleRoom(rectRoom);
				final Zone redCarpet = redCarpetZone.get();
				if (redCarpet == null) {
					Global.errLog(SquidTags.GENERATION, "Red carpet zone of gobling throne room is null.");
				} else {
					if (level.redCarpetZones == null)
						level.redCarpetZones = new ArrayList<Zone>();
					level.redCarpetZones.add(redCarpet);
					level.putRedCarpet(detail, redCarpet);
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * @param redCarpetZone
	 *            THe red carpet zone to use, if not {@code room}.
	 * @param acc
	 *            Where to add created monsters.
	 */
	private boolean buildGoblinThroneRoom(Global global, LevelGenerator lg, IItemGenerator iig, RawMap rmap,
			Rectangle room, boolean queenOrKing, boolean mustBeAbandoned, ByRef<Zone> redCarpetZone,
			Collection<IAnimate> acc) {
		final HPool pool = global.pool;
		final List<Coord> throneFloor = new ArrayList<Coord>(room.getAll());
		/* Place the pillars */
		final Rectangle inside = Rectangle.Utils.shrink(room);
		final Direction open = stable.getRandomElement(Direction.CARDINALS);
		final ArrayList<Coord> buffer = pool.obtainALC();
		final HashSet<Coord> pillars = pool.obtainSC();
		try {
			Coord bookshelfCenter = null;
			final Iterator<Item> items = mustBeAbandoned ? null
					: iig.getBookshelfInGoblinThroneRoom(stable, 1 + (stable.nextBoolean() ? 1 : 0))
							.iterator();
			for (Direction dir : Direction.CARDINALS) {
				if (dir.equals(open))
					continue;

				if (bookshelfCenter == null) {
					buffer.clear();
					final List<Coord> border = Rectangle.Utils.getBorder(room, dir, buffer);
					if (2 <= border.size()) {
						/*
						 * Because the bookshelf is of size 2 or 3, do not put
						 * its center on the edge of a border:
						 */
						border.remove(0);
						border.remove(border.size() - 1);
						bookshelfCenter = placeBookshelf(pool, border, dir, items, false);
					}
				}

				{
					buffer.clear();
					final List<Coord> border = Rectangle.Utils.getBorder(inside, dir, buffer);
					makeHolyWall(pool, border, pillars, false);
				}
			}
			throneFloor.removeAll(pillars);
			boolean abandonedRoom = mustBeAbandoned;
			{
				final int sz = throneFloor.size();
				for (int i = 0; i < sz && !abandonedRoom; i++) {
					final Coord inThroneRoom = throneFloor.get(i);
					if (level.grid.calculateLOS(false, level.start.x, level.start.y, inThroneRoom.x,
							inThroneRoom.y)) {
						abandonedRoom = true;
						break;
					}
				}
			}
			if (abandonedRoom && bookshelfCenter != null) {
				emptyBookshelfIfAnyAt(bookshelfCenter);
				for (Direction dir : Direction.OUTWARDS)
					emptyBookshelfIfAnyAt(bookshelfCenter.translate(dir));
			}
			/* Locations where monsters are placed, null <==> empty */
			final HashSet<Coord> forbiddenChestLocations;
			if (abandonedRoom) {
				forbiddenChestLocations = null;

				/* Destroy some of the red carpet */
				final ArrayList<Coord> shuffle = pool.obtainALC();
				try {
					final List<Coord> holyRedCarpet = new ArrayList<Coord>(throneFloor.size() / 3);
					{
						/* Take 1/2 of the floor */
						stable.shuffle(throneFloor, shuffle);
						final int sz = shuffle.size();
						for (int i = 0; i < sz; i += 2)
							holyRedCarpet.add(shuffle.get(i));
					}
					shuffle.clear();
					{
						/* Take 1/2 of the pillars */
						stable.shuffle(pillars, shuffle);
						final int sz = shuffle.size();
						for (int i = 0; i < sz; i += 2)
							holyRedCarpet.add(shuffle.get(i));
					}
					redCarpetZone.set(new ListZone(holyRedCarpet));
				} finally {
					pool.freeALC(shuffle);
				}
				lg.generatedQuestCallback(QuestKind.ABANDONED_THRONE_ROOM);
			} else {
				final MonstersFactory mf = new MonstersFactory(global);
				final IMonsterGenerator.ByNumber img = IQuest.QuestUtil.monsterGeneratorForGoblinQuest(mf,
						queenOrKing);
				final List<IAnimate> monsters = img.getMonsters(stable,
						/* doesn't matter */ 0);
				img.groupify(stable, monsters);
				/*
				 * We want the king/queen to be first, because the first monster
				 * has more chance to be put.
				 */
				Collections.sort(monsters, new Comparator<IAnimate>() {
					@Override
					public int compare(IAnimate o1, IAnimate o2) {
						final MKind m1 = o1.getMonsterKind();
						if (m1 == MKind.GOBLIN_KING || m1 == MKind.GOBLIN_QUEEN)
							return -1;
						final MKind m2 = o2.getMonsterKind();
						if (m2 == MKind.GOBLIN_KING || m2 == MKind.GOBLIN_QUEEN)
							return 1;
						return 0;
					}
				});
				final int nbb = monsters.size();
				final Zone throneFloorZone = new ListZone(throneFloor);
				/* Tell monsters to stay in the throne room */
				for (int i = 0; i < nbb; i++)
					monsters.get(i).getAI().setZone(throneFloorZone);
				placeMonstersIn(monsters, stable.shuffle(throneFloor).iterator(), acc);
				lg.generatedQuestCallback(queenOrKing ? QuestKind.GOBLIN_QUEEN : QuestKind.GOBLIN_KING);
				if (Global.DEBUG)
					Global.infoLog(SquidTags.GENERATION, "Placed a throne room in " + room);

				forbiddenChestLocations = pool.obtainSC();
				for (int i = 0; i < nbb; i++) {
					final IAnimate monster = monsters.get(i);
					if (acc.contains(monster)) {
						/* Got placed */
						forbiddenChestLocations.add(monster.toCoord());
					}
				}
			}

			{
				/* Place chests now */
				final List<Coord> shuffle = stable.shuffle(throneFloor);
				final int bound = shuffle.size();
				final int expectedNbChests = stable.nextInt(3) + 1;
				Item toPutInChest = abandonedRoom ? null : iig.getReward(stable);
				int placedChests = 0;
				for (int i = 0; i < bound && placedChests < expectedNbChests; i++) {
					final Coord floor = shuffle.get(i);
					if (rmap.pathBetweenStairs.contains(floor)
							|| (forbiddenChestLocations != null && forbiddenChestLocations.contains(floor)))
						continue;
					final boolean put = putChestInThroneRoomAt(rmap, floor, toPutInChest);
					if (put) {
						toPutInChest = null;
						placedChests++;
					}
				}

				if (forbiddenChestLocations != null)
					pool.freeSC(forbiddenChestLocations);
			}

			return true;
		} finally {
			pool.freeALC(buffer);
			pool.freeSC(pillars);
		}
	}

	private boolean putChestInThroneRoomAt(RawMap rmap, Coord c, /* @Nullable */ Item item) {
		if (!DungeonUtility.inLevel(level.grid.map, c))
			return false;
		for (Direction dir : Direction.OUTWARDS) {
			final Coord d = c.translate(dir);
			if (!DungeonUtility.inLevel(level.grid.map, d))
				continue;
			final IMapCell mc = level.grid.map[d.x][d.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				if (rmap.pathBetweenStairs.contains(d))
					return false;
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAnyAttribute() || floor.hasAnyFeature() || floor.getWalker() != null)
					return false;
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		final IMapCell mc = level.grid.map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasAnyAttribute() || floor.hasAnyFeature())
				return false;
			level.floors.remove(c);
			level.rawMap[c.x][c.y] = RawMapSymbol.WALL.getSym();
			break;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			if (wall.getWallKind() != IMapCell.Wall.WallKind.VANILLA)
				return false;
			break;
		}

		final Chest chest = new Chest(c.x, c.y, item);
		level.grid.set(c.x, c.y, chest);
		level.chests.add(c);
		Global.logIfDebug(SquidTags.GENERATION,
				"Placed a chest at " + c.x + "," + c.y + " containing " + (item == null ? "nothing" : item),
				false);
		return true;
	}

	/**
	 * Creates a wall out of 1/2 element in {@code line}. Fills {@code acc} with
	 * positions where a wall was created
	 */
	private void makeHolyWall(HPool pool, List<Coord> line, Collection<Coord> acc, boolean dry) {
		final int len = line.size();
		final boolean odd = len % 2 != 0;
		if (odd) {
			/* Easy, mark as follows: "xoxox" */
			for (int i = 0; i < len; i += 2) {
				final Coord c = line.get(i);
				if (makeWall(c, dry))
					acc.add(c);
			}
		} else {
			final int sz = line.size();
			if (sz == 0)
				return;
			/* Mark as follows: "xoox" (4) */
			/* Mark as follows: "xoxxox" (6) */
			/* Mark as follows: "xoxooxox" (8) */
			/* Mark as follows: "xoxoxxoxox" (10) */
			/* Mark as follows: "xoxoxooxoxox" (12) */
			final ArrayList<Coord> half = pool.obtainALC();
			try {
				/* Do left part of wall */
				takeHalf(line, true, half);
				if (!half.isEmpty() && half.size() % 2 == 0)
					half.remove(half.size() - 1);
				assert half.size() % 2 != 0;
				makeHolyWall(pool, half, acc, dry);
				half.clear();
				/* Do right part of wall */
				takeHalf(line, false, half);
				if (!half.isEmpty() && half.size() % 2 == 0)
					half.remove(0);
				assert half.size() % 2 != 0;
				makeHolyWall(pool, half, acc, dry);
			} finally {
				pool.freeALC(half);
			}
		}
	}

	private boolean makeWall(Coord c, boolean dry) {
		if (!DungeonUtility.inLevel(level.grid.map, c))
			return false;
		final IMapCell mc = level.grid.map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			if (cof.getWalker() != null)
				return false;
			else {
				if (!dry) {
					makeWall(c);
					level.chasms.remove(c);
				}
				return true;
			}
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.getWalker() != null)
				return false;
			if (floor.hasAnyAttribute())
				return false;
			else {
				if (!dry) {
					makeWall(c);
					level.floors.remove(c);
				}
				return true;
			}
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private void makeWall(Coord c) {
		level.grid.set(c.x, c.y, new VanillaWall(0));
		level.rawMap[c.x][c.y] = RawMapSymbol.WALL.sym;
	}

	/**
	 * Place a bookshelf {@code dir} of line.
	 * 
	 * @return The center of the bookshelf, if placed. Otherwise null.
	 */
	private Coord placeBookshelf(HPool pool, List<Coord> border, Direction dir,
			/* @Nullable */ Iterator<Item> items, boolean dry) {
		final ArrayList<Coord> buf = pool.obtainALC();
		try {
			final List<Coord> shuffle = stable.shuffle(border, buf);
			final int bound = shuffle.size();
			for (int i = 0; i < bound; i++) {
				final Coord center = shuffle.get(i);
				final Coord dcenter = center.translate(dir);
				if (placeBookshelfAround(dcenter, true, true, items, dry))
					return dcenter;
				if (placeBookshelfAround(dcenter, false, true, items, dry))
					return dcenter;
				if (placeBookshelfAround(dcenter, true, false, items, dry))
					return dcenter;
			}
			return null;
		} finally {
			pool.freeALC(buf);
		}
	}

	private boolean placeBookshelfAround(Coord center, boolean left, boolean right,
			/* @Nullable */ Iterator<Item> items, boolean dry) {
		int ok = 0;
		int expected = 1 + (left ? 1 : 0) + (right ? 1 : 0);
		if (placeBookshelfAt(center, null, true))
			ok++;
		else
			return false;
		if (left) {
			if (placeBookshelfAt(center.translate(Direction.LEFT), null, true))
				ok++;
			else
				return false;
		}
		if (right) {
			if (placeBookshelfAt(center.translate(Direction.RIGHT), null, true))
				ok++;
			else
				return false;
		}
		assert ok == expected;
		if (!dry) {
			placeBookshelfAt(center, items != null && items.hasNext() ? items.next() : null, false);
			if (left)
				placeBookshelfAt(center.translate(Direction.LEFT),
						items != null && items.hasNext() ? items.next() : null, false);
			if (right)
				placeBookshelfAt(center.translate(Direction.RIGHT),
						items != null && items.hasNext() ? items.next() : null, false);
		}
		return true;
	}

	private boolean placeBookshelfAt(Coord c, /* @Nullable */ Item item, boolean dry) {
		if (!DungeonUtility.inLevel(level.grid.map, c))
			return false;

		final IMapCell mc = level.grid.map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TORCH:
				return false;
			case VANILLA:
				if (!dry) {
					final IMapCell.Wall bookshelf = new Bookshelf(c.x, c.y, item);
					level.grid.set(c.x, c.y, bookshelf);
				}
				return true;
			}
			throw Utils.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private boolean emptyBookshelfIfAnyAt(Coord c) {
		if (!DungeonUtility.inLevel(level.grid.map, c))
			return false;
		final IMapCell mc = level.grid.map[c.x][c.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case BOOKSHELF:
				final Bookshelf shelf = (Bookshelf) wall;
				if (shelf.hasItem()) {
					shelf.removeItem();
					return true;
				} else
					return false;
			case ALTAR:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TORCH:
			case VANILLA:
				return false;
			}
			throw Utils.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	static boolean disjointGroups(Set<IAnimate> monsters) {
		final Set<IGroup> groups = new HashSet<>();
		for (IAnimate monster : monsters) {
			final IGroup group = monster.getGroup();
			if (group != null)
				groups.add(group);
		}
		final Set<IAnimate> inGroup = new HashSet<>();
		for (IGroup g : groups) {
			for (IAnimate ing : g.getMembers()) {
				if (inGroup.contains(ing))
					return false;
				inGroup.add(ing);
			}
		}
		return true;
	}

	static boolean acceptTorches(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall w = (IMapCell.Wall) mc;
			switch (w.getWallKind()) {
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case STAIR:
			case ITEM_ON_RACK:
			case TORCH:
				return false;
			case VANILLA:
				return true;
			}
			throw Utils.newUnmatchedISE(w.getWallKind());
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

	private static final <T> void takeHalf(List<T> l, boolean firstHalf, List<T> buf) {
		final int len = l.size();
		final int hlen = len / 2;
		final int start = firstHalf ? 0 : (hlen + (hlen * 2 == len ? 0 : 1));
		for (int i = 0; i < hlen; i++)
			buf.add(l.get(i + start));
	}
}
