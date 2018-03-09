package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.grid.Grid;
import com.hgames.core.grid.Grids;
import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Stair.StairKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.Torch;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.level.ILevelBuildingInstructions.LevelKind;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.core.level.placement.QuestsInstaller;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorCaller;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.poisonous.PoisonousArea;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.move.IMoveResolution;
import com.hgames.core.move.MoveOption;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.scheduling.PoisonousAreaEvent;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.collection.Union;
import com.hgames.lib.collection.Unions;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.collection.set.Sets;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.generation.map.DungeonSymbol;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.IMonstersFactory;
import com.hgames.rhogue.level.ILevel;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidai.DijkstraMap;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * A level, at some depth.
 * 
 * @author smelC
 * 
 * @see Grid
 * @see LevelExtras
 * @see LevelUtils
 */
public final class Level<T> implements ILevel<IMapCell>, Serializable {

	protected transient HColorCenter<T> colorCenter;

	public final int depth;

	final Dungeon dungeon;
	/** Please don't use the public visibility */
	public final DungeonPrepper dprepper;

	/** The background colors in the map */
	protected transient T[][] backgroundColors;

	/**
	 * This is the refined version of rawMap, where there are different types of
	 * walls. This is the map to draw in the panel.
	 */
	public final Grid<T> grid;

	/** Rebuilt when reinitializing. Please don't use the package visibility. */
	/*
	 * Note that we don't need to maintain this path when barrels are pushed,
	 * because they don't count as blocking the mandatory path. We avoid
	 * *generating* barrels on this path, but if the player blocks it, it's his
	 * problem. In addition this fits the implementation, because reinit ignores
	 * barrels when recomputing this path upon reloading.
	 */
	transient /* @Nullable */ HashSet<Coord> mandatoryPath;

	/** How this level was generated */
	public final LevelKind levelKind;

	/**
	 * The arch if the first level, otherwise the upward stair. If this field is
	 * muted, {@link #mandatoryPath} should be updated accordingly.
	 */
	public Coord start;

	/**
	 * The downward stair. Can be null if this is the last level. If this field is
	 * muted, {@link #mandatoryPath} should be updated accordingly.
	 */
	public /* @Nullable */Coord exit;

	/**
	 * The index of the last bottom left cell that got drawn, map-wise. Indexes may
	 * not be valid w.r.t to the map (view port too décalé). Indexes are in SquidLib
	 * coordinates ((0,0) is the top left).
	 */
	protected/* @Nullable */Coord lastBotLeftMapCellDrawn;

	/**
	 * The value returned by {@link #getLayersToDrawFor(Game, DrawOptions, double)}.
	 * Highly mutable.
	 */
	protected transient Layers<T> layers;

	protected final double torchesRadius;
	private transient ILevelAddService<T> addService;
	/**
	 * The view of this as an {@link IEventHandler} that delegates all calls to
	 * actual handlers.
	 */
	private final LevelEventHandler<T> eventHandler;
	private transient ILevelFovService fovService;
	private transient ILevelMapService mapService;

	/**
	 * Non-engraved monsters living in this level. Members of this set should NOT be
	 * {@link IAnimate#isDead() dead}. Doesn't contain players.
	 */
	/* Please keep me private */
	private final HashSet<IAnimate> monsters;

	/** Contains shallow waters */
	transient List<Coord> floors;
	/**
	 * The part of {@link #floors} that shouldn't be used for placement (closed
	 * locked rooms) during level construction (and when falling). It applies to
	 * monsters, items, and chests.
	 */
	/* @Nullable */ Zone forbiddenPlacement;

	protected transient List<Coord> chasms;
	transient List<Coord> deepWaters;

	/**
	 * This map is complete, it neither misses a team, nor a monster; and is always
	 * up-to-date. It does not contain dead elements.
	 * 
	 * <p>
	 * It concerns non-engraved monsters.
	 * </p>
	 */
	private transient EnumMap<Team, HashSet<Coord>> teamToCoords = new EnumMap<>(Team.class);

	/** Maps for non waterborn monsters. Lazily initialized. */
	transient SearchMaps groundMap;

	/** Maps for waterborn monsters. Lazily initialized. */
	transient SearchMaps waterbornMap;

	/** Maps for non waterborn, flying monsters. Lazily initialized. */
	transient SearchMaps flyersMap;

	/**
	 * Computed by
	 * {@link #createNewMonsterLessGrid(ILevelBuildingInstructions, HPool, IRNG, IRNG, IGridConfiguration, DungeonPrepper, double)}
	 */
	protected transient Set<Coord> waterPerlinAffectedCells = new HashSet<Coord>(32);

	/**
	 * Computed by
	 * {@link LevelPlacement#placeMonsters(LevelGenerator, IItemGenerator, DungeonPrepper)}
	 * .
	 */
	protected transient Set<Coord> firePerlinAffectedCells = new HashSet<Coord>(4);

	/** Filled in {@code placeAltars} */
	final List<AltarAffectedPerlinCells> altarAffectedPerlinCells = new ArrayList<>(2);

	/**
	 * Filled in positions where {@link #waterPerlinAffectedCells} and
	 * {@link #altarAffectedPerlinCells} are computed.
	 */
	protected transient Set<Coord> perlinAffectedCells = new HashSet<Coord>(48);

	/**
	 * Filled during level generation. It contains red carpet zones. Such rooms
	 * modify {@link #backgroundColors}. Left to null if none.
	 */
	List<Zone> redCarpetZones = null;

	/**
	 * Filled during level generation. Contains poisonous areas, that affect
	 * foreground colors of cells. Left to null if none.
	 */
	EnumMap<PoisonousAreaKind, List<PoisonousArea>> poisonousAreas;

	public transient Item phantom;

	public final LevelExtras<T> extras = new LevelExtras<T>(this);
	private transient CanGo canGo = new CanGo(this);

	public static final int STARTING_DEPTH = 1;

	public static final int MAX_DEPTH = 14;

	private static final long serialVersionUID = 4149629882783524883L;

	/**
	 * The players are placed after this method is called.
	 * 
	 * @param levelInput
	 *            An instance forgotten by the caller, of size
	 *            {@code (width, height)}. Its {@link HColorCenter}'s
	 *            {@link HColorCenter#getLevelColors()} method must be working
	 *            already.
	 * @param stable
	 *            The rng that matters for stability, seed-wise.
	 * @param detail
	 *            The rng that doesn't matter for stability, seed-wise.
	 * @param depth
	 *            A depth greater in {@link #STARTING_DEPTH}-{@link #MAX_DEPTH}.
	 * @throws UnbuildableLevel
	 */
	public Level(LevelInput<T> levelInput, LevelGenerator<T> lg, IRNG stable, IRNG detail, int depth)
			throws UnbuildableLevel {
		this.colorCenter = levelInput.icf;
		this.depth = depth;
		this.layers = levelInput.layers;
		this.torchesRadius = lg.getTorchesRadius();
		this.addService = new LevelAddService<T>(this);
		this.eventHandler = new LevelEventHandler<T>(this);
		this.fovService = new LevelFovService<T>(this);
		this.mapService = new LevelMapService(this);

		final IGridConfiguration config = lg.getGridConfig(depth);

		final ILevelBuildingInstructions instructions = levelInput.instructions;
		if (instructions == null)
			throw new UnbuildableLevel("Instructions are null. This is an internal bug.");
		this.levelKind = instructions.getLevelKind();
		this.dprepper = instructions.getDungeonPrepper();
		this.mandatoryPath = dprepper.getMandatoryPath();

		this.dungeon = dprepper.getDungeon();

		assert levelInput.layers.getNumberOfHorizontalVisibleCells() <= getWidth();
		assert levelInput.layers.getNumberOfVerticalVisibleCells() <= getHeight();

		this.grid = createNewMonsterLessGrid(instructions, levelInput.ab, levelInput.global.pool, stable, detail,
				config, dprepper, lg.getTorchDistribution(depth));
		assert grid.getWidth() == getWidth();
		assert grid.getHeight() == getHeight();

		{
			this.backgroundColors = levelInput.array;
			this.floors = new ArrayList<Coord>(128);
			this.chasms = new ArrayList<Coord>(64);
			this.deepWaters = new ArrayList<Coord>(64);

			fillBGColors(stable);
			fillWalkablesAndStairsAndPerlinAndTeamToCoords();
		}

		this.monsters = Sets.newHashSet();

		/*
		 * It's important to use the same generator all along below, because it keeps
		 * track of items already generated, for those that aren't entirely random
		 * (health/life).
		 */
		final IItemGenerator iig = lg.getItemGenerator(depth);

		final LevelPlacement placement = new LevelPlacement(this, instructions, stable, detail);
		final HPool pool = levelInput.global.getPool();

		final EnumMultiset<QuestKind> questsDone = EnumMultiset.noneOf(QuestKind.class);
		/* Do quests asap, because they like dungeons to be as simple as possible. */
		final QuestsInstaller questsInstall = new QuestsInstaller(this, instructions, stable, detail, questsDone);
		if (!placement.placeTombsAsInstructed())
			questsInstall.placeCemetery(lg, dprepper);

		final ArrayList<Zone> forbiddenZonesForItems = pool.obtainALZ();
		final ArrayList<Item> additionalItems = pool.obtainALI();
		final List<Item> items = iig.getItems(stable, depth);
		createSpecialRooms(lg, stable, detail, iig, items, pool, forbiddenZonesForItems, questsDone, additionalItems);

		placement.placeAltars(lg.getAltars(), dprepper); /* Consumes floors */

		final List<Statue> ncs = lg.getStableStatues(depth);
		/* This method mutes #floors and #backgroundColors */
		placement.getStatues().placeAll(pool, ncs, -1, false);

		placement.placeChests(lg.getNumberOfChests(depth), items, mandatoryPath); /* Consumes flors */
		placement.getBarrels().placeBarrels(lg, dprepper);
		placement.placeForges(lg);
		placement.placePoisonousAreas(pool, lg);

		placement.placeGravasAsInstructed();
		placement.placeBookshelfsAsInstructed();
		placement.placeBenchsAsInstructed();

		/* Place items. Done last because #forbiddenPlacement must be filled. */
		final ArrayList<Item> itemsToPlace = pool.obtainALI();
		/* So that items from special rooms are first, because they are important */
		itemsToPlace.addAll(additionalItems);
		itemsToPlace.addAll(items); /* 'items' shouldn't be used anymore */
		pool.freeALI(additionalItems);

		placement.placeItems(itemsToPlace,
				forbiddenZonesForItems == null ? Collections.<Zone>emptyList() : forbiddenZonesForItems, false);
		pool.freeALI(itemsToPlace);
		pool.freeALZ(forbiddenZonesForItems);

		/*
		 * Finally place monsters. Done last because #forbiddenPlacement must be filled
		 * before and because we don't want to disturb quests.
		 */
		// 'iig' is used to place rewards close to dangerous monsters
		monsters.addAll(placement.placeMonsters(lg, iig, dprepper));
		if (levelKind.accepts(QuestKind.GOBLIN_KING) && levelKind.accepts(QuestKind.GOBLIN_QUEEN)) {
			final ArrayList<IAnimate> acc = pool.obtainALA();
			placement.placeGoblinThroneRoom(pool, lg, iig, dprepper, acc, questsDone);
			// inamovible.addAll(acc);
			monsters.addAll(acc);
			pool.freeALA(acc);
		}

		/* Callback to notify the quests generator */
		lg.getQuestGenerator().questsDone(depth, questsDone);

		/* Done last, disturbed by very few things */
		placeCorpses(lg, stable);

		instructions.dispose();

		assert invariant(levelInput.global);
	}

