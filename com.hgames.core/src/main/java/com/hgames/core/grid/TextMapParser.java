package com.hgames.core.grid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.ItemOnWall;
import com.hgames.core.item.Item;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.ILevelBuildingInstructions.LevelKind;
import com.hgames.core.level.Level;
import com.hgames.core.monster.MKind;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.core.pool.HPool;
import com.hgames.lib.Exceptions;
import com.hgames.lib.GwtIncompatible;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.draw.DungeonSymbolArrayDrawer;
import com.hgames.rhogue.generation.map.dungeon.DungeonAdapter;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * We shouldn't depend on {@link IGridConfiguration} here. It's the role of
 * {@link Level} to interpret the raw map we provide and build the symbols
 * according to the configuration. This is coherent with the fact that we want
 * all custom maps to have the same symbols.
 * 
 * @author smelC
 */
public class TextMapParser {

	protected final HPool pool;
	protected final /* @Nullable */ String filename;

	/** Filled by {@link #parse(String)} */
	protected final TextMapBuildingInstructions acc;

	protected final Map<Character, MKind> char2Mk;

	protected static final char UNSUPPORTED_MKINDS = '¤';

	/**
	 * The variants are obtained by adding those diacritics:
	 * 
	 * <pre>
	 * '
	 * ,
	 * .
	 * </pre>
	 */

	/**
	 * Here are the symbols corresponding to subtypes of
	 * {@link com.hgames.core.gridelement.IMapCell.Wall}, {@link ItemOnWall} being
	 * ignored for now.
	 */
	/*
	 * I avoid symbols for elements that could later be monsters (hene no 'F')
	 */
	protected static final char CHAOS_ALTAR = 'Ą';
	protected static final char WAR_ALTAR = 'À';
	protected static final char DWARVEN_FORGE = 'Ƒ';
	protected static final char ELVEN_FORGE = 'ℱ';
	protected static final char HUMAN_FORGE = 'Ḟ';
	protected static final char OPENED_CHEST = 'ć';
	protected static final char CLOSED_CHEST = 'ç';
	protected static final char STAIR_UP = '<';
	protected static final char STAIR_DOWN = '>';
	protected static final char BENCH = '=';
	protected static final char BOOKSHELF = '{';
	protected static final char TORCH = '^';
	protected static final char VANILLA_WALL = '#';

	/** Symbol for {@link com.hgames.core.gridelement.IMapCell.Chasm} */
	protected static final char CHASM = ':';

	/** Symbols for {@link com.hgames.core.gridelement.IMapCell.Floor} */
	protected static final char FLOOR1 = ' ';
	protected static final char FLOOR2 = '.';
	protected static final char SHALLOW_WATER = ',';
	protected static final char DEEP_WATER = '~';
	protected static final char GRASS = '"';
	protected static final char GRAVAS = ';';
	protected static final char HIGH_GRASS = 'ψ';

	protected static final char DYNAMITE_BARREL = 'Ú';
	protected static final char PARALYSIS_BARREL = 'Ų';
	protected static final char POISON_BARREL = 'Ü';
	protected static final char VANILLA_BARREL = 'Ū';

	/**
	 * Not encoded in {@link TextMapBuildingInstructions#cmap} as there's no
	 * {@link DungeonSymbol} for this one.
	 */
	protected static final char TOMB = '†';

	/**
	 * @param filename
	 *            The name of the file being parsed, or null if unknown.
	 */
	public TextMapParser(HPool pool, String filename) {
		if (Global.DEBUG)
			verifyMKindCorrectness();

		this.pool = pool;
		this.filename = filename;

		final MKind[] mks = MKind.values();

		this.char2Mk = new HashMap<Character, MKind>(mks.length);
		for (MKind mk : mks) {
			final char c = ofMKind(mk);
			if (c != UNSUPPORTED_MKINDS)
				char2Mk.put(Character.valueOf(c), mk);
			/* else unsupported */
		}

		this.acc = new TextMapBuildingInstructions(pool);
	}

