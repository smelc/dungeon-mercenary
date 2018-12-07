package com.hgames.core.generation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.grid.Grids;
import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.MapOnlyLevelBuildingInstructions;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.defendedreward.DefendedRewardCreator;
import com.hgames.core.level.specialroom.packedmonsters.PackedMonstersRoomCreator;
import com.hgames.core.level.specialroom.prisoner.PrisonerRoomCreator;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.Monsters;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.generation.map.lifetime.OneShot;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.RectangleRoomGenerator;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 *
 * @param <I>
 * @param <T>
 *            The type of colors
 */
public abstract class SkeletalLevelGenerator<I extends ILevelIdentifier, T> implements LevelGenerator<I, T> {

	protected transient HTitle<I> title;

	protected static final double TORCHES_BASE_DISTRIBUTION = 0.025;

	private static final long serialVersionUID = 1936820556850277195L;

	protected SkeletalLevelGenerator(HTitle<I> title) {
		this.title = title;
	}

	@Override
	public ILevelBuildingInstructions getBuildingInstructions(HPool pool, IRNG stable, I depth)
			throws UnbuildableLevel {
		/* 1/ generate monsters */
		final HMonstersGenerator<I> hmg = getMonsterGenerator();
		final ArrayList<IAnimate> monsters;
		final List<Item> drops;
		{
			final IMonstersGenerator<MKind, IAnimate> mgen = hmg.getDepthSpecificGenerator(
					getItemGenerator(), stable, depth, false);
			final int mnum = getNumberOfMonsters(stable, depth);
			monsters = Lists.newArrayListWithExpectedSize(mnum);
			mgen.generate(title.getHatchery(), stable, monsters, mnum);
			drops = getDrops(stable, depth);
			nextDrop: while (drops != null && !drops.isEmpty()) {
				// Likely an ArrayList, remove from the end
				final Item last = drops.get(drops.size() - 1);
				int trials = monsters.size();
				while (0 < trials) {
					final IAnimate monster = stable.getRandomElement(monsters);
					if (monster.getDrop() == null) {
						monster.setDrop(last);
						drops.remove(drops.size() - 1);
						continue nextDrop;
					}
					trials--;
				}
			}
			if (drops != null && !drops.isEmpty() && Global.DEBUG) Global.infoLog(Tags.GENERATION,
					drops.size() + " drops carried on to level random placement");
			assert isUniquenessCorrect(monsters, hmg.getUniques());
			switch (title.getKind()) {
			case DM:
				Monsters.groupify(stable, monsters);
				break;
			case RVE:
				break;
			}
			assert disjointGroups(monsters);
			if (Global.DEBUG) {
				final int sz = monsters.size();
				Global.infoLog(Tags.GENERATION, sz + " monster" + (sz == 1 ? "has" : "s have") + " to be put");
			}
		}
		/* 2/ generate the map */
		final MapGenerator<I> dmg = getMapGenerator();
		final DungeonGenerator dgen = dmg.getDungeonGenerator(stable, depth);
		configureDungeonForQuests(stable, depth, dgen);
		/* Let monster generator configure the dungeon generator */
		hmg.configure(monsters, depth, dgen);
		/* This calls 'dgen.generate()' */
		final DungeonPrepper prepper = dmg.getDungeonPrepper(dgen);
		final MapOnlyLevelBuildingInstructions instructions = new MapOnlyLevelBuildingInstructions(
				monsters, drops == null || drops.isEmpty() ? null : drops);
		instructions.setDungeonPrepper(prepper);
		/*
		 * Give back generated dungeon to monster generator, to further build
		 * instructions. 'monsters' may be muted by this method.
		 */
		final Map<IAnimate, Zone> placement = hmg.configure(stable, monsters, depth, dgen, prepper);
		prepper.addPlacementInstruction(placement);
		return instructions;
	}

	@Override
	public final IGridConfiguration getGridConfig(I depth) {
		return Grids.DEFAULT_CONFIG;
	}

	@Override
	public final BarrelKind getNextBarrelKind(IRNG rng) {
		return rng.nextBoolean() ? BarrelKind.VANILLA : rng.getRandomElement(BarrelKind.values());
	}

	@Override
	public final ArrayList<SpecialRoomCreator<I, T>> getSpecialRoomCreators(IRNG stable, I depth) {
		final /* @Nullable */ EnumMultiset<QuestKind> dquests = getQuestGenerator().getQuests(depth);
		ArrayList<SpecialRoomCreator<I, T>> result = null;
		if (dquests == null) return result;
		if (Global.DEBUG) Global.infoLog(Tags.GENERATION, "Quests to honor: " + dquests);
		for (QuestKind quest : dquests.keySet()) {
			final SpecialRoomKind srk = quest.toSpecialRoomKind();
			if (srk == null)
				/* Not associated to an instance of {@link SpecialRoomCreator}. It's fine. */
				continue;
			final int count = dquests.count(quest);
			assert count <= quest.maxInLevel();
			if (result == null)
				result = Lists.newArrayList();
			for (int i = 0; i < count; i++) {
				final SpecialRoomCreator<I, T> src = srk.<I, T>questToSpecialRoomCreator(title, quest, depth);
				if (src == null)
					Global.errLog(Tags.GENERATION, "Cannot build special room creator for quest: " + quest);
				else
					result.add(src);
			}
		}
		return result;
	}

	@Override
	public final List<Statue> getStableStatues(IRNG stable, I depth) {
		int nb = getNumberStableStatues(stable, depth);
		if (nb == 0)
			return Collections.emptyList();

		final List<Statue> result = Lists.newArrayListWithExpectedSize(nb);
		while (0 < nb) {
			result.add(createStableMonsterStatue(stable));
			nb--;
		}

		if (Global.DEBUG)
			Global.infoLog(Tags.GENERATION,
					"Requesting placement of " + result.size() + " stable statue" + (result.size() == 1 ? "" : "s"));

		return result;
	}

