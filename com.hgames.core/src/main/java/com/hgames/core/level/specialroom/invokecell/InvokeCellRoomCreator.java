package com.hgames.core.level.specialroom.invokecell;

import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * Room creator that creates a cell which spawns an animate when a player lefts it.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class InvokeCellRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.INVOKE_EVIL_CELL;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.INVOKE_EVIL_CELL;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int minRoomSize() {
		return 9;
	}

	@Override
	public int maxRoomSize() {
		return 128;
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
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		assert callIdx == 0;
		final Level<I, ?> level = input.getLevel();
		final Coord center = candidate.getCenter();
		/* Check */
		if (!AbstractSpecialRoomCreator.acceptableAnimateApparitionCell(level.getMapCellAt(center), true))
			return null;
		/* Commit */
		install(input, center);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, true,
				new InvokeEventHandler<I, T>(center), null);
		return result;
	}

	private void install(SpecialRoomCreatorInput<I> input, Coord coord) {
		final Level<I, ?> level = input.getLevel();
		final IMapCell cmc = level.getMapCellAt(coord);
		if (cmc == null) { assert false; return; }
		switch (cmc.getMapCellKind()) {
		case CHASM: case WALL: assert false; return;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) cmc;
			floor.decal = Tile.DECAL_0;
			return;
		}
		throw Utils.newUnmatchedMapCellKind(cmc);
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

}
