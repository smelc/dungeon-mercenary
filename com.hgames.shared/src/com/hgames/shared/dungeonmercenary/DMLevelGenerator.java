package com.hgames.shared.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;

import com.hgames.shared.Game.UnbuildableLevel;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.DarkEternalNightColors;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.color.MudColors;
import com.hgames.shared.color.UndeadDesolationGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.grid.TextMapParser;
import com.hgames.shared.grid.TextMapParser.TextMapBuildingInstructions;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.wall.Altar;
import com.hgames.shared.gridelement.wall.Altar.AltarKind;
import com.hgames.shared.gridelement.wall.ForgeKind;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.level.ILevelBuildingInstructions;
import com.hgames.shared.level.ILevelBuildingInstructions.LevelKind;
import com.hgames.shared.level.IQuest.QuestKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.level.MapGenerator.RawMap;
import com.hgames.shared.level.MapOnlyLevelBuildingInstructions;
import com.hgames.shared.monster.DragonColor;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.persistent.ITextMapInAssetsLoader;
import com.hgames.shared.pool.HPool;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * The level generator for {@code Dungeon Mercenary!}.
 * 
 * @author smelC
 */
public class DMLevelGenerator implements LevelGenerator {

	protected transient ITextMapInAssetsLoader assetLoader;
	protected transient RNG stable;
	protected transient MonstersFactory mf;

	protected boolean mastersOfficeAtDepth3;
	protected boolean goblinBridgeAtDepth5;

	protected transient ILevelBuildingInstructions masterOfficeMap;
	protected transient ILevelBuildingInstructions solidBridgeMap;

	protected /* @Nullable */ EnumMap<QuestKind, Integer> numberDoneAlready;

	private static final long serialVersionUID = -4368549907880766437L;

	public DMLevelGenerator(ITextMapInAssetsLoader assetLoader, RNG stable, Global g) {
		reinit(assetLoader, stable, g);
		// FIXME CH Change me
		this.mastersOfficeAtDepth3 = true; // stable.nextInt(7) == 0;
		this.goblinBridgeAtDepth5 = true; // stable.nextInt(3) == 0;
	}

	/**
	 * To call after deserialization
	 * 
	 * @param assetLoader
	 */
	@Override
	public void reinit(ITextMapInAssetsLoader assetLoader, RNG stable, Global g) {
		this.assetLoader = assetLoader;
		this.stable = stable;
		this.mf = new MonstersFactory(g);
	}

	@Override
	public boolean isInitialized() {
		return assetLoader != null && stable != null && mf != null;
	}

	@Override
	public int getMapSize(HPool pool, int depth, boolean widthOrHeight) {
		try {
			final ILevelBuildingInstructions instructions = getRawMap(pool, stable, depth);
			return widthOrHeight ? instructions.getWidth() : instructions.getHeight();
		} catch (UnbuildableLevel e) {
			return widthOrHeight ? DMMapGenerator.DEFAULT_MAP_WIDTH : DMMapGenerator.DEFAULT_MAP_HEIGHT;
		}
	}

	@Override
	public ILevelBuildingInstructions getRawMap(HPool pool, RNG stable, int depth) throws UnbuildableLevel {
		if (shouldLoadMastersOffice(depth)) {
			/* Load */
			loadMasterOfficeMap(pool);
			if (masterOfficeMap == null || masterOfficeMap.isDisposed()) {
				/* Fallback, coz loading failed */
				assert !mastersOfficeAtDepth3;
				return getRawMap(pool, stable, depth);
			} else
				return masterOfficeMap;
		} else if (shouldLoadSolidbridge(depth)) {
			/* Load */
			loadSolidBridgeMap(pool);
			if (solidBridgeMap == null || solidBridgeMap.isDisposed()) {
				/* Fallback, coz loading failed */
				assert !goblinBridgeAtDepth5;
				return getRawMap(pool, stable, depth);
			} else
				return solidBridgeMap;
		} else {
			final RawMap rawMap = new DMMapGenerator(stable).getRawMap(depth);
			return new MapOnlyLevelBuildingInstructions(rawMap);
		}
	}

	private boolean shouldLoadMastersOffice(int depth) {
		return depth == 3 && mastersOfficeAtDepth3;
	}

	private boolean shouldLoadSolidbridge(int depth) {
		return depth == 5 && goblinBridgeAtDepth5;
	}

	@Override
	public IGridConfiguration getGridConfig(int depth) {
		return IGridConfiguration.DEFAULT_CONFIG;
	}

