package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Utils;
import com.hgames.shared.item.IWeapon.WeaponActionKind;

/**
 * What happens when an action is done with a weapon from the inventory.
 * 
 * @author Clément Hurlin
 */
public class WeaponSolver extends ItemSolver<IWeapon> {

	protected final WeaponActionKind wak;

	public WeaponSolver(Game<?> game, IWeapon weapon, WeaponActionKind wak) {
		super(game, game.getPlayers(true).get(0), weapon);
		this.wak = wak;
	}

	public final RedrawNeeds solve() {
		switch (wak) {
		case WIELD:
			throw Utils.newImplementMeISE();
		case DROP:
			return drop();
		case THROW:
			throw Utils.newImplementMeISE();
		}
		throw Utils.newUnmatchedISE(wak);
	}

}
