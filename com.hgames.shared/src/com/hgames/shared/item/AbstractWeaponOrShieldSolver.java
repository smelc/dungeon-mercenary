package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Utils;
import com.hgames.shared.item.IWeapon.WeaponOrShieldActionKind;
import com.hgames.shared.messages.IMessages;

/**
 * What happens when an action is done with a {@link IWeapon} or {@link Shield}
 * from the inventory.
 * 
 * @author Clément Hurlin
 */
public abstract class AbstractWeaponOrShieldSolver extends ItemSolver<Item> {

	protected final WeaponOrShieldActionKind wak;

	/**
	 * @param game
	 * @param item
	 *            A shield or a weapon.
	 * @param wak
	 */
	protected AbstractWeaponOrShieldSolver(Game<?> game, Item item, WeaponOrShieldActionKind wak) {
		super(game, game.getPlayers(true).get(0), item);
		this.wak = wak;
	}

	public final RedrawNeeds solve() {
		switch (wak) {
		case WIELD:
			return wield();
		case UNEQUIP: {
			final IMessages msgs = game.getGlobal().messages;
			final Inventory inventory = ae.getInventory();
			if (inventory == null) {
				game.writeInInfoPanel(msgs.youCannotUnequip(item), null);
				return new RedrawNeeds(true, false, false, true);
			}
			final boolean unequipped = inventory.unequip(item);
			if (unequipped)
				game.writeInInfoPanel(msgs.youUnequip(item), null);
			else
				game.writeInInfoPanel(msgs.youCannotUnequip(item), null);
			return new RedrawNeeds(true, false, false, true);
		}
		case DROP:
			return drop();
		// case THROW:
		// throw Utils.newImplementMeISE();
		}
		throw Utils.newUnmatchedISE(wak);
	}

	protected abstract RedrawNeeds wield();

}