	/**
	 * This method must be called at most once.
	 * 
	 * <p>
	 * Do not forget to call
	 * {@link TextMapBuildingInstructions#setLevelKind(LevelKind)} on the result.
	 * </p>
	 * 
	 * @throws ParsingException
	 *             If the underlying map is erroneous. The exception's message is
	 *             informative.
	 */
	public TextMapBuildingInstructions parse(String string) throws ParsingException {
		if (string == null)
			throw new ParsingException(buildErrMsg("Text map could not be loaded"));
		if (string.isEmpty())
			throw new ParsingException(buildErrMsg("Text map is empty"));
		final MutableInt current = new MutableInt();
		final String firstLine = getNextLine(current, string);
		if (firstLine == null)
			throw new ParsingException(buildErrMsg("Cannot parse first line"));
		final int height = computeMapHeight(string);
		if (height == 0)
			throw new ParsingException(buildErrMsg("Map height is 0"));
		int y = 0;
		if (!isOnlyWall(y, firstLine))
			throw new ParsingException(buildErrMsg("First line must only be walls"));
		final int width = firstLine.length();
		acc.cmap = new DungeonSymbol[width][height];
		/* The first line */
		parseLine(y, width, firstLine);
		y++;
		while (y < height - 1) {
			final String line = getNextLine(current, string);
			parseLine(y, width, line);
			y++;
			if (line == null)
				/* We're done */
				break;
		}
		assert y == height - 1;
		final String lastLine = getNextLine(current, string);
		if (!isOnlyWall(y, lastLine))
			throw new ParsingException(
					buildErrMsg("Last line (#" + internalIndexToUserIndex(y) + ") must only be walls"));
		parseLine(y, width, lastLine);

		setChasmBelowFlyingMonsters(width, height);
		setTerrainBelowBarrels(width, height);

		if (acc.stairDown == null)
			throw new ParsingException(buildErrMsg("There's no stair down (character: " + STAIR_DOWN + ")."));
		assert acc.cmap[acc.stairDown.x][acc.stairDown.y] == DungeonSymbol.STAIR_DOWN;
		if (acc.stairUp == null)
			throw new ParsingException(buildErrMsg("There's no stair up (character: " + STAIR_UP + ")."));
		assert acc.cmap[acc.stairUp.x][acc.stairUp.y] == DungeonSymbol.STAIR_UP;

		try {
			acc.computeWrapper();
		} catch (Exception e) {
			throw new ParsingException(buildErrMsg("No player-walkable path between stairs has been found"), e);
		}

		return acc;
	}

	private void parseLine(int y, int width, String line) throws ParsingException {
		final int len = line.length();
		for (int x = 0; x < len; x++) {
			final char c = line.charAt(x);
			if (width <= x) {
				Global.infoLog(Tags.CUSTOM_MAP,
						"Ignoring character beyond map width: " + c + " (line " + internalIndexToUserIndex(y) + ")");
				continue;
			}
			/* By order of likeliness */
			if (parseMapCellFloor(x, y, c, false))
				/* cmap[x][y] has been assigned */
				continue;
			else if (parseMapCellWall(x, y, c, false))
				/* cmap[x][y] has been assigned */
				continue;
			else if (parseMapCellChasm(x, y, c, false))
				/* cmap[x][y] has been assigned */
				continue;
			else if (parseMKind(x, y, c, false)) {
				/*
				 * Maybe this cell will be turned into a chasm if the monster is flying and this
				 * cell is surrounded by chasms or flying monsters.
				 */
				acc.cmap[x][y] = DungeonSymbol.FLOOR;
				continue;
			} else {
				throw new ParsingException("Unrecognized character: " + c + " at " + internalIndexToUserIndex(x) + ","
						+ internalIndexToUserIndex(y));
			}
		}
	}

	/**
	 * Turns cells below flying monsters into chasms, if the cell is surrounded by
	 * chasms or other flying monsters.
	 */
	private void setChasmBelowFlyingMonsters(int width, int height) {
		if (acc.animates == null)
			return;

		nextMonster: for (Map.Entry<Coord, MKind> entry : acc.animates.entrySet()) {
			final MKind mk = entry.getValue();
			if (mk == null)
				/* Should not happen */
				continue;
			switch (mk.moverKind) {
			case FLYER:
				final Coord c = entry.getKey();
				for (Direction dir : Direction.OUTWARDS) {
					final Coord d = c.translate(dir);
					if (d.x < 0 || width <= d.x || d.y < 0 || height <= d.y)
						continue;
					if (!isChasmOrFlyingMosnter(d.x, d.y))
						continue nextMonster;
				}
				/* Turn into chasm */
				acc.cmap[c.x][c.y] = DungeonSymbol.CHASM;
				continue;
			case WALKER:
			case WATERBORN:
				continue;
			}
			throw Exceptions.newUnmatchedISE(mk.moverKind);
		}
	}

