package com.hgames.core.attack.teleportation;

import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.BarrelNCoord;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BarrelTeleporter<T> extends ThingTeleporter.FloorTeleporter<T, BarrelKind> {

	public BarrelTeleporter(Game<T> game, Level<T> level, IAttackSolver toPourInto) {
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
		final ILevelFovService fov = level.getFovService();
		if (Boolean.TRUE.equals(fov.visibleByPlayersFOV(src)))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(true, new BarrelNCoord(bk, src)));
		if (Boolean.TRUE.equals(fov.visibleByPlayersFOV(dest)))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(false, new BarrelNCoord(bk, dest)));
	}

}