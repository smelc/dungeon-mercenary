package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.messages.IMessages;

/**
 * @author smelC
 */
public class ArmorSolver extends ItemSolver<IArmor> {

	protected final ArmorActionKind aak;

	public ArmorSolver(Game<?> game, IAnimateElement ae, IArmor item, ArmorActionKind aak) {
		super(game, ae, item);
		this.aak = aak;
	}

	@Override
	public RedrawNeeds solve() {
		switch (aak) {
		case DROP:
			return super.drop();
		case EQUIP:
			return equip();
		case UNEQUIP:
			return unequip();
		}
		throw Utils.newUnmatchedISE(aak);
	}

	protected RedrawNeeds equip() {
		/* What happens when 'equip' is chosen on an armor */
		final IMessages msgs = game.getGlobal().messages;

		final Inventory inventory = ae.getInventory();
		if (inventory == null) {
			/* Should not happen */
			game.writeInInfoPanel(msgs.youCannotEquip(item), null);
			return new RedrawNeeds(true, false, false, true);
		}

		final IArmor worn = inventory.getWornArmor();
		if (worn != null) {
			/* Need to remove the existing armor */
			final boolean unequipped = inventory.unequip(worn);
			if (!unequipped)
				Global.log(Tags.GAME, "Unexpected state in " + getClass().getSimpleName() + "#equip()");
		}

		final boolean equipped = inventory.equip(item);
		if (equipped)
			game.writeInInfoPanel(msgs.youPut(item), null);

		/*
		 * We need to redraw the map, because it is behind the inventory that is
		 * getting closed
		 */
		return new RedrawNeeds(true, true, false, false);
	}
}
