package com.hgames.core.dm.item.armor;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.InventoryEquipResult;
import com.hgames.core.dm.item.ItemSolver;
import com.hgames.core.dm.item.armor.Armor.ArmorActionKind;
import com.hgames.core.dm.messages.IMessages;

/**
 * @author smelC
 */
public class ArmorSolver<U> extends ItemSolver<U, Armor> {

	protected final ArmorActionKind aak;

	public ArmorSolver(Game<U> game, IAnimate ae, Armor item, ArmorActionKind aak,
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
		final IMessages msgs = game.getGlobal().messages;

		final Inventory inventory = ae.getInventory();
		if (inventory == null) {
			/* Should not happen */
			game.getMessageService().write(msgs.youCannotEquip(item));
			return;
		}

		final Armor worn = inventory.getWornArmor();
		if (worn != null) {
			/* Need to remove the existing armor */
			final boolean unequipped = inventory.unequip(worn);
			if (!unequipped)
				Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName() + "#equip()");
		}

		final InventoryEquipResult res = inventory.equip(item);
		if (res.equipped) {
			game.getMessageService().write(msgs.youPut(item));
			setConsumeTurn();
		}
	}
}
