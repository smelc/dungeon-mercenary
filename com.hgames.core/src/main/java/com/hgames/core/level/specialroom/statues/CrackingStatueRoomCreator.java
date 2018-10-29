package com.hgames.core.level.specialroom.statues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.PetrifiedAllyTextNote;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.placement.StatuePlacement;
import com.hgames.core.level.placement.TextNotePlacement;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The implementation of {@link SpecialRoomCreator} that puts a single statue in
 * a room, and triggers to make it crack.
 * 
 * @author smelC
 * @see CrackStatueEventHandler
 */
public class CrackingStatueRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	private final CrackingRoomKind crk;

	/** The {@link TextNote} to put, if any */
	private /* @Nullable */ TextNote textNote;

	/** The animate to put in the statue. Do not access me directly. */
	private /* @Nullable */ IAnimate animate;

	/**
	 * @param crk
	 *            The kind of room to generate.
	 */
	private CrackingStatueRoomCreator(CrackingRoomKind crk) {
		this.crk = crk;
	}

	/**
	 * @param qk
	 *            The quest to honor
	 */
	public static <I extends ILevelIdentifier, T> /* @Nullable */ CrackingStatueRoomCreator<I, T> create(QuestKind qk) {
		for (CrackingRoomKind crk : CrackingRoomKind.values()) {
			if (crk.toQuestKind() == qk)
				return new CrackingStatueRoomCreator<I, T>(crk);
		}
		/* Should not happen */
		return null;
	}

	@Override
	public QuestKind getQuestKind() {
		return crk.toQuestKind();
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.CRACKING_STATUE;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int priority() {
		return Integer.MAX_VALUE;
	}

	@Override
	public int getRoomGeneratorIdentifier(I depth) {
		return -1;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return false;
	}

	@Override
	public int minRoomSize() {
		return 9;
	}

	@Override
	public int maxRoomSize() {
		return Integer.MAX_VALUE;
	}

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		Boolean crackEasily = null;
		switch (crk) {
		case CRACKING_MONSTER:
		case PETRIFIED_GARGOYLE:
			assert callIdx == 0;
			/* Statue may crack when walking nearby */
			crackEasily = Boolean.TRUE;
			break;
		case PETRIFIED_ALLY:
			assert Ints.inInterval(0, callIdx, 1);
			if (callIdx == 1)
				/* Generate negation potion and parchment */
				return petrifiedAllySecondResult(input, candidate);
			/* Ally should be freed by throwing a negation potion on it */
			crackEasily = Boolean.FALSE;
			break;
		}
		if (crackEasily == null)
			throw Exceptions.newUnmatchedISE(crk);

		final IRNG stable = input.getStableRNG();
		final HPool pool = input.getPool();

		final boolean book = true;
		final boolean acceptRandomItems = true;

		switch (crk) {
		case CRACKING_MONSTER:
		case PETRIFIED_ALLY: {
			final IAnimate petrified = getStatueAnimate(input);
			if (petrified == null)
				/* Cannot do */
				return null;
			final LightLevelPlacement<I> placement = input.getPlacement();
			final Statue statue = Statue.createStatue(stable, petrified, crackEasily.booleanValue());
			final ArrayList<Coord> internalBorder = pool.obtainALC();
			try {
				/* Statues are placed on the border of a Zone */
				internalBorder.addAll(candidate.getInternalBorder());
				stable.shuffleInPlace(internalBorder);
				final int sz = internalBorder.size();
				for (int i = 0; i < sz; i++) {
					final Coord coord = internalBorder.get(i);
					final boolean done = placement.getStatues().place(coord, statue, false);
					if (done) {
						if (Global.DEBUG)
							Global.infoLog(Tags.QUESTS, "Placed " + statue.getAnimate().getMonsterKind() + " statue at "
									+ statue.toCoord() + " for " + crk);
						IEventHandler<I, T> eventHandler = null;
						boolean needAnotherRoom = false;
						switch (crk) {
						case CRACKING_MONSTER:
							/* Handler to make the statue crack when nearby */
							eventHandler = createCrackingMonsterEventHandler(input, candidate, coord, statue);
							break;
						case PETRIFIED_ALLY:
							needAnotherRoom = true;
							break;
						case PETRIFIED_GARGOYLE:
							assert false;
							return null;
						}
						return new SpecialRoomCreatorResult<I, T>(candidate, book, acceptRandomItems, eventHandler,
								needAnotherRoom ? this : null);
					}
				}
				/* Couldn't find an adequate spot */
				return null;
			} finally {
				pool.freeALC(internalBorder);
			}
			/* Unreachable */
		}
		case PETRIFIED_GARGOYLE:
			/* Statues are placed in the middle of a Zone */
			final int nbs = stable.between(1, 4);
			assert 1 <= nbs && nbs <= 3;
			if (candidate.size() < nbs * 2)
				return null;
			final Zone inside = candidate.shrink();
			if (inside.size() < nbs)
				return null;
			final List<Statue> statues = new ArrayList<Statue>();
			for (int i = 0; i < nbs; i++)
				statues.add(Statue.createCrackingStatue(stable, createGargoyle(input)));
			final StatuePlacement<I> splacement = input.getPlacement().getStatues();
			final ArrayList<Coord> coords = pool.obtainALC();
			/* So that statues can be adjacent */
			splacement.addAllowedNeighbor(WallKind.STATUE);
			try {
				coords.addAll(inside.getAll(false));
				stable.shuffleInPlace(coords);
				final int nbc = coords.size();
				for (int i = 0; i < nbc; i++) {
					assert 1 <= nbs && nbs <= 3;
					final Coord coord = coords.get(i);
					if (!canPlaceStatues(stable, splacement, coords, coord, statues))
						continue;
					for (int j = 0; j < nbs; j++) {
						final Statue statue = statues.get(j);
						final boolean done = splacement.place(statue.toCoord(), statue, false);
						assert done;
						if (Global.DEBUG)
							Global.infoLog(Tags.QUESTS, "Generated statue containing "
									+ statue.getAnimate().getMonsterKind() + " at " + statue.toCoord() + " for " + crk);
					}
					final List<Coord> scoords = new ArrayList<Coord>(nbs);
					for (int j = 0; j < nbs; j++)
						scoords.add(statues.get(j).toCoord());
					assert scoords.size() == nbs;
					final IEventHandler<I, T> eventHandler = new CrackStatueEventHandler<I, T>(scoords, null,
							candidate.getAll(true));
					if (Global.DEBUG)
						Global.infoLog(Tags.GENERATION,
								"Placed " + nbs + " gargoyle" + (nbs == 1 ? "" : "s") + " at " + scoords);
					/* Success */
					return new SpecialRoomCreatorResult<I, T>(candidate, book, acceptRandomItems, eventHandler, null);
				}
				/* Failure */
				return null;
			} finally {
				pool.freeALC(coords);
				splacement.clearAllowedNeighbors();
			}
		}
		throw Exceptions.newUnmatchedISE(crk);
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		switch (crk) {
		case CRACKING_MONSTER:
		case PETRIFIED_GARGOYLE:
			assert false;
			return false;
		case PETRIFIED_ALLY:
			/* We don't put a parchment, it's okay */
			assert failingSuccessor instanceof CrackingStatueRoomCreator;
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, getClass().getSimpleName() + " (" + crk + ") handle failures of "
						+ failingSuccessor.getClass().getSimpleName() + " by doing nothing, so no hint parchment.");
			return true;
		}
		throw Exceptions.newUnmatchedISE(crk);
	}

	/*
	 * This method has no 'dry' parameter because it was requiring to not shuffle
	 * Directions.OUTWARDS upon the non-dry call. Reshuffling had the unwanted
	 * effect that it sometimes made the non-dry call fail (apparently the order in
	 * which positions are tried matters); hence I preferred to move away from this
	 * solution.
	 */
	private boolean canPlaceStatues(IRNG stable, StatuePlacement<I> placement, ArrayList<Coord> zone, Coord coord,
			List<Statue> statues) {
		final int nbs = statues.size();
		if (nbs == 0) {
			assert false;
			return false;
		}
		stable.shuffleInPlace(Directions.OUTWARDS);
		/*
		 * else reuse data of non-dry call, it seems to matter since otherwise I
		 * (rarely) observe an assertion failure ('assert done') in the caller.
		 */
		int placeds = 0;
		for (int i = 0, j = 0; i < nbs && j < Directions.OUTWARDS.length && placeds < nbs;) {
			final Direction dir = i == 0 ? Direction.NONE : Directions.OUTWARDS[j];
			final Coord neighbor = coord.translate(dir);
			if (!zone.contains(neighbor)) {
				assert 0 < i;
				j++;
				continue;
			}
			final Statue statue = statues.get(i);
			if (!placement.place(neighbor, statue, true)) {
				if (i == 0) {
					/* Cannot place the first statue, we'll never succeed */
					return false;
				}
				j++;
				continue;
			}
			j++;
			i++;
			/* To record the location */
			statue.setCoord(neighbor);
			placeds++;
		}
		assert placeds <= nbs;
		final boolean result = placeds == nbs;
		return result;
	}

	private /* @Nullable */ SpecialRoomCreatorResult<I, T> petrifiedAllySecondResult(SpecialRoomCreatorInput<I> input,
			Zone candidate) {
		assert crk == CrackingRoomKind.PETRIFIED_ALLY;
		assert animate != null;
		if (animate == null)
			return null;

		final TextNotePlacement<I> placement = input.getPlacement().getTextNotes();
		final IRNG stable = input.getStableRNG();
		if (textNote == null)
			textNote = TextNote.create(stable, new PetrifiedAllyTextNote(animate.getMonsterKind()), null);
		/* Dry trial */
		boolean placed = placement.placeInZone(candidate, textNote, true);
		if (!placed)
			return null;
		/* Do it. We should be able to finish successfully now. */
		placed = placement.placeInZone(candidate, textNote, false);
		if (Global.DEBUG)
			Global.infoLog(Tags.GENERATION, "Placed text note: " + textNote + " in zone: " + candidate);
		assert placed;
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, false,
				/* whatever */ false, null, null);
		result.addItemToPutRandomlyInLevel(Potion.NEGATION);
		return result;
	}

	/**
	 * @param coord
	 * @param statue
	 * @return The event handler to make {@code statue} crack when walking nearby.
	 */
	private IEventHandler<I, T> createCrackingMonsterEventHandler(SpecialRoomCreatorInput<I> input, Zone chosen,
			Coord coord, Statue statue) {
		assert crk == CrackingRoomKind.CRACKING_MONSTER;
		final Level<?, ?> level = input.getLevel();
		final Iterator<Coord> square = new SquidIterators.CenteredSquare(level.getWidth(), level.getHeight(), coord, 2);
		List<Coord> dist1 = null;
		List<Coord> dist2 = null;
		while (square.hasNext()) {
			final Coord next = square.next();
			if (coord.equals(next))
				continue;
			if (!acceptableCrackTrigger(chosen, level, next))
				continue;
			if (coord.isAdjacent(next)) {
				if (dist1 == null)
					dist1 = new ArrayList<Coord>(4);
				dist1.add(next);
			} else {
				if (dist2 == null)
					dist2 = new ArrayList<Coord>(16);
				dist2.add(next);
			}
		}
		if (dist1 == null && dist2 == null)
			return null;
		assert !dist1.isEmpty() || !dist2.isEmpty() : "Lazy allocation failed";
		return new CrackStatueEventHandler<I, T>(Lists.newSingletonArrayList(coord), dist1, dist2);
	}

	private boolean acceptableCrackTrigger(Zone chosen, Level<?, ?> level, Coord c) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			if (!chosen.contains(c))
				return false;
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				switch (fa) {
				case BARREL: case DECAL: case ITEM: case PASSIVE_TRAP:
					/* Acceptable */
					break;
				case DOOR: case ON_FIRE: case TRAP:
					if (floor.hasAttribute(fa))
						/* Unacceptable */
						return false;
					break;
				}
			}
			final FloorTerrain terrain = floor.getLiquidOrPlant();
			if (terrain != null) {
				switch (terrain.kind) {
				case BENCH:
				case DEEP_WATER:
				case LAVA:
				case SHALLOW_WATER:
				case TOMB:
					return false;
				case CHASM_NEIGHBOR:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
				case MUD:
					/* Acceptable */
					break;
				}
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private /* @Nullable */ IAnimate getStatueAnimate(SpecialRoomCreatorInput<I> input) {
		if (animate == null) {
			final HMonstersFactory mf = input.getMonstersFactory();
			final IRNG stable = input.getStableRNG();
			switch (crk) {
			case CRACKING_MONSTER:
				final HMonstersGenerator<I> hmg = input.getMonstersGenerator();
				final Level<I, ?> level = input.getLevel();
				final I depth = getDepthToPickMonsterFrom(input.getTitle(), input.getStableRNG(),
						level.getIdentifier());
				final IMonstersGenerator<MKind, IAnimate> mgen = hmg.getDepthSpecificGenerator(
						input.getItemGenerator(), stable, depth, true);
				final int nbm = 12; // To have some variance, and avoid the "must" monsters at the beginning
				final HPool pool = input.getPool();
				final ArrayList<IAnimate> monsters = pool.obtainALA();
				try {
					mgen.generate(mf, stable, monsters, nbm);
					if (!monsters.isEmpty())
						animate = stable.getRandomElement(monsters);
				} finally {
					pool.freeALA(monsters);
				}
				break;
			case PETRIFIED_ALLY:
				final MKind mk = MKind.getRandomByDefaultAlly(stable);
				if (mk == null)
					return null;
				assert mk.getDefaultTeam() == Team.PLAYER_ALLIES;
				animate = mf.create(Team.PLAYER_ALLIES, mk, AIState.WANDERING);
				assert animate.getTeam() == Team.PLAYER_ALLIES;
				break;
			case PETRIFIED_GARGOYLE:
				assert false;
				animate = createGargoyle(input);
				break;
			}
			assert animate != null;
		}
		return animate;
	}

	@SuppressWarnings("unchecked")
	private I getDepthToPickMonsterFrom(HTitle<I> title, IRNG stable, I depth_) {
		switch (title.getKind()) {
		case DM:
			final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
			/* depth, depth+1, depth+2, depth+3 */
			final int chosen = stable.between(depth, Math.min(depth + 4, DMTitle.MAX_DEPTH + 1));
			final IntegerLevelIdentifier chosenID = IntegerLevelIdentifier.get(Integer.valueOf(chosen));
			return (I) chosenID;
		case RVE:
			final RVELevelIdentifier level = (RVELevelIdentifier) depth_;
			return (I) level.getMoreDifficult();
		}
		throw Utils.newUnmatchedTitle(title);
	}

	private IAnimate createGargoyle(SpecialRoomCreatorInput<I> input) {
		final HMonstersFactory mf = input.getMonstersFactory();
		return mf.create(Team.MONSTERS, MKind.GARGOYLE, AIState.WANDERING);
	}

	/**
	 * @author smelC
	 */
	private static enum CrackingRoomKind {
		/** Kind for when a monster is petrified in a statue */
		CRACKING_MONSTER,
		/**
		 * Kind for when an ally is petrified in a statue, possibly with a
		 * {@link TextNote} giving a hint.
		 */
		PETRIFIED_ALLY,
		/**
		 * Kind for when 1 to 3 gargoyles are petrified in a room, and the whole room is
		 * a cracking trigger.
		 */
		PETRIFIED_GARGOYLE;

		protected QuestKind toQuestKind() {
			switch (this) {
			case CRACKING_MONSTER:
				return QuestKind.CRACKING_STATUE;
			case PETRIFIED_ALLY:
				return QuestKind.PETRIFIED_ALLY;
			case PETRIFIED_GARGOYLE:
				return QuestKind.PETRIFIED_GARGOYLES;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}
}
