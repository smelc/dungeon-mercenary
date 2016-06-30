package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.messages.IMessages;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class ArmorSolver<U> extends ItemSolver<U, IArmor> {

	protected final ArmorActionKind aak;

	public ArmorSolver(Game<U> game, IAnimateElement ae, IArmor item, ArmorActionKind aak) {
		super(game, ae, item);
		this.aak = aak;
	}

	@Override
	public void solve() {
		switch (aak) {
		case DROP: {
			/* This method closes all menus */
			drop();
			return;
		}
		case EQUIP: {
			/* This method does not affect menus. */
			equip();
			game.getMenusManager().closeAnyMenu();
			return;
		}
		case UNEQUIP: {
			/* This method closes all menus */
			unequip();
			return;
		}
		}
		throw Utils.newUnmatchedISE(aak);
	}

	@Override
	public void doThrow(Coord where) {
		Global.log(Tags.GAME, "Armors should not be thrown for the moment. This is a bug.", true);
	}

	/**
	 * This method does not affect menus.
	 */
	protected void equip() {
		/* What happens when 'equip' is chosen on an armor */
		final IMessages msgs = game.getGlobal().messages;

		final Inventory inventory = ae.getInventory();
		if (inventory == null) {
			/* Should not happen */
			game.writeInInfoPanel(msgs.youCannotEquip(item), null);
			return;
		}

		final IArmor worn = inventory.getWornArmor();
		if (worn != null) {
			/* Need to remove the existing armor */
			final boolean unequipped = inventory.unequip(worn);
			if (!unequipped)
				Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName() + "#equip()");
		}

		final InventoryEquipResult res = inventory.equip(item);
		if (res.equipped)
			game.writeInInfoPanel(msgs.youPut(item), null);
	}
}