	/**
	 * Turns cells below barrels into a terrain, if the cell is surrounded this
	 * terrain.
	 */
	private void setTerrainBelowBarrels(int width, int height) {
		if (acc.barrels == null)
			return;

		for (Coord c : acc.barrels.keySet()) {
			final DungeonSymbol rms = getSurroundingTerrainSymbolIfUniform(width, height, c, false);
			if (rms == null)
				continue;
			acc.cmap[c.x][c.y] = rms;
		}
	}

	/**
	 * A terrain symbol, for now only {@link DungeonSymbol#GRASS} or
	 * {@link DungeonSymbol#HIGH_GRASS}, or null
	 */
	private /* @Nullable */ DungeonSymbol getSurroundingTerrainSymbolIfUniform(int width, int height, Coord c,
			boolean allowWater) {
		DungeonSymbol prev = null;
		for (Direction dir : Direction.OUTWARDS) {
			final Coord d = c.translate(dir);
			if (d.x < 0 || width <= d.x || d.y < 0 || height <= d.y)
				/* Ignore */
				continue;
			final DungeonSymbol rms = acc.cmap[d.x][d.y];
			switch (rms) {
			case CHASM:
			case DOOR:
			case WALL:
			case STAIR_DOWN:
			case STAIR_UP:
				/* Ignore */
				continue;
			/* Those two can be returned */
			case GRASS:
			case HIGH_GRASS:
			case FLOOR:
				break;
			/* Those two can be returned if 'allowWater' is true */
			case SHALLOW_WATER:
			case DEEP_WATER:
				if (!allowWater)
					return null;
			}
			if (prev == null)
				prev = rms;
			else if (prev != rms)
				return null;
		}
		return prev == DungeonSymbol.FLOOR ? null : prev;
	}

	private boolean isChasmOrFlyingMosnter(int x, int y) {
		if (acc.animates != null) {
			final MKind mk = acc.animates.get(Coord.get(x, y));
			if (mk != null) {
				switch (mk.moverKind) {
				case FLYER: return true;
				case WALKER: case WATERBORN: return false;
				}
				throw Exceptions.newUnmatchedISE(mk.moverKind);
			}
		}

		return acc.cmap[x][y] == DungeonSymbol.CHASM;
	}

	private boolean isOnlyWall(int y, String line) throws ParsingException {
		final int len = line.length();
		int i = 0;
		while (i < len) {
			final char c = line.charAt(i);
			if (!parseMapCellWall(i, y, c, true))
				return false;
			i++;
		}
		return true;
	}

	/**
	 * @param c
	 * @param dry
	 *            true if state should not be mutated.
	 * @return Whether {@code c} is recognized. In that case, if {@code dry} is
	 *         false, {@link TextMapBuildingInstructions#cmap} has been assigned.
	 * @throws ParsingException
	 */
	private boolean parseMapCellWall(int x, int y, char c, boolean dry) throws ParsingException {
		boolean recognized = false;
		switch (c) {
		case BOOKSHELF:
			if (!dry)
				acc.addBookshelf(x, y);
			recognized = true;
			break;
		case TORCH:
			if (!dry)
				acc.addTorch(x, y);
			recognized = true;
			break;
		case OPENED_CHEST:
		case CLOSED_CHEST:
			if (!dry)
				acc.addChest(x, y, c == OPENED_CHEST);
			recognized = true;
			break;
		case CHAOS_ALTAR:
		case WAR_ALTAR:
			if (!dry)
				acc.addAltar(x, y, c == CHAOS_ALTAR ? AltarKind.CHAOS : AltarKind.WAR);
			recognized = true;
			break;
		case DWARVEN_FORGE:
		case ELVEN_FORGE:
		case HUMAN_FORGE:
			if (!dry)
				acc.addForge(x, y, forgeKindOf(c));
			recognized = true;
			break;
		case STAIR_DOWN:
			if (!dry)
				acc.setStairDown(x, y);
			acc.cmap[x][y] = DungeonSymbol.STAIR_DOWN;
			return true;
		case STAIR_UP:
			if (!dry)
				acc.setStairUp(x, y);
			acc.cmap[x][y] = DungeonSymbol.STAIR_UP;
			return true;
		case VANILLA_WALL:
			recognized = true;
			break;
		}
		if (recognized && !dry)
			acc.cmap[x][y] = DungeonSymbol.WALL;
		return recognized;
	}

