package com.hgames.core.item.armor;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.armor.Armor.ArmorActionKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryEquipResult;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class ArmorSolver<I extends ILevelIdentifier, U> extends ItemSolver<I, U, Armor> {

	protected final ArmorActionKind aak;

	public ArmorSolver(Game<I, U> game, IAnimate ae, Armor item, ArmorActionKind aak,
			boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, shouldSuggestPanelShortcut);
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

	/**
	 * This method does not affect menus.
	 */
	protected void equip() {
		/* What happens when 'equip' is chosen on an armor */
		final IMessages msgs = game.getMessages();

		final IInventory inventory = ae.getInventory();
		if (inventory == null) {
			/* Should not happen */
			game.getMessageService().write(msgs.youCannotEquip(ae, item));
			return;
		}

		final Armor worn = inventory.getWornArmor();
		if (worn != null) {
			/* Need to remove the existing armor */
			final boolean unequipped = inventory.unequip(worn);
			if (!unequipped)
				Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName() + "#equip()");
		}

		final InventoryEquipResult res = inventory.equip(item, false);
		if (res.equipped) {
			/* No Coord given, we want the message to be big */
			game.getMessageService().write(msgs.youPut(item));
			setConsumeTurn();
		}
	}
}