	@Override
	public ILevelColors.Builder getGridColors(int depth) {
		/*
		 * If this is changed, do not forget to change
		 * GreyCastleGridColors.{START,END}_DEPTH
		 */
		if (depth <= 4)
			return new GreyCastleGridColors();
		/*
		 * If this is changed, do not forget to change
		 * UndeadDesolationGridColors.{START,END}_DEPTH
		 */
		else if (depth == 5)
			return ILevelColors.Builder.mean(new UndeadDesolationGridColors(), 1, new GreyCastleGridColors(),
					1);
		else if (depth == 6)
			return ILevelColors.Builder.mean(new UndeadDesolationGridColors(), 3, new GreyCastleGridColors(),
					1);
		else if (depth == 7)
			return new UndeadDesolationGridColors();
		else if (MudColors.START_DEPTH <= depth && depth <= MudColors.END_DEPTH)
			return new MudColors();
		else if (Level.MAX_DEPTH == depth)
			return new DarkEternalNightColors();
		else {
			Global.errLog(SquidTags.GENERATION, "Unexpected state in " + getClass().getSimpleName()
					+ "::getGridColors(depth=" + depth + "). Defaulting to start theme (depth 1).");
			return getGridColors(1);
		}
	}

	@Override
	public double getTorchDistribution(int depth) {
		/* No torches in the last level */
		return depth == Level.MAX_DEPTH ? 0 : 0.025;
	}

	@Override
	public double getTorchesRadius() {
		return 3;
	}

	@Override
	public IMonsterGenerator getMonsterGenerator(int depth) {
		if (Level.STARTING_DEPTH == depth)
			return new IMonsterGenerator.Skeleton(mf) {
				@Override
				public Collection<IAnimate> getMonsters(RNG stable, int nb) {
					/* We don't want any surprise for the first level */
					final List<IAnimate> result = new ArrayList<IAnimate>(8);

					/* Three non sleeping rats and a sleeping rat */
					for (int i = 0; i < 4; i++) {
						result.add(mf.createMonster(MKind.RAT, createMAS(i == 3)));
					}

					/* A non-sleeping leader */
					result.add(mf.createMonster(MKind.RAT_LEADER, createMAS(false)));

					/* Two kobolds */
					result.add(mf.createMonster(MKind.KOBOLD));
					result.add(mf.createMonster(MKind.KOBOLD));

					/* A non-leader sleeping goblin */
					result.add(mf.createMonster(MKind.GOBLIN, true));

					/* A ghost */
					result.add(mf.createMonster(MKind.WHITE_GHOST));

					return result;
				}
			};
		else if (depth <= Level.STARTING_DEPTH + 1 || depth <= Level.STARTING_DEPTH + 2) {
			/* Depth 2 or 3 */
			final IMonsterGenerator base = new DMMonsterGenerator(mf, depth);
			if (depth == Level.STARTING_DEPTH + 2) {
				/* Depth 3 */
				final IMonsterGenerator snd = new IMonsterGenerator.SingleMonsterGenerator() {
					@Override
					protected IAnimate getMonster(RNG stable) {
						final DragonColor dc = stable.getRandomElement(DragonColor.values());
						/*
						 * This baby dragon is always sleeping, because it is a
						 * difficult monster at this level. In addition, Level
						 * takes care of placing dragons on optional paths (i.e.
						 * not on the path between the stairs).
						 */
						return mf.createMonster(dc.toMKind(), true);
					}
				};
				return new IMonsterGenerator.Union(base, snd);
			} else
				return base;
		} else
			return new DMMonsterGenerator(mf, depth);
	}

	@Override
	public IItemGenerator getItemGenerator(int depth) {
		return new DMItemGenerator(depth);
	}

	@Override
	public int getNumberOfMonsters(int depth) {
		if (depth == Level.STARTING_DEPTH)
			return 8;
		else if (depth == Level.STARTING_DEPTH + 1)
			return 10;
		else if (depth == Level.STARTING_DEPTH + 2)
			return 12;
		else
			return 16;
	}

	@Override
	public int getNumberOfCorpses(int depth) {
		return Math.min(32, depth * 3);
	}

	@Override
	public int getNumberOfChests(int depth) {
		return stable.between(1, 4);
	}

	@Override
	public int getNumberOfClosedDoors(int depth) {
		return depth == Level.STARTING_DEPTH ? 1
				: (stable.nextBoolean() ? (stable.nextBoolean() ? 2 : 1) : 0);
	}