	/**
	 * @return Whether {@code c} was recognized as a chasm. In that case, if
	 *         {@code dry} is false, {@link TextMapBuildingInstructions#cmap} has
	 *         been assigned.
	 * @throws ParsingException
	 */
	/*
	 * In addition to this method, we turn cells that contain a flying monster to a
	 * chasm.
	 */
	private boolean parseMapCellChasm(int x, int y, char c, boolean dry) throws ParsingException {
		if (c == CHASM) {
			if (!dry)
				acc.cmap[x][y] = DungeonSymbol.CHASM;
			return true;
		} else
			return false;
	}

	/**
	 * @return Whether {@code c} was recognized as a floor. In that case, if
	 *         {@code dry} is false, {@link TextMapBuildingInstructions#cmap} has
	 *         been assigned.
	 * @throws ParsingException
	 */
	private boolean parseMapCellFloor(int x, int y, char c, boolean dry) throws ParsingException {
		switch (c) {
		case DYNAMITE_BARREL:
		case PARALYSIS_BARREL:
		case POISON_BARREL:
		case VANILLA_BARREL:
			if (!dry) {
				acc.addBarrel(x, y, barrelKindOf(c));
				acc.cmap[x][y] = DungeonSymbol.FLOOR;
			}
			return true;
		case BENCH:
		case GRAVAS:
		case TOMB:
			if (!dry) {
				if (c == BENCH)
					acc.addBench(x, y);
				else if (c == GRAVAS)
					acc.addGravas(x, y);
				else if (c == TOMB)
					acc.addTomb(x, y);
				else
					assert false;
			}
			//$FALL-THROUGH$
		case FLOOR1:
		case FLOOR2:
			if (!dry)
				acc.cmap[x][y] = DungeonSymbol.FLOOR;
			return true;
		case GRASS:
			if (!dry)
				acc.cmap[x][y] = DungeonSymbol.GRASS;
			return true;
		case SHALLOW_WATER:
			if (!dry)
				acc.cmap[x][y] = DungeonSymbol.SHALLOW_WATER;
			return true;
		case DEEP_WATER:
			if (!dry)
				acc.cmap[x][y] = DungeonSymbol.DEEP_WATER;
			return true;
		default:
			return false;
		}
	}

	private boolean parseMKind(int x, int y, char c, boolean dry) throws ParsingException {
		if (c == UNSUPPORTED_MKINDS)
			return false;
		final MKind mk = char2Mk.get(Character.valueOf(c));
		if (mk == null)
			return false;
		else {
			if (!dry)
				acc.addAnimate(x, y, mk);
			return true;
		}
	}

	private String buildErrMsg(String string) {
		return filename == null ? string : (filename + ": " + string);
	}

