package com.hgames.core.dm.level.specialroom.assassincorridor;

import java.util.Set;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.core.dm.level.specialroom.SpecialRoomZoneRequest;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class AssassinCorridorCreator extends AbstractSpecialRoomCreator {

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.ASSASSIN_CORRIDOR;
	}

	@Override
	public SpecialRoomZoneRequest getSpecialZoneKind() {
		return SpecialRoomZoneRequest.CORRIDOR;
	}

	@Override
	protected int minRoomSize() {
		return 5;
	}

	@Override
	protected int maxRoomSize() {
		return 16;
	}

	@Override
	protected int getOccurencesBound() {
		return 1;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected /* @Nullable */ SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		if (!(candidate instanceof Rectangle))
			return null;
		final Rectangle r = (Rectangle) candidate;
		final Set<Coord> pathBetweenStairs = input.getPathBetweenStairs();
		if (Zones.intersects(candidate, pathBetweenStairs))
			return null;

		final Level<?> level = input.getLevel();

		for (Coord c : r) {
			if (!isAcceptable(level, c))
				return null;
		}

		final AssassinCorridorEventHandler handler = new AssassinCorridorEventHandler(r);
		final SpecialRoomCreatorResult result = new SpecialRoomCreatorResult(candidate, false, handler);
		return result;
	}

	private boolean isAcceptable(Level<?> level, Coord c) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) {
			assert false;
			return false;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			assert false;
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (floor.hasAttribute(fa)) {
					switch (fa) {
					case BARREL:
					case DOOR:
					case ITEM:
					case ON_FIRE:
					case TRAP:
						return false;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
