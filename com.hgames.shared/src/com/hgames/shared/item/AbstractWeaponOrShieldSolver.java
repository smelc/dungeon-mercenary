package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Utils;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;

/**
 * What happens when an action is done with a {@link IWeapon} or {@link Shield}
 * from the inventory.
 * 
 * @author smelC
 */
public abstract class AbstractWeaponOrShieldSolver<U> extends ItemSolver<U, Item> {

	protected final WeaponOrShieldActionKind wak;

	/**
	 * @param game
	 * @param item
	 *            A shield or a weapon.
	 * @param wak
	 */
	protected AbstractWeaponOrShieldSolver(Game<U> game, Item item, WeaponOrShieldActionKind wak) {
		super(game, game.getPlayers(true).get(0), item);
		this.wak = wak;
	}

	@Override
	public final void solve() {
		switch (wak) {
		case WIELD: {
			/* Maybe it opens the unequip menu */
			wield();
			return;
		}
		case UNEQUIP: {
			/* This method closes all menus */
			unequip();
			return;
		}
		case DROP: {
			/* This method closes all menus */
			drop();
			return;
		}
		}
		throw Utils.newUnmatchedISE(wak);
	}

	/**
	 * This method should do menu closing on its own.
	 */
	protected abstract void wield();

}