	/**
	 * The variants are obtained by adding those diacritics:
	 * 
	 * <pre>
	 * '
	 * ,
	 * .
	 * </pre>
	 * 
	 * @return The symbol or '¤' if unsupported.
	 */
	private static char ofMKind(MKind mkind) {
		/*
		 * This switch is ordered by the returned character (all variants of a letter
		 * are consecutive)
		 */
		switch (mkind) {
		case CERBERUS:
			return 'C';
		case CHAOS_DANCER:
			return 'ḑ';
		case CHAOS_DOG:
			return 'd';
		case DRAGON_BLUE_BABY:
			return 'ḑ';
		case DRAGON_GREEN_BABY:
			return 'ḋ';
		case DRAGON_GREEN:
			return 'Ḋ';
		case DRAGON_BLUE:
			return 'Ḑ';
		case DRAGON_BLACK:
			return 'Ď';
		case DRAGON_RED:
			return 'Ḍ';
		case DRAGON_GOLD:
			return 'Đ';
		case CHAOS_DWARF_HANDGUNNER:
			return 'ẁ';
		case CHAOS_FAIRY:
			return 'f';
		case FAIRY:
			return 'ḟ';
		case GOBLIN:
			return 'g';
		case GOBLIN_MECHANIC:
			return 'ģ';
		case GOBLIN_NECROMANCER:
			return 'ġ';
		case GOBLIN_NINJA:
			return 'ǵ';
		case WHITE_GHOST:
			return 'ĝ';
		case GOBLIN_KING:
			return 'ǧ';
		case GOBLIN_QUEEN:
			return 'ğ';
		case GOBLIN_ASSASSIN:
			return 'Ģ';
		case MUD_GOLEM:
			return 'G';
		case KNIGHT:
			return MKind.KNIGHT.getSymbol(); // kappa
		case KOBOLD:
			return 'k';
		case KOBOLD_WIZARD:
			return 'ḱ';
		case OGRE:
			return 'O';
		case OGRE_ARTILLERYMAN:
			return MKind.OGRE_ARTILLERYMAN.getSymbol(); // O grave
		case OGRE_SHAMAN:
			return MKind.OGRE_SHAMAN.getSymbol(); // O tilde
		case ORC:
			return 'o';
		case ORC_CROSSBOWMAN:
			return MKind.ORC_CROSSBOWMAN.getSymbol(); // o grave
		case ORC_SHAMAN:
			return 'ó';
		case ORC_WITCH:
			return 'ȯ';
		case ORC_WARRIOR:
			return 'ö';
		case SKELETON:
			return 's';
		case SPIDER_MOTHER:
			return 'Ş';
		case SPIDER_BLACK:
			return 'ş';
		case SPIDER_EGG:
			return MKind.SPIDER_EGG.getSymbol(); // some dot
		case SPIDER_WHITE:
			return 'ṡ';
		case PLAYER:
			return Constants.AT;
		case RAT:
			return MKind.RAT.getSymbol(); // 'r'
		case TROLL:
			return 'T';
		case MOUNTAIN_TROLL:
			return 'Ţ';
		case UNICORN:
			return MKind.UNICORN.getSymbol(); // 'Ú';
		case YOUNG_VAMPIRE:
			return 'V';
		case GARGOYLE:
		case GHOUL:
		case PINK_ARCHER:
		case KOBOLD_SPEARMAN:
		case KNIGHT_BLUE:
		case DEATH_MAGE:
		case GOBLIN_ARCHER:
		case LICH:
		case MASTER_OF_RATS:
		case BOUNTY_HUNTRESS:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case POISON_WORM:
		case SPIDER_GREEN:
		case SPIDER_PINK:
			// Unsupported in text maps
			return UNSUPPORTED_MKINDS;
		}
		throw Utils.newUnmatchedISE(mkind);
	}

	private static int computeMapHeight(String string) {
		int result = 0;
		final MutableInt current = new MutableInt();
		while (0 <= current.i) {
			final String line = getNextLine(current, string);
			if (!line.isEmpty())
				result++;
		}
		return result;
	}

	private static /* @Nullable */ String getNextLine(MutableInt cur, /* @Nullable */ String string) {
		if (string == null || cur.i < 0)
			return null;
		/* This should be platform independent */
		String eol = "\n";
		int idx = string.indexOf(eol, cur.i);
		if (idx < 0) {
			/* Try the Windows one */
			eol = "\r\n";
			idx = string.indexOf(eol, cur.i);
		}
		if (idx < 0) {
			/* Last line */
			final String result = string.substring(cur.i);
			cur.i = -1;
			return result;
		} else {
			final String result = string.substring(cur.i, idx);
			cur.i = idx + eol.length();
			return result;
		}
	}

	private static /* @Nullable */ ForgeKind forgeKindOf(char c) {
		switch (c) {
		case DWARVEN_FORGE:
			return ForgeKind.DWARF_FORGE;
		case ELVEN_FORGE:
			return ForgeKind.ELF_FORGE;
		case HUMAN_FORGE:
			return ForgeKind.HUMAN_FORGE;
		default:
			return null;
		}
	}

