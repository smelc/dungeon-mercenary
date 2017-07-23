package com.hgames.core.dm.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.DarkEternalNightColors;
import com.hgames.core.dm.color.ForestColors;
import com.hgames.core.dm.color.GreyCastleGridColors;
import com.hgames.core.dm.color.MudColors;
import com.hgames.core.dm.color.UndeadDesolationGridColors;
import com.hgames.core.dm.game.Game.UnbuildableLevel;
import com.hgames.core.dm.grid.IGridConfiguration;
import com.hgames.core.dm.grid.ILevelColors;
import com.hgames.core.dm.grid.TextMapParser;
import com.hgames.core.dm.grid.TextMapParser.TextMapBuildingInstructions;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.wall.Altar;
import com.hgames.core.dm.gridelement.wall.Altar.AltarKind;
import com.hgames.core.dm.gridelement.wall.ForgeKind;
import com.hgames.core.dm.item.IItemGenerator;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.ILevelBuildingInstructions;
import com.hgames.core.dm.level.ILevelBuildingInstructions.LevelKind;
import com.hgames.core.dm.level.IQuest.QuestKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LevelGenerator;
import com.hgames.core.dm.level.MapGenerator.RawMap;
import com.hgames.core.dm.level.MapOnlyLevelBuildingInstructions;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.core.dm.level.specialroom.assassincorridor.AssassinCorridorCreator;
import com.hgames.core.dm.level.specialroom.closingroomtrap.ClosingRoomTrapCreator;
import com.hgames.core.dm.level.specialroom.treasurechoiceroom.TreasureChoiceRoomCreator;
import com.hgames.core.dm.level.specialroom.vampirecross.VampireCrossRoomCreator;
import com.hgames.core.dm.monster.IMonsterGenerator;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.monster.Monsters.MonstersFactory;
import com.hgames.core.dm.persistent.ITextMapInAssetsLoader;
import com.hgames.core.dm.pool.HPool;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * The level generator for {@code Dungeon Mercenary!}.
 * 
 * @author smelC
 * 
 * @see DMMapGenerator
 */
public class DMLevelGenerator implements LevelGenerator {

	protected transient ITextMapInAssetsLoader assetLoader;
	protected transient RNG stable;
	protected transient MonstersFactory mf;

	protected boolean mastersOfficeAtDepth3;
	protected boolean goblinBridgeAtDepth5;
	protected boolean dragonsDenAtPenUltimateDepth = true;

	protected final EnumMultiset<SpecialRoomKind> specialRoomHistory = EnumMultiset
			.noneOf(SpecialRoomKind.class);

	protected transient ILevelBuildingInstructions masterOfficeMap;
	protected transient ILevelBuildingInstructions solidBridgeMap;
	protected transient ILevelBuildingInstructions dragonsDenMap;

	protected /* @Nullable */ EnumMap<QuestKind, Integer> numberDoneAlready;

	private static final long serialVersionUID = -4368549907880766437L;

	public DMLevelGenerator(ITextMapInAssetsLoader assetLoader, RNG stable) {
		reinit(assetLoader, stable);
		/* 1/8 chance */
		this.mastersOfficeAtDepth3 = stable.nextInt(8) == 0;
		/* 1/8 chance */
		this.goblinBridgeAtDepth5 = stable.nextInt(8) == 0;
	}

	/**
	 * To call after deserialization
	 * 
	 * @param assetLoaderToUse
	 */
	@Override
	public void reinit(ITextMapInAssetsLoader assetLoaderToUse, RNG stableToUse) {
		this.assetLoader = assetLoaderToUse;
		this.stable = stableToUse;
		this.mf = new MonstersFactory(stableToUse);
	}

	@Override
	public boolean isInitialized() {
		return assetLoader != null && stable != null && mf != null;
	}

