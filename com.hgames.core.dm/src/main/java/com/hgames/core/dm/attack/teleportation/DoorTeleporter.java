package com.hgames.core.dm.attack.teleportation;

import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.floor.IDoor;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * Contrary to other teleporters, doors simply vanish.
 * 
 * @author smelC
 */
public class DoorTeleporter extends ThingTeleporter.FloorTeleporter<IDoor> {

	public DoorTeleporter(Game<?> game, Level<?> level, IAttackSolver toPourInto) {
		super(game, level, toPourInto);
	}

	@Override
	protected IDoor extractFromSourceFloor(IMapCell.Floor floor) {
		return floor.getDoor();
	}

	@Override
	protected boolean solve0(Coord srcCoord, IMapCell.Floor src, IDoor __, Coord destCoord) {
		src.removeDoor();
		/* So that data related to doors (or not) is updated: */
		level.set(srcCoord.x, srcCoord.y, src);
		return true;
	}

	@Override
	protected void addTeleportationInfo(Coord src, IDoor t, Coord dest) {
		final IMessages messages = game.getMessages();
		if (Boolean.TRUE.equals(level.visibleByPlayersFOV(src)))
			toPourInto.addInfo(messages.theDoorTeleportsInABlueHaze(true));
	}
}
