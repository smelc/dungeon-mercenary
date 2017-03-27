package com.hgames.core.dm.level.specialroom.treasurechoiceroom;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.item.IItemGenerator;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.IEventHandler;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.core.dm.pool.HPool;
import com.hgames.rhogue.zone.DirectionsZone;
import com.hgames.rhogue.zone.Zones;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class TreasureChoiceRoomCreator extends AbstractSpecialRoomCreator {

	@Override
	public int minRoomSize() {
		return 9;
	}

	@Override
	public int maxRoomSize() {
		return 24;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.TREASURE_CHOICE_ROOM;
	}

	@Override
	protected int getOccurencesBound() {
		return Level.MAX_DEPTH / 2;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		final RNG stable = input.getStableRNG();
		final List<DirectionsZone> centers = findItemsZones(stable, input.getPool(), input.getLevel(),
				candidate);
		if (centers == null) {
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Could not place a " + getSpecialRoomKind() + " zone");
			return null;
		}
		final int nbz = centers.size();
		final Level<?> level = input.getLevel();
		final LightLevelPlacement placement = input.getPlacement();
		final IItemGenerator iig = input.getItemGenerator();
		final Set<Coord> ccenters = new HashSet<Coord>(nbz);
		for (int i = 0; i < nbz; i++) {
			final boolean fst = i == 0;
			final Item item = fst ? input.getItem(false, true) : iig.getRandom(stable, level.depth);
			final Coord c = centers.get(i).getCenter();
			ccenters.add(c);
			final boolean placed = placement.placeItem(c, item, false);
			/* Effectively remove item */
			if (placed && fst)
				input.getItem(false, false);
		}
		final IEventHandler handler = new TreasureChoiceRoomStepEffect(ccenters);
		final SpecialRoomCreatorResult result = new SpecialRoomCreatorResult(candidate, handler);
		result.addRedCarpetZones(centers);
		return result;
	}

	private /* @Nullable */ List<DirectionsZone> findItemsZones(RNG stable, HPool pool, Level<?> level,
			Zone candidate) {
		final Direction[] dirs = new Direction[3];
		fillWithAllExceptOne(stable, dirs, Direction.DIAGONALS);
		List<DirectionsZone> result = findItemsZones0(pool, level, candidate, dirs);
		if (!acceptableItemsZones(result)) {
			fillWithAllExceptOne(stable, dirs, Direction.CARDINALS);
			result = findItemsZones0(pool, level, candidate, dirs);
		}
		return acceptableItemsZones(result) ? result : null;
	}

	private /* @Nullable */ List<DirectionsZone> findItemsZones0(HPool pool, Level<?> level, Zone candidate,
			Direction[] dirs) {
		final List<DirectionsZone> result = new ArrayList<DirectionsZone>();
		final HashSet<Coord> buffer = pool.obtainSC();
		try {
			nextDir: for (Direction dir : dirs) {
				final Set<Coord> corner = Zones.getCorner(candidate, dir, buffer);
				for (Coord inCorner : corner) {
					if (!acceptableCenter(level, inCorner))
						continue;
					final DirectionsZone zone = circleAroundItem(level, inCorner);
					if (zone != null && !Zones.anyIntersectsWith(result, zone)) {
						result.add(zone);
						continue nextDir;
					}
				}
			}
		} finally {
			pool.freeSC(buffer);
		}
		return result;
	}

	private static DirectionsZone circleAroundItem(Level<?> level, Coord inCorner) {
		final EnumSet<Direction> dirs = EnumSet.noneOf(Direction.class);
		for (Direction out : Direction.OUTWARDS) {
			final Coord c = inCorner.translate(out);
			final IMapCell mc = level.getMapCellAt(c.x, c.y);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAnyAttribute() || floor.getLiquidOrPlant() != null)
					continue;
				dirs.add(out);
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		return dirs.size() <= 2 ? null : new DirectionsZone(inCorner, dirs, false);
	}

	private static boolean acceptableCenter(Level<?> level, Coord inCorner) {
		for (Direction dir : Direction.CARDINALS) {
			final IMapCell mc = level.getMapCellAt(inCorner.x + dir.deltaX, inCorner.y + dir.deltaY);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.DOOR))
					return false;
				continue;
			}
		}
		return true;
	}

	private static boolean acceptableItemsZones(List<? extends Zone> zones) {
		return zones != null && 2 <= zones.size();
	}

	private static void fillWithAllExceptOne(RNG stable, Direction[] buf, Direction[] avail) {
		assert avail.length - buf.length == 1;
		final int skipped = stable.nextInt(avail.length);
		for (int i = 0; i < avail.length; i++) {
			if (i < skipped)
				buf[i] = avail[i];
			else if (i == skipped)
				continue;
			else
				buf[i - 1] = avail[i];
		}
		assert !Utils.hasNull(buf);
	}
}
