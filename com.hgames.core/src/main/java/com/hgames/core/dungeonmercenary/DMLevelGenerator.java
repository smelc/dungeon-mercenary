package com.hgames.core.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.DarkEternalNightColors;
import com.hgames.core.color.ForestColors;
import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.color.MudColors;
import com.hgames.core.color.UndeadDesolationGridColors;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.grid.TextMapParser;
import com.hgames.core.grid.TextMapParser.TextMapBuildingInstructions;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.ILevelBuildingInstructions.LevelKind;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.MapOnlyLevelBuildingInstructions;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.defendedreward.DefendedRewardCreator;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.core.level.specialroom.prisoner.PrisonerRoomCreator;
import com.hgames.core.level.specialroom.treasurechoiceroom.TreasureChoiceRoomCreator;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.Monsters;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.generation.map.DungeonSymbol;
import com.hgames.rhogue.generation.map.lifetime.SomeShots;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.RectangleRoomGenerator;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * The level generator for {@code Dungeon Mercenary!}.
 * 
 * @author smelC
 * 
 * @see DMMapGenerator
 * @param <T>
 *            The type of colors
 */
public class DMLevelGenerator<T> implements LevelGenerator<T> {

	protected transient ITextMapsInAssetsLoader assetLoader;
	protected transient IRNG stable;
	protected transient MonstersFactory mf;

	protected boolean mastersOfficeAtDepth3;
	protected boolean goblinBridgeAtDepth5;
	protected boolean dragonsDenAtPenUltimateDepth = true;

	protected final EnumMultiset<SpecialRoomKind> specialRoomHistory = EnumMultiset.noneOf(SpecialRoomKind.class);

	protected transient ILevelBuildingInstructions masterOfficeMap;
	protected transient ILevelBuildingInstructions solidBridgeMap;
	protected transient ILevelBuildingInstructions dragonsDenMap;

	protected /* @Nullable */ EnumMap<QuestKind, Integer> numberDoneAlready;

	private final DMNewNewMonsterGenerator img;
	private final IQuestGenerator quests;
	private IItemGenerator iig;

	/** The depth at which choice treasure rooms become being closed */
	public static final int CLOSED_CHOICE_TREASURE_ROOMS_DEPTH = 4;

	private static final long serialVersionUID = -4368549907880766437L;

	/**
	 * @param assetLoader
	 * @param stable
	 * @param players
	 *            The classes of players.
	 * @param headless
	 *            Give {@code false} to avoid requiring a working AssetLoader.
	 */
	public DMLevelGenerator(ITextMapsInAssetsLoader assetLoader, IRNG stable,
			EnumMultiset<com.hgames.core.player.Class> players, boolean headless) {
		reinit(assetLoader, stable);
		/* 1/8 chance */
		this.mastersOfficeAtDepth3 = !headless && stable.nextInt(8) == 0;
		/* 1/8 chance */
		this.goblinBridgeAtDepth5 = !headless && stable.nextInt(8) == 0;
		// TODO CH Make these dragons sleepy to replug this level
		this.dragonsDenAtPenUltimateDepth = Boolean.FALSE.booleanValue() && !headless;

		this.img = new DMNewNewMonsterGenerator(stable);
		if (mastersOfficeAtDepth3)
			img.markGenerated(MKind.KOBOLD_WIZARD);
		this.quests = new DMQuestGenerator(stable, players);
	}

	/**
	 * To call after deserialization
	 * 
	 * @param assetLoaderToUse
	 */
	@Override
	public void reinit(ITextMapsInAssetsLoader assetLoaderToUse, IRNG stableToUse) {
		this.assetLoader = assetLoaderToUse;
		this.stable = stableToUse;
		this.mf = MonstersFactory.get();
	}

	@Override
	public boolean isInitialized() {
		return assetLoader != null && stable != null && mf != null;
	}

