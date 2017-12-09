package com.hgames.core.attack.teleportation;

import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * Contrary to other teleporters, doors simply vanish.
 * 
 * @author smelC
 */
public class DoorTeleporter<T> extends ThingTeleporter.FloorTeleporter<T, IDoor> {

	public DoorTeleporter(Game<T> game, Level<T> level, IAttackSolver toPourInto) {
		super(game, level, toPourInto);
	}

	@Override
	protected IDoor extractFromSourceFloor(IMapCell.Floor floor) {
		return floor.getDoor();
	}

	@Override
	protected boolean solve0(Coord srcCoord, IMapCell.Floor src, IDoor __, Coord destCoord) {
		level.destroy(game.getDetailRNG(), DestroyKind.DOOR, srcCoord.x, srcCoord.y, null);
		return true;
	}

	@Override
	protected void addTeleportationInfo(Coord src, IDoor t, Coord dest) {
		final IMessages messages = game.getMessages();
		if (Boolean.TRUE.equals(level.getFovService().visibleByPlayersFOV(src)))
			toPourInto.addInfo(messages.theDoorTeleportsInABlueHaze(true));
	}
}
