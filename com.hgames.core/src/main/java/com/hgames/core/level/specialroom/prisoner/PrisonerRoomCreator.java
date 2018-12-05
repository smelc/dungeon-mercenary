package com.hgames.core.level.specialroom.prisoner;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.item.misc.Key;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.statuesguardeditem.StatuesGuardedItemCreator;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.rng.ProbabilityTable;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public final class PrisonerRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	public static final int MIN_SIDE_SIZE = 3;
	public static final int MAX_SIDE_SIZE = 4;

	private /* @Nullable */ Key<I> key;

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.PRISONER_ROOM;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.PRISONER_ROOM;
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
		return SkeletalMapGenerator.LOCKED_PRISONER_ROOM;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return false;
	}

	@Override
	public int minRoomSize() {
		return MIN_SIDE_SIZE * MIN_SIDE_SIZE;
	}

	@Override
	public int maxRoomSize() {
		return MAX_SIDE_SIZE * MAX_SIDE_SIZE;
	}

	@Override
	public SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone zone, int callIdx) {
		assert callIdx == 0;
		final Coord doorLocation = AbstractSpecialRoomCreator.getDoorLocationForSingleDoorRoom(input, zone);
		if (doorLocation == null)
			return null;
		final Level<I, ?> level = input.getLevel();
		assert UnsafeMapCell.noBarrel(level, zone);
		assert UnsafeMapCell.noItem(level, zone);

		final IDoor doorToLock = UnsafeMapCell.getDoor(level.getMapCellAt(doorLocation));
		if (doorToLock == null || doorToLock.requiresKey()) {
			assert false;
			return null;
		}

		final ProbabilityTable<MKind> table = getProbabilityTable(input);

		if (table.isEmpty())
			return null;

		final IRNG stable = input.getStableRNG();
		final MKind prisonerKind = table.get(stable);
		final HMonstersFactory hatchery = input.getMonstersFactory();
		final IAnimate prisoner = hatchery.create(Team.PLAYER_ALLIES, prisonerKind, AIState.WANDERING);

		final ILevelAddService<I, ?> addService = level.getAddService();
		/* First modification takes place here, if 'placed' is true */
		final boolean placed = addService.addAnimateElementAtOrFallback(null, true, prisoner, zone.getCenter(), stable,
				zone.getAll(false), /* shouldn't matter */ false, false) != null;
		if (!placed)
			return null;

		/*
		 * Alright we're good to go, nothing can stop us from now on. So let's continue
		 * with modifications.
		 */

		key = new Key<I>(level.getIdentifier());
		doorToLock.setKey(key);

		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(zone, true, false, null, null);
		final SpecialRoomCreator<I, T> successor = addKeyToLevel(input, result);
		if (successor != null)
			result.setNextCreator(successor);
		result.addLockedDoor(doorLocation);
		if (Global.DEBUG) {
			Global.infoLog(Tags.GENERATION, "Locked a door for a " + getSpecialRoomKind() + " room");
			Global.infoLog(Tags.GENERATION, "Prisoner is " + prisoner);
		}
		result.addForbiddenZonePlacement(zone);

		// for the "ambiance"
		placeBench(input, zone);

		return result;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		result.addItemToPutRandomlyInLevel(key);
		return true;
	}

	/**
	 * @return The successor to install, or null if none
	 */
	private SpecialRoomCreator<I, T> addKeyToLevel(SpecialRoomCreatorInput<I> input,
			SpecialRoomCreatorResult<I, T> result) {
		final IRNG stable = input.getStableRNG();
		final List<? extends SpecialRoomCreatorResult<?, ?>> previous = input.getGenerateds().get(getSpecialRoomKind());
		final Zone previousPrisonerRoom = previous == null || previous.isEmpty() ? null
				: previous.get(previous.size() - 1).getZone();
		if (previousPrisonerRoom != null && stable.nextInt(3) == 0) {
			/* 33% Put key in a previous room */
			final LightLevelPlacement<?> placement = input.getPlacement();
			final Coord dest = placement.placeItem(previousPrisonerRoom, key, false);
			if (dest != null)
				/* Placed in other room */
				return null;
		}

		if (stable.nextInt(20) == 0) {
			/* 5% */
			return StatuesGuardedItemCreator.createForGuardingKey(key);
		}

		/*
		 * 66% or fallback Put key in level, as in the fallback if the installation with
		 * StatuesGuardedItemCreator failed (A).
		 */
		result.addItemToPutRandomlyInLevel(key);
		return null;
	}

	private ProbabilityTable<MKind> getProbabilityTable(SpecialRoomCreatorInput<I> input) {
		final IRNG stable = input.getStableRNG();
		final Level<I, ?> level = input.getLevel();
	
		final ProbabilityTable<MKind> result = ProbabilityTable.create();
	
		switch (input.getTitle().getKind()) {
		case DM:
			final IMonstersGenerator<MKind, IAnimate> mgen = input.getMonstersGenerator()
			.getDepthSpecificGenerator(input.getItemGenerator(), stable, level.getIdentifier(), true);
			final EnumSet<MKind> may = EnumSet.noneOf(MKind.class);
			mgen.addMay(may);
			for (MKind mkind : may) {
				final int weight = mkind.prisonerWeight;
				if (0 < weight)
					result.add(mkind, weight);
			}
			break;
		case RVE:
			assert ((RVELevelIdentifier) level.getIdentifier()).toDungeonKind() == RVEDungeonKind.UNDEAD_EASY;
			result.add(MKind.DWARF_HANDGUNNER, 1);
			result.add(MKind.DWARF_MINER, 1);
			result.add(MKind.FAIRY, 1);
			result.add(MKind.HUMAN_ARCHER, 1);
			result.add(MKind.HUMAN_DRUID, 1);
			result.add(MKind.HUMAN_FIGHTER, 1);
			result.add(MKind.HUMAN_MAGE, 1);
			result.add(MKind.HUMAN_PRIEST, 1);
			break;
		}
	
		return result;
	}

	private boolean placeBench(SpecialRoomCreatorInput<?> input, Zone zone) {
		final Level<?, ?> level = input.getLevel();
		final List<Coord> border = new ArrayList<Coord>(zone.getInternalBorder());
		input.getDetailRNG().shuffleInPlace(border);
		final int bsz = border.size();
		final LightLevelPlacement<?> placement = input.getPlacement();
		for (int i = 0; i < bsz; i++) {
			final Coord c = border.get(i);
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null) {
				assert false;
				continue;
			}
			if (UnsafeMapCell.hasWalker(mc)) {
				assert UnsafeMapCell.getWalker(mc).getTeam() == Team.PLAYER_ALLIES;
				continue;
			}
			if (adjacentToDoor(level, c, Direction.CARDINALS))
				continue;
			final boolean done = placement.placeBench(c, false);
			if (done)
				return true;
		}
		return false;
	}

	private boolean adjacentToDoor(Level<?, ?> level, Coord c, Direction[] dirs) {
		for (Direction dir : dirs) {
			final IMapCell neighbor = level.getMapCellAt(c.translate(dir));
			if (neighbor != null && UnsafeMapCell.hasDoor(neighbor))
				return true;
		}
		return false;
	}

}