	@Override
	public ILevelBuildingInstructions getBuildingInstructions(HPool pool, int depth) throws UnbuildableLevel {
		if (shouldLoadMastersOffice(depth)) {
			/* Load */
			loadMasterOfficeMap(pool);
			if (masterOfficeMap == null || masterOfficeMap.isDisposed()) {
				/* Fallback, coz loading failed */
				assert !mastersOfficeAtDepth3;
				return getBuildingInstructions(pool, depth);
			} else
				return masterOfficeMap;
		} else if (shouldLoadSolidbridge(depth)) {
			/* Load */
			loadSolidBridgeMap(pool);
			if (solidBridgeMap == null || solidBridgeMap.isDisposed()) {
				/* Fallback, coz loading failed */
				assert !goblinBridgeAtDepth5;
				return getBuildingInstructions(pool, depth);
			} else
				return solidBridgeMap;
		} else if (depth == Level.MAX_DEPTH - 1 && dragonsDenAtPenUltimateDepth) {
			/* Load */
			loadDragonsDenMap(pool);
			if (dragonsDenMap == null || dragonsDenMap.isDisposed()) {
				/* Fallback, coz loading failed */
				dragonsDenAtPenUltimateDepth = false;
				return getBuildingInstructions(pool, depth);
			} else
				return dragonsDenMap;
		} else {
			/* 1/ generate monsters */
			final HMonstersGenerator hmg = getMonsterGenerator();
			final ArrayList<IAnimate> monsters;
			{
				final IMonstersGenerator<MKind, IAnimate> mgen = hmg.getDepthSpecificGenerator(depth, false);
				final int mnum = getNumberOfMonsters(depth);
				monsters = Lists.newArrayListWithExpectedSize(mnum);
				mgen.generate(mf, stable, monsters, mnum);
				assert isUniquenessCorrect(monsters, hmg.getUniques());
				Monsters.groupify(stable, monsters);
				assert disjointGroups(monsters);
				if (Global.DEBUG) {
					final int sz = monsters.size();
					Global.infoLog(Tags.GENERATION, sz + " monster" + (sz == 1 ? "has" : "s have") + " to be put");
				}
			}
			/* 2/ generate the map */
			final DMMapGenerator dmg = new DMMapGenerator(stable);
			final DungeonGenerator dgen = dmg.getDungeonGenerator(depth);
			configureDungeonForQuests(depth, dgen);
			/* Let monster generator configure the dungeon generator */
			hmg.configure(monsters, depth, dgen);
			/* This calls 'dgen.generate()' */
			final DungeonPrepper prepper = dmg.getDungeonPrepper(dgen);
			final MapOnlyLevelBuildingInstructions instructions = new MapOnlyLevelBuildingInstructions(monsters);
			instructions.setDungeonPrepper(prepper);
			/*
			 * Give back generated dungeon to monster generator, to further build
			 * instructions. 'monsters' may be muted by this method.
			 */
			final Map<IAnimate, Zone> placement = hmg.configure(stable, monsters, depth, dgen, prepper);
			prepper.addPlacementInstruction(placement);
			return instructions;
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
	public LevelColorsBuilder getGridColors(int depth) {
		if (depth <= 4)
			return new GreyCastleGridColors();
		/*
		 * If you change below, change constants in UndeadDesolationGridColors
		 */
		else if (depth == 5)
			return LevelColorsBuilder.mean(new UndeadDesolationGridColors(), 1, new GreyCastleGridColors(), 1);
		else if (depth == 6)
			return LevelColorsBuilder.mean(new UndeadDesolationGridColors(), 3, new GreyCastleGridColors(), 1);
		else if (depth == 7)
			return new UndeadDesolationGridColors();
		else if (MudColors.START_DEPTH <= depth && depth <= MudColors.END_DEPTH)
			return new MudColors();
		else if (depth == MudColors.END_DEPTH + 1) {
			assert depth == ForestColors.STARTING_DEPTH;
			return LevelColorsBuilder.mean(new MudColors(), 1, new ForestColors(), 1);
		} else if (depth <= ForestColors.END_DEPTH)
			return new ForestColors();
		else if (depth == Level.MAX_DEPTH - 1)
			return new GreyCastleGridColors();
		else if (Level.MAX_DEPTH == depth)
			return new DarkEternalNightColors();
		else {
			Global.errLog(Tags.GENERATION, "Unexpected state in " + getClass().getSimpleName()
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
	public HMonstersGenerator getMonsterGenerator() {
		return img;
	}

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
		return stable.between(depth == 1 ? 1 : 0, 4);
	}

	@Override
	public int getNumberOfClosedDoors(int depth) {
		return depth == Level.STARTING_DEPTH ? 1 : (stable.nextBoolean() ? (stable.nextBoolean() ? 2 : 1) : 0);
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
	public /* @Nullable */ EnumMultiset<PoisonousAreaKind> getPoisonedAreas(int depth) {
		if (depth < GreyCastleGridColors.GREY_CASTLE_END_DEPTH)
			return null;
		if (Ints.inInterval(ForestColors.STARTING_DEPTH, depth, ForestColors.END_DEPTH))
			return null;
		int nb = 0;
		if (stable.nextInt() == 4) {
			/* 1/4 chance to have one */
			nb++;
			/* Then 1/6 chance to have two */
			if (0 == stable.nextInt(6)) {
				nb++;
				/* Then 1/9 chance to have three */
				if (0 == stable.nextInt(9))
					nb++;
			}
		}
		if (nb == 0)
			return null;
		final EnumMultiset<PoisonousAreaKind> result = EnumMultiset.noneOf(PoisonousAreaKind.class);
		final PoisonousAreaKind[] paks = PoisonousAreaKind.values();
		for (int i = 0; i < nb; i++)
			result.add(stable.getRandomElement(paks));
		return result;
	}

	@Override
	public int getSizeOfPoisonousArea(int depth) {
		final int base = 12;
		int mult = 1;
		final int quarter = Level.MAX_DEPTH / 4;
		if (quarter < depth)
			mult++;
		if (quarter * 2 < depth)
			mult++;
		if (quarter * 3 < depth)
			mult++;
		assert 1 <= mult;
		assert base <= base * mult;
		return stable.between(base, base * mult);
	}

	@Override
	public BarrelKind getBarrelKind() {
		if (stable.nextBoolean())
			return BarrelKind.VANILLA;
		else
			return stable.getRandomElement(BarrelKind.values());
	}

	@Override
	public /* @Nullable */ EnumMultiset<Altar.AltarKind> getAltars() {
		int nb = 0;
		/* 1/8 chance to have 1 altar */
		if (stable.nextInt(8) == 0) {
			nb++;
			/* Then 1/10 chance to have two */
			if (0 == stable.nextInt(10)) {
				nb++;
				/* Then 1/10 chance to have three */
				if (0 == stable.nextInt(10))
					nb++;
			}
		}
		if (nb == 0)
			return null;
		else {
			final EnumMultiset<Altar.AltarKind> result = EnumMultiset.noneOf(Altar.AltarKind.class);
			final AltarKind[] aks = AltarKind.values();
			for (int i = 0; i < nb; i++)
				result.add(stable.getRandomElement(aks));
			return result;
		}
	}

	@Override
	public EnumMap<ForgeKind, Integer> getForges(int depth) {
		final EnumMap<ForgeKind, Integer> result = new EnumMap<ForgeKind, Integer>(ForgeKind.class);
		if (depth == Level.STARTING_DEPTH) {
			result.put(ForgeKind.HUMAN_FORGE, Integer.valueOf(1));
		} else {
			if (0 == stable.nextInt(8)) {
				/* 1/8 chance to have a forge */
				result.put(stable.getRandomElement(ForgeKind.values()), Integer.valueOf(1));
			}
		}
		return result;
	}

	@Override
	public List<Statue> getStableStatues(int depth) {
		int nb = 0;
		if (depth == Level.STARTING_DEPTH)
			/* There's always a stable statue at depth 1 */
			nb++;
		else {
			while (stable.nextInt(101) <= 8 && nb <= 8)
				/* 8% chance */
				nb++;
		}
		if (nb == 0)
			return Collections.emptyList();

		final List<Statue> result = Lists.newArrayListWithExpectedSize(nb);
		while (0 < nb) {
			final MKind mk = MKind.getRandomMonster(stable);
			final IAnimate animate = mf.create(Team.MONSTERS, mk, AIState.WANDERING);
			assert animate.getTeam() == Team.MONSTERS;
			/* Stable statue: no event handler to make it crack */
			result.add(Statue.createStableStatue(stable, animate));
			nb--;
		}

		if (Global.DEBUG)
			Global.infoLog(Tags.GENERATION,
					"Requesting placement of " + result.size() + " stable statue" + (result.size() == 1 ? "" : "s"));

		return result;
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
		case PINK_ARCHER:
		case WHITE_GHOST:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case KNIGHT:
		case BLUE_KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case TROLL:
		case MOUNTAIN_TROLL:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case SKELETON:
		case UNICORN:
		case URUK_HAI:
		case YOUNG_VAMPIRE:
		case BLACK_SPIDER:
		case SPIDER_EGG:
		case GREEN_SPIDER:
		case MOTHER_OF_SPIDERS:
		case PINK_SPIDER:
		case WHITE_SPIDER:
		case POISON_WORM:
			return false;
		}
		throw Utils.newUnmatchedISE(mk);
	}

	@Override
	public IQuestGenerator getQuestGenerator() {
		return quests;
	}

	@Override
	public ArrayList<SpecialRoomCreator<T>> getSpecialRoomCreators(int depth) {
		final EnumMultiset<QuestKind> dquests = getQuestGenerator().getQuests(depth);
		ArrayList<SpecialRoomCreator<T>> result = null;
		for (QuestKind quest : dquests.keySet()) {
			final SpecialRoomKind srk = quest.toSpecialRoomKind();
			if (srk == null)
				/* Not associated to an instance of {@link SpecialRoomCreator}. It's fine. */
				continue;
			final int count = dquests.count(quest);
			assert count <= quest.maxInLevel();
			if (result == null)
				result = Lists.newArrayList();
			for (int i = 0; i < count; i++)
				result.add(srk.<T>toSpecialRoomCreator(quest, depth));
		}
		return result;
	}

	private void configureDungeonForQuests(int depth, DungeonGenerator dgen) {
		final EnumMultiset<QuestKind> dquests = quests.getQuests(depth);
		for (QuestKind qk : QuestKind.values()) {
			if (!dquests.contains(qk))
				continue;
			switch (qk) {
			case DEFENDED_REWARD: {
				final int count = dquests.count(qk);
				assert 0 < count; // by contains(qk) above
				for (int i = 0; i < count; i++) {
					final IRoomGenerator rg = new RectangleRoomGenerator();
					rg.setAcceptsStairs(false);
					rg.setMaxConnections(1); // So that opposite of door is clear
					setAcceptsOnlyWallsNeighbors(rg);
					/* We like this room to be really rectangular */
					final boolean smallWorH = stable.nextBoolean();
					int w = DefendedRewardCreator.MIN_SIDE_SIZE;
					int h = DefendedRewardCreator.MIN_SIDE_SIZE;
					final int increment = (1 + stable.nextInt(3)) * DefendedRewardCreator.MIN_OTHER_SIDE_INCREMENT;
					if (smallWorH) {
						h += increment;
					} else
						rg.setMinMaxSideSizes(w, true);
					rg.setMinMaxSideSizes(h, true);
					rg.setMinSideSizes(DefendedRewardCreator.MIN_SIDE_SIZE);
					rg.setMaxSideSizes(DefendedRewardCreator.MIN_SIDE_SIZE + increment);
					final int watermark = DMMapGenerator.DEFENDED_REWARD_ROOM;
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION,
								"Installing room generator with watermark " + watermark + " for defended reward room");
					dgen.installRoomGenerator(new DelegatingRoomGenerator(rg, watermark), 100, new SomeShots(count));
				}
				continue;
			}
			case TREASURE_CHOICE_ROOM: {
				if (depth < CLOSED_CHOICE_TREASURE_ROOMS_DEPTH)
					continue;
				final int count = dquests.count(qk);
				assert 0 < count; // by contains(qk) above
				for (int i = 0; i < count; i++) {
					final IRoomGenerator rg = new RectangleRoomGenerator();
					configureLockedRoomGenerator(rg);
					rg.setMinSideSizes(TreasureChoiceRoomCreator.MIN_SIDE_SIZE);
					rg.setMaxSideSizes(TreasureChoiceRoomCreator.MAX_SIDE_SIZE);
					final int watermark = DMMapGenerator.LOCKED_TREASURE_CHOICE_ROOM;
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION,
								"Installing room generator with watermark " + watermark + " for locked treasure rooms");
					dgen.installRoomGenerator(new DelegatingRoomGenerator(rg, watermark), 100, new SomeShots(count));
				}
				continue;
			}
			case PRISONER_ROOM: {
				final int count = dquests.count(qk);
				assert 0 < count; // by contains(qk) above
				for (int i = 0; i < count; i++) {
					final IRoomGenerator rg = new RectangleRoomGenerator();
					configureLockedRoomGenerator(rg);
					rg.setMinSideSizes(PrisonerRoomCreator.MIN_SIDE_SIZE);
					rg.setMaxSideSizes(PrisonerRoomCreator.MAX_SIDE_SIZE);
					final int watermark = DMMapGenerator.LOCKED_PRISONER_ROOM;
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION,
								"Installing room generator with watermark " + watermark + " for locked prisoner room");
					dgen.installRoomGenerator(new DelegatingRoomGenerator(rg, watermark), 100, new SomeShots(count));
				}
				continue;
			}
			case ABANDONED_THRONE_ROOM:
			case ASSASSIN_CORRIDOR:
			case CEMETERY:
			case CLOSING_ROOM_TRAP:
			case CRACKING_STATUE:
			case GOBLIN_KING:
			case GOBLIN_QUEEN:
			case PETRIFIED_ALLY:
			case PETRIFIED_GARGOYLES:
			case SLAYER_WEAPON:
			case VAMPIRE_CROSS:
			case VAMPIRE_WEAPON:
				/* No configuration */
				continue;
			}
			throw Exceptions.newUnmatchedISE(qk);
		}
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

	static boolean disjointGroups(Iterable<IAnimate> monsters) {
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

	/** Configures {@code rg} for generating locked rooms. */
	private static void configureLockedRoomGenerator(IRoomGenerator rg) {
		/* We don't want the stairs to be in locked rooms */
		rg.setAcceptsStairs(false);
		rg.setMaxConnections(1);
		rg.setForceDoors(true);
		setAcceptsOnlyWallsNeighbors(rg);
	}

	private static void setAcceptsOnlyWallsNeighbors(IRoomGenerator rg) {
		final EnumSet<DungeonSymbol> neighbors = EnumSet.noneOf(DungeonSymbol.class);
		for (DungeonSymbol dsym : DungeonSymbol.values()) {
			switch (dsym) {
			case CHASM:
			case DEEP_WATER:
			case DOOR:
			case FLOOR:
			case GRASS:
			case HIGH_GRASS:
			case SHALLOW_WATER:
			case STAIR_DOWN:
			case STAIR_UP:
				/* Not an acceptable neighbor */
				continue;
			case WALL:
				neighbors.add(dsym);
				continue;
			}
		}
		rg.setAcceptedNeighbors(neighbors);
	}

	private static void logWitnessingDisposedCustomMap() {
		Global.infoLog(Tags.CUSTOM_MAP, "Requesting the same custom map twice. This should work, but is unexpected.");
	}

	private static ILevelBuildingInstructions loadCustomMap(ITextMapsInAssetsLoader assetLoader, HPool pool,
			LevelKind lkind) {
		final String filename = toFilename(lkind);
		if (filename == null) {
			Global.infoLog(Tags.GENERATION, "Defaulting to a generated map.");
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
			Global.infoLog(Tags.GENERATION, "Defaulting to a generated map.");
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

	private static boolean isUniquenessCorrect(List<IAnimate> monsters, Collection<MKind> uniques) {
		final EnumMultiset<MKind> mkinds = EnumMultiset.noneOf(MKind.class);
		for (IAnimate monster : monsters)
			mkinds.add(monster.getMonsterKind());
		for (MKind unique : uniques) {
			final int count = mkinds.count(unique);
			if (1 < count) {
				Global.errLog(Tags.GENERATION, unique + " is found " + count + " times, despite being unique");
				return false;
			}
		}
		return true;
	}

}