	private static BarrelKind barrelKindOf(char c) {
		switch (c) {
		case DYNAMITE_BARREL:
			return BarrelKind.DYNAMITE;
		case PARALYSIS_BARREL:
			return BarrelKind.PARALYSIS;
		case POISON_BARREL:
			return BarrelKind.POISON;
		case VANILLA_BARREL:
			return BarrelKind.VANILLA;
		default:
			return null;
		}
	}

	private static int internalIndexToUserIndex(int y) {
		return y + 1;
	}

	private static void verifyMKindCorrectness() {
		final Map<Character, MKind> char2Mk = new HashMap<Character, MKind>();
		for (MKind mk : MKind.values()) {
			final char c = ofMKind(mk);
			if (c != UNSUPPORTED_MKINDS && char2Mk.containsKey(Character.valueOf(c))) {
				throw new IllegalStateException("There's a bug in " + TextMapParser.class.getSimpleName()
						+ ": character " + c + " serves both for " + char2Mk.get(Character.valueOf(c)) + " and " + mk);
			}
		}

	}

	public static void main(String[] args) {
		TextMapParser.verifyMKindCorrectness();
		System.out.println("MKind mapping is correct");
	}

	/**
	 * @author smelC
	 */
	public final class TextMapBuildingInstructions extends ILevelBuildingInstructions.Skeleton {

		// FIXME CH Rename me
		protected DungeonSymbol[][] cmap;

		protected DungeonPrepper wrapper;

		/*
		 * If you add a field initialized by querying the pool, don't forget to update
		 * dispose()
		 */

		protected ArrayList<Coord> gravas = null;
		/*
		 * Next ones aren't lazily allocated, as null encodes "should be autogenerated"
		 */
		protected final ArrayList<Coord> benchs;
		protected final ArrayList<Coord> bookshelfs;
		protected final ArrayList<Coord> torches;
		protected final ArrayList<Coord> openedChests;
		protected final ArrayList<Coord> closedChests;
		protected final ArrayList<Coord> tombs;

		/* Not final for GC */
		protected Map<Coord, AltarKind> altars;
		protected Map<Coord, MKind> animates;
		protected Map<Coord, BarrelKind> barrels;
		protected Map<Coord, ForgeKind> forges;

		protected Coord stairUp;
		protected Coord stairDown;

		/** A {@link LevelKind} (different from {@link LevelKind#GENERATED}). */
		private LevelKind levelKind;

		private boolean disposed = false;

		protected TextMapBuildingInstructions(HPool pool) {
			this.benchs = pool.obtainALC();
			this.bookshelfs = pool.obtainALC();
			this.torches = pool.obtainALC();
			this.openedChests = pool.obtainALC();
			this.closedChests = pool.obtainALC();
			this.tombs = pool.obtainALC();
			this.animates = new HashMap<Coord, MKind>();
			this.altars = new HashMap<Coord, AltarKind>();
			this.barrels = new HashMap<Coord, BarrelKind>();
			this.forges = new HashMap<Coord, ForgeKind>();
		}

		@Override
		public /* @Nullable */ List<IAnimate> getMonsters() {
			/* getAnimates() is used instead */
			return null;
		}

		@Override
		public DungeonPrepper getDungeonPrepper() {
			return wrapper;
		}

		@Override
		public Map<Coord, MKind> getAnimates() {
			return animates;
		}

		@Override
		public Map<Coord, AltarKind> getAltars() {
			return altars;
		}

		@Override
		public Map<Coord, BarrelKind> getBarrels() {
			return barrels;
		}

		@Override
		public List<Coord> getBenchs() {
			return benchs;
		}

		@Override
		public Map<Coord, ForgeKind> getForges() {
			return forges;
		}

		@Override
		public List<Coord> getBookshelfs() {
			return bookshelfs;
		}

		@Override
		public List<Coord> getChests(boolean openedOrClosed) {
			return openedOrClosed ? openedChests : closedChests;
		}

		@Override
		public /* @Nullable */ List<Coord> getGravas() {
			return gravas;
		}

		@Override public List<Item> getItems() { return null; }

		@Override
		public List<Coord> getTombs() {
			return tombs;
		}

