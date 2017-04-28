package com.hgames.core.dm.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.dm.Coords;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.ForestColors;
import com.hgames.core.dm.color.MudColors;
import com.hgames.core.dm.game.Game.UnbuildableLevel;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.Grids;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.MapGenerator;
import com.hgames.core.dm.level.Searchs;
import com.hgames.lib.Pair;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.generation.corridor.CorridorComputer;
import com.hgames.rhogue.generation.corridor.Corridors;
import com.hgames.rhogue.zone.Zones;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.Splash;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonGenerator;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidgrid.mapping.MixedGenerator;
import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidgrid.zone.CoordPackerZone;
import squidpony.squidgrid.zone.ListZone;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;
import squidpony.squidmath.CoordPacker;
import squidpony.squidmath.RNG;

/**
 * The map generator for <em>Dungeon Mercenary</em>.
 * 
 * @author smelC
 */
public class DMMapGenerator implements MapGenerator {

	protected final RNG stable;
	protected static final PriorityCell<Pair<Coord, Coord>> PCELL2 = PriorityCell.createEmpty();

	public DMMapGenerator(RNG stable) {
		// Funky seeds for bridges: 134, 136, 150 (fix this last one)
		// TODO Correct problem with seed 132 (deep water makes
		// part of the dungeon unreachable)
		// See seed 258 for useless chasm-neighbor door
		this.stable = stable; // new RNG(seed++);
	}

