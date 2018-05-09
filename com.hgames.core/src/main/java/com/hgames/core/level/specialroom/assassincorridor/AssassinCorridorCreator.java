package com.hgames.core.level.specialroom.assassincorridor;

import java.util.Set;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.level.Level;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidmath.Coord;

/**
 * Implememtation of the {@link QuestKind#ASSASSIN_CORRIDOR} quest.
 * 
 * @author smelC
 */
public final class AssassinCorridorCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.ASSASSIN_CORRIDOR;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return false;
	}

	@Override
	public final QuestKind getQuestKind() {
		return QuestKind.ASSASSIN_CORRIDOR;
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
		return 5;
	}

	@Override
	public int maxRoomSize() {
		return 16;
	}

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		assert callIdx == 0;
		if (!(candidate instanceof Rectangle))
			return null;
		final Rectangle rectangle = (Rectangle) candidate;
		final Set<Coord> pathBetweenStairs = input.getPathBetweenStairs();
		if (Zones.intersects(candidate, pathBetweenStairs))
			return null;

		final Level<?, ?> level = input.getLevel();

		for (Coord c : rectangle) {
			if (!isMemberOfCorridorAcceptable(level, c))
				return null;
		}

		final AssassinCorridorEventHandler<I, T> handler = new AssassinCorridorEventHandler<I, T>(rectangle);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, true, handler,
				null);
		return result;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

	private boolean isMemberOfCorridorAcceptable(Level<?, ?> level, Coord c) {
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
					case ON_FIRE:
					case TRAP:
						/* Don't mix things up */
						return false;
					case ITEM:
					case PASSIVE_TRAP:
						/* Those are okay */
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
