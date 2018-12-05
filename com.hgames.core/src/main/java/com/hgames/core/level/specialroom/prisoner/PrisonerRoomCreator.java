package com.hgames.core.level.specialroom.prisoner;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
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
import com.hgames.core.level.specialroom.statuesguardeditem.StatuesGuardedItemCreator;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.rng.ProbabilityTable;
import com.hgames.rhogue.zone.Zone;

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

		final IEventHandler<I, T> stepEffect = createEventHandler(zone);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(zone, true, false, stepEffect, null);
		final SpecialRoomCreator<I, T> successor = addKeyToLevel(input, result);
		if (successor != null)
			result.setNextCreator(successor);
		result.addLockedDoor(doorLocation);
		if (Global.DEBUG) {
			Global.infoLog(Tags.GENERATION, "Locked a door for a " + getSpecialRoomKind() + " room");
			Global.infoLog(Tags.GENERATION, "Prisoner is " + prisoner);
		}
		result.addForbiddenZonePlacement(zone);

		// for the "ambiance", place a table
		final HPool pool = input.getPool();
		final ArrayList<Coord> tableBuf = pool.obtainALC();
		try {
			final LightLevelPlacement<I> placement = input.getPlacement();
			placement.placeTableInRoomDry(zone, tableBuf, 2);
			if (!tableBuf.isEmpty())
				placement.placeTableCommit(tableBuf);
		} finally {
			pool.freeALC(tableBuf);
		}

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

	private IEventHandler<I, T> createEventHandler(Zone candidate) {
		return new NopEventHandlerExtension<I, T>(candidate);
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

	private static final class NopEventHandlerExtension<I extends ILevelIdentifier, T>
		extends IEventHandler.NopEventHandler<I, T> {

		private final Set<Coord> room;
		private boolean shouldBeRemoved = false;

		private static final long serialVersionUID = 2282358963771208347L;
	
		private NopEventHandlerExtension(Zone room) {
			this.room = new HashSet<Coord>(room.getAll(false));
		}
	
		@Override
		public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
			if (!ae.isPlayer()) return;
			if (shouldBeRemoved) return;
			if (!room.contains(cdest)) return;
			shouldBeRemoved = true;
			final IMessages msgs = game.getMessages();
			final IMessageService service = game.getMessageService();
			final Level<?, ?> level = ae.getLevel();
			if (level == null)
				assert false;
			else {
				final ILevelIdentifier id = level.getIdentifier();
				boolean wrote = false;
				switch (game.getTitle().getKind()) {
				case DM:
					break;
				case RVE:
					final RVELevelIdentifier rveID = (RVELevelIdentifier) id;
					switch (rveID.toDungeonKind()) {
					case UNDEAD_EASY:
					case UNDEAD_HARD:
						wrote = true;
						service.write(msgs.bundle_get("ally_prisoner_save_undead_level"));
						break;
					case EVIL:
					case GOBLINS:
					case KOBOLDS:
					case OGRES_N_TROLLS:
					case ORCS:
					case RATS:
						break;
					}
					break;
				}
				if (!wrote) {
					/* Default message */
					final String kstart = "ally_prisoner_save_";
					final IRNG detail = game.getDetailRNG();
					service.write(msgs.bundle_get(kstart + (detail.nextBoolean() ? "1" : "2")));
				}
			}
		}
	
		@Override
		public boolean shouldBeRemoved() {
			return shouldBeRemoved;
		}
	}

}
