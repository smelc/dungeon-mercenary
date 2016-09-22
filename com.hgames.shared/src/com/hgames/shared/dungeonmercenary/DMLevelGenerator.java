package com.hgames.shared.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;

import com.hgames.shared.Game.UnbuildableLevel;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.color.DarkEternalNightColors;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.color.MudColors;
import com.hgames.shared.color.UndeadDesolationGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.Altar.AltarKind;
import com.hgames.shared.gridelement.ForgeKind;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.level.IQuest.QuestKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.level.MapGenerator.GeneratedMap;
import com.hgames.shared.monster.DragonColor;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * The level generator for {@code Dungeon Mercenary!}.
 * 
 * @author smelC
 */
public class DMLevelGenerator implements LevelGenerator {

	protected final RNG stable;

	protected transient MonstersFactory mf;

	public DMLevelGenerator(RNG stable, Global g) {
		this.stable = stable;
		this.mf = new MonstersFactory(g);
	}

	@Override
	public GeneratedMap getRawMap(RNG stable, IGridConfiguration config, int depth) throws UnbuildableLevel {
		return new DMMapGenerator(stable).getRawMap(config, depth);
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
		return 12;
	}

	@Override
	public IMonsterGenerator getMonsterGenerator(int depth) {
		if (Level.STARTING_DEPTH == depth)
			return new IMonsterGenerator.Skeleton(mf) {
				@Override
				public Collection<IAnimateElement> getMonsters(RNG stable, int nb) {
					/* We don't want any surprise for the first level */
					final List<IAnimateElement> result = new ArrayList<IAnimateElement>(8);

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
					protected IAnimateElement getMonster(RNG stable) {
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
			return BarrelKind.DYNAMITE; // stable.getRandomElement(BarrelKind.values());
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
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case KOBOLD:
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
		default:
			break;
		}
		throw Utils.newUnmatchedISE(qk);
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
