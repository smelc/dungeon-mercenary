package com.hgames.gdx.closed.solvers;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryEquipResult;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingActionKind;
import com.hgames.core.item.ring.RingSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.game.IMessageService;

/**
 * @author smelC
 */
public class GdxRingSolver extends RingSolver<Color> {

	public GdxRingSolver(Game<Color> game, IAnimate ae, Ring item, RingActionKind action,
			boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, action, shouldSuggestPanelShortcut);
	}

	@Override
	protected void equip() {
		final IInventory inventory = ae.getInventory();
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		if (inventory.equip(item, true).equipped) {
			final InventoryEquipResult equip = inventory.equip(item, false);
			if (equip.equipped) {
				ms.write(msgs.youPutOnYourFinger(item, equip.rightHand));
				setConsumeTurn();
			} else
				ms.write(msgs.youCannotEquip(item));
			game.getMenusManager().closeAnyMenu();
		} else {
			/* Need to unequip a ring first */
			final IGameMenusManager mm = game.getMenusManager();
			mm.closeAnyMenu();
			mm.openUnequipMenu(ae, item);
		}
	}

}
