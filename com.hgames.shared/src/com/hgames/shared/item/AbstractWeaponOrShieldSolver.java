package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Utils;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;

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

	@Override
	public final RedrawNeeds solve() {
		switch (wak) {
		case WIELD:
			return wield();
		case UNEQUIP:
			return unequip();
		case DROP:
			return drop();
		}
		throw Utils.newUnmatchedISE(wak);
	}

	protected abstract RedrawNeeds wield();

}
