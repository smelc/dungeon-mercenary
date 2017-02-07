package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.GameExtras.ShortcutSuggestionKind;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;

/**
 * What happens when an action is done with a {@link IWeapon} or {@link Shield}
 * from the inventory.
 * 
 * @author smelC
 */
public abstract class AbstractWeaponOrShieldSolver<U> extends ItemSolver<U, ItemWithRunics> {

	protected final WeaponOrShieldActionKind wak;

	/**
	 * @param game
	 * @param item
	 *            A shield or a weapon.
	 * @param wak
	 */
	protected AbstractWeaponOrShieldSolver(Game<U> game, ItemWithRunics item, WeaponOrShieldActionKind wak,
			boolean shouldSuggestPanelShortcut) {
		super(game, game.getPlayers(true).get(0), item, shouldSuggestPanelShortcut);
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
			if (item.isCursed())
				Global.errLog(Tags.GAME,
						"Unequipping cursed item: " + item + ". This is a bug. My UI caller is wrong.");
			/* This method closes all menus */
			unequip();
			return;
		}
		case DROP: {
			/* This method closes all menus */
			drop();
			if (shouldSuggestPanelShortcut)
				game.extras.maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.DROP);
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