	@Override
	public RawMap getRawMap(int depth) throws UnbuildableLevel {
		final int width = getSize(depth, true);
		final int height = getSize(depth, false);
		final DungeonGenerator dg = new DungeonGenerator(width, height, stable);
		final int wp = getWaterPercentage(depth);
		/* nah SquidLib's generator for water sucks */
		// dg.addWater(wp);
		dg.addGrass(getGrassPercentage(depth));
		dg.addDoors(getDoorsPercentage(depth), true);
		final char[][] baseMap;
		if (4 <= depth && depth <= 7) {
			/* Undead desolation */
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Using map generator for 4 <= depth <= 7");
			final MixedGenerator mg = new MixedGenerator(width, height, stable);
			mg.putBoxRoomCarvers(getBoxRoomCarvers(depth));
			mg.putCaveCarvers(getCaveCarvers(depth));
			mg.putRoundRoomCarvers(getRoundRoomCarvers(depth));
			mg.putWalledBoxRoomCarvers(getWalledBoxRoomCarvers(depth));
			mg.putWalledRoundRoomCarvers(getWalledRoundRoomCarvers(depth));
			baseMap = mg.generate();
		} else {
			baseMap = null;
			Global.infoLog(SquidTags.GENERATION, "Using map generator for depth < 4 && 8 <= depth");
		}
		final char[][] result = baseMap == null ? dg.generate(getTilesetType(depth)) : dg.generate(baseMap);

		/* Used to generate stairs */
		final List<Coord> validWallsForStairs = new ArrayList<Coord>(
				(result.length * (result.length == 0 ? 0 : result[0].length)) / 8);
		final List<Coord> eastWestDoors = new ArrayList<Coord>(16);
		final List<Coord> southNorthDoors = new ArrayList<Coord>(16);
		{
			/*
			 * This loop computes valid walls for stairs, swaps SquidLib's
			 * second symbol for doors, and compute doors.
			 */
			final char wall = RawMapSymbol.WALL.getSym();
			final char empty = RawMapSymbol.FLOOR.getSym();
			for (int i = 0; i < width; ++i) {
				for (int j = 0; j < height; j++) {
					final char c = result[i][j];
					if (c == Constants.SQUIDLIB_ADDITIONAL_DOOR) {
						final Coord coord = Coord.get(i, j);
						if (c == Constants.SQUIDLIB_ADDITIONAL_DOOR) {
							southNorthDoors.add(coord);
							/* Change symbol */
							result[i][j] = Constants.DOOR;
						} else
							eastWestDoors.add(coord);
						continue;
					}
					if (c != wall)
						continue;
					/*
					 * This code must be consistent with
					 * LightLevelPlacement::placeStair
					 */
					for (Direction d : Direction.CARDINALS) {
						if (d == Direction.NONE)
							continue;
						final int closex = i + d.deltaX;
						final int closey = j + d.deltaY;
						if (!DungeonUtility.inLevel(result, closex, closey))
							continue;
						final char ch = result[closex][closey];
						if (ch == empty) {
							validWallsForStairs.add(Coord.get(i, j));
							break;
						}
					}
				}
			}
		}

		final Coord stairUp;
		final Coord stairDown;
		{
			final boolean arch = depth == Level.STARTING_DEPTH;
			if (arch)
				stairUp = generateStartingArch(result);
			else
				stairUp = generateStair(result, stable, validWallsForStairs, false);
			assert stairUp != null;
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION,
						"Generated " + (arch ? "arch" : "upward stair") + " at " + stairUp);
			stairDown = generateStair(result, stable, validWallsForStairs, true);
			assert stairDown != null;
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Generated "
						+ (depth == Level.MAX_DEPTH ? "escape" : "downward stair") + " at " + stairDown);
		}

		result[stairUp.x][stairUp.y] = RawMapSymbol.STAIR_UP.getSym();
		result[stairDown.x][stairDown.y] = RawMapSymbol.STAIR_DOWN.getSym();

		final Set<Coord> betweenStairs;
		{
			final double[][] stairsMap = Searchs.astarMapForStairsPath(result);
			/*
			 * Find a path in-between stairs, and make sure water don't spill on
			 * that. If it does, turn it into shallow water (done below).
			 */
			final Queue<Coord> path = findCardinalPath(stairsMap, stairUp, stairDown);
			if (path == null) {
				if (Global.DEBUG)
					Global.errLog(SquidTags.GENERATION, "Discarding level " + Grids.printc(result));
				throw new UnbuildableLevel("Cannot find path between stairs");
			}
			betweenStairs = Utils.toHashSet(path);
		}

		final RawMap gmap = new RawMap(result, betweenStairs);

		if (0 < wp) {
			generateWater(result, betweenStairs, wp, stairUp, stairDown);
			assert gmap.hasStairs(stairUp, stairDown);
		}

		final int[] chasms = getChasms(depth);

		if (0 < chasms.length) {
			/* Generate chasms */
			final Splash spill = new Splash();
			spill.removeImpassableChar(RawMapSymbol.WALL.getSym());
			spill.addImpassableChar(RawMapSymbol.STAIR_UP.getSym());
			spill.addImpassableChar(RawMapSymbol.STAIR_DOWN.getSym());
			final char floor = RawMapSymbol.FLOOR.getSym();
			final char chasm = RawMapSymbol.CHASM.getSym();
			final Set<Character> acceptable = new HashSet<Character>(1);
			acceptable.add(floor);
			acceptable.add(RawMapSymbol.WALL.getSym());
			acceptable.add(RawMapSymbol.GRASS.getSym());
			@SuppressWarnings("unused")
			int nbBrigdes = stable.nextInt(chasms.length + 1);
			for (int percent : chasms) {
				if (percent <= 0)
					/* Should not happen */
					continue;
				final int nbCells = width * height;
				final Coord start = DungeonUtility.getRandomCell(stable, result, acceptable, 32);
				if (start == null)
					continue;
				final float fp = percent;
				final List<Coord> spilt = spill.spill(stable, result, start, Math.round(nbCells * (fp / 100)),
						2);
				final int bound = spilt.size();
				if (bound == 0)
					continue;
				final Iterator<Coord> it = spilt.iterator();
				boolean mayHaveBridge = false;
				while (it.hasNext()) {
					final Coord c = it.next();
					if (c.x <= 0 || c.y <= 0 || width - 1 <= c.x || height - 1 <= c.y) {
						it.remove();
						/* On the edge, do not take */
						continue;
					}
					if (betweenStairs.contains(c)) {
						/* Leave a bridge */
						/*
						 * This removes the door (if any); that would be weird
						 * on a bridge
						 */
						assert !(c.equals(stairDown) || c.equals(stairUp));
						result[c.x][c.y] = floor;
						eastWestDoors.remove(c);
						southNorthDoors.remove(c);
						it.remove();
						mayHaveBridge |= true;
						continue;
					}
					eastWestDoors.remove(c);
					southNorthDoors.remove(c);
					assert !(c.equals(stairDown) || c.equals(stairUp));
					result[c.x][c.y] = chasm;
				}
				if (mayHaveBridge) {
					/* Find the chasm's different parts */
					final ArrayList<short[]> seas = CoordPacker.split(CoordPacker.packSeveral(spilt));
					final int nbs = seas.size();
					for (int i = 0; i < nbs; i++) {
						final short[] packed = seas.get(i);
						gmap.addChasm(new CoordPackerZone(packed));
					}
				} else
					gmap.addChasm(new ListZone(spilt));
			}

			assert gmap.hasStairs(stairUp, stairDown);
			removeTooSmallChasms(gmap);
			assert gmap.hasStairs(stairUp, stairDown);

			if (gmap.hasChasm()) {
				/* Rebuild one, to be sure it's right */
				final double[][] stairsMap = Searchs.astarMapForStairsPath(result);
				fixConnectivityBrokenByChasms(gmap, stairsMap, stairUp, stairDown);
				assert gmap.hasStairs(stairUp, stairDown);
			}
		}

		/*
		 * Must be done after generating chasms, because chasms create useless
		 * doors.
		 */
		{
			int nbRemoveds = 0;
			nbRemoveds += removeUselessDoors(gmap.rawMap, eastWestDoors, true);
			nbRemoveds += removeUselessDoors(gmap.rawMap, southNorthDoors, false);
			if (1 <= nbRemoveds)
				Global.infoLog(SquidTags.GENERATION, "Removed " + nbRemoveds + " door"
						+ (nbRemoveds == 1 ? "" : "s") + " during postprocessing.");
		}

		assert isAll(gmap.rawMap, betweenStairs, getAcceptableForPathBetweenStairs());

		final CorridorComputer cc = buildCorridorComputer(gmap.rawMap);
		final Corridors corridors = cc.compute();
		for (Zone z : corridors.getAll()) {
			for (Coord c : z) {
				assert isCorridorCell(RawMapSymbol.ofSym(gmap.rawMap[c.x][c.y]));
				gmap.rawMap[c.x][c.y] = RawMapSymbol.HIGH_GRASS.sym;
			}
		}

		return gmap;
	}

	private void generateWater(char[][] rawMap, Set<Coord> betweenStairs, int wp, Coord stairUp,
			Coord stairDown) {
		/* Generate water */
		final int islands = wp / 10;
		final Splash spill = new Splash();
		for (RawMapSymbol rms : RawMapSymbol.values()) {
			switch (rms) {
			case DOOR:
			case FLOOR:
				/*
				 * If a case is added here, an assert below should change.
				 */
				/* Can spill water on */
				continue;
			case CHASM:
			case HIGH_GRASS:
			case GRASS:
			case SHALLOW_WATER:
			case STAIR_DOWN:
			case STAIR_UP:
			case WALL:
			case DEEP_WATER:
				/* cannot be spilled on */
				spill.addImpassableChar(rms.getSym());
				continue;
			}
		}
		final char floor = RawMapSymbol.FLOOR.getSym();
		final char deepWater = RawMapSymbol.DEEP_WATER.getSym();
		final char shallowWater = RawMapSymbol.SHALLOW_WATER.getSym();
		final char door = RawMapSymbol.DOOR.getSym();
		/* Doors can be passed, otherwise spills cannot expand enough */
		final int walkables = nonWallsCells(rawMap);
		final int totalVolume = (walkables * wp) / 100;
		final int eachIslandVolume = totalVolume / islands;
		final Set<Character> acceptable = new HashSet<Character>(1);
		acceptable.add(RawMapSymbol.FLOOR.getSym());
		for (int i = 0; i < islands; i++) {
			final Coord start = DungeonUtility.getRandomCell(stable, rawMap, acceptable, 32);
			if (start == null)
				continue;
			final Collection<Coord> spilled = spill.spill(stable, rawMap, start, eachIslandVolume, 0);
			for (Coord c : spilled) {
				final int x = c.x;
				final int y = c.y;
				/* Because of calls to 'addImpassableChar' above */
				assert rawMap[x][y] == floor || rawMap[x][y] == door
						|| rawMap[x][y] == Constants.SQUIDLIB_ADDITIONAL_DOOR;
				rawMap[x][y] = deepWater;
			}
			nextc: for (Coord c : spilled) {
				if (betweenStairs.contains(c)) {
					/* Leave path intact */
					rawMap[c.x][c.y] = shallowWater;
					continue nextc;
				}

				for (Direction dir : Direction.OUTWARDS) {
					final Coord d = c.translate(dir);
					if (!DungeonUtility.inLevel(rawMap, d))
						continue;
					final char ch = rawMap[d.x][d.y];
					switch (RawMapSymbol.ofSym(ch)) {
					case CHASM:
						assert false;
						continue;
					case STAIR_DOWN:
					case STAIR_UP:
					case WALL:
					case DEEP_WATER:
					case SHALLOW_WATER:
						continue;
					case DOOR:
					case FLOOR:
					case GRASS:
					case HIGH_GRASS:
						/*
						 * A frontier with walkable terrain, make it shallow
						 * water
						 */
						assert !(d.equals(stairDown) || d.equals(stairUp));
						rawMap[d.x][d.y] = shallowWater;
						continue nextc;
					}
					throw Utils.newUnmatchedISE(RawMapSymbol.ofSym(ch));
				}
			}
		}
	}

	private void removeTooSmallChasms(RawMap gmap) {
		final List<Zone> chasms = gmap.getChasms();
		if (chasms == null || chasms.isEmpty())
			/* Nothing to do */
			return;
		final Iterator<Zone> it = chasms.iterator();
		while (it.hasNext()) {
			final Zone chasm = it.next();
			if (chasm.size() <= 2) {
				changeSymbol(gmap, chasm, RawMapSymbol.CHASM, RawMapSymbol.FLOOR);
				it.remove();
			}
		}
	}

	private void fixConnectivityBrokenByChasms(RawMap gmap, double[][] stairsMap, Coord stairUp,
			Coord stairDown) {
		final List<Zone> chasms = gmap.getChasms();
		if (chasms == null || chasms.isEmpty())
			/* Nothing to do */
			return;
		final Set<Coord> border = new LinkedHashSet<Coord>(32);
		for (Zone chasm : chasms)
			addNonWallBorder(gmap.rawMap, chasm, border);
		// Zones reachable from a border cell, that are reachable from the
		// stair.
		final List<Set<Coord>> goodZones = new ArrayList<Set<Coord>>(8);
		final ArrayList<Coord> possibleBridgesStarts = new ArrayList<Coord>();
		// Zones reachable from a border cell, that aren't reachable from the
		// stair.
		final ArrayList<Set<Coord>> zonesToFix = new ArrayList<Set<Coord>>(8);
		for (Coord chasmBorder : border) {
			if (Coords.anyContains(goodZones, chasmBorder)) {
				assert possibleBridgesStarts.contains(chasmBorder);
				continue;
			}
			if (Coords.anyContains(zonesToFix, chasmBorder))
				continue;
			final Set<Coord> toFix = disconnectedZoneReachableFrom(gmap, chasmBorder);
			assert toFix == null || !toFix.contains(stairUp);
			assert toFix == null || !toFix.contains(stairDown);
			if (toFix == null || toFix.isEmpty()) {
				// Nothing to fix
				possibleBridgesStarts.add(chasmBorder);
				continue;
			}
			assert !Coords.anyContainsAny(goodZones, toFix);
			// assert !Coords.anyContainsAny(zonesToFix, toFix);
			final Queue<Coord> connection = findCardinalPath(stairsMap, stairUp, toFix.iterator().next());
			if (connection == null)
				zonesToFix.add(toFix);
			else {
				goodZones.add(toFix);
				System.out.println("Zone bordering chasm (of size " + toFix.size()
						+ ") is connected to the rest of the dungeon");
				for (Coord c : toFix) {
					if (border.contains(c)) {
						assert !possibleBridgesStarts.contains(c);
						possibleBridgesStarts.add(c);
					}
				}
			}
		}
		if (zonesToFix.isEmpty())
			return;
		if (Global.DEBUG) {
			final int nb = zonesToFix.size();
			Global.infoLog(SquidTags.GENERATION, "Chasm border has " + nb + " zone(s) to fix");
			final StringBuilder sizes = new StringBuilder();
			for (Collection<?> zoneToFix : zonesToFix)
				sizes.append((sizes.length() == 0 ? "" : ", ") + zoneToFix.size());
			Global.infoLog(SquidTags.GENERATION,
					"Size of the zone" + (nb == 1 ? "" : "s") + ": " + sizes.toString());
		}
		final ArrayList<Zone> zToFix = new ArrayList<Zone>(zonesToFix.size());
		for (Set<Coord> zoneToFix : zonesToFix)
			zToFix.add(new ListZone(new ArrayList<Coord>(zoneToFix)));
		// assert Zones.allDisjoint(zToFix);
		connectNeighbors(gmap, zToFix, 6);
		// assert Zones.allDisjoint(zToFix);
		if (zToFix.isEmpty())
			/* Nothing more to do */
			return;
		if (possibleBridgesStarts.isEmpty()) {
			Global.infoLog(SquidTags.GENERATION,
					"Cannot fix connectivity of zones disconnected by chasm, as there's no possible bridge starting point");
			return;
		}
		if (Global.DEBUG)
			Global.infoLog(SquidTags.GENERATION, "Still " + zToFix.size()
					+ " zone(s) to connect to the main dungeon, will be done with bridges");
		doGoodBridges(gmap, zToFix, possibleBridgesStarts);
		if (zToFix.isEmpty())
			/* Nothing more to do */
			return;
		doCrappyBridges(gmap, zToFix, possibleBridgesStarts);
	}

	private void doGoodBridges(RawMap gmap, ArrayList<Zone> zToFix, ArrayList<Coord> possibleBridgesStarts) {
		final List<Zone> chasms = gmap.getChasms();
		if (chasms == null || chasms.isEmpty()) {
			assert false;
			return;
		}
		final Coord chasmCenter = Zones.center(chasms);
		final ArrayList<List<Coord>> possibleBridgesEnd = new ArrayList<List<Coord>>(zToFix.size());
		final Iterator<Zone> it = zToFix.iterator();
		while (it.hasNext()) {
			final Zone z = it.next();
			final List<Coord> possibleEnds = cardinallyAccessibleChasmCells(gmap, z);
			if (possibleEnds.isEmpty()) {
				/* Zone cannot be connected, wallifying it */
				if (Global.DEBUG)
					Global.infoLog(SquidTags.GENERATION, "Turning zone of size " + z.size()
							+ " into walls, because it has no valid bridge endpoint");
				changeSymbol(gmap, z, null, RawMapSymbol.WALL);
				it.remove();
			} else
				possibleBridgesEnd.add(possibleEnds);
		}
		if (zToFix.isEmpty())
			return;
		/*
		 * 'false' conditions the use of 'getLastStraightBridgeDirection' below
		 */
		final BridgeBuilder bb = new BridgeBuilder(gmap, false);
		int i = -1;
		/* true if last bridge was east-west, false if north-south */
		Boolean lastOrientation = null;
		for (List<Coord> possibleBridgesEnds : possibleBridgesEnd) {
			i++;
			PCELL2.clear();
			for (Coord possibleBridgeStart : possibleBridgesStarts) {
				for (Coord possibleBridgeEnd : possibleBridgesEnds) {
					int priority = bb.build(stable, possibleBridgeStart, possibleBridgeEnd, null, true);
					if (lastOrientation != null) {
						final Direction dir = bb.getLastStraightBridgeDirection();
						final boolean orientation = dir == Direction.LEFT || dir == Direction.RIGHT;
						if (orientation == lastOrientation)
							/* Avoid successive parallel bridges */
							priority = priority * 3;
					}
					if (priority == 0)
						continue;
					final Coord bridgeCenter = mean(possibleBridgeStart, possibleBridgeEnd);
					priority += chasmCenter.distance(bridgeCenter);
					if (priority < 0)
						priority = 0;
					/* Take the shortest bridge closest to the chasm's center */
					PCELL2.union(Pair.of(possibleBridgeStart, possibleBridgeEnd), priority);
				}
			}
			final Pair<Coord, Coord> pair = PCELL2.get();
			if (pair != null) {
				/*
				 * Augment the possible bridge starts, to allow a bridge to
				 * start from another bridge.
				 */
				final int bsz = bb.build(stable, pair.fst, pair.snd, possibleBridgesStarts, false);
				final Direction dir = bb.getLastStraightBridgeDirection();
				assert dir.isCardinal();
				lastOrientation = dir == Direction.LEFT || dir == Direction.RIGHT;
				if (Global.DEBUG) {
					Global.infoLog(SquidTags.GENERATION,
							"Built a 'good' bridge to zone of size " + zToFix.get(i).size());
					Global.infoLog(SquidTags.GENERATION,
							"Bridge goes from " + pair.fst + " to " + pair.snd + " and is of size " + bsz);
				}
				zToFix.remove(i);
				i--;
			}
		}
	}

	private void doCrappyBridges(RawMap gmap, ArrayList<Zone> zToFix, List<Coord> possibleBridgesStarts) {
		final ArrayList<List<Coord>> possibleBridgesEnd = new ArrayList<List<Coord>>(zToFix.size());
		for (Zone z : zToFix)
			possibleBridgesEnd.add(cardinallyAccessibleChasmCells(gmap, z));
		final BridgeBuilder bb = new BridgeBuilder(gmap, true);
		int i = -1;
		for (List<Coord> possibleBridgeEnd : possibleBridgesEnd) {
			i++;
			PCELL2.clear();
			for (Coord start : possibleBridgesStarts) {
				for (Coord end : possibleBridgeEnd) {
					final int len = bb.build(stable, start, end, null, true);
					PCELL2.union(Pair.of(start, end), len);
				}
			}
			final Pair<Coord, Coord> pair = PCELL2.get();
			if (pair == null) {
				assert possibleBridgesStarts.isEmpty() || possibleBridgeEnd.isEmpty();
				if (Global.DEBUG) {
					Global.infoLog(SquidTags.GENERATION, "Zone of size " + zToFix.get(i).size()
							+ " has no bridge endpoint. Cannot connect it");
				}
			} else {
				final int len = bb.build(stable, pair.fst, pair.snd, null, false);
				if (Global.DEBUG)
					Global.infoLog(SquidTags.GENERATION, "Built crappy bridge of length " + len);
				zToFix.remove(i);
				i--;
			}
		}
	}

	private List<Coord> cardinallyAccessibleChasmCells(RawMap gmap, Zone z) {
		final List<Coord> result = new ArrayList<Coord>(z.size() / 4);
		for (Coord c : z) {
			if (hasNeighborOfKind(gmap, c, Direction.CARDINALS, RawMapSymbol.CHASM))
				result.add(c);
		}
		return result;
	}

	private void connectNeighbors(RawMap gmap, ArrayList<Zone> zonesToFix, int bound) {
		final Map<Zone, Zone> zoneToConnection = new LinkedHashMap<Zone, Zone>();
		final Map<Zone, Double> zoneToConnectionDistance = new HashMap<Zone, Double>();
		for (Zone zoneToFix : zonesToFix) {
			for (Zone other : zonesToFix) {
				if (zoneToFix == other)
					/* Do not connect to itself */
					continue;
				if (zoneToConnection.get(other) == zoneToFix)
					/* Do not need to link in two ways */
					continue;
				final double connectingDistance = Zones.connectingDistance(zoneToFix, other);
				if (bound < connectingDistance)
					/* Too far */
					continue;
				if (!zoneToConnectionDistance.containsKey(zoneToFix)
						|| connectingDistance < zoneToConnectionDistance.get(zoneToFix)) {
					zoneToConnectionDistance.put(zoneToFix, connectingDistance);
					zoneToConnection.put(zoneToFix, other);
				}
			}
		}
		final Map<Zone, Zone> zoneToMerge = new HashMap<Zone, Zone>();
		final Iterator<Zone> kit = zoneToConnection.keySet().iterator();
		while (kit.hasNext()) {
			final Zone src = kit.next();
			final Zone dst = zoneToConnection.get(src);
			final Zone merge = connect(gmap, src, dst);
			if (merge == null)
				continue;
			kit.remove();
			zonesToFix.remove(src);
			zonesToFix.remove(dst);
			if (zoneToMerge.containsKey(src))
				zonesToFix.remove(zoneToMerge.get(src));
			if (zoneToMerge.containsKey(dst))
				zonesToFix.remove(zoneToMerge.get(dst));
			zoneToMerge.put(src, merge);
			zoneToMerge.put(dst, merge);
			zonesToFix.add(merge);
			if (Global.DEBUG && !zonesToFix.isEmpty())
				Global.infoLog(SquidTags.GENERATION, "Still " + zonesToFix.size() + " zone(s) to fix");
		}
	}

	private Zone connect(RawMap gmap, Zone src, Zone dst) {
		assert src != dst;
		final Pair<Coord, Coord> link = Zones.getAClosestPair(src, dst);
		if (link == null) {
			Global.errLog(SquidTags.GENERATION, "Unexpectedly found no connection between zones");
			assert false;
			return null;
		}
		final List<Coord> connection = link.fst.isAdjacent(link.snd)
				? connectAdjacentCells(gmap, link.fst, link.snd)
				: makeCorridor(gmap, link.fst, false, link.snd, false);
		if (connection == null || connection.isEmpty()) {
			Global.errLog(SquidTags.GENERATION, "Unexpectedly computed an empty connection between zones");
			return null;
		}
		final Zone merge = Zones.union(src, dst, new ListZone(connection));
		if (Global.DEBUG)
			Global.infoLog(SquidTags.GENERATION, "Connected zone of size " + src.size() + " and zone of size "
					+ dst.size() + " with a corridor of length " + connection.size());
		return merge;
	}

	private List<Coord> connectAdjacentCells(RawMap gmap, Coord src, Coord dst) {
		if (src == dst) {
			assert false;
			return Collections.emptyList();
		}
		if (!src.isAdjacent(dst)) {
			Global.errLog(SquidTags.GENERATION,
					"I was expecting adjacent cells here, but I'll recover; because I'm nice");
			return makeCorridor(gmap, src, false, dst, false);
		}
		final Direction dir = src.toGoTo(dst);
		if (dir.isCardinal()) {
			Global.errLog(SquidTags.GENERATION,
					"I should not need to connect cardinally adjacent cells (" + src + " and " + dst);
			return Collections.emptyList();
		} else {
			final Coord chosen = src
					.translate(stable.nextBoolean() ? dir.clockwise() : dir.counterClockwise());
			setSymbol(gmap, chosen, RawMapSymbol.FLOOR);
			return Lists.newSingletonArrayList(chosen);
		}
	}

	private List<Coord> makeCorridor(RawMap gmap, Coord src, boolean includeSrc, Coord end,
			boolean includeDst) {
		final Coord[] line = Bresenham.line2D_(src, end);
		assert line[0].equals(src);
		assert line[line.length - 1].equals(end);
		final List<Coord> result = new ArrayList<Coord>(line.length);
		Coord prev = includeSrc ? null : src;
		for (int i = 0; i < line.length; i++) {
			if (!includeSrc && i == 0)
				continue;
			if (!includeDst && i == line.length - 1)
				continue;
			final Coord now = line[i];
			result.add(now);
			final boolean done = setSymbol(gmap, now, RawMapSymbol.FLOOR);
			assert done;
			if (prev != null) {
				assert prev.isAdjacent(now);
				final Direction dir = prev.toGoTo(now);
				if (dir.isDiagonal()) {
					/* We need to add a cardinal move */
					final Coord alt = now
							.translate(stable.nextBoolean() ? dir.clockwise() : dir.counterClockwise());
					assert DungeonUtility.inLevel(gmap.rawMap, alt);
					setSymbol(gmap, alt, RawMapSymbol.FLOOR);
					result.add(alt);
				}
			}
			prev = now;
		}
		return result;
	}

	private void changeSymbol(RawMap gmap, Zone z, /* @Nullable */ RawMapSymbol expected,
			RawMapSymbol novel) {
		for (Coord c : z) {
			assert expected == null || gmap.rawMap[c.x][c.y] == expected.getSym();
			setSymbol(gmap, c, novel);
		}
	}

	private boolean setSymbol(RawMap gmap, Coord c, RawMapSymbol rms) {
		if (DungeonUtility.inLevel(gmap.rawMap, c)) {
			gmap.rawMap[c.x][c.y] = rms.getSym();
			return true;
		} else
			return false;
	}

	/**
	 * @param gmap
	 * @param c
	 * @return The zone reachable from {@code c} that is disconnected from the
	 *         main map (if any). Otherwise null.
	 */
	private static /* @Nullable */ Set<Coord> disconnectedZoneReachableFrom(RawMap gmap, Coord c) {
		switch (RawMapSymbol.ofSym(gmap.rawMap[c.x][c.y])) {
		case CHASM:
		case DEEP_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			/* Starting point isn't walkable */
			return null;
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
			break;
		}
		final Set<Coord> result = new HashSet<Coord>(32);
		final LinkedList<Coord> toTry = new LinkedList<>();
		toTry.add(c);
		final Set<Coord> trieds = new HashSet<>();
		while (!toTry.isEmpty()) {
			final Coord current = toTry.removeFirst();
			if (gmap.pathBetweenStairs != null && gmap.pathBetweenStairs.contains(current))
				/* The zone is connected to the rest of the dungeon */
				return null;
			assert DungeonUtility.inLevel(gmap.rawMap, current);
			final boolean added = trieds.add(current);
			if (!added)
				continue;
			result.add(current);
			/* CARDINALS: intended */
			for (Direction out : Direction.CARDINALS) {
				final Coord neighbor = current.translate(out);
				if (!DungeonUtility.inLevel(gmap.rawMap, neighbor) || trieds.contains(neighbor))
					continue;
				final RawMapSymbol rms = RawMapSymbol.ofSym(gmap.rawMap[neighbor.x][neighbor.y]);
				switch (rms) {
				case DOOR:
				case FLOOR:
				case GRASS:
				case HIGH_GRASS:
				case SHALLOW_WATER:
					toTry.add(neighbor);
					continue;
				case CHASM:
				case STAIR_DOWN:
				case STAIR_UP:
				case DEEP_WATER:
				case WALL:
					continue;
				}
				throw Utils.newUnmatchedISE(rms);
			}
		}
		return result;
	}

	private static int nonWallsCells(char[][] raw) {
		final int width = raw.length;
		final int height = width == 0 ? 0 : raw[0].length;

		int result = 0;
		final char wall = RawMapSymbol.WALL.getSym();

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++)
				if (raw[x][y] != wall)
					result++;
		}

		return result;
	}

	@Override
	public /* @Nullable */ TilesetType getTilesetType(int depth) {
		if (depth <= 4)
			return TilesetType.DEFAULT_DUNGEON;
		else if (depth <= 6) {
			Global.errLog(SquidTags.GENERATION,
					"Unexpected state in " + getClass().getSimpleName() + "::getTilesetType");
			return TilesetType.DEFAULT_DUNGEON;
		} else
			return TilesetType.DEFAULT_DUNGEON;
	}

	@Override
	public int getWaterPercentage(int depth) {
		if (Level.STARTING_DEPTH == depth) {
			/*
			 * There's always water at depth 1 to show how the rendering is so
			 * kewwwl
			 */
			return 10;
		} else if (MudColors.START_DEPTH == depth) {
			/* Always water, because it looks kewwwwl */
			return 15;
		} else if (Level.MAX_DEPTH == depth)
			return 0;
		else {
			if (stable.nextInt(3) == 0)
				return 15 + stable.nextInt(10);
			else
				return 0;
		}
	}

	@Override
	public int getGrassPercentage(int depth) {
		int result = 15;
		if (2 <= depth && depth <= 4)
			result += (depth - 1) * 5;
		return result;
	}

	@Override
	public int getHighGrassPercentage(int depth) {
		// Not coded for the moment
		return 0;
	}

	@Override
	public int getDoorsPercentage(int depth) {
		int result = 50;
		if (2 <= depth && depth <= 4)
			result -= (depth - 1) * 10;
		return result;
	}

	private static final int[] EMPTY = new int[0];

	@Override
	public int[] getChasms(int depth) {
		if (depth == 1) {
			final int[] result = { 40 };
			return result;
		} else if (depth == 2) {
			// For the chaos fairy
			final int[] result = { 30 };
			return result;
		} else if (ForestColors.STARTING_DEPTH <= depth && depth <= ForestColors.END_DEPTH) {
			/* No chasm in the forest */
			return EMPTY;
		} else {
			if (stable.nextBoolean()) {
				final int[] result = new int[stable.nextInt(3) + 1];
				for (int i = 0; i < result.length; i++)
					result[i] = 10 + stable.nextInt(15);
				return result;
			} else {
				return EMPTY;
			}
		}
	}

	/*
	 * We want the map to look more and more cave-like when depth grows from 4
	 * to 7
	 */
	public int getBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 2;
		case 7:
			return 1;
		default:
			Global.errLog(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getBoxRoomCarvers");
			return 0;
		}
	}

	public int getCaveCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 2;
		case 6:
			return 3;
		case 7:
			return 4;
		default:
			Global.errLog(SquidTags.GENERATION, "Unexpected state in AMAMapGenerator#getCaveCarvers");
			return 0;
		}
	}

	public int getRoundRoomCarvers(int depth) {
		return 0;
	}

	public int getWalledBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 2;
		case 7:
			return 1;
		default:
			Global.errLog(SquidTags.GENERATION,
					"Unexpected state in AMAMapGenerator#getWalledBoxRoomCarvers");
			return 0;
		}
	}

	public int getWalledRoundRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 2;
		case 6:
			return 3;
		case 7:
			return 4;
		default:
			Global.errLog(SquidTags.GENERATION,
					"Unexpected state in AMAMapGenerator#getWalledRoundRoomCarvers");
			return 0;
		}
	}

	static int getSize(int depth, boolean widthOrHeight) {
		if (ForestColors.STARTING_DEPTH + 1 <= depth && depth <= ForestColors.END_DEPTH)
			return 30;
		else
			return widthOrHeight ? 60 : 30;
	}

	private Coord generateStartingArch(char[][] rawMap) throws UnbuildableLevel {
		final int width = rawMap.length;
		final int height = width == 0 ? 0 : rawMap[0].length;
		final SquidIterators.BottomLeftToTopRight it = new SquidIterators.BottomLeftToTopRight(width, height);

		final char wall = RawMapSymbol.WALL.getSym();
		final char deepWater = RawMapSymbol.DEEP_WATER.getSym();
		/* (TRAP) */

		while (it.hasNext()) {
			final Coord p = it.next();

			if (it.hasAbove() && wall == rawMap[p.x][p.y]) {
				final Coord above = it.above();
				final char above_ = rawMap[above.x][above.y];
				if (above_ != wall && above_ != deepWater /* && (TRAP) */) {
					return p;
				}
			}
		}

		if (Global.DEBUG)
			Global.errLog(SquidTags.GENERATION, "Discarding level " + Grids.printc(rawMap));
		throw new UnbuildableLevel(
				"Can't place starting arch. Either the dunjeon generator is weird or the map is too small.");
	}

	private Coord generateStair(char[][] map, RNG stable, List<Coord> wallsNextToWalkable, boolean downOrUp)
			throws UnbuildableLevel {
		for (Coord wall : stable.getRandomStartIterable(wallsNextToWalkable))
			return wall;
		if (Global.DEBUG)
			Global.errLog(SquidTags.GENERATION, "Discarding level " + Grids.printc(map));
		throw new UnbuildableLevel("Cannot place stair " + (downOrUp ? "down" : "up"));
	}

	/**
	 * @param doors
	 *            A surapproximation of the doors (some may have been removed
	 *            already when doing chasms).
	 * @param eastWestOrNorthSouth
	 * @return The number of doors removed.
	 */
	private int removeUselessDoors(char[][] rawMap, List<Coord> doors, boolean eastWestOrNorthSouth) {
		/* The direction where there should be a wall */
		final Direction blockingDir = eastWestOrNorthSouth ? Direction.UP : Direction.RIGHT;
		final Direction goDir = eastWestOrNorthSouth ? Direction.RIGHT : Direction.UP;

		int result = 0;

		final int bound = doors.size();
		for (int i = 0; i < bound; i++) {
			final Coord door = doors.get(i);
			if (shouldRemoveUselessDoor(rawMap, door, blockingDir, goDir)) {
				final char neighbor1 = symbolAt(rawMap, door.translate(goDir));
				final char neighbor2 = symbolAt(rawMap, door.translate(goDir.opposite()));
				final char novel = neighbor1 == neighbor2 ? neighbor1 : RawMapSymbol.FLOOR.getSym();
				rawMap[door.x][door.y] = novel;
				if (Global.DEBUG)
					Global.infoLog(SquidTags.GENERATION, "Removed door at " + door.x + "," + door.y);
				result++;
			}
		}

		return result;
	}

	private boolean shouldRemoveUselessDoor(char[][] rawMap, Coord door, Direction blockingDir,
			Direction goDir) {
		if (rawMap[door.x][door.y] == RawMapSymbol.DOOR.getSym())
			/* Door was removed already */
			return false;
		Coord neighbor = null;
		{
			neighbor = door.translate(blockingDir);
			if (!DungeonUtility.inLevel(rawMap, neighbor))
				/* A door should not be on the map's edge */
				return true;
			if (!acceptableDoorWall(RawMapSymbol.ofSym(rawMap[neighbor.x][neighbor.y])))
				return true;
		}
		{
			neighbor = door.translate(blockingDir.opposite());
			if (!DungeonUtility.inLevel(rawMap, neighbor))
				/* A door should not be on the map's edge */
				return true;
			if (!acceptableDoorWall(RawMapSymbol.ofSym(rawMap[neighbor.x][neighbor.y])))
				return true;
		}

		{
			neighbor = door.translate(goDir);
			if (!DungeonUtility.inLevel(rawMap, neighbor))
				/* A door should not be on the map's edge */
				return true;
			if (!acceptableDoorDestination(RawMapSymbol.ofSym(rawMap[neighbor.x][neighbor.y])))
				return true;
		}
		{
			neighbor = door.translate(goDir.opposite());
			if (!DungeonUtility.inLevel(rawMap, neighbor))
				/* A door should not be on the map's edge */
				return true;
			if (!acceptableDoorDestination(RawMapSymbol.ofSym(rawMap[neighbor.x][neighbor.y])))
				return true;
		}

		return false;
	}

	/**
	 * @return true if {@code rms} is an acceptable neighbor for a door, in the
	 *         position where a wall is expected (north and south for east/west
	 *         door).
	 */
	private boolean acceptableDoorWall(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DEEP_WATER:
		case DOOR:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
			return false;
		case WALL:
			return true;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	/**
	 * @param rms
	 * @return true if {@code rms} is an acceptable destination for a door, in
	 *         the position where the door leads.
	 */
	private boolean acceptableDoorDestination(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DEEP_WATER:
		case DOOR:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			return false;
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
			return true;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private boolean hasNeighborOfKind(RawMap gmap, Coord c, Direction[] dirs, RawMapSymbol searched) {
		final char s = searched.getSym();
		for (Direction dir : dirs) {
			final Coord neighbor = c.translate(dir);
			if (DungeonUtility.inLevel(gmap.rawMap, neighbor) && gmap.rawMap[neighbor.x][neighbor.y] == s)
				return true;
		}
		return false;
	}

	private static CorridorComputer buildCorridorComputer(char[][] map) {
		final CorridorComputer cc = new CorridorComputer(map) {
			@Override
			protected boolean isCorridor(char c) {
				return DMMapGenerator.isCorridorCell(RawMapSymbol.ofSym(c));
			}

			@Override
			protected boolean isCorridorNeighbor(char c) {
				return DMMapGenerator.isCorridorNeighborCell(RawMapSymbol.ofSym(c));
			}

		};
		return cc;
	}

	private static boolean isCorridorCell(RawMapSymbol rms) {
		switch (rms) {
		case CHASM:
		case DEEP_WATER:
		case DOOR:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
			return false;
		case WALL:
			return false;
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
			return true;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static boolean isCorridorNeighborCell(RawMapSymbol rms) {
		switch (rms) {
		case WALL:
		case STAIR_DOWN:
		case STAIR_UP:
		case CHASM:
		case DEEP_WATER:
		case DOOR:
			return true;
		case SHALLOW_WATER:
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
			return false;
		}
		throw Utils.newUnmatchedISE(rms);
	}

	private static Queue<Coord> findCardinalPath(double[][] map, Coord src, Coord dst) {
		return new AStarSearch(map, SearchType.MANHATTAN).path(src.x, src.y, dst.x, dst.y);
	}

	private static void addNonWallBorder(char[][] map, Zone zone, Collection<Coord> acc) {
		for (Coord inz : zone) {
			for (Direction out : Direction.OUTWARDS) {
				final Coord neighbor = inz.translate(out);
				if (!DungeonUtility.inLevel(map, neighbor))
					continue;
				if (acc.contains(neighbor) || zone.contains(neighbor))
					continue;
				final RawMapSymbol rms = RawMapSymbol.ofSym(map[neighbor.x][neighbor.y]);
				switch (rms) {
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL:
					continue;
				case CHASM:
				case DEEP_WATER:
				case DOOR:
				case FLOOR:
				case GRASS:
				case HIGH_GRASS:
				case SHALLOW_WATER:
					acc.add(neighbor);
					continue;
				}
				throw Utils.newUnmatchedISE(rms);
			}
		}
	}

	@SuppressWarnings("unused")
	private static /* @Nullable */ Direction isBridgeStart(char[][] map, int x, int y, char chasm) {
		if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.RIGHT, chasm))
			return Direction.UP;
		else if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.DOWN, chasm))
			return Direction.RIGHT;
		else if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.UP, chasm))
			return Direction.LEFT;
		else if (thisDirAndFourAntiClockDirHave(map, x, y, Direction.LEFT, chasm))
			return Direction.DOWN;
		else
			return null;
	}

	private static boolean thisDirAndFourAntiClockDirHave(char[][] map, int x, int y, Direction dir,
			char chasm) {
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		dir = dir.counterClockwise();
		if (map[x + dir.deltaX][y + dir.deltaY] != chasm)
			return false;
		return true;
	}

	/**
	 * @param rawMap
	 * @param path
	 * @param symbols
	 * @return true if {@code path} only consists of {@code symbols}
	 */
	private boolean isAll(char[][] rawMap, Collection<Coord> path, EnumSet<RawMapSymbol> symbols) {
		final Iterator<Coord> it = path.iterator();

		nextCoord: while (it.hasNext()) {
			final Coord next = it.next();
			if (!DungeonUtility.inLevel(rawMap, next)) {
				Global.errLog(SquidTags.GENERATION, next.x + "," + next.y + " is oob");
				return false;
			}
			final char c = rawMap[next.x][next.y];
			for (RawMapSymbol symbol : symbols) {
				if (c == symbol.getSym()) {
					continue nextCoord;
				}
			}
			Global.errLog(SquidTags.GENERATION, "Found '" + c + "' at " + next.x + "," + next.y
					+ ", but only members of '" + symbols + "' were expected.");
			return false;
		}

		return true;
	}

	private static EnumSet<RawMapSymbol> getAcceptableForPathBetweenStairs() {
		final EnumSet<RawMapSymbol> result = EnumSet.noneOf(RawMapSymbol.class);
		for (RawMapSymbol rms : RawMapSymbol.values()) {
			if (rms.acceptableForPathBetweenStairs())
				result.add(rms);
		}
		result.add(RawMapSymbol.STAIR_DOWN);
		result.add(RawMapSymbol.STAIR_UP);
		return result;
	}

	private static char symbolAt(char[][] rawMap, Coord c) {
		return rawMap[c.x][c.y];
	}

	private static Coord mean(Coord c1, Coord c2) {
		return Coord.get((c1.x + c2.x) / 2, (c1.y + c2.y / 2));
	}
}
