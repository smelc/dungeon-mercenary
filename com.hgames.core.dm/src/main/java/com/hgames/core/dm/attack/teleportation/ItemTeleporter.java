package com.hgames.core.dm.attack.teleportation;

import com.hgames.core.dm.item.ItemNCoord;
import com.hgames.core.dm.ItemOrTrap;
import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class ItemTeleporter extends ThingTeleporter.FloorTeleporter<Item> {

	public ItemTeleporter(Game<?> game, Level<?> level, IAttackSolver toPourInto) {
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
		if (Boolean.TRUE.equals(level.visibleByPlayersFOV(src)))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(true, new ItemNCoord(item, src)));
		if (Boolean.TRUE.equals(level.visibleByPlayersFOV(dest)))
			toPourInto.addInfo(messages.theThingTeleportsInABlueHaze(false, new ItemNCoord(item, dest)));
	}

}