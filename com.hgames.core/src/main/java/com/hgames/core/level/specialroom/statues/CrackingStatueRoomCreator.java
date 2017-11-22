package com.hgames.core.level.specialroom.statues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.level.specialroom.SpecialRoomZoneRequest;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * The implementation of {@link SpecialRoomCreator} that puts a single statue in
 * a room, and triggers to make it crack.
 * 
 * @author smelC
 */
public class CrackingStatueRoomCreator<T> extends AbstractSpecialRoomCreator<T> {

	/** The animate to put in the statue. Do not access me directly. */
	private /* @Nullable */ IAnimate animate;

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.CRACKING_STATUE;
	}

	@Override
	public SpecialRoomZoneRequest getSpecialZoneKind() {
		return SpecialRoomZoneRequest.CLASSICAL;
	}

	@Override
	protected int minRoomSize() {
		return 9;
	}

	@Override
	protected int maxRoomSize() {
		return Integer.MAX_VALUE;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected /* @Nullable */ SpecialRoomCreatorResult<T> create(SpecialRoomCreatorInput input, Zone candidate) {
		final IAnimate petrified = getStatueAnimate(input);
		if (petrified == null)
			/* Cannot do */
			return null;
		final HPool pool = input.getPool();
		final LightLevelPlacement placement = input.getPlacement();
		final RNG stable = input.getStableRNG();
		final Statue statue = Statue.createCrackingStatue(stable, petrified);
		final ArrayList<Coord> internalBorder = pool.obtainALC();
		try {
			/* Statues are placed on the border of a Zone */
			internalBorder.addAll(candidate.getInternalBorder());
			stable.shuffleInPlace(internalBorder);
			final int sz = internalBorder.size();
			for (int i = 0; i < sz; i++) {
				final Coord coord = internalBorder.get(i);
				final boolean done = placement.placeStatue(coord, statue, false);
				if (done) {
					final IEventHandler<T> eventHandler = createEventHandler(input, candidate, coord, statue);
					return new SpecialRoomCreatorResult<T>(candidate, true, eventHandler);
				}
			}
			/* Couldn't find an adequate spot */
			return null;
		} finally {
			pool.freeALC(internalBorder);
		}
	}

	/**
	 * @param coord
	 * @param statue
	 * @return The event handler to make {@code statue} crack when walking nearby.
	 */
	private IEventHandler<T> createEventHandler(SpecialRoomCreatorInput input, Zone chosen, Coord coord,
			Statue statue) {
		final Level<?> level = input.getLevel();
		final Iterator<Coord> square = new SquidIterators.CenteredSquare(level.getWidth(), level.getHeight(), coord, 2);
		List<Coord> dist1 = null;
		List<Coord> dist2 = null;
		while (square.hasNext()) {
			final Coord next = square.next();
			if (coord.equals(next))
				continue;
			if (!acceptableCrackTrigger(chosen, level, next))
				continue;
			final double dist = coord.distance(next);
			if (dist <= 1) {
				if (dist1 == null)
					dist1 = new ArrayList<Coord>(4);
				dist1.add(next);
			} else {
				assert dist <= 2;
				if (dist2 == null)
					dist2 = new ArrayList<Coord>(16);
				dist2.add(next);
			}
		}
		if (dist1 == null && dist2 == null)
			return null;
		assert !dist1.isEmpty() || !dist2.isEmpty() : "Lazy allocation failed";
		return new CrackStatueEventHandler<T>(coord, dist1, dist2);
	}

	private boolean acceptableCrackTrigger(Zone chosen, Level<?> level, Coord c) {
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
				case BARREL:
				case ITEM:
					/* Acceptable */
					break;
				case DOOR:
				case ON_FIRE:
				case TRAP:
					if (floor.hasAttribute(fa))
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

	private IAnimate getStatueAnimate(SpecialRoomCreatorInput input) {
		if (animate == null) {
			final HMonstersGenerator hmg = input.getMonstersGenerator();
			final Level<?> level = input.getLevel();
			final int depth = getDepthToPickMonsterFrom(input.getStableRNG(), level.depth);
			final IMonstersGenerator<MKind, IAnimate> mgen = hmg.getDepthSpecificGenerator(depth, true);
			final int nbm = 12; // To have some variance, and avoid the "must" monsters at the beginning
			final HPool pool = input.getPool();
			final RNG stable = input.getStableRNG();
			final ArrayList<IAnimate> monsters = pool.obtainALA();
			try {
				mgen.generate(input.getMonstersFactory(), stable, monsters, nbm);
				if (!monsters.isEmpty())
					animate = stable.getRandomElement(monsters);
			} finally {
				pool.freeALA(monsters);
			}
		}
		return animate;
	}

	private int getDepthToPickMonsterFrom(RNG stable, int depth) {
		/* depth, depth+1, depth+2, depth+3 */
		return stable.between(depth, Math.min(depth + 4, Level.MAX_DEPTH + 1));
	}

}
