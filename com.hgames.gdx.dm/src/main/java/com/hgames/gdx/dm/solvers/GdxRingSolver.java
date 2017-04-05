package com.hgames.gdx.dm.solvers;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.IGameMenusManager;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.InventoryEquipResult;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.ring.RingActionKind;
import com.hgames.core.dm.item.ring.RingSolver;
import com.hgames.core.dm.messages.IMessages;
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
		final Inventory inventory = ae.getInventory();
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		if (inventory.canEquipRing()) {
			final InventoryEquipResult equip = inventory.equip(item);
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