	@Override
	public ILevelBuildingInstructions getRawMap(HPool pool, int depth) throws UnbuildableLevel {
		if (shouldLoadMastersOffice(depth)) {
			/* Load */
			loadMasterOfficeMap(pool);
			if (masterOfficeMap == null || masterOfficeMap.isDisposed()) {
				/* Fallback, coz loading failed */
				assert !mastersOfficeAtDepth3;
				return getRawMap(pool, depth);
			} else
				return masterOfficeMap;
		} else if (shouldLoadSolidbridge(depth)) {
			/* Load */
			loadSolidBridgeMap(pool);
			if (solidBridgeMap == null || solidBridgeMap.isDisposed()) {
				/* Fallback, coz loading failed */
				assert !goblinBridgeAtDepth5;
				return getRawMap(pool, depth);
			} else
				return solidBridgeMap;
		} else if (depth == Level.MAX_DEPTH - 1 && dragonsDenAtPenUltimateDepth) {
			/* Load */
			loadDragonsDenMap(pool);
			if (dragonsDenMap == null || dragonsDenMap.isDisposed()) {
				/* Fallback, coz loading failed */
				dragonsDenAtPenUltimateDepth = false;
				return getRawMap(pool, depth);
			} else
				return dragonsDenMap;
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
		if (depth <= 4)
			return new GreyCastleGridColors();
		/*
		 * If you change below, change constants in UndeadDesolationGridColors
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
		else if (depth == MudColors.END_DEPTH + 1) {
			assert depth == ForestColors.STARTING_DEPTH;
			return ILevelColors.Builder.mean(new MudColors(), 1, new ForestColors(), 1);
		} else if (depth <= ForestColors.END_DEPTH)
			return new ForestColors();
		else if (depth == Level.MAX_DEPTH - 1)
			return new GreyCastleGridColors();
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
	// Do not use Level.STARTING_DEPTH: handier when changing it for testing
	public IMonsterGenerator getMonsterGenerator(int depth) {
		if (1 == depth)
			return new IMonsterGenerator.Skeleton(mf) {
				@Override
				public Collection<IAnimate> getMonsters(RNG __, int nb) {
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

		final IMonsterGenerator base = new DMMonsterGenerator(mf, depth);
		if (depth == 3) {
			final IMonsterGenerator snd = new IMonsterGenerator.SingleMonsterGenerator() {
				@Override
				protected IAnimate getMonster(RNG stableRNG) {
					final MKind mkind = stableRNG.getRandomElement(MKind.BABY_DRAGON_KINDS);
					/*
					 * This baby dragon is always sleeping, because it is a
					 * difficult monster at this level. In addition, Level takes
					 * care of placing dragons on optional paths (i.e. not on
					 * the path between the stairs).
					 */
					return mf.createMonster(mkind, true);
				}
			};
			return new IMonsterGenerator.Union(base, snd);
		}

		return base;
	}

	private IItemGenerator iig;

	@Override
	public IItemGenerator getItemGenerator(int depth) {
		if (iig == null)
			iig = new DMItemGenerator();
		return iig;
	}

	@Override
	public int getNumberOfMonsters(int depth) {
		if (depth == 1)
			return 8;
		else if (depth == 2)
			return 10;
		else if (depth == 3)
			return 12;
		else if (depth < UndeadDesolationGridColors.STARTING_DEPTH)
			/* < 5 */
			return 16;
		else if (Ints.inInterval(UndeadDesolationGridColors.STARTING_DEPTH, depth, MudColors.END_DEPTH))
			/* 5 -> 9 */
			return 20;
		else if (Ints.inInterval(ForestColors.STARTING_DEPTH, depth, ForestColors.END_DEPTH))
			/* 10 -> 12 */
			/* Because these levels are a bit smaller */
			return 16;
		else
			return 20;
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
			if (0 == stable.nextInt(8)) {
				/* 1/8 chance to have a forge */
				result.put(stable.getRandomElement(ForgeKind.values()), 1);
			}
		}
		return result;
	}

	@Override
	public boolean placeStartingRack(int depth) {
		return false;
	}

	@Override
	public boolean isDangerous(int depth, MKind mk) {
		switch (mk) {
		case BLUE_BABY_DRAGON:
		case GREEN_BABY_DRAGON:
			return depth < 6;
		case GREEN_DRAGON:
		case BLUE_DRAGON:
		case BLACK_DRAGON:
		case RED_DRAGON:
		case GOLD_DRAGON:
			return depth < 18;
		case WHITE_GHOST:
		case BLACK_SPIDER:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_FAIRY:
		case GOBLIN:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case TROLL:
		case MOUNTAIN_TROLL:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case SKELETON:
		case URUK_HAI:
		case YOUNG_VAMPIRE:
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
			return depth == 4;
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
			return false;
		case ABANDONED_THRONE_ROOM:
			return depth == 1;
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
			return 0;
		case CEMETERY:
			if (depth == 1)
				/* 100%, but there'll be no monsters */
				return 1;
			else if (depth == 4)
				/* 50% */
				return 2;
			else if (depth <= UndeadDesolationGridColors.END_DEPTH)
				/* 12% */
				return 8;
			else
				return 0;
		case GOBLIN_KING:
			if (0 < numberDoneAlready(QuestKind.GOBLIN_KING))
				/* No more */
				return 0;
			else {
				if (depth == 4)
					/* 25% */
					return 4;
				else if (depth == 5)
					/* 33% */
					return 3;
				else if (depth == 6)
					/* 50% */
					return 2;
				else
					return 0;
			}
		case GOBLIN_QUEEN:
			if (0 < numberDoneAlready(QuestKind.GOBLIN_QUEEN))
				/* No more */
				return 0;
			else {
				if (depth == 3)
					/* 25% */
					return 4;
				else if (depth == 4)
					/* 33% */
					return 3;
				else if (depth == 5)
					/* 50% */
					return 2;
				else
					return 0;
			}
		case ABANDONED_THRONE_ROOM:
			Global.errLog(SquidTags.GENERATION, "Probability of " + qk + " quest should not be requested");
			return 0;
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

	@Override
	public EnumMultiset<SpecialRoomKind> getSpecialRoomHistory() {
		return specialRoomHistory;
	}

	@Override
	public List<SpecialRoomCreator> getSpecialRoomCreators(int depth) {
		final List<SpecialRoomCreator> result = new ArrayList<SpecialRoomCreator>();
		for (SpecialRoomKind kind : SpecialRoomKind.values()) {
			if (!shouldCreateSpecialRoom(kind, depth))
				continue;
			switch (kind) {
			case ASSASSIN_CORRIDOR:
				result.add(new AssassinCorridorCreator());
				continue;
			case CLOSING_ROOM_TRAP:
				result.add(new ClosingRoomTrapCreator());
				continue;
			case PRISONER_ROOM:
				continue;
			case TREASURE_CHOICE_ROOM:
				result.add(new TreasureChoiceRoomCreator());
				continue;
			case VAMPIRE_CROSS:
				result.add(new VampireCrossRoomCreator());
				continue;
			}
		}
		return result;
	}

	private boolean shouldCreateSpecialRoom(SpecialRoomKind kind, int depth) {
		switch (kind) {
		case ASSASSIN_CORRIDOR:
			if (specialRoomHistory.contains(SpecialRoomKind.ASSASSIN_CORRIDOR))
				return false;
			if (depth < UndeadDesolationGridColors.STARTING_DEPTH - 2)
				return false;
			if (UndeadDesolationGridColors.STARTING_DEPTH <= depth)
				return false;
			return stable.nextInt(8) == 0;
		case CLOSING_ROOM_TRAP:
			if (specialRoomHistory.contains(SpecialRoomKind.CLOSING_ROOM_TRAP))
				return false;
			return stable.nextInt(8) == 0;
		case PRISONER_ROOM:
			return false;
		case TREASURE_CHOICE_ROOM:
			return depth == Level.STARTING_DEPTH || stable.nextBoolean();
		case VAMPIRE_CROSS:
			if (specialRoomHistory.contains(SpecialRoomKind.VAMPIRE_CROSS))
				return false;
			if (depth < UndeadDesolationGridColors.STARTING_DEPTH)
				return false;
			if (UndeadDesolationGridColors.END_DEPTH < depth)
				return false;
			return stable.nextInt(8) == 0;
		}
		throw Utils.newUnmatchedISE(kind);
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

	private void loadDragonsDenMap(HPool pool) {
		if (dragonsDenMap != null) {
			if (dragonsDenMap.isDisposed()) {
				logWitnessingDisposedCustomMap();
				dragonsDenMap = null;
			} else
				/* Reuse #dragonsDenMap */
				return;
		}

		dragonsDenMap = loadCustomMap(assetLoader, pool, LevelKind.DRAGONS_DEN);
		if (dragonsDenMap == null)
			/* Could not load */
			dragonsDenAtPenUltimateDepth = false;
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
		case DRAGONS_DEN:
			return "dragonsden.hmap";
		case GENERATED:
		case UNKNOWN_HANDWRITTEN:
			Global.errLog(Tags.CUSTOM_MAP, "Filename of a " + lkind + " map should not be requested.");
			return null;
		}
		throw Utils.newUnmatchedISE(lkind);
	}

}