	/**
	 * @param lg
	 * @param stable
	 * @param detail
	 * @param iig
	 * @param items
	 *            Items to put in the level, that haven't been put yet.
	 * @param pool
	 * @param forbiddenZonesForItems
	 * @param questsDone
	 * @param extraItemsToPlaceRandomly
	 *            Where to record extra items.
	 */
	private void createSpecialRooms(LevelGenerator<T> lg, IRNG stable, IRNG detail, final IItemGenerator iig,
			final List<Item> items, final HPool pool, List<Zone> forbiddenZonesForItems,
			EnumMultiset<QuestKind> questsDone, List<Item> extraItemsToPlaceRandomly) {
		final ArrayList<SpecialRoomCreator<T>> srcreators = lg.getSpecialRoomCreators(depth);
		if (srcreators == null || srcreators.isEmpty())
			return;
		final int nbsr = srcreators.size();
		boolean needSorting = false;
		boolean needTracking = false;
		for (int i = 0; i < nbsr; i++) {
			final SpecialRoomCreator<T> creator = srcreators.get(i);
			if (creator == null) {
				assert false;
				continue;
			}
			needSorting |= creator.priority() != AbstractSpecialRoomCreator.NO_PRIORITY;
			needTracking |= creator.getSpecialRoomKind().trackGeneratedRooms();
		}
		if (needSorting) {
			Global.logIfDebug(Tags.GENERATION, "Sorting special rooms creator", false);
			Collections.sort(srcreators, new Comparator<SpecialRoomCreator<?>>() {
				@Override
				public int compare(SpecialRoomCreator<?> o1, SpecialRoomCreator<?> o2) {
					return Integer.compare(o1.priority(), o2.priority());
				}
			});
		}
		final AvailableZones availables = dprepper.getAvailables();
		final EnumMap<SpecialRoomKind, List<SpecialRoomCreatorResult<T>>> generateds = needTracking
				? new EnumMap<SpecialRoomKind, List<SpecialRoomCreatorResult<T>>>(SpecialRoomKind.class)
				: null;
		final SpecialRoomCreatorInput input = new SpecialRoomCreatorInput(pool, lg, iig, stable, detail, this,
				Collections.unmodifiableSet(mandatoryPath), availables, items, generateds);
		for (SpecialRoomCreator<T> srcreator : srcreators) {
			final List<SpecialRoomCreatorResult<T>> createds = SpecialRoomCreatorCaller.create(input, srcreator);
			final SpecialRoomKind srk = srcreator.getSpecialRoomKind();
			final int nbc = createds == null ? 0 : createds.size();
			if (nbc == 0) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, srk + " could not be honored");
				continue;
			}
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION,
						"Handling " + nbc + " " + SpecialRoomCreator.class.getSimpleName() + " for " + srk);
			final boolean tracking = srk.trackGeneratedRooms();
			for (int i = 0; i < nbc; i++) {
				final SpecialRoomCreatorResult<T> created = createds.get(i);
				addRedCarpetZones(created.getRedCarpetZones(), detail);
				if (created.hasEventHandler())
					eventHandler.add(created.getEventHandler());
				final Zone zone = created.getZone();
				if (zone != null) {
					if (!created.acceptsRandomItems())
						forbiddenZonesForItems.add(zone);
					if (created.isBooking())
						availables.book(zone);
				}
				final List<Item> additionalItems = created.getItemsToPlaceRandomlyInLevel();
				extraItemsToPlaceRandomly.addAll(additionalItems);

				setClosedDoorsBG(detail, created.getLockedDoors());

				final Zone forbidden = created.getForbiddenZoneForPlacement();
				forbiddenPlacement = Zones.union(forbiddenPlacement, forbidden);

				if (tracking) {
					assert generateds != null;
					List<SpecialRoomCreatorResult<T>> list = generateds.get(srk);
					if (list == null) {
						list = Lists.newArrayList();
						generateds.put(srk, list);
					}
					assert list != null;
					list.add(created);
				}
			}

			/* Record creation */
			final QuestKind qk = srcreator.getQuestKind();
			if (qk == null)
				assert false; // Should not be observed here
			else
				questsDone.add(qk);

			if (availables.isEmpty())
				/* Cannot add additional rooms */
				break;
		}
	}

	private void fillBGColors(IRNG stable) {
		final IMapCell[][] map = grid.map;
		assert getWidth() == map.length;
		assert getHeight() == (map.length == 0 ? 0 : map[0].length);
		final DungeonSymbol[][] rawMap = dungeon.getMap();

		final int width = getWidth();
		final int height = getHeight();

		for (int i = 0; i < width; ++i) {
			for (int j = 0; j < height; j++) {
				final DungeonSymbol rms = rawMap[i][j];
				final IMapCell mc = map[i][j];
				if (mc == null) {
					assert false;
					Global.errLog(Tags.GENERATION, "Oops no cell at " + i + "," + j + ". Continuing but this is bad.");
					continue;
				}

				fillBGColor(rms, i, j, mc, stable, colorCenter.getLevelColors());
			}
		}
	}

	// This code must be consistent with IMapCell::toRawMapSymbol
	public void fillBGColor(DungeonSymbol rms, int i, int j, IMapCell mc, IRNG stable, ILevelColors<T> colors) {
		switch (rms) {
		case CHASM: {
			backgroundColors[i][j] = colors.getChasm(Layer.BG);
			return;
		}
		case DOOR: {
			/*
			 * Beware that the background of closed doors is changed later on in
			 * 'closeDoors' (when called from the constructor).
			 */
			final IMapCell.Floor stack = (IMapCell.Floor) mc;
			if (stack.hasAttribute(FloorAttribute.DOOR)) {
				backgroundColors[i][j] = stack.getDoor().requiresKey()
						? stable.getRandomElement(colors.getClosedDoorsBG())
						: colors.getOpenDoorsBG();
				return;
			} else {
				Global.errLog(Tags.GENERATION,
						"Expected a door at " + i + "," + j + ", but there's none. Working around it, but it's a bug.");
			}
		} //$FALL-THROUGH$
		case FLOOR:
		case GRASS:
		case HIGH_GRASS:
		case SHALLOW_WATER:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null && lop.kind == FloorTerrain.Kind.CHASM_NEIGHBOR)
				backgroundColors[i][j] = colors.getChasmNeighborBG();
			else {
				final List<T> emptyBGColors = colors.getFloorBG();
				backgroundColors[i][j] = stable.getRandomElement(emptyBGColors);
			}
			return;
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL: {
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case STATUE:
				backgroundColors[i][j] = colors.getPedestalBG();
				return;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TEXT_NOTE:
			case TORCH:
			case VANILLA:
				final List<T> wallsBGColors = colors.getWalls(Layer.BG);
				final int nbColors = wallsBGColors.size();
				backgroundColors[i][j] = wallsBGColors.get(stable.nextInt(nbColors));
				return;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		}
		case DEEP_WATER: {
			backgroundColors[i][j] = colors.getWater(false, Layer.BG, ((IMapCell.Floor) mc).getLiquidOrPlant().i);
			return;
		}
		}
		throw Utils.newUnmatchedISE(rms);
	}

	/** This method sets {@link #exit} and {@link #start}. */
	private void fillWalkablesAndStairsAndPerlinAndTeamToCoords() throws UnbuildableLevel {
		final IMapCell[][] map = grid.map;
		assert getWidth() == map.length;
		assert getHeight() == (map.length == 0 ? 0 : map[0].length);

		final DungeonSymbol[][] rawMap = dungeon.getMap();

		final int width = getWidth();
		final int height = getHeight();

		for (int i = 0; i < width; ++i) {
			for (int j = 0; j < height; j++) {
				final DungeonSymbol rms = rawMap[i][j];
				final Coord coord = Coord.get(i, j);
				final IMapCell mc = map[i][j];
				if (mc == null) {
					assert false;
					Global.errLog(Tags.GENERATION, "Oops no cell at " + i + "," + j + ". Continuing but this is bad.");
					continue;
				}

				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
					final IAnimate walker = cof.getWalker();
					if (walker != null && !walker.isDead())
						contributeToTeamToCoords(walker);
					break;
				case WALL:
					break;
				}

				// This code must be consistent with IMapCell::toRawMapSymbol

				switch (rms) {
				case CHASM: {
					chasms.add(coord);
					continue;
				}
				case DOOR: {
					/*
					 * Beware that the background of closed doors is changed later on in
					 * 'closeDoors' (when called from the constructor).
					 */
					final IMapCell.Floor stack = (IMapCell.Floor) mc;
					if (stack.hasAttribute(FloorAttribute.DOOR)) {
						floors.add(coord);
						continue;
					} else {
						Global.errLog(Tags.GENERATION, "Expected a door at " + i + "," + j
								+ ", but there's none. Working around it, but it's a bug.");
					}
				} //$FALL-THROUGH$
				case FLOOR:
				case GRASS:
				case HIGH_GRASS:
					floors.add(coord);
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					if (floor.hasAttribute(FloorAttribute.ON_FIRE))
						firePerlinAffectedCells.add(coord);
					continue;
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL: {
					if (rms == DungeonSymbol.STAIR_UP)
						start = coord;
					else if (rms == DungeonSymbol.STAIR_DOWN)
						exit = coord;
					continue;
				}
				case SHALLOW_WATER:
				case DEEP_WATER: {
					final boolean shallow = rms == DungeonSymbol.SHALLOW_WATER;
					(shallow ? floors : deepWaters).add(coord);
					waterPerlinAffectedCells.add(coord);
					continue;
				}
				}
				throw Utils.newUnmatchedISE(rms);
			}
		}

		perlinAffectedCells = new HashSet<>(waterPerlinAffectedCells.size() + firePerlinAffectedCells.size()
				+ (altarAffectedPerlinCells.size() * 10));
		perlinAffectedCells.addAll(waterPerlinAffectedCells);
		perlinAffectedCells.addAll(firePerlinAffectedCells);

		for (AltarAffectedPerlinCells aapc : altarAffectedPerlinCells)
			perlinAffectedCells.addAll(aapc.getAffectedCells());

		if (start == null || exit == null) {
			final String msg = "Stair " + (start == null ? "up" : "down") + " is missing";
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Discarding level (" + msg + "): " + grid.toString());
			throw new UnbuildableLevel(msg);
		}
	}

	public boolean needReinit() {
		return layers == null;
	}

	/**
	 * Method to initialize {@code this}. This is mostly used after deserialization,
	 * but also after the RSQS screen (see {@link Game}'s constructor about that).
	 * 
	 * @param players
	 *            The players (not the monsters in this level!)
	 */
	public void reinit(ReinitLevelInput<T> levelInput, /* @Nullable */List<? extends IAnimate> players, IRNG stable,
			IRNG detail) {
		this.colorCenter = levelInput.icf;
		this.layers = levelInput.layers;
		this.canGo = new CanGo(this);

		this.addService = new LevelAddService<T>(this);
		this.fovService = new LevelFovService<T>(this);
		this.mapService = new LevelMapService(this);

		Queue<Coord> path = getMapService().getPathBetweenWalls(start.x, start.y, exit.x, exit.y, true);
		if (path == null)
			Global.errLog(Tags.GENERATION,
					"Cannot recompute mandatory path. This is bad, but I should be able to keep going.");
		else {
			this.mandatoryPath = Utils.toHashSet(path);
			Global.infoLog(Tags.GENERATION,
					"Recomputed mandatory path for level " + depth + ". It is of size " + mandatoryPath.size() + ".");
		}

		grid.init(levelInput.ab, colorCenter, detail);

		this.backgroundColors = levelInput.array;
		this.floors = new ArrayList<Coord>(128);
		this.chasms = new ArrayList<Coord>(64);
		this.deepWaters = new ArrayList<Coord>(64);
		this.waterPerlinAffectedCells = new HashSet<Coord>(32);
		this.firePerlinAffectedCells = new HashSet<Coord>(4);
		this.perlinAffectedCells = new HashSet<>(48);
		this.teamToCoords = new EnumMap<Team, HashSet<Coord>>(Team.class);
		try {
			fillBGColors(stable);
			fillWalkablesAndStairsAndPerlinAndTeamToCoords();
		} catch (UnbuildableLevel e) {
			throw new IllegalStateException("Unbuildable saved level. This should not happen!", e);
		}

		if (redCarpetZones != null) {
			final int bound = redCarpetZones.size();
			for (int i = 0; i < bound; i++) {
				final Zone z = redCarpetZones.get(i);
				putRedCarpet(detail, z);
			}
		}

		fovService.reinit(players);
	}

	/** Inverse of {@code reinit()}, to free some memory */
	public void tini() {
		/* Fields freed here must be transient */
		layers = null;
		if (fovService != null)
			fovService.free();
	}

	public ILevelAddService<T> getAddService() {
		return addService;
	}

	public ILevelFovService getFovService() {
		return fovService;
	}

	public IEventHandler<T> getEventHandler() {
		return eventHandler;
	}

	public ILevelMapService getMapService() {
		return mapService;
	}

	/**
	 * @param scheduled
	 *            Whether {@code this} is being scheduled or unscheduled.
	 */
	public void handleScheduleChange(Game<T> game, boolean scheduled) {
		final Scheduler scheduler = game.getScheduler();
		if (scheduled) {
			/* Being scheduled */
			for (IAnimate monster : monsters) {
				if (!monster.isPlayer() && !monster.isDead())
					scheduler.schedule(new MonsterTurnEvent<T>(game, monster));
			}
			if (poisonousAreas != null) {
				for (PoisonousAreaKind pak : PoisonousAreaKind.values()) {
					final List<PoisonousArea> areas = poisonousAreas.get(pak);
					final int sz = areas == null ? 0 : areas.size();
					for (int i = 0; i < sz; i++) {
						final PoisonousArea area = areas.get(i);
						scheduler.schedule(new PoisonousAreaEvent<T>(game, this, area));
					}
				}
			}
		} else {
			/* Being unscheduled */
			scheduler.unschedule(this);
		}
	}

	/**
	 * Moves {@code ge} to {@code cdest} (that may not be adjacent). The move must
	 * be valid already. Beware that this call can do quite a lot of stuff (for
	 * example change {@code ae}'s inventory, or add/remove walls).
	 * 
	 * @param game
	 * @param ge
	 * @param cdest
	 *            The destination
	 * @return Whether the move was done. It must be {@code true}, otherwise a crash
	 *         was avoided.
	 */
	public boolean move(Game<T> game, IAnimate ge, Coord cdest) {
		final Coord gec = ge.toCoord();

		eventHandler.preMove(game, ge, cdest);

		final int oldx = gec.x;
		final int oldy = gec.y;
		final boolean done = grid.move(ge, cdest);
		if (!done)
			/* Very bad */
			return false;
		final int newx = ge.getX();
		assert newx == cdest.x;
		final int newy = ge.getY();
		assert newy == cdest.y;

		final Team team = ge.getTeam();
		HashSet<Coord> coords = teamToCoords.get(team);
		if (coords == null) {
			coords = new HashSet<>(team.toLevelSize());
			teamToCoords.put(team, coords);
		}
		final boolean rmed = coords.remove(Coord.get(oldx, oldy));
		if (!rmed && Global.DEBUG) {
			Global.errLog(Tags.GAME, "Monster's position (" + oldx + "," + oldy + ") wasn't correctly in depth " + depth
					+ "'s cache when moving");
		}
		coords.add(Coord.get(newx, newy));

		if (Global.EXTRA_DEBUG)
			Global.infoLog(Tags.GAME, "Moved " + ge + " from " + oldx + "," + oldy + " to " + newx + "," + newy);

		eventHandler.postPlacement(game, ge, cdest, false);

		return true;
	}

	/**
	 * Do things required to be done when a monster/player leaves the level or dies.
	 * 
	 * @param game
	 *            The game. Can be null only if {@code kill} is false.
	 * @param element
	 * @param kill
	 *            {@code true} if {@code monster} is being removed because it has
	 *            been killed.
	 * @param c
	 *            The location of {@code ae} to consider, or {@code null} to use
	 *            {@link IAnimate#toCoord()}.
	 * @param recovery
	 */
	public void remove(/* @Nullable */ Game<T> game, IAnimate element, boolean kill, /* @Nullable */ Coord c,
			boolean recovery) {
		assert !kill || element.getHealth() <= 0;

		final Coord c_ = c == null ? element.toCoord() : c;
		final boolean rmed1 = teamToCoords.get(element.getTeam()).remove(c_);
		if (!rmed1 && !recovery)
			Global.errLog(Tags.GAME, "Monster's position (" + element + ") wasn't correctly in team cache at depth "
					+ depth + " when being " + (kill ? "killed" : "removed"));
		if (!element.isPlayer()) {
			final boolean rmed2 = monsters.remove(element);
			if (!rmed2 && !recovery)
				Global.errLog(Tags.GAME, "Monster's position (" + element + ") wasn't correctly in the cache at depth "
						+ depth + " when being " + (kill ? "killed" : "removed"));
		}
		if (kill) {
			/*
			 * So that dead monsters aren't paralyzed, poisoned, etc. It would affect the
			 * display of corpses otherwise (when debug is ON). And it is anyway a good
			 * practice, in case the corpse is reused.
			 */
			element.getAttributes().removeAllEffects();
		}

		grid.remove(element, kill, c_);

		eventHandler.removeAnimate(game, element, kill);
	}

	public IMoveResolution canGo(Game<?> game, IAnimate e, Direction d, /* @Nullable */ MoveOption moption,
			boolean dry) {
		return canGo.canGo(game, e, d, moption, dry);
	}

	/** Remove {@code element}, without supposing its position */
	void recoveryRemoveWalker(IAnimate element) {
		final int width = getWidth();
		final int height = getHeight();
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final IMapCell mc = grid.map[x][y];
				switch (mc.getMapCellKind()) {
				case WALL:
					continue;
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
					final IAnimate walker = cof.getWalker();
					if (walker == element) {
						Global.infoLog(Tags.GAME, "Recovery removal of walking " + element + " at " + x + "," + y);
						remove(null, walker, false, Coord.get(x, y), true);
					}
					/*
					 * Do not quit, this is a recovery, maybe the element is at multiple places
					 */
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}
	}

	/** Please avoid calling this method. */
	public void updateRawMap(int x, int y, DungeonSymbol sym) {
		dungeon.getBuilder().setSymbol(x, y, sym);
	}

	/**
	 * Sets a new cell, updating internal data accordinly.
	 * 
	 * @param x
	 * @param y
	 * @param novel
	 *            The new cell to set at {@code (x, y)}.
	 */
	public void set(int x, int y, IMapCell novel) {
		final IMapCell before = getMapCellAt(x, y);
		if (before == null) {
			assert false;
			return;
		}

		Boolean chasmBefore_ = null;
		Boolean floorBefore_ = null;
		boolean doorBefore = false;
		switch (before.getMapCellKind()) {
		case CHASM:
			chasmBefore_ = true;
			floorBefore_ = false;
			break;
		case FLOOR:
			chasmBefore_ = false;
			floorBefore_ = true;
			doorBefore = ((IMapCell.Floor) before).hasAttribute(FloorAttribute.DOOR);
			break;
		case WALL:
			chasmBefore_ = false;
			floorBefore_ = false;
			break;
		}

		final boolean done = grid.set(x, y, novel);
		if (!done)
			return;

		final boolean chasmBefore = chasmBefore_;
		final boolean floorBefore = floorBefore_;

		final DungeonSymbol rms = novel.toRawMapSymbol();
		updateRawMap(x, y, rms);
		updateSearchMaps(x, y, rms);

		final Coord c = Coord.get(x, y);
		switch (novel.getMapCellKind()) {
		case FLOOR:
			if (floorBefore) {
				if (doorBefore)
					backgroundColors[x][y] = colorCenter.getLevelColors().getFloorBG().get(0);
			} else {
				if (chasmBefore)
					// May do nothing when it's a custom map, it's okay
					chasms.remove(c);
				backgroundColors[x][y] = colorCenter.getLevelColors().getFloorBG().get(0);
				floors.add(c);
			}
			return;
		case CHASM:
			if (!chasmBefore) {
				if (floorBefore)
					// May do nothing when it's a custom map, it's okay
					floors.remove(c);
				backgroundColors[x][y] = colorCenter.getLevelColors().getChasm(Layer.BG);
				chasms.add(c);
			}
			return;
		case WALL:
			if (floorBefore)
				floors.remove(c);
			else if (chasmBefore)
				chasms.remove(c);
			else
				assert before.getMapCellKind() == IMapCell.MapCellKind.WALL;

			final IMapCell.Wall novelWall = (IMapCell.Wall) novel;
			switch (novelWall.getWallKind()) {
			case STATUE:
				final Statue statue = (Statue) novelWall;
				statue.setCoord(c);
				/* Does something when initially placing a Statue: */
				statue.getAnimate().setLevel(this);
				backgroundColors[x][y] = colorCenter.getLevelColors().getPedestalBG();
				return;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TEXT_NOTE:
			case TORCH:
			case VANILLA:
				if (floorBefore || chasmBefore)
					backgroundColors[x][y] = colorCenter.getLevelColors().getWalls(Layer.BG).get(0);
				return;
			}
			throw Utils.newUnmatchedISE(novelWall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(novel);
	}

	public void setLayers(Level.Layers<T> layers) {
		this.layers = layers;
	}

	public void setColorCenter(HColorCenter<T> hcc, IRNG stable) {
		this.colorCenter = hcc;
		if (ldrawer != null)
			ldrawer.handleColorCenterChange();
		/*
		 * Recompute background colors, which are computed once and for all (i.e. not at
		 * each drawing, contrary to other layers)
		 */
		fillBGColors(stable);
	}

	/**
	 * @author smelC
	 */
	public static enum DestroyKind {
		BENCH, DOOR, TOMB, WALL;
	}

	/**
	 * If you destroy a stair, it is YOUR responsibility to update {@link #start} or
	 * {@link #exit}.
	 * 
	 * <p>
	 * This method doesn't destroy a wall that is on the map's edge. It replaces it
	 * with a vanilla wall.
	 * </p>
	 * 
	 * @param detail
	 * @param what
	 * @param x
	 * @param y
	 * @param novelTerrain
	 *            The terrain to put or null for none.
	 * @return Whether it could be done
	 */
	public boolean destroy(IRNG detail, DestroyKind what, int x, int y, /* @Nullable */ FloorTerrain novelTerrain) {
		/* Must be retrieved before the call to 'grid.destroy' */
		final IMapCell before = getMapCellAt(x, y);
		if (before == null) {
			assert false;
			return false;
		}
		final boolean done = grid.destroy(what, x, y, novelTerrain, false);
		if (!done) {
			Global.infoLog(Tags.GAME, "Level::destroy was expecting a " + what + " at " + x + "," + y
					+ ". Can be a concurrency issue (which is okay). Not destroying it.");
			return false;
		}

		switch (what) {
		case BENCH: // Nothing special to do
		case DOOR:
		case TOMB: // Nothing special to do
			switch (before.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final boolean doorBefore = UnsafeMapCell.hasDoor(before);
				if (doorBefore) {
					final ILevelColors<T> levelColors = colorCenter.getLevelColors();
					if (levelColors != null)
						backgroundColors[x][y] = detail.getRandomElement(levelColors.getFloorBG());
				}
				/* bench||tomb: nothing to do */
				return true;
			}
			throw Utils.newUnmatchedMapCellKind(before);
		case WALL:
			switch (before.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				return false;
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) before;
				switch (wall.getWallKind()) {
				case ALTAR:
					/* Need to update #altarAffectedPerlinCells */
					if (altarAffectedPerlinCells != null) {
						final Iterator<AltarAffectedPerlinCells> it = altarAffectedPerlinCells.iterator();
						Coord target = Coord.get(x, y);
						while (it.hasNext()) {
							if (it.next().center.equals(target)) {
								if (Global.DEBUG)
									Global.infoLog(Tags.GENERATION, "Removed altar at " + target);
								it.remove();
								break;
							}
						}
					}
					break;
				case BOOKSHELF:
				case CHEST:
				case FORGE:
				case ITEM_ON_RACK:
				case STAIR:
				case STATUE:
				case TEXT_NOTE:
				case TORCH:
				case VANILLA:
					/* Nothing special to do */
					break;
				}
				final boolean onEdge = grid.isOnEdge(x, y);
				final DungeonSymbol rms = onEdge ? DungeonSymbol.WALL : DungeonSymbol.FLOOR;
				updateSearchMaps(x, y, rms);
				updateRawMap(x, y, rms);
				if (!onEdge) {
					final ILevelColors<T> levelColors = colorCenter.getLevelColors();
					if (levelColors != null)
						backgroundColors[x][y] = detail.getRandomElement(levelColors.getFloorBG());
					floors.add(Coord.get(x, y));
				}
				return true;
			}
			throw Utils.newUnmatchedMapCellKind(before);
		}
		throw Utils.newUnmatchedISE(what);
	}

	private transient LayersDrawer<T> ldrawer;

	public/* @Nullable */Layers<T> getLayersToDrawFor(Game<T> game, DrawOptions opts, double perlinCounter) {
		assert invariant(game.getGlobal());

		if (ldrawer == null)
			ldrawer = new LayersDrawer<T>(this);

		return ldrawer.getLayersToDrawFor(game, opts, perlinCounter);
	}

	/**
	 * This method only updates data concerning backgrounds. Foreground is done in
	 * {@link #getLayersToDrawFor(Game, DrawOptions, double)}.
	 * 
	 * @param perlinCounter
	 * @return Whether something was updated.
	 */
	public boolean updatePerlinSensitiveBGData(Global global, double perlinCounter, IAnimate player) {
		final double[][] playersFOV = fovService == null ? null : fovService.getPlayersFOV();
		if (layers == null || playersFOV == null)
			/* Nothing to do or cannot do */
			return false;

		final ILevelColors<T> lcs = colorCenter.getLevelColors();
		if (lcs == null)
			/* Cannot do */
			return false;

		/* We do not use #backgroundColors. It is too dark */
		final IColor iemptyBG = colorCenter.toIColor(lcs.getFloorBG().get(0));

		final int lwidth = layers.getNumberOfHorizontalVisibleCells();
		final int lheight = layers.getNumberOfVerticalVisibleCells();

		final int playerX = player.getX();
		final int playerY = player.getY();

		/* The most topLeft cell that is drawn */
		final int leftX = computeLeftX(playerX);
		final int topY = computeTopY(playerY);

		final IMapCell[][] map = grid.map;

		int changes = 0;

		final boolean omniscient = global.omniscient;

		final int nbAAPC = altarAffectedPerlinCells.size();
		final int altarBGWeight = 20;

		for (int x = 0; x < lwidth; x++) {
			for (int y = 0; y < lheight; y++) {
				final int mapx = x + leftX;
				assert mapx < getWidth();
				final int mapy = y + topY;
				assert mapy < getHeight();
				final boolean visible = omniscient || 0.0 < playersFOV[mapx][mapy];
				if (!visible)
					continue;
				final Coord c = Coord.get(mapx, mapy);
				if (!perlinAffectedCells.contains(c))
					continue;
				/* Assigned if something to do */
				T base = null;
				switch (map[mapx][mapy].getMapCellKind()) {
				case CHASM:
					/* Cannot contain perlin sensitive data */
					break;
				case FLOOR:
					final FloorTerrain lop = ((IMapCell.Floor) map[mapx][mapy]).getLiquidOrPlant();
					if (lop == null) {
						/* Can be affected because of a nearby altar */
						for (int i = 0; i < nbAAPC; i++) {
							final AltarAffectedPerlinCells aapc = altarAffectedPerlinCells.get(i);
							if (aapc.altar.isActive()) {
								if (aapc.getAffectedCells().contains(c)) {
									base = colorCenter.get(ImmutableIColor.weightedMean(iemptyBG, altarBGWeight,
											aapc.altar.ak.toColor(), 1));
									break;
								}
							} else
								Global.errLog(Tags.GAME,
										"Witnessing an inactive altar in Level::updatePerlinSensitiveData. Harmless but this is a bug.");
						}
					} else {
						/* Can be affected because of the liquid */
						switch (lop.kind) {
						case BENCH:
						case CHASM_NEIGHBOR:
						case GRASS:
						case GRAVAS:
						case HIGH_GRASS:
						case MUD:
						case SHALLOW_WATER:
						case TOMB:
							/* Not perlin affected */
							break;
						case LAVA:
							throw Utils.newImplementMeISE();
						case DEEP_WATER:
							/* Perlin affected */
							final boolean shallow = lop.kind == FloorTerrain.Kind.SHALLOW_WATER;
							if (lop.i < FloorTerrain.WATERS.length) {
								base = lcs.getWater(shallow, Layer.BG, lop.i);
							} else {
								Global.logIfDebug(Tags.RENDER, "Unexpected state in Level::updatePerlinSensitiveData",
										true);
							}
							break;
						}
					}
					break;
				case WALL:
					/* Can be the center of an altar */
					for (int i = 0; i < nbAAPC; i++) {
						final AltarAffectedPerlinCells aapc = altarAffectedPerlinCells.get(i);
						if (aapc.altar.isActive()) {
							if (c.equals(aapc.center)) {
								base = colorCenter.get(ImmutableIColor.weightedMean(iemptyBG, altarBGWeight,
										aapc.altar.ak.toColor(), 1));
								break;
							}
						} else
							Global.log(Tags.GAME,
									"Witnessing an inactive altar in Level::updatePerlinSensitiveData. Harmless but this is a bug.",
									true);
					}
					break;
				}

				if (base == null)
					continue;

				final T dest = Utils.applyNoise(colorCenter, base, mapx, mapy, perlinCounter);
				backgroundColors[mapx][mapy] = dest;
				changes++;
			}
		}

		return 0 < changes;
	}

	public void deactivateAltar(IRNG detail, Altar a) {
		final Iterator<AltarAffectedPerlinCells> it = altarAffectedPerlinCells.iterator();
		while (it.hasNext()) {
			final AltarAffectedPerlinCells aapc = it.next();
			final Altar altar = aapc.altar;
			if (altar == a) {
				final Set<Coord> affectedCells = aapc.getAffectedCells();
				final ILevelColors<T> lc = colorCenter.getLevelColors();
				final List<T> walls = lc == null ? null : lc.getWalls(Layer.BG);
				if (walls != null) {
					/* Make cells color normal again */
					for (Coord c : affectedCells)
						backgroundColors[c.x][c.y] = detail.getRandomElement(walls);
				}
				/* else don't worry */
				perlinAffectedCells.removeAll(affectedCells);
				altar.deactivate();
				it.remove();
				return;
			}
		}
		Global.log(Tags.GAME, "Could not deactivate this altar: " + a + ". This is a harmless bug.", true);
	}

	/**
	 * @param c
	 * @return Whether a monster is guarding {@code c} already.
	 */
	public boolean hasGuardian(Coord c) {
		for (IAnimate ae : monsters) {
			if (ae.isDead())
				/* Dead monsters do not guard anything */
				continue;
			final AI aiState = ae.getAI();
			if (c.equals(aiState.getGuarded()))
				return true;
		}
		return false;
	}

	/** @return This level's monsters. You should NOT modify it. */
	public Set<IAnimate> getMonsters() {
		return monsters;
	}

	/** @return The walkable cells of this level. */
	public List<Coord> getWalkables(MoverKind movek) {
		switch (movek) {
		case FLYER:
			// TODO CH It could be deepWaters + floors
			return floors;
		case WALKER:
			return floors;
		case WATERBORN:
			return deepWaters;
		}
		throw Exceptions.newUnmatchedISE(movek);
	}

	public boolean hasPerlinAffectedCells() {
		return !perlinAffectedCells.isEmpty();
	}

	/**
	 * @param team
	 * @return A view of the coordinates of members of {@code team}.
	 */
	public Set<Coord> getTeamCoords(Team team) {
		final Set<Coord> res = teamToCoords.get(team);
		return res == null ? Collections.<Coord>emptySet() : res;
	}

	/**
	 * @param team
	 * @return A set containing all coordinates of all enemies/allies of
	 *         {@code team}.
	 */
	/* This method is optimized, because it is called quite often */
	public Union<Coord> getEnemiesOrAlliesOf(Team team, boolean enemiesOrAllies, boolean considerItselfAsAlly) {
		final EnumSet<Team> toInclude = EnumSet.noneOf(Team.class);
		/* Detect allocating strategy */
		for (Team avail : teamToCoords.keySet()) {
			if (avail.adversariesOrAllies(team, enemiesOrAllies, considerItselfAsAlly))
				toInclude.add(avail);
		}

		switch (toInclude.size()) {
		case 0:
			return Unions.getEmpty();
		case 1: {
			/* Less allocations, yummy */
			for (Team avail : teamToCoords.keySet()) {
				if (toInclude.contains(avail))
					return Unions.ofOne(teamToCoords.get(avail));
			}
			Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName() + "::getEnemiesOrAlliesOf");
			assert false;
			return Unions.getEmpty();
		}
		default: {
			/* Lazily allocated */
			List<Set<Coord>> sets = null;
			for (Team avail : teamToCoords.keySet()) {
				if (toInclude.contains(avail)) {
					final HashSet<Coord> set = teamToCoords.get(avail);
					if (set != null && !set.isEmpty()) {
						if (sets == null)
							sets = new ArrayList<Set<Coord>>(2);
						sets.add(set);
					}
				}
			}
			return sets == null ? Unions.<Coord>getEmpty() : Unions.ofLists(sets);
		}
		}
	}

	@Override
	public Union<Coord> getEnemiesOf(com.hgames.rhogue.team.Team t) {
		return getEnemiesOrAlliesOf((Team) t, true, /* Irrelevant */ false);
	}

	@Override
	public Union<Coord> getAlliesOf(com.hgames.rhogue.team.Team t, boolean considerItselfAsAlly) {
		return getEnemiesOrAlliesOf((Team) t, false, considerItselfAsAlly);
	}

	/**
	 * The index of the last bottom left cell that got drawn, map-wise. Indexes may
	 * not be valid w.r.t to the map (view port too décalé).
	 */
	public/* @Nullable */Coord getLastBotLeftCellMapDrawn() {
		return lastBotLeftMapCellDrawn;
	}

	/**
	 * The index of the last top left cell that got drawn, map-wise. Indexes may not
	 * be valid w.r.t to the map (view port too décalé).
	 */
	public/* @Nullable */Coord getLastTopLeftCellMapDrawn() {
		if (lastBotLeftMapCellDrawn == null || layers == null)
			return null;
		else
			return Coord.get(lastBotLeftMapCellDrawn.x,
					lastBotLeftMapCellDrawn.y - layers.getNumberOfVerticalVisibleCells());
	}

	public T getBackgroundColor(int x, int y) {
		return backgroundColors[x][y];
	}

	public boolean isRedCarpet(int x, int y) {
		if (colorCenter == null)
			/* Should not happen */
			return false;
		final ILevelColors<T> ilc = colorCenter.getLevelColors();
		if (ilc == null)
			return false;
		return ilc.getRedCarpetBG().contains(backgroundColors[x][y]);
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

	/**
	 * @param c
	 * @param clamp
	 *            Whether the result must be clamped if outside the map.
	 * @return {@code c} in libgdx-coordinates i.e. where the bottom left cell is
	 *         (0,0).
	 */
	public/* @Nullable */Coord absoluteToAbsoluteGdx(Coord c, boolean clamp) {
		final int width = getWidth();
		final int height = getHeight();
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

		final int width = getWidth();
		final int height = getHeight();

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

	@Override
	public int getWidth() {
		return dungeon.getWidth();
	}

	@Override
	public int getHeight() {
		return dungeon.getHeight();
	}

	public final IMapCell getMapCellAt(Coord c) {
		return getMapCellAt(c.x, c.y);
	}

	@Override
	public IMapCell getMapCellAt(int x, int y) {
		return grid.isInGrid(x, y) ? grid.map[x][y] : null;
	}

	private transient List<Coord> exits;

	@Override
	public List<Coord> getExits() {
		if (exits == null) {
			exits = new ArrayList<>(2);
			exits.add(start);
			exits.add(exit);
		}
		assert exits != null;
		return exits;
	}

	public Boolean isStartOrExit(Coord c) {
		if (c.equals(start))
			return true;
		else if (c.equals(exit))
			return false;
		else
			return null;
	}

	@Override
	public String toString() {
		return "level " + depth;
	}

	/**
	 * Creates a monster less grid from {@link #rawMap}.
	 * 
	 * @param rng
	 *            The rng that matters for stability.
	 * @param detail
	 *            A rng that doesn't matter for stability, seed-wise.
	 * @param config
	 * @param gmap
	 * @return A {@link Grid} corresponding to {@link #rawMap}
	 */
	protected Grid<T> createNewMonsterLessGrid(ILevelBuildingInstructions instructions, ArrayBuilder<T> ab, HPool pool,
			IRNG rng, IRNG detail, IGridConfiguration config, DungeonPrepper gmap, double torchDistribution) {
		final int width = getWidth();
		final int height = getHeight();

		final IMapCell[][] result = new IMapCell[width][height];
		final int szwc = colorCenter.getLevelColors().getWalls(Layer.FG).size();

		final boolean genProcTorches = instructions.getTorches() == null;

		/* Will only contain locations where the cell is a IMapCell.Wall */
		final ArrayList<Coord> wallsEligibleForTorches = genProcTorches ? pool.obtainALC() : null;

		final EnumSet<DungeonSymbol> torchesReqNeighbors = EnumSet.noneOf(DungeonSymbol.class);
		torchesReqNeighbors.add(DungeonSymbol.FLOOR);
		torchesReqNeighbors.add(DungeonSymbol.GRASS);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final DungeonSymbol rms = dungeon.getSymbol(x, y);
				switch (rms) {
				case CHASM:
					result[x][y] = new IMapCell.Chasm(null);
					continue;
				case DOOR:
					/* Create an unlocked door */
					result[x][y] = new IMapCell.Floor(new IDoor.Impl(null));
					continue;
				case FLOOR:
					result[x][y] = new IMapCell.Floor();
					continue;
				case GRASS:
				case HIGH_GRASS:
					result[x][y] = new IMapCell.Floor(
							(rms == DungeonSymbol.GRASS ? FloorTerrain.GRASSES : FloorTerrain.HIGH_GRASSES)[0]);
					continue;
				case STAIR_UP:
				case STAIR_DOWN:
				case WALL: {
					final StairKind sk;
					if (rms == DungeonSymbol.STAIR_UP) {
						sk = depth == STARTING_DEPTH ? StairKind.ARCH : StairKind.UP;
					} else if (rms == DungeonSymbol.STAIR_DOWN) {
						sk = depth == MAX_DEPTH ? StairKind.ESCAPE : StairKind.DOWN;
					} else
						sk = null;
					final IMapCell.Wall w = sk == null ? new VanillaWall(detail.nextInt(szwc)) : new Stair(sk);
					result[x][y] = w;
					if (wallsEligibleForTorches != null
							&& LightLevelPlacement.adjacentToOneIn(dungeon, x, y, torchesReqNeighbors))
						wallsEligibleForTorches.add(Coord.get(x, y));
					continue;
				}
				case SHALLOW_WATER:
					result[x][y] = new IMapCell.Floor(detail.getRandomElement(FloorTerrain.SHALLOW_WATERS));
					continue;
				case DEEP_WATER:
					result[x][y] = new IMapCell.Floor(detail.getRandomElement(FloorTerrain.WATERS));
					continue;
				}
				throw Utils.newUnmatchedISE(rms);
			}
		}

		if (gmap.hasChasm() && /* coz color is like empty BG for now */ Boolean.FALSE) {
			/* Mark border of chasms */

			/* A buffer shared between loop rolls */
			List<Coord> border = null;

			final List<Zone> gchasms = gmap.getChasms();
			final int nbc = gchasms.size();
			for (int i = 0; i < nbc; i++) {
				if (border != null)
					/* Reset */
					border.clear();
				border = DungeonUtility.border(gchasms.get(i).getAll(), border);
				final int bsz = border.size();
				for (int j = 0; j < bsz; j++) {
					final Coord c = border.get(j);
					for (int d = 0; d < Direction.CARDINALS.length; d++) {
						final Direction dir = Direction.CARDINALS[d];
						final int x = c.x + dir.deltaX;
						if (x < 0 || width <= x)
							continue;
						final int y = c.y + dir.deltaY;
						if (y < 0 || height <= y)
							continue;
						final IMapCell mc = result[x][y];
						switch (mc.getMapCellKind()) {
						case CHASM:
						case WALL:
							continue;
						case FLOOR:
							final IMapCell.Floor floor = (IMapCell.Floor) mc;
							floor.setStackTerrain(FloorTerrain.CHASM_NEIGHBOR);
							continue;
						}
						throw Utils.newUnmatchedISE(mc.getMapCellKind());
					}
				}
			}
		}

		if (wallsEligibleForTorches != null) {
			/* Torches are generated */
			/* Place torches now */
			double nbTorchs = wallsEligibleForTorches.size() * torchDistribution;

			while (0 < nbTorchs) {
				nbTorchs--;

				final Coord cw = rng.getRandomElement(wallsEligibleForTorches);
				if (LightLevelPlacement.acceptTorch(result[cw.x][cw.y]))
					result[cw.x][cw.y] = new Torch(true);
			}

			pool.freeALC(wallsEligibleForTorches);
		} else {
			/* Torches are placed according to instructions */

			final List<Coord> torches = instructions.getTorches();
			assert torches != null;
			final int nbTorchs = torches.size();
			for (int i = 0; i < nbTorchs; i++) {
				final Coord c = torches.get(i);
				if (LightLevelPlacement.acceptTorch(result[c.x][c.y]))
					result[c.x][c.y] = new Torch(true);
				else
					Global.infoLog(Tags.CUSTOM_MAP, "Invalid torch position in text map. Skipping it.");
			}
		}

		return new Grid<T>(ab, colorCenter, detail, result, config, torchesRadius);
	}

	private void placeCorpses(LevelGenerator<T> lg, IRNG stable) {
		final int nbCorpses = lg.getNumberOfCorpses(depth);

		final IMonstersFactory<MKind, IAnimate> mf = MonstersFactory.get();
		final IMonstersGenerator<MKind, IAnimate> img = lg.getMonsterGenerator().getDepthSpecificGenerator(depth, true);

		int i = 0;
		int placeds = 0;

		nextCorpse: while (i < nbCorpses) {
			int frustration = 0;
			final Iterator<Coord> it = stable.getRandomStartIterable(floors).iterator();
			while (frustration < 32 && it.hasNext()) {
				frustration++;
				final Coord c = it.next();
				final IMapCell mc_ = getMapCellAt(c);
				if (mc_ == null || mc_.getMapCellKind() != MapCellKind.FLOOR) {
					assert false;
					continue;
				}
				final IMapCell.Floor mc = (IMapCell.Floor) mc_;
				if (mc.getBuried() != null)
					continue;
				final List<IAnimate> ms = new ArrayList<IAnimate>(1);
				img.generate(mf, stable, ms, 1);
				if (ms.isEmpty())
					continue;
				final IAnimate m = ms.iterator().next();
				m.kill();
				/* Required because monsters factory return monsters at (0,0) */
				m.setXY(c.x, c.y);
				mc.add(null, null, m);
				placeds++;
				i++;
				continue nextCorpse;
			}
			i++;
		}

		if (0 < placeds)
			Global.logIfDebug(Tags.GENERATION, "Placed " + placeds + " corpses", false);
	}

	private void setClosedDoorsBG(IRNG detail, /* @Nullable */ List<Coord> doors) {
		final int nb = doors == null ? 0 : doors.size();
		if (nb == 0)
			return;

		final ILevelColors<T> levelColors = colorCenter.getLevelColors();
		if (levelColors == null) {
			Global.log(Tags.GENERATION, "Cannot close doors, because level colors aren't available. Not closing doors.",
					false);
			return;
		}

		final List<T> closedDoorsBG = levelColors.getClosedDoorsBG();
		if (closedDoorsBG == null || closedDoorsBG.isEmpty()) {
			Global.log(Tags.GENERATION, "Cannot close doors, because there are no colors for them. Not closing doors.",
					false);
			return;
		}

		for (int i = 0; i < nb && !doors.isEmpty(); i++) {
			final Coord door = doors.get(i);
			assert !mandatoryPath.contains(door) : "Mandatory path contains a closed door: " + door;
			final IMapCell mc = getMapCellAt(door);
			if (mc == null) {
				assert false;
				continue;
			}
			final IMapCell.Floor cell = mc.getMapCellKind() == MapCellKind.FLOOR ? (IMapCell.Floor) mc : null;
			if (cell != null && cell.hasAttribute(FloorAttribute.DOOR)) {
				/* Do not keep track of the key for now */
				backgroundColors[door.x][door.y] = detail.getRandomElement(closedDoorsBG);
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, "Closed a door at " + door.x + "," + door.y);
			} else {
				Global.errLog(Tags.GENERATION, "Expected to find a door at " + door.x + "," + door.y);
			}
		}
	}

	/**
	 * Prefer calling
	 * {@link ILevelAddService#addAnimateElementAt(boolean, IAnimate, Coord, Direction[], boolean)}
	 * .
	 * 
	 * <p>
	 * This method doesn't ping
	 * {@link IEventHandler#postPlacement(Game, IAnimate, Coord, boolean)}. This is
	 * intended as {@link #addWalkerAt} is a low-level method.
	 * </p>
	 * 
	 * <b>It is likely WRONG to add new callers.</b>
	 * 
	 * @return Whether {@code ae} could be added.
	 */
	boolean addWalkerAt(boolean initial, IAnimate ae, Coord c, boolean dry) {
		if (c.x < 0 || c.y < 0)
			return false;

		final IMapCell[][] map = grid.map;
		final int width = getWidth();
		final int height = getHeight();

		if (width <= c.x || height <= c.y)
			return false;

		if (map[c.x][c.y].canPutAnimate(initial, ae.getMonsterKind().toMoverKind(), false)) {
			setWalkerOrEngraved(grid, c, ae, false, dry);
			if (!ae.isPlayer() && !dry)
				monsters.add(ae);
			return true;
		} else
			return false;
	}

	/**
	 * Prefer calling {@link #addWalkerAt(boolean, IAnimate, Coord, boolean)} if
	 * {@code this} isn't initializing. You should very likely call
	 * {@link IMapCell#canPutAnimate(boolean, boolean, boolean, boolean)}
	 * beforehand.
	 * 
	 * <p>
	 * It is the caller's responsibility to fill {@link #monsters}.
	 * </p>
	 * 
	 * <p>
	 * This method doesn't ping
	 * {@link IEventHandler#postPlacement(Game, IAnimate, Coord, boolean)}. This is
	 * intended as {@link #setWalkerOrEngraved} should only be used when
	 * initializing the level (at this moment we don't want notifications).
	 * </p>
	 * 
	 * @param engraved
	 *            Whether the monster is engraved.
	 */
	boolean setWalkerOrEngraved(Grid<?> g, Coord p, IAnimate e, boolean engraved, boolean dry) {
		final IMapCell mc = g.map[p.x][p.y];
		switch (mc.getMapCellKind()) {
		case CHASM:
			if (engraved) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot place engraved monster on chasm. Please correct my caller.");
				return false;
			}
			//$FALL-THROUGH$
		case FLOOR:
			if (!dry) {
				e.setXY(p.x, p.y);
				e.setLevel(this);
				if (engraved) {
					final IMapCell.Floor floor = (IMapCell.Floor) g.map[p.x][p.y];
					floor.add(null, null, e);
				} else {
					final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) g.map[p.x][p.y];
					cof.addWalker(e);
				}
				g.update(p.x, p.y);
				if (!engraved)
					contributeToTeamToCoords(e);
			}
			return true;
		case WALL:
			Global.errLog(Tags.GAME, "Cannot place walker or engraved monster on wall");
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param detail
	 * @param r
	 * @return Whether the red carpet could be put.
	 */
	boolean putRedCarpet(IRNG detail, Rectangle r) {
		final ILevelColors<T> ilc = colorCenter.getLevelColors();
		if (ilc == null)
			return false;
		final List<T> redCarpetBG = ilc.getRedCarpetBG();
		if (redCarpetBG == null || redCarpetBG.isEmpty())
			/* Cannot do */
			return false;
		for (Coord c : r)
			putRedCarpet(detail, c.x, c.y, redCarpetBG);
		return true;
	}

	/**
	 * @param z
	 *            Where to put red carpet.
	 * @return Whether the red carpet could be put.
	 */
	boolean putRedCarpet(IRNG detail, Zone z) {
		final ILevelColors<T> ilc = colorCenter.getLevelColors();
		if (ilc == null)
			return false;
		final List<T> redCarpetBG = ilc.getRedCarpetBG();
		if (redCarpetBG == null || redCarpetBG.isEmpty())
			/* Cannot do */
			return false;
		final List<Coord> all = z.getAll();
		final int bound = all.size();
		for (int i = 0; i < bound; i++) {
			final Coord c = all.get(i);
			putRedCarpet(detail, c.x, c.y, redCarpetBG);
		}
		return true;
	}

	/**
	 * @param z
	 * @param putIt
	 *            Non-null to put the red carpet at the same time as recording it.
	 *            It must be the detail RNG.
	 */
	void addRedCarpetZone(Zone z, /* @Nullable */ IRNG putIt) {
		if (redCarpetZones == null)
			redCarpetZones = new ArrayList<Zone>();
		redCarpetZones.add(z);
		if (putIt != null)
			putRedCarpet(putIt, z);
	}

	/**
	 * @param zones
	 * @param putIt
	 *            Non-null to put the red carpet at the same time as recording it.
	 *            It must be the detail RNG.
	 */
	void addRedCarpetZones(List<Zone> zones, /* @Nullbale */ IRNG putIt) {
		if (zones == null || zones.isEmpty())
			return;
		if (redCarpetZones == null)
			redCarpetZones = new ArrayList<Zone>();
		redCarpetZones.addAll(zones);
		if (putIt != null) {
			for (Zone zone : zones)
				putRedCarpet(putIt, zone);
		}
	}

	boolean hasInCache(IAnimate e) {
		final HashSet<Coord> set = teamToCoords.get(e.getTeam());
		return set == null ? false : set.contains(e.toCoord());
	}

	/**
	 * @param playerX
	 *            The X-coordinate of the player for which maps are being put.
	 * @return The leftmost X-coordinate to draw.
	 */
	int computeLeftX(int playerX) {
		final int w = layers.getNumberOfHorizontalVisibleCells();

		final int r;
		if (Utils.isEven(w)) {
			/* No rounding */
			final int halfWidth = w / 2;
			assert halfWidth * 2 == w;
			r = (playerX - halfWidth) + 1;
		} else {
			/*
			 * The player is exactly centered, i.e. it is in the middle column
			 */
			r = playerX - ((int) Math.ceil(w / 2f));
		}
		if (r < 0)
			return 0;
		else {
			final int width = getWidth();
			if (width <= r + w)
				return width - w;
			else
				/* We're good to go */
				return r;
		}
	}

	/**
	 * @param playerY
	 *            The Y-coordinate of the player for which maps are being put.
	 * @return The topmost Y-coordinate to draw.
	 */
	int computeTopY(int playerY) {
		final int h = layers.getNumberOfVerticalVisibleCells();

		final int r;
		if (Utils.isEven(h)) {
			/* No rounding */
			final int halfHeight = h / 2;
			assert halfHeight * 2 == h;
			r = (playerY - halfHeight) + 1;
		} else {
			/*
			 * The player is exactly centered, i.e. it is in the middle line
			 */
			r = playerY - ((int) Math.ceil(h / 2f));
		}
		if (r < 0)
			return 0;
		else {
			final int height = getHeight();
			if (height <= r + h) {
				return height - h;
			} else
				/* We're good to go */
				return r;
		}
	}

	protected int clampXCoordinate(int x) {
		final int width = getWidth();
		if (x < 0)
			return 0;
		else if (width <= x)
			return width - 1;
		else
			return x;
	}

	protected int clampYCoordinate(int y) {
		final int height = getHeight();
		if (y < 0)
			return 0;
		else if (height <= y)
			return height - 1;
		else
			return y;
	}

	private void putRedCarpet(IRNG detail, int x, int y, /* @Nullable */ List<T> redCarpetBG) {
		if (redCarpetBG == null || redCarpetBG.isEmpty())
			/* Cannot do */
			return;

		final IMapCell mc = grid.map[x][y];
		switch (mc.getMapCellKind()) {
		case FLOOR:
		case WALL:
			/* Walls can be redcarpeted in goblin throne rooms */
			backgroundColors[x][y] = detail.getRandomElement(redCarpetBG);
			return;
		case CHASM:
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	SearchMaps initSearchMaps(SearchMapsKind smk) {
		switch (smk) {
		case WATERBORN:
			if (waterbornMap == null)
				waterbornMap = SearchMaps.createForMonstersAndPlayers(smk);
			return waterbornMap;
		case FLYING:
			if (flyersMap == null)
				flyersMap = SearchMaps.createForMonstersAndPlayers(smk);
			return flyersMap;
		case CLASSICAL:
			if (groundMap == null)
				groundMap = SearchMaps.createForMonstersAndPlayers(smk);
			return groundMap;
		}
		throw Utils.newUnmatchedISE(smk);
	}

	private void updateSearchMaps(int x, int y, DungeonSymbol rms) {
		if (waterbornMap != null)
			waterbornMap.update(x, y, rms);
		if (flyersMap != null)
			flyersMap.update(x, y, rms);
		if (groundMap != null)
			groundMap.update(x, y, rms);
	}

	private void contributeToTeamToCoords(IAnimate e) {
		final Team team = e.getTeam();
		HashSet<Coord> coords = teamToCoords.get(team);
		if (coords == null) {
			coords = new HashSet<Coord>(team.toLevelSize());
			teamToCoords.put(team, coords);
		}
		if (Global.EXTRA_DEBUG)
			Global.infoLog(Tags.GAME, "Recording " + e + " at " + e.getX() + "," + e.getY());
		coords.add(e.toCoord());
	}

	private boolean invariant(/* @Nullable */ Global global) {
		assert Animates.allLiving(monsters);
		assert LevelUtils.allMonstersOnFloorsOrChasms(this, monsters);
		assert LevelUtils.cachesAreCorrect(this, global == null ? null : global.pool, monsters, teamToCoords);
		assert LevelUtils.statuesAreCorrect(this);
		return true;
	}

	/**
	 * An abstraction over the depths.
	 * 
	 * @author smelC
	 */
	public static enum WhatDepth {
		/** In the first third of depths */
		EARLY,
		/** In the second third of depths */
		MIDDLE,
		/** In the last third of depths */
		LATE;

		public static WhatDepth of(int depth) {
			final int third = MAX_DEPTH / 3;
			if (depth <= third)
				return EARLY;
			else if (depth <= 2 * third)
				return MIDDLE;
			else
				return LATE;
		}

		/**
		 * @param stable
		 * @param depth
		 * @return {@code true} at 66% probability if the depth is
		 *         {@link WhatDepth#EARLY}, at 50% if the depth is
		 *         {@link WhatDepth#MIDDLE}, at 33% if depth is {@link WhatDepth#LATE}.
		 */
		public static boolean triggers(IRNG stable, int depth) {
			switch (of(depth)) {
			case EARLY:
				return stable.nextInt(101) <= 66;
			case LATE:
				return stable.nextInt(101) <= 50;
			case MIDDLE:
				return stable.nextInt(101) <= 33;
			}
			throw Utils.newUnmatchedISE(of(depth));
		}
	}

	/**
	 * A dumb container.
	 * 
	 * @author smelC
	 */
	public static class ReinitLevelInput<T> {

		public final Global global;
		public final ArrayBuilder<T> ab;

		public final HColorCenter<T> icf;

		/**
		 * Arrays in this object have the size of the number of visible cells
		 */
		public final Level.Layers<T> layers;

		/** This array has the map's size */
		public final T[][] array;

		public ReinitLevelInput(Global global, ArrayBuilder<T> ab, HColorCenter<T> icf, Layers<T> layers, T[][] array) {
			this.global = global;
			this.ab = ab;
			this.icf = icf;
			this.layers = layers;
			this.array = array;
		}

	}

	/**
	 * A dumb container.
	 * 
	 * @author smelC
	 */
	public static final class LevelInput<T> extends ReinitLevelInput<T> {

		public final ILevelBuildingInstructions instructions;

		/**
		 * @param instructions
		 *            Can be null when reinitializing a level.
		 * @param dwidth
		 *            The dungeon's width (not the viewport's one)
		 * @param dheight
		 *            The dungeon's height (not the viewport's one)
		 */
		public LevelInput(Global global, ArrayBuilder<T> ab, HColorCenter<T> icf, Layers<T> layers, int dwidth,
				int dheight, /* @Nullable */ ILevelBuildingInstructions instructions) {
			super(global, ab, icf, layers, ab.build(dwidth, dheight, false));
			this.instructions = instructions;
		}

	}

	/**
	 * A dumb container.
	 * 
	 * @author smelC
	 */
	public static final class SearchMaps {

		/** For which monsters {@code this} is */
		public final SearchMapsKind kind;

		/** Lazily allocated. Never visible as {@code null} outside Level. */
		protected AStarSearch starSearch;

		/** Lazily allocated. Never visible as {@code null} outside Level. */
		protected DijkstraMap dijsktraMap;

		private final AStarSearch.SearchType searchType;
		private final DijkstraMap.Measurement measurement;

		private SearchMaps(SearchMapsKind kind, AStarSearch.SearchType searchType,
				DijkstraMap.Measurement measurement) {
			this.kind = kind;
			this.searchType = searchType;
			this.measurement = measurement;
		}

		protected static SearchMaps createForMonstersAndPlayers(SearchMapsKind kind) {
			return new SearchMaps(kind, AStarSearch.SearchType.CHEBYSHEV, DijkstraMap.Measurement.CHEBYSHEV);
		}

		protected static SearchMaps createForMandatoryPath(SearchMapsKind kind) {
			return new SearchMaps(kind, AStarSearch.SearchType.MANHATTAN, DijkstraMap.Measurement.MANHATTAN);
		}

		public void changeDijkstraStairsStatus(Level<?> encloser, boolean makePassable) {
			init(encloser, false);
			final double cost = makePassable ? 1.0 : DijkstraMap.WALL;
			dijsktraMap.costMap[encloser.start.x][encloser.start.y] = cost;
			dijsktraMap.costMap[encloser.exit.x][encloser.exit.y] = cost;

			final double physical = makePassable ? DijkstraMap.FLOOR : DijkstraMap.WALL;
			dijsktraMap.physicalMap[encloser.start.x][encloser.start.y] = physical;
			dijsktraMap.physicalMap[encloser.exit.x][encloser.exit.y] = physical;
		}

		void initStarSearch(Level<?> encloser) {
			starSearch = Searchs.aStarSearch(encloser.dungeon.getMap(), kind, searchType);
			if (Global.DEBUG) {
				Global.infoLog(Tags.GAME, "Initialized A* map for " + kind);
				// Global.infoLog(Tags.GAME, starSearch.toString());
			}
		}

		void initDijkstraSearch(Level<?> encloser) {
			dijsktraMap = Searchs.dijkstraMap(encloser.dungeon.getMap(), kind, measurement);
			if (Global.DEBUG) {
				Global.infoLog(Tags.GAME, "Initialized Dijkstra map for " + kind);
				// Global.infoLog(Tags.GAME, dijsktraMap.toString());
			}
		}

		protected void update(int x, int y, DungeonSymbol rms) {
			if (starSearch != null) {
				final double weight = Searchs.aStarWeight(rms, kind);
				final int width = starSearch.getWidth();
				final int height = starSearch.getHeight();
				if (x < 0 || y < 0 || width <= x || height <= y)
					assert false;
				else
					starSearch.changeCellWeight(x, y, weight);
			}
			if (dijsktraMap != null) {
				final double weight = Searchs.dijsktraWeight(rms, kind);
				final int width = dijsktraMap.width;
				final int height = dijsktraMap.height;
				if (x < 0 || y < 0 || width <= x || height <= y)
					assert false;
				else
					dijsktraMap.physicalMap[x][y] = weight;
			}
		}

		private void init(Level<?> encloser, boolean starOrDijkstra) {
			if (starOrDijkstra)
				initStarSearch(encloser);
			else
				initDijkstraSearch(encloser);
		}

		@Override
		@GwtIncompatible
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append(starSearch.toString());
			result.append(System.getProperty("line.separator"));
			result.append(dijsktraMap.toString());
			return result.toString();
		}
	}

	/**
	 * TODO CH Remove me, use MoverKind instead.
	 * 
	 * @author smelC
	 */
	static enum SearchMapsKind {
		WATERBORN, FLYING, CLASSICAL;

		static SearchMapsKind of(MKind mkind) {
			switch (mkind.toMoverKind()) {
			case FLYER:
				return SearchMapsKind.FLYING;
			case WALKER:
				return SearchMapsKind.CLASSICAL;
			case WATERBORN:
				return SearchMapsKind.WATERBORN;
			}
			throw Exceptions.newUnmatchedISE(mkind.toMoverKind());
		}
	}

	/**
	 * @author smelC
	 */
	public static final class Layers<T> {

		/** Background */
		public final T[][] bgColors;
		/** Foreground */
		public final char[][] symbols;
		/** Colors of symbols */
		public final T[][] symColors;
		/** Lights under the fog of war */
		public final T[][] lightsUnderFow;
		/** Fog of war */
		public final T[][] fow;
		/** Global lights */
		public final T[][] lights;

		/**
		 * An empty instance.
		 * 
		 * @param width
		 *            The minimum of the dungeon's width and the viewport's width.
		 * @param height
		 *            The minimum of the dungeon's height and the viewport's height.
		 * @param c1
		 *            An array forgotten by the caller.
		 * @param c2
		 *            An array forgotten by the caller.
		 * @param c3
		 *            An array forgotten by the caller.
		 * @param c4
		 *            An array forgotten by the caller.
		 * @param c5
		 *            An array forgotten by the caller.
		 */
		@Deprecated
		public Layers(int width, int height, T[][] c1, T[][] c2, T[][] c3, T[][] c4, T[][] c5) {
			this.bgColors = c1;
			this.symColors = c2;
			this.symbols = new char[width][height];
			this.lightsUnderFow = c3;
			this.fow = c4;
			this.lights = c5;
		}

		/**
		 * An empty instance.
		 * 
		 * @param width
		 * @param height
		 */
		public Layers(ArrayBuilder<T> ab, int width, int height) {
			this.bgColors = ab.build(width, height, false);
			this.symColors = ab.build(width, height, false);
			this.symbols = new char[width][height];
			this.lightsUnderFow = ab.build(width, height, false);
			this.fow = ab.build(width, height, false);
			this.lights = ab.build(width, height, false);
		}

		/**
		 * @return The number of visible cells horizontally.
		 */
		public int getNumberOfHorizontalVisibleCells() {
			return bgColors.length;
		}

		/**
		 * @return The number of visible cells vertically.
		 */
		public int getNumberOfVerticalVisibleCells() {
			return bgColors.length == 0 ? 0 : bgColors[0].length;
		}

		@Override
		@GwtIncompatible
		public String toString() {
			final String EOL = System.getProperty("line.separator");
			final StringBuilder builder = new StringBuilder(256 * 256 * 16);
			builder.append("bgColors:" + EOL);
			builder.append(Grids.printAny(bgColors));
			builder.append(EOL + "fow:" + EOL);
			builder.append(Grids.printAny(fow));
			builder.append(EOL + "symColors:" + EOL);
			builder.append(Grids.printAny(symColors));
			builder.append(EOL + "symbolds:" + EOL);
			builder.append(Grids.printc(symbols));
			return builder.toString();
		}
	}
}