	@Override
	public final double getTorchesRadius() {
		return 3;
	}

	@Override
	public boolean isInitialized() {
		return title != null;
	}

	@Override
	public void reinit(HTitle<I> t, ITextMapsInAssetsLoader textMaploader) {
		this.title = t;

		final IItemGenerator<I> iig = getItemGenerator();
		if (iig != null) iig.reinit(title);
		else assert false;

		final IQuestGenerator<I> qg = getQuestGenerator();
		if (qg != null) qg.reinit(title);
		else assert false;
	}

	protected void configureDungeonForQuests(IRNG stable, I depth, DungeonGenerator dgen) {
		/* This method handles quests that are supported by all subclassers */
		final IQuestGenerator<I> quests = getQuestGenerator();
		final /* @Nullable */ EnumMultiset<QuestKind> dquests = quests.getQuests(depth);
		for (QuestKind qk : QuestKind.values()) {
			if (dquests == null || !dquests.contains(qk))
				continue;
			switch (qk) {
			case DEFENDED_REWARD:  {
				final int count = dquests.count(qk);
				assert 0 < count; // by contains(qk) above
				configureDungeonForDefendedRewardQuest(dgen, stable, count);
				continue;
			}
			case DOGS_IN_A_ROOM: 
			case SKELETONS_IN_A_ROOM: {
				final int count = dquests.count(qk);
				assert 0 < count; // by contains(qk) above
				for (int i = 0; i < count; i++)
					configureDungeonForPackedMonstersRoomQuest(dgen);
				continue;
			}
			case PRISONER_ROOM:  {
				final int count = dquests.count(qk);
				assert 0 < count; // by contains(qk) above
				for (int i = 0; i < count; i++) {
					final IRoomGenerator rg = new RectangleRoomGenerator();
					configureLockedRoomGenerator(rg);
					rg.setMinSideSizes(PrisonerRoomCreator.MIN_SIDE_SIZE);
					rg.setMaxSideSizes(PrisonerRoomCreator.MAX_SIDE_SIZE);
					final int watermark = SkeletalMapGenerator.LOCKED_PRISONER_ROOM;
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION,
								"Installing room generator with watermark " + watermark + " for locked prisoner room");
					dgen.installRoomGenerator(new DelegatingRoomGenerator(rg, watermark), 100, new OneShot());
				}
				continue;
			}
			case TREASURE_CHOICE_ROOM: 
				/* Not supported yet here */
				continue;
			case ABANDONED_THRONE_ROOM:
			case ASSASSIN_CORRIDOR:
			case CEMETERY:
			case CLOSING_ROOM_TRAP:
			case CRACKING_STATUE:
			case INVOKE_EVIL_CELL:
			case GOBLIN_KING:
			case GOBLIN_QUEEN:
			case PETRIFIED_ALLY:
			case PETRIFIED_GARGOYLES:
			case POISONOUS_AREA:
			case PRIESTS_INVOKING:
			case SLAYER_WEAPON:
			case VAMPIRE_CROSS:
			case VAMPIRE_WEAPON:
			case WIZARD_LIBRARY:
				/* No configuration */
				continue;
			}
			throw Exceptions.newUnmatchedISE(qk);
		}
	}

	protected Statue createStableMonsterStatue(IRNG stable) {
		final MKind mk = MKind.getRandomMonster(stable);
		final IAnimate animate = title.getHatchery().create(Team.MONSTERS, mk, AIState.WANDERING);
		assert animate.getTeam() == Team.MONSTERS;
		/* Stable statue: no event handler to make it crack */
		return Statue.createStableStatue(stable, animate);
	}

	protected abstract IItemGenerator<I> getItemGenerator();

	protected abstract int getNumberStableStatues(IRNG stable, I depth);

	protected abstract MapGenerator<I> getMapGenerator();

	private void configureDungeonForPackedMonstersRoomQuest(DungeonGenerator dgen) {
		final IRoomGenerator rg = new RectangleRoomGenerator();
		configureLockedRoomGenerator(rg);
		rg.setMinSideSizes(PackedMonstersRoomCreator.MIN_SIDE_SIZE);
		rg.setMaxSideSizes(PackedMonstersRoomCreator.MAX_SIDE_SIZE);
		final int watermark = SkeletalMapGenerator.PACKED_MONSTERS_ROOM;
		if (Global.DEBUG)
			Global.infoLog(Tags.GENERATION,
					"Installing room generator with watermark " + watermark + " for packed room");
		dgen.installRoomGenerator(new DelegatingRoomGenerator(rg, watermark), 100, new OneShot());
	}

	private void configureDungeonForDefendedRewardQuest(DungeonGenerator dgen, IRNG stable, int count) {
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
			final int watermark = SkeletalMapGenerator.DEFENDED_REWARD_ROOM;
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION,
						"Installing room generator with watermark " + watermark + " for defended reward room");
			dgen.installRoomGenerator(new DelegatingRoomGenerator(rg, watermark), 100, new OneShot());
		}
	}

	/** Configures {@code rg} for generating locked rooms. */
	protected static void configureLockedRoomGenerator(IRoomGenerator rg) {
		/* We don't want the stairs to be in locked rooms */
		rg.setAcceptsStairs(false);
		rg.setMaxConnections(1);
		rg.setForceDoors(true);
		setAcceptsOnlyWallsNeighbors(rg);
	}

	protected static void setAcceptsOnlyWallsNeighbors(IRoomGenerator rg) {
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

	private static boolean disjointGroups(Iterable<IAnimate> monsters) {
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
