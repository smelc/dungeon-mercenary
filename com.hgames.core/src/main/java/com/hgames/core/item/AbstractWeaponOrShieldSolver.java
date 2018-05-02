package com.hgames.core.item;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * What happens when an action is done with a {@link Weapon} or {@link Shield}
 * from the inventory.
 * 
 * @author smelC
 */
public abstract class AbstractWeaponOrShieldSolver<I extends ILevelIdentifier, U>
		extends ItemSolver<I, U, ItemWithRunics> {

	protected final WeaponOrShieldActionKind wak;

	/**
	 * @param game
	 * @param item
	 *            A shield or a weapon.
	 * @param wak
	 */
	protected AbstractWeaponOrShieldSolver(Game<I, U> game, ItemWithRunics item, WeaponOrShieldActionKind wak,
			boolean shouldSuggestPanelShortcut) {
		super(game, game.getPlayerService().getPlayers(true).get(0), item, shouldSuggestPanelShortcut);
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
				game.getExtras().maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.DROP, item);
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
