package com.hgames.core.level.specialroom.dogsinaroom;

import java.util.List;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.item.Item;
import com.hgames.core.item.misc.Key;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public final class DogsInARoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	public static final int MIN_SIDE_SIZE = 4;
	public static final int MAX_SIDE_SIZE = 8;

	private /* @Nullable */ Key<I> key;
	private /* @Nullable */ Coord doorStep;
	private /* @Nullable */ Coord keyPosition;
	private /* @Nullable */ List<IAnimate> monsters;

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.DOGS_IN_A_ROOM;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.DOGS_IN_A_ROOM;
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
		return SkeletalMapGenerator.DOGS_ROOM;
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

		if (key == null)
			key = new Key<I>(level.getIdentifier());

		doorStep = null;
		keyPosition = null;
		boolean placed = setKeyPosition(input, zone, doorLocation);
		if (!placed)
			return null;
		assert doorStep != null;
		assert keyPosition != null;

		final List<IAnimate> dogs = getMonsters(input, zone);
		if (dogs.isEmpty()) { assert false; return null; }
		final ILevelAddService<I, ?> addService = level.getAddService();
		final HPool pool = input.getPool();
		final IRNG stable = input.getStableRNG();
		/* Can monsters be put? */
		placed = addService.addAnimates(null, true, pool, stable, zone, dogs, true);
		if (!placed)
			return null;

		/*
		 * Alright we're good to go, nothing can stop us from now on. So let's continue
		 * with modifications.
		 */

		final LightLevelPlacement<I> placement = input.getPlacement();

		/* Put monsters */
		placed = addService.addAnimates(null, true, pool, stable, zone, dogs, false);
		if (!placed) { assert false; return null; }

		/* Put key */
		doorToLock.setKey(key);
		placed = placement.placeItem(keyPosition, key, false);
		if (!placed) { assert false; return null; }

		/* Put reward in zone */
		final Item reward = input.getItemGenerator().getReward(stable, level.getIdentifier());
		if (reward != null)
			placement.placeItem(zone, reward, false);

		assert doorStep != null;
		final IEventHandler<I, T> stepEffect = new DogsRoomDoorStepHandler<I, T>(doorStep);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(zone, true, false, stepEffect, null);
		result.addLockedDoor(doorLocation);
		if (Global.DEBUG)
			Global.infoLog(Tags.GENERATION, "Locked a door for a " + getSpecialRoomKind() + " room");
		result.addForbiddenZonePlacement(zone);

		return result;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

	/**
	 * @param input
	 * @return The monsters, initially at (0, 0)
	 */
	private List<IAnimate> getMonsters(SpecialRoomCreatorInput<I> input, Zone candidate) {
		if (monsters == null) {
			final IRNG stable = input.getStableRNG();
			final HMonstersFactory hatchery = input.getTitle().getHatchery();

			final int nb = 4 + stable.nextInt(3);
			assert 4 <= nb && nb <= 6;
			monsters = Lists.newArrayListWithExpectedSize(nb);
			for (int i = 0; i < nb; i++)
				monsters.add(hatchery.create(Team.MONSTERS, MKind.CHAOS_DOG, AIState.WANDERING));
		}
		/* Let them guard this zone */
		final int nb = monsters.size();
		for (int i = 0; i < nb; i++)
			monsters.get(i).getAI().setZone(candidate);
		return monsters;
	}

	/**
	 * The key is put right outside {@code zone}
	 * 
	 * @param zone
	 *            Where dogs are put
	 * @param doorLocation
	 *            zone's unique door
	 */
	private boolean setKeyPosition(SpecialRoomCreatorInput<I> input, Zone zone, Coord door) {
		final Level<I, ?> level = input.getLevel();

		assert doorStep == null;
		assert keyPosition == null;

		/* Let's find the doorstep */
		dirs: for (Direction dir : Direction.CARDINALS) {
			final Coord dneighbor = door.translate(dir);
			final IMapCell mc = level.getMapCellAt(dneighbor);
			if (mc == null) continue;
			switch (mc.getMapCellKind()) {
			case CHASM: case WALL: continue;
			case FLOOR: 
				if (!zone.contains(dneighbor)) {
					doorStep = dneighbor; 
					break dirs;
				}
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}

		if (doorStep == null) return false;

		final LightLevelPlacement<I> placement = input.getPlacement();

		final IRNG stable = input.getStableRNG();
		stable.shuffleInPlace(Directions.OUTWARDS);

		for (Direction out : Directions.OUTWARDS) {
			final Coord neighbor = doorStep.translate(out);
			if (zone.contains(neighbor))
				continue;
			final boolean placed = placement.placeItem(neighbor, key, true);
			if (placed) {
				keyPosition = neighbor;
				return true;
			}
		}

		/* Try at 'doorStep' exactly */
		if (placement.placeItem(doorStep, key, true)) {
			keyPosition = doorStep;
			return true;
		}
		else {
			assert keyPosition == null;
			return false;
		}
	}
}
