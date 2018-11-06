package com.hgames.core.level.specialroom.defendedreward;

import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.or;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.PriorityQueue;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.Utils.CoordAndDistance;
import com.hgames.core.color.ForestColors;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Ints;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 *
 * @param <T>
 */
public class DefendedRewardCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	private final RewardDefenderKind defenderKind;

	public static final int MIN_SIDE_SIZE = 3;
	public static final int MIN_OTHER_SIDE_INCREMENT = 2;

	private static final IMonstersGroupGenerator<MKind, IAnimate> RANGED_ATTACKERS_GENERATOR;

	static {
		final EnumSet<MKind> rangedAttackers = EnumSet.noneOf(MKind.class);
		for (MKind mkind : MKind.values()) {
			switch (mkind) {
			case CHAOS_DWARF_HANDGUNNER:
			case GOBLIN_ARCHER:
			case OGRE_ARTILLERYMAN:
			case ORC_CROSSBOWMAN:
				rangedAttackers.add(mkind);
				continue;
			case CERBERUS:
			case DRAGON_BLACK:
			case SPIDER_BLACK:
			case DRAGON_BLUE_BABY:
			case DRAGON_BLUE:
			case KNIGHT_BLUE:
			case CHAOS_DANCER:
			case CHAOS_DOG:
			case CHAOS_FAIRY:
			case DEATH_MAGE:
			case FAIRY:
			case GARGOYLE:
			case GHOUL:
			case GOBLIN: case GOBLIN_ASSASSIN: case GOBLIN_KING:
			case GOBLIN_MECHANIC: case GOBLIN_NECROMANCER: case GOBLIN_NINJA:
			case GOBLIN_QUEEN:
			case DRAGON_GOLD: case DRAGON_GREEN_BABY: case DRAGON_GREEN:
			case SPIDER_GREEN:
			case KNIGHT:
			case KOBOLD: case KOBOLD_SPEARMAN: case KOBOLD_WIZARD:
			case BOUNTY_HUNTRESS:
			case LICH:
			case MASTER_OF_RATS:
			case SPIDER_MOTHER:
			case MOUNTAIN_TROLL:
			case MUD_GOLEM:
			case OGRE:
			case OGRE_SHAMAN:
			case ORC:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PINK_ARCHER:
			case SPIDER_PINK:
			case PLAYER:
			case POISON_WORM:
			case RAT:
			case DRAGON_RED:
			case SKELETON:
			case SPIDER_EGG:
			case TOTEM_FURY: case TOTEM_HASTE: case TOTEM_REGENERATION: case TOTEM_SLOWNESS: case TOTEM_TOUGHNESS:
			case TROLL:
			case UNICORN:
			case ORC_WARRIOR:
			case WHITE_GHOST:
			case SPIDER_WHITE:
			case YOUNG_VAMPIRE:
				continue;
			}
			throw Exceptions.newUnmatchedISE(mkind);
		}

		RANGED_ATTACKERS_GENERATOR = or(rangedAttackers.toArray(new MKind[rangedAttackers.size()]));

	}

	public DefendedRewardCreator(int depth) {
		this(Ints.inInterval(ForestColors.STARTING_DEPTH, depth, ForestColors.END_DEPTH)
				? RewardDefenderKind.PINK_ARCHER
				: RewardDefenderKind.BAND_OF_RANGED_ATTACKERS);
	}

	public DefendedRewardCreator(RewardDefenderKind rdk) {
		this.defenderKind = rdk;
	}

	@Override
	public int minRoomSize() {
		return MIN_SIDE_SIZE * (MIN_SIDE_SIZE + MIN_OTHER_SIDE_INCREMENT);
	}

	@Override
	public int maxRoomSize() {
		return Integer.MAX_VALUE;
	}

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.DEFENDED_REWARD;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.DEFENDED_REWARD;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int priority() {
		return NO_PRIORITY;
	}

	@Override
	public int getRoomGeneratorIdentifier(I depth) {
		return SkeletalMapGenerator.DEFENDED_REWARD_ROOM;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return true; // To increase chances of success
	}

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		assert callIdx == 0;
		// final int width = candidate.getWidth();
		// final int height = candidate.getHeight();
		// if (Math.abs(width - height) < 2)
		// /* Theoretically, we don't want a squarish room; but this lowers the success
		// rate too much */
		// return null;
		final Collection<Coord> encirclingNonWalls = input.getEncirclingNonWalls(candidate);
		if (encirclingNonWalls.size() != 1)
			/* We want a single doorway */
			return null;
		final Coord doorway = encirclingNonWalls.iterator().next();
		final Level<I, ?> level = input.getLevel();
		final Coord creward = getRewardPosition(input.getPool(), level, candidate, doorway);
		if (creward == null)
			/* Cannot place reward */
			return null;
		final ArrayList<IAnimate> defenders = createDefenders(input, candidate, creward);
		if (defenders == null)
			/* Can happen but should be rare */
			return null;
		try {
			/* Place reward */
			{
				final LightLevelPlacement<I> placement = input.getPlacement();
				/* Peek but do no consumed it */
				final Item reward = getReward(input, true);
				if (reward == null) return null; /* No reward :-( */
				/* We're good do go, nothing can stop us now */
				final boolean placed = placement.placeItem(creward, reward, false);
				if (!placed) {
					assert false;
					return null;
				}
				/* Consume it for real */
				getReward(input, false);
			}
			final int nbd = defenders.size();
			assert 0 < nbd;
			final ILevelAddService<I, ?> addService = level.getAddService();
			/* Place defenders */
			for (int i = 0; i < nbd; i++) {
				final IAnimate defender = defenders.get(i);
				final Coord c = defender.toCoord();
				final boolean placed = addService.addAnimateElementAt(null, true, defender, c, null, false) != null;
				if (!placed) {
					assert false;
					return null;
				}
				assert defender.toCoord().equals(c);
				assert defender.getAI().getZone() == candidate;
			}
			final boolean benchs = placeBenchs(input, candidate, doorway, creward);
			if (Global.DEBUG) {
				if (!benchs)
					Global.infoLog(Tags.GENERATION, "Could not place benchs. It's okay.");
				Global.infoLog(Tags.GENERATION,
						getSpecialRoomKind() + ": placed " + nbd + " defender" + (nbd == 1 ? "" : "s"));
			}
			return new SpecialRoomCreatorResult<I, T>(candidate, true, true, null, null);
		} finally {
			input.getPool().freeALA(defenders);
		}
	}

	private int getNumberOfBenchs(SpecialRoomCreatorInput<I> input) {
		switch (input.getTitle().getKind()) {
		case DM: default: return 4;
		case RVE: return 1;
		}
	}

	private Item getReward(SpecialRoomCreatorInput<I> input, boolean dry) {
		switch (defenderKind) {
		case KOBOLD_SPEARMEN:
			final Foundry foundry = input.getTitle().getFoundry();
			final Weapon result = foundry.getWeapon(WeaponKind.SPEAR, true);
			return result.addToRunicKindLevel(RunicKind.FORCE, 4);
		case BAND_OF_RANGED_ATTACKERS: case PINK_ARCHER: default:
			final boolean fstOrLast = false;
			return input.getItemToPutInLevel(fstOrLast, dry);
		}
	}

	/**
	 * @param zone
	 * @param doorway
	 * @return One of the cells farther away from {@code doorway} that is surrounded
	 *         only by empty floor cells.
	 */
	private /* @Nullable */ Coord getRewardPosition(HPool pool, Level<?, ?> level, Zone zone, Coord doorway) {
		final DoublePriorityCell<Coord> pcell = pool.obtainDPCC();
		try {
			final List<Coord> cells = zone.getAll(false);
			final int sz = cells.size();
			for (int i = 0; i < sz; i++) {
				final Coord cell = cells.get(i);
				if (!isFreeFloorEncircled(level, cell))
					continue;
				/*
				 * pcell is inverted, no need to fiddle the priority; even if we want the
				 * cell the farther away.
				 */
				pcell.union(cell, cell.distance(doorway));
			}
			return pcell.get();
		}
		finally {
			pool.freeDPCC(pcell);
		}
	}

	private boolean placeBenchs(SpecialRoomCreatorInput<I> input, Zone zone, Coord doorway, Coord reward) {
		final Level<I, ?> level = input.getLevel();
		final List<Coord> cells = zone.getAll(false);
		final int sz = cells.size();
		final Coord inBetweenDoorAndReward = doorway.between(reward);
		final HPool pool = input.getPool();
		final PriorityQueue<CoordAndDistance> queue = pool.obtainPQCAD(); // (A)
		for (int i = 0; i < sz; i++) {
			final Coord c = cells.get(i);
			if (c.equals(doorway) || reward.equals(c))
				continue;
			if (!isFreeFloorEncircled(level, c))
				continue;
			/*
			 * We don't do the isFreeFloorEncircled check on all cells where benchs will be
			 * placed. We consider that doing it on 'c' suffices because benchs will be
			 * placed on neighbor cells.
			 */
			final CoordAndDistance cnd = pool.obtainCnD(); // (B)
			cnd.c = c;
			cnd.distance = inBetweenDoorAndReward.distance(c);
			queue.add(cnd);
		}
		final ArrayList<Coord> coords = pool.obtainALC(); // (C)
		while (!queue.isEmpty()) {
			final CoordAndDistance cnd = queue.poll();
			coords.add(cnd.c); // (B)
			pool.freeCnD(cnd);
		}
		pool.freePQCAD(queue); // (A)
		final int nbc = coords.size();
		int nbBenchs = getNumberOfBenchs(input);
		try {
			outer: while (true) {
				for (int i = 0; i < nbc; i++) {
					final Coord c = coords.get(i);
					if (placeBenchs(input, zone, doorway, c, nbBenchs))
						/* Success */
						return true;
				}
				if (nbBenchs == 4)
					nbBenchs = 2;
				else if (nbBenchs == 2)
					nbBenchs = 1;
				else if (nbBenchs == 1)
					/* Failure */
					break;
				else {
					assert false;
					break;
				}
			}
			return false;
		} finally {
			pool.freeALC(coords); // (C)
		}
	}

	private boolean placeBenchs(SpecialRoomCreatorInput<I> input, Zone candidate, Coord doorway, Coord coord,
			int nbBenchs) {
		for (Direction dir : Direction.DIAGONALS) {
			if (placeBenchs(input, candidate, doorway, coord, nbBenchs, dir, true)) {
				final boolean done = placeBenchs(input, candidate, doorway, coord, nbBenchs, dir, false);
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION,
							"Placed " + nbBenchs + " bench" + (nbBenchs == 1 ? "" : "s") + " around " + coord);
				assert done;
				return true;
			}
		}
		return false;
	}

	private boolean placeBenchs(SpecialRoomCreatorInput<I> input, Zone candidate, Coord doorway, Coord coord,
			int nbBenchs, Direction dir, boolean dry) {
		assert nbBenchs == 1 || nbBenchs == 2 || nbBenchs == 4;
		final LightLevelPlacement<I> placement = input.getPlacement();
		for (int i = 0; i < nbBenchs; i++) {
			final Direction translateDir;
			if (i == 0)
				translateDir = Direction.NONE;
			else if (i == 1)
				translateDir = dir.clockwise();
			else if (i == 2)
				translateDir = dir.counterClockwise();
			else if (i == 3)
				translateDir = dir;
			else {
				assert false;
				return false;
			}
			final Coord neighbor = coord.translate(translateDir);
			assert !neighbor.equals(doorway);
			assert candidate.contains(neighbor);
			if (neighbor.isAdjacent(doorway))
				/* We don't a bench to be adjacent to the doorway */
				return false;
			final boolean placed = placement.placeBench(neighbor, dry);
			if (!placed)
				return false;
		}
		return true;
	}

	/**
	 * @param input
	 * @param candidate
	 * @param creward
	 * @param dry
	 * @return The defenders (with their position set, but not yet added to the
	 *         level), or null if impossible
	 */
	private ArrayList<IAnimate> createDefenders(SpecialRoomCreatorInput<I> input, Zone candidate, Coord creward) {
		final HPool pool = input.getPool();
		final ArrayList<IAnimate> result = pool.obtainALA();
		createDefenders(input, candidate, result);
		final int nbd = result.size();
		if (nbd == 0) {
			assert false;
			pool.freeALA(result);
			return null;
		}
		final IRNG stable = input.getStableRNG();
		final ILevelAddService<I, ?> addService = input.getLevel().getAddService();
		final boolean placed = addService.addAnimates(null, false, pool, stable, candidate, result, true);
		if (!placed) {
			/* Cannot place defenders */
			pool.freeALA(result);
			return null;
		}
		assert Animates.allIn(result, candidate);
		/* result hasn't been freed */
		return result;
	}

	private void createDefenders(SpecialRoomCreatorInput<I> input, Zone guarded, List<IAnimate> acc) {
		assert acc.isEmpty();

		final IRNG stable = input.getStableRNG();
		final HMonstersFactory mf = input.getMonstersFactory();

		switch (defenderKind) {
		case BAND_OF_RANGED_ATTACKERS:
			for (int i = 0; i < 4; i++) {
				RANGED_ATTACKERS_GENERATOR.generate(mf, stable, acc);
				if (acc.isEmpty()) {
					assert false;
					continue;
				} else {
					final IAnimate last = acc.get(acc.size() - 1);
					if (last.getTeam() != Team.MONSTERS) {
						assert false;
						last.setTeam(Team.MONSTERS);
					}
				}
			}
			break;
		case KOBOLD_SPEARMEN: {
			final int nb = 4 + stable.nextInt(3);
			assert 4 <= nb && nb <= 6;
			for (int i = 0; i < nb; i++) {
				final IAnimate monster = mf.create(Team.MONSTERS, MKind.KOBOLD_SPEARMAN, AIState.WANDERING);
				final IInventory inventory = monster.getInventory();
				final Weapon weapon = inventory.getFirstWieldedWeapon();
				assert weapon != null;
				final Weapon boosted = weapon.addToRunicKindLevel(RunicKind.FORCE, 2);
				inventory.replace(weapon, boosted);
				assert inventory.getFirstWieldedWeapon() == boosted;
				acc.add(monster);
			}
			break;
		}
		case PINK_ARCHER:
			acc.add(mf.create(Team.MONSTERS, MKind.PINK_ARCHER, AIState.WANDERING));
			break;
		}
		final int sz = acc.size();
		assert 0 < sz;
		for (int i = 0; i < sz; i++) {
			final IAnimate ae = acc.get(i);
			assert ae != null;
			assert ae.getTeam() == Team.MONSTERS;
			final AI ai = ae.getAI();
			assert ai.getZone() == null;
			ai.setZone(guarded);
		}
	}

	private boolean isFreeFloorEncircled(Level<?, ?> level, Coord cell) {
		for (Direction dir : Direction.OUTWARDS) {
			final IMapCell mc = level.getMapCellAt(cell.translate(dir));
			if (mc == null)
				return false;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				for (FloorAttribute fa : FloorAttribute.values()) {
					if (!floor.hasAttribute(fa))
						continue;
					switch (fa) {
					case BARREL: case DOOR: case ITEM: case ON_FIRE:
						/* Disallowed on cell that is a reward neighbor */
						return false;
					case DECAL: case PASSIVE_TRAP: case TRAP:
						/* Authorized on cell that is a reward neighbor */
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
				final FloorTerrain lop = floor.getLiquidOrPlant();
				if (lop != null) {
					switch (lop.kind) {
					case BENCH:
					case CHASM_NEIGHBOR:
					case DEEP_WATER:
					case HIGH_GRASS:
					case LAVA:
					case MUD:
					case TOMB:
						/* Disallowed on cell that is a reward neighbor */
						return false;
					case GRASS:
					case GRAVAS:
					case SHALLOW_WATER:
						break;
					}
				}
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return true;
	}

	/**
	 * @author smelC
	 */
	public static enum RewardDefenderKind {
		BAND_OF_RANGED_ATTACKERS, KOBOLD_SPEARMEN, PINK_ARCHER,
	}
}