		@Override
		public List<Coord> getTorches() {
			return torches;
		}

		@Override
		public LevelKind getLevelKind() {
			return levelKind;
		}

		public void setLevelKind(LevelKind lk) {
			levelKind = lk;
		}

		@Override
		public void dispose() {
			if (gravas != null)
				pool.freeALC(gravas);
			pool.freeALC(benchs);
			pool.freeALC(bookshelfs);
			pool.freeALC(bookshelfs);
			pool.freeALC(torches);
			pool.freeALC(openedChests);
			pool.freeALC(closedChests);
			pool.freeALC(tombs);

			animates = null;
			altars = null;
			barrels = null;
			forges = null;

			/* No DungeonGenerator to dispose, since computeWrapper doesn't give one */

			disposed = true;
		}

		@Override
		public boolean isDisposed() {
			return disposed;
		}

		protected void addAltar(int x, int y, AltarKind ak) {
			if (ak == null) {
				Global.errLog(Tags.CUSTOM_MAP, "Unexpected state: seeing a null " + AltarKind.class.getSimpleName());
				return;
			}

			altars.put(Coord.get(x, y), ak);
		}

		protected void addBarrel(int x, int y, BarrelKind bk) {
			if (bk == null) {
				Global.errLog(Tags.CUSTOM_MAP, "Unexpected state: seeing a null " + BarrelKind.class.getSimpleName());
				return;
			}

			barrels.put(Coord.get(x, y), bk);
		}

		protected void addBench(int x, int y) {
			benchs.add(Coord.get(x, y));
		}

		protected void addBookshelf(int x, int y) {
			bookshelfs.add(Coord.get(x, y));
		}

		protected void addChest(int x, int y, boolean openedOrClosed) {
			final ArrayList<Coord> target = openedOrClosed ? openedChests : closedChests;
			target.add(Coord.get(x, y));
		}

		protected void addForge(int x, int y, ForgeKind fk) {
			if (fk == null) {
				Global.errLog(Tags.CUSTOM_MAP, "Unexpected state: seeing a null " + ForgeKind.class.getSimpleName());
				return;
			}

			forges.put(Coord.get(x, y), fk);
		}

		protected void addTorch(int x, int y) {
			torches.add(Coord.get(x, y));
		}

		protected void setStairDown(int x, int y) throws ParsingException {
			if (stairDown != null)
				throw new ParsingException(
						"Stair down set twice: once at " + present(stairDown) + " and once at " + x + "," + y);
			stairDown = Coord.get(x, y);
		}

		protected void setStairUp(int x, int y) throws ParsingException {
			if (stairUp != null)
				throw new ParsingException(
						"Stair up set twice: once at " + present(stairUp) + " and once at " + x + "," + y);
			stairUp = Coord.get(x, y);
		}

		protected void addAnimate(int x, int y, MKind mkind) throws ParsingException {
			final Coord c = Coord.get(x, y);
			final MKind prev = animates.put(c, mkind);
			if (prev != null)
				throw new ParsingException("Setting a monster at " + present(c) + " twice (" + prev + " and " + mkind);
		}

		protected void addGravas(int x, int y) {
			if (gravas == null)
				gravas = pool.obtainALC();
			gravas.add(Coord.get(x, y));
		}

		protected void addTomb(int x, int y) {
			tombs.add(Coord.get(x, y));
		}

		protected void computeWrapper() throws Exception {
			if (this.wrapper != null) {
				Global.errLog(Tags.CUSTOM_MAP, "Unexpected state");
				return;
			}
			final DungeonAdapter adapter = new DungeonAdapter(cmap);
			this.wrapper = new DungeonPrepper(adapter.build(), new AvailableZones());
		}

		private String present(Coord c) {
			return c.x + "," + c.y;
		}

		@Override
		@GwtIncompatible // System.getProperty
		public String toString() {
			return new DungeonSymbolArrayDrawer(System.getProperty("line.separator")).draw(cmap);
		}
	}

	/**
	 * @author smelC
	 */
	public class ParsingException extends Exception {

		private static final long serialVersionUID = -1977307710184806976L;

		public ParsingException(String message) {
			super(message);
		}

		public ParsingException(String s, Exception e) {
			super(s, e);
		}

	}

}
