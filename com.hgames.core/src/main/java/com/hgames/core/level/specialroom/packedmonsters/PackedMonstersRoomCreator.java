package com.hgames.core.level.specialroom.packedmonsters;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.TextNoteKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.placement.TextNotePlacement;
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
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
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
public final class PackedMonstersRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	private final boolean dogsOrSkeletons;

	private /* @Nullable */ Key<I> key;
	private /* @Nullable */ Coord doorStep;
	private /* @Nullable */ Coord keyPosition;
	private /* @Nullable */ List<Coord> potionsPositions;
	private /* @Nullable */ List<IAnimate> monsters;

	public static final int MIN_SIDE_SIZE = 4;
	public static final int MAX_SIDE_SIZE = 8;

	public PackedMonstersRoomCreator(QuestKind quest) {
		assert quest == QuestKind.DOGS_IN_A_ROOM
			|| quest == QuestKind.SKELETONS_IN_A_ROOM;
		this.dogsOrSkeletons = quest == QuestKind.DOGS_IN_A_ROOM;
	}

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.DOGS_IN_A_ROOM;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.PACKED_MONSTERS_ROOM;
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
		return SkeletalMapGenerator.PACKED_MONSTERS_ROOM;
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
		assert !dogsOrSkeletons || potionsPositions == null;
		if (potionsPositions != null) potionsPositions.clear();
		boolean placed = setKeyPosition(input, zone, doorLocation);
		if (!placed) return null;
		assert keyPosition != null;

		final List<IAnimate> ms = getMonsters(input, zone);
		if (ms.isEmpty()) { assert false; return null; }
		assert monsters != null && !monsters.isEmpty();
		final IRNG stable = input.getStableRNG();

		/* Can monsters be put? */
		placed = placeMonsters(input, zone, true);
		if (!placed) return null;

		if (!dogsOrSkeletons) {
			/* Potions must be done after key and monsters */
			placed = setPotionsPositions(input, zone);
			if (!placed) return null;
		}
		assert doorStep != null;
		assert dogsOrSkeletons || (potionsPositions != null && !potionsPositions.isEmpty());

		/*
		 * Alright we're good to go, nothing can stop us from now on. So let's continue
		 * with modifications.
		 */

		final LightLevelPlacement<I> placement = input.getPlacement();

		/* Put monsters */
		placed = placeMonsters(input, zone, false);
		if (!placed) { assert false; return null; }

		/* Put key */
		doorToLock.setKey(key);
		placed = placement.placeItem(keyPosition, key, false);
		if (!placed) { assert false; return null; }

		if (!dogsOrSkeletons) {
			/* Put potions */
			assert potionsPositions != null;
			final int nbi = potionsPositions.size();
			for (int i = 0; i < nbi; i++) {
				placed = placement.placeItem(potionsPositions.get(i), Potion.NEGATION, false);
				if (!placed) { assert false; return null; }
			}

			final Zone znote = placeTextNote(input, zone);
			if (znote != null) {
				/* Try to place a gravas with a skeleton, for ambiance matching the note */
				final List<Coord> all = znote.getAll(false);
				for (Coord c : stable.getRandomStartIterable(all)) {
					if (keyPosition.equals(c)) continue;
					if (potionsPositions.contains(c)) continue;
					if (placement.placeGravas(c, false)) {
						((IMapCell.Floor) level.getMapCellAt(c)).terrainOverride
						  = Tile.GRAVAS_SKELETON;
						break;
					}
				}
			}
		}

		/* Put reward in zone */
		final Item reward = input.getItemGenerator().getReward(stable, level.getIdentifier());
		if (reward != null) placement.placeItem(zone, reward, false);

		assert doorStep != null;
		final IEventHandler<I, T> stepEffect = new PackedMonstersRoomDoorStepHandler<I, T>(dogsOrSkeletons, doorStep);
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
		final int zsz = candidate.size();
		final MKind mkind = dogsOrSkeletons ? MKind.CHAOS_DOG : MKind.SKELETON;
		if (monsters == null) {
			final IRNG stable = input.getStableRNG();
			final HMonstersFactory hatchery = input.getTitle().getHatchery();

			final int nb = dogsOrSkeletons ? 4 + stable.nextInt(3) : zsz;
			assert !dogsOrSkeletons || 4 <= nb && nb <= 6;
			monsters = Lists.newArrayListWithExpectedSize(nb);
			for (int i = 0; i < nb; i++)
				monsters.add(hatchery.create(Team.MONSTERS, mkind, AIState.WANDERING));
		}
		else {
			/* Skeletons were created for a smaller room. Add missing ones */
			if (!dogsOrSkeletons) {
				final HMonstersFactory hatchery = input.getTitle().getHatchery();
				while (monsters.size() < zsz)
					monsters.add(hatchery.create(Team.MONSTERS, mkind, AIState.WANDERING));
			}
		}
		assert dogsOrSkeletons || zsz <= monsters.size();
		/* Let them guard this zone */
		final int nb = monsters.size();
		for (int i = 0; i < nb; i++)
			monsters.get(i).getAI().setZone(candidate);
		return monsters;
	}

	private boolean placeMonsters(SpecialRoomCreatorInput<I> input, Zone zone, boolean dry) {
		final Level<I, ?> level = input.getLevel();
		final ILevelAddService<I, ?> addService = level.getAddService();
		final HPool pool = input.getPool();
		final IRNG stable = input.getStableRNG();
		if (dogsOrSkeletons) {
			/* All monsters should be put */
			return addService.addAnimates(null, true, pool, stable, zone, monsters, dry);
		} else {
			/* It's fine if half of the monsters are put since we're totally
			 * filling the room.
			 */
			final int msz = monsters.size();
			final ArrayList<IAnimate> buf = pool.obtainALA();
			try {
				for (int i = 0; i < msz; i++) {
					final IAnimate monster = monsters.get(i);
					buf.add(monster);
					final boolean placed = addService.addAnimates(null, true, pool, stable,
							zone, buf, dry);
					if (!placed) {
						/* Did we place half the monsters ? */
						return (msz / 2) < i;
					}
					buf.clear();
				}
				return true;
			}
			finally {
				pool.freeALA(buf);
			}
		}
	}

	/** @return The zone where it was placed, or null if not placed */
	private /*@Nullable*/ Zone placeTextNote(SpecialRoomCreatorInput<I> input, Zone packed) {
		if (keyPosition == null) { assert false; return null; }

		final IRNG stable = input.getStableRNG();
		final HPool pool = input.getPool();
		final ArrayList<Coord> candidates = pool.obtainALC();
		try {
			final Dungeon dungeon = input.prepper.getDungeon();
			final Zone target = dungeon.findRoomOrCorridorContaining(keyPosition);
			if (target == null) { assert false; return null; }
			assert !target.equals(packed);

			candidates.addAll(target.getExternalBorder());
			stable.shuffleInPlace(candidates);

			final LightLevelPlacement<I> placement = input.getPlacement();
			final TextNotePlacement<I> tplacement = placement.getTextNotes();
			final TextNote tnote = TextNote.create(stable, TextNoteKind.PACKED_SKELETONS_ROOM, null);

			final boolean result = tplacement.placeInList(candidates, null, tnote, false);
			return result ? target : null;
		} finally {
			pool.freeALC(candidates);
		}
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

	private boolean setPotionsPositions(SpecialRoomCreatorInput<I> input, Zone packed) {
		assert keyPosition != null;
		if (potionsPositions == null) potionsPositions = Lists.newArrayList();
		else { assert potionsPositions.isEmpty(); potionsPositions.clear(); }
		final int nbPotions = Math.max(monsters.size() / 12, 1);
		assert 0 < nbPotions;

		final HPool pool = input.getPool();
		final ArrayList<Coord> candidates = pool.obtainALC();
		try {
			final Dungeon dungeon = input.prepper.getDungeon();
			final Zone target = dungeon.findRoomOrCorridorContaining(keyPosition);
			if (target == null) { assert false; return false; }
			assert !target.equals(packed);

			candidates.addAll(target.getAll(false));

			input.getStableRNG().shuffleInPlace(candidates);

			final LightLevelPlacement<I> placement = input.getPlacement();
			final int sz = candidates.size();
			int nbPlaced = 0;
			for (int i = 0; i < sz; i++) {
				final Coord c = candidates.get(i);
				if (c.equals(keyPosition)) continue;
				final boolean placed = placement.placeItem(c, null, true);
				if (placed) {
					nbPlaced++;
					potionsPositions.add(c);
					if (nbPlaced == nbPotions) return true;
				}
			}
			return false;
		} finally {
			pool.freeALC(candidates);
		}
	}
}