	@Override
	public int getNumberOfBarrelsSpots(int depth) {
		if (depth == Level.STARTING_DEPTH)
			/* There are always barrels at depth 1 */
			return 2;
		else
			return stable.nextBoolean() ? (stable.nextInt(3) + 1) : 0;
	}

	@Override
	public BarrelKind getBarrelKind() {
		if (stable.nextBoolean())
			return BarrelKind.VANILLA;
		else
			return stable.getRandomElement(BarrelKind.values());
	}

	@Override
	public EnumMap<Altar.AltarKind, Integer> getAltars() {
		final EnumMap<Altar.AltarKind, Integer> result = new EnumMap<>(Altar.AltarKind.class);
		int nb = 0;
		/* 1/8 chance to have 1 altar */
		if (stable.nextInt(8) == 0) {
			nb++;
			/* Then 1/10 change to have two */
			if (0 == stable.nextInt(10)) {
				nb++;
				/* Then 1/10 change to have three */
				if (0 == stable.nextInt(10))
					nb++;
			}
		}
		final AltarKind[] aks = AltarKind.values();
		while (0 < nb) {
			nb--;
			final AltarKind ak = stable.getRandomElement(aks);
			Integer i = result.get(ak);
			if (i == null)
				i = 0;
			i++;
			result.put(ak, i);
		}
		return result;
	}

	@Override
	public EnumMap<ForgeKind, Integer> getForges(int depth) {
		final EnumMap<ForgeKind, Integer> result = new EnumMap<ForgeKind, Integer>(ForgeKind.class);
		if (depth == Level.STARTING_DEPTH) {
			result.put(ForgeKind.HUMAN_FORGE, 1);
		} else {
			if (stable.nextBoolean()) {
				/* 1/2 chance to have a forge */
				result.put(stable.getRandomElement(ForgeKind.values()), 1);
			}
		}
		return result;
	}

	@Override
	public boolean placeStartingRack(int depth) {
		return depth == Level.STARTING_DEPTH;
	}

	@Override
	public boolean isDangerous(int depth, MKind mk) {
		switch (mk) {
		case BLUE_BABY_DRAGON:
		case GREEN_BABY_DRAGON:
			return depth < 6;
		case WHITE_GHOST:
		case BLACK_SPIDER:
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_KING:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MUD_GOLEM:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case URUK_HAI:
		case WHITE_SPIDER:
			return false;
		}
		throw Utils.newUnmatchedISE(mk);
	}

	@Override
	public boolean forceOneQuest(int depth, QuestKind qk) {
		switch (qk) {
		case FIRECAMP:
			return depth == 3;
		case CEMETERY:
			return depth == UndeadDesolationGridColors.START_DEPTH - 1;
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
			return depth == 1;
		case ABANDONED_THRONE_ROOM:
			return false;
		}
		throw Utils.newUnmatchedISE(qk);
	}

	@Override
	public int questProbability(int depth, QuestKind qk) {
		switch (qk) {
		case FIRECAMP:
			/*
			 * Recall that this probability is already conditioned by the
			 * probability of groups.
			 */
			switch (ColorThemeKind.of(depth)) {
			case GREY_CASTLE:
			case MUD:
				/* 1/2 */
				return 2;
			case UNDEAD_DESOLATION:
			case LAST_LEVEL:
				/* None */
				return -1;
			}
			throw Utils.newUnmatchedISE(ColorThemeKind.of(depth));
		case CEMETERY:
			if (depth == 1)
				/* 100%, but there'll be no monsters */
				return 1;
			else if (depth == UndeadDesolationGridColors.START_DEPTH - 1)
				/* 100% */
				return 1;
			else if (depth <= UndeadDesolationGridColors.END_DEPTH) {
				/* 25% */
				return 4;
			} else
				return -1;
		case GOBLIN_KING:
			if (0 < numberDoneAlready(QuestKind.GOBLIN_KING))
				/* No more */
				return -1;
			else {
				if (depth == UndeadDesolationGridColors.START_DEPTH - 1)
					/* 25% */
					return 4;
				else if (depth == UndeadDesolationGridColors.START_DEPTH)
					/* 33% */
					return 3;
				else if (depth == UndeadDesolationGridColors.START_DEPTH + 1)
					/* 50% */
					return 2;
				else
					return -1;
			}
		case GOBLIN_QUEEN:
			if (0 < numberDoneAlready(QuestKind.GOBLIN_QUEEN))
				/* No more */
				return -1;
			else {
				if (depth == UndeadDesolationGridColors.START_DEPTH - 2)
					/* 25% */
					return 4;
				else if (depth == UndeadDesolationGridColors.START_DEPTH - 1)
					/* 33% */
					return 3;
				else if (depth == UndeadDesolationGridColors.START_DEPTH)
					/* 50% */
					return 2;
				else
					return -1;
			}
		case ABANDONED_THRONE_ROOM:
			Global.errLog(SquidTags.GENERATION, "Probability of " + qk + " quest should not be requested");
			return -1;
		}
		throw Utils.newUnmatchedISE(qk);
	}

