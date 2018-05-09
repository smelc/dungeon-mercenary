package com.hgames.core.attack.teleportation;

import com.hgames.core.ItemOrTrap;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class ItemTeleporter<I extends ILevelIdentifier, T> extends ThingTeleporter.FloorTeleporter<I, T, Item> {

	public ItemTeleporter(Game<I, T> game, Level<I, T> level, IAttackSolver toPourInto) {
		super(game, level, toPourInto);
	}

	@Override
	protected Item extractFromSourceFloor(IMapCell.Floor floor) {
		final ItemOrTrap iot = floor.getOnFloor();
		if (iot == null)
			return null;
		else
			return iot.isItem() ? (Item) iot : null;
	}

	@Override
	protected boolean solve0(Coord srcCoord, IMapCell.Floor src, Item t, Coord destCoord) {
		if (placement.placeItem(destCoord, t, false)) {
			src.remove(false, true, false);
			return true;
		} else
			return false;
	}

	@Override
	protected void addTeleportationInfo(Coord src, Item item, Coord dest) {
		final IMessages messages = game.getMessages();
		final ILevelFovService fov = level.getFovService();
		if (fov.visibleByPlayersFOV(src))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(true, new ItemNCoord(item, src)));
		if (fov.visibleByPlayersFOV(dest))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(false, new ItemNCoord(item, dest)));
	}

}