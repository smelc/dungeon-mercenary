package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.panel.WeaponOrShieldSolver;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public abstract class WeaponOrShieldItemPanel<T extends ItemWithRunics>
		extends ItemPanel<T, WeaponOrShieldActionKind> {

	protected WeaponOrShieldItemPanel(GDXGame game, IAnimate player, T item,
			boolean reopenInventoryAtCancel) {
		this(game, player, item, actions(!player.getInventory().isInHand(item)), reopenInventoryAtCancel);
	}

	protected WeaponOrShieldItemPanel(GDXGame game, IAnimate player, T item,
			WeaponOrShieldActionKind[] actions, boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected final IColoredString<IColor> buttonText(IMessages msgs, WeaponOrShieldActionKind u) {
		IColor color = null;
		switch (u) {
		case DROP:
		case UNEQUIP:
			if (item.isCursed()) {
				final HColorCenter<Color> hcc = game.getColorCenter();
				color = hcc.toIColor(hcc.getDisabledButtonColor());
			}
			break;
		case WIELD:
			break;
		}

		return IColoredString.Impl.create(msgs.presentWeaponOrShieldActionKind(u, isForWeaponOrForShield()),
				color);
	}

	@Override
	protected final String buttonString(IMessages msgs, WeaponOrShieldActionKind u) {
		return msgs.presentWeaponOrShieldActionKind(u, isForWeaponOrForShield());
	}

	@Override
	protected final void selectedButton(WeaponOrShieldActionKind u) {
		boolean shouldSuggestShortcuts = false;
		switch (u) {
		case DROP:
			shouldSuggestShortcuts = true;
			//$FALL-THROUGH$
		case UNEQUIP:
			if (item.isCursed()) {
				/* Haha you won't escape */
				openUnequidCursedDialog();
				return;
			}
			//$FALL-THROUGH$
		case WIELD:
			new WeaponOrShieldSolver(game, item, u, shouldSuggestShortcuts).solve();
			return;
		}
		throw Utils.newUnmatchedISE(u);
	}

	protected abstract boolean isForWeaponOrForShield();

	private static WeaponOrShieldActionKind[] actions(boolean unequipOrWield) {
		final WeaponOrShieldActionKind[] all = WeaponOrShieldActionKind.values();
		final WeaponOrShieldActionKind[] result = new WeaponOrShieldActionKind[all.length - 1];
		final WeaponOrShieldActionKind no = unequipOrWield ? WeaponOrShieldActionKind.WIELD
				: WeaponOrShieldActionKind.UNEQUIP;
		int i = 0;
		for (WeaponOrShieldActionKind a : all) {
			if (a != no)
				result[i++] = a;
		}
		return result;
	}

}