	@Override
	public void generatedQuestCallback(QuestKind qk) {
		if (numberDoneAlready == null)
			numberDoneAlready = new EnumMap<QuestKind, Integer>(QuestKind.class);
		final Integer i = numberDoneAlready.get(qk);
		numberDoneAlready.put(qk, i == null ? 1 : (i + 1));
	}

	@Override
	public int numberDoneAlready(QuestKind qk) {
		final Integer i = numberDoneAlready == null ? null : numberDoneAlready.get(qk);
		return i == null ? 0 : i;
	}

	private void loadMasterOfficeMap(HPool pool) {
		if (masterOfficeMap != null) {
			if (masterOfficeMap.isDisposed()) {
				logWitnessingDisposedCustomMap();
				masterOfficeMap = null;
			} else
				/* Reuse #masterOfficeMap */
				return;
		}

		masterOfficeMap = loadCustomMap(assetLoader, pool, LevelKind.MASTER_OFFICE);
		if (masterOfficeMap == null)
			/* Could not load */
			mastersOfficeAtDepth3 = false;
	}

	private void loadSolidBridgeMap(HPool pool) {
		if (solidBridgeMap != null) {
			if (solidBridgeMap.isDisposed()) {
				logWitnessingDisposedCustomMap();
				solidBridgeMap = null;
			} else
				/* Reuse #solidBridgeMap */
				return;
		}

		solidBridgeMap = loadCustomMap(assetLoader, pool, LevelKind.GOBLIN_BRIDGE);
		if (solidBridgeMap == null)
			/* Could not load */
			goblinBridgeAtDepth5 = false;
	}

	private static void logWitnessingDisposedCustomMap() {
		Global.infoLog(Tags.CUSTOM_MAP,
				"Requesting the same custom map twice. This should work, but is unexpected.");
	}

	private static ILevelBuildingInstructions loadCustomMap(ITextMapInAssetsLoader assetLoader, HPool pool,
			LevelKind lkind) {
		final String filename = toFilename(lkind);
		if (filename == null) {
			Global.infoLog(SquidTags.GENERATION, "Defaulting to a generated map.");
			return null;
		}

		final String content = assetLoader.getTextMapFromAssets(filename);
		final TextMapParser parser = new TextMapParser(pool, filename);
		try {
			final TextMapBuildingInstructions result = parser.parse(content);
			result.setLevelKind(lkind);
			return result;
		} catch (Throwable e) {
			Global.log(Tags.CUSTOM_MAP, "Could not load custom map: " + filename + ".", e);
			Global.infoLog(SquidTags.GENERATION, "Defaulting to a generated map.");
			return null;
		}
	}

	private static String toFilename(LevelKind lkind) {
		switch (lkind) {
		case GOBLIN_BRIDGE:
			return "solidbridge.hmap";
		case MASTER_OFFICE:
			return "masteroffice.hmap";
		case GENERATED:
		case UNKNOWN_HANDWRITTEN:
			Global.errLog(Tags.CUSTOM_MAP, "Filename of a " + lkind + " map should not be requested.");
			return null;
		}
		throw Utils.newUnmatchedISE(lkind);
	}

	private static enum ColorThemeKind {
		GREY_CASTLE, UNDEAD_DESOLATION, MUD, LAST_LEVEL;

		static ColorThemeKind of(int depth) {
			if (depth <= GreyCastleGridColors.END_DEPTH)
				return GREY_CASTLE;
			else if (depth <= UndeadDesolationGridColors.END_DEPTH)
				return UNDEAD_DESOLATION;
			else if (depth <= MudColors.END_DEPTH)
				return MUD;
			else
				return LAST_LEVEL;
		}

	}
}
