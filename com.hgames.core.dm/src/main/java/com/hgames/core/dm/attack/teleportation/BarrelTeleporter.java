package com.hgames.core.dm.attack.teleportation;

import com.hgames.core.dm.level.BarrelNCoord;

import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BarrelTeleporter extends ThingTeleporter.FloorTeleporter<BarrelKind> {

	public BarrelTeleporter(Game<?> game, Level<?> level, IAttackSolver toPourInto) {
		super(game, level, toPourInto);
	}

	@Override
	protected BarrelKind extractFromSourceFloor(IMapCell.Floor floor) {
		return floor.getBarrelKind();
	}

	@Override
	protected boolean solve0(Coord srcCoord, IMapCell.Floor src, BarrelKind bk, Coord destCoord) {
		if (placement.placeBarrel(null, destCoord, bk, false)) {
			src.removeBarrel();
			return true;
		} else
			return false;
	}

	@Override
	protected void addTeleportationInfo(Coord src, BarrelKind bk, Coord dest) {
		final IMessages messages = game.getMessages();
		if (Boolean.TRUE.equals(level.visibleByPlayersFOV(src)))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(true, new BarrelNCoord(bk, src)));
		if (Boolean.TRUE.equals(level.visibleByPlayersFOV(dest)))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(false, new BarrelNCoord(bk, dest)));
	}

}