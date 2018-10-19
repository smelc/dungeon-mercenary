package com.hgames.core.attack.teleportation;

import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * Contrary to other teleporters, doors simply vanish.
 * 
 * @author smelC
 */
public class DoorTeleporter<I extends ILevelIdentifier, T> extends ThingTeleporter.FloorTeleporter<I, T, IDoor> {

	public DoorTeleporter(Game<I, T> game, Level<I, T> level, IAttackSolver<I, T> toPourInto) {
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
		if (level.getFovService().visibleByPlayersFOV(src))
			toPourInto.addInfo(messages.theDoorTeleportsInABlueHaze(src, true));
	}
}
