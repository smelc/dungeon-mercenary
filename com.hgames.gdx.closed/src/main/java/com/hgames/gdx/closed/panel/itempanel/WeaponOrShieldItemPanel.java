package com.hgames.gdx.closed.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxWeaponOrShieldSolver;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public abstract class WeaponOrShieldItemPanel<I extends ILevelIdentifier, T extends ItemWithRunics>
		extends ItemPanel<I, T, WeaponOrShieldActionKind> {

	protected WeaponOrShieldItemPanel(GDXGame<I> game, IAnimate player, T item,
			boolean reopenInventoryAtCancel) {
		this(game, player, item, actions(player.getInventory().isEquipped(item)), reopenInventoryAtCancel);
	}

	protected WeaponOrShieldItemPanel(GDXGame<I> game, IAnimate player, T item,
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
	protected final boolean selectedButton(WeaponOrShieldActionKind u) {
		boolean shouldSuggestShortcuts = false;
		switch (u) {
		case DROP:
			shouldSuggestShortcuts = true;
			//$FALL-THROUGH$
		case UNEQUIP:
			if (item.isCursed()) {
				/* Haha you won't escape */
				openUnequidCursedDialog();
				return false;
			}
			//$FALL-THROUGH$
		case WIELD:
			final ItemSolver<?, ?, ?> solver = new GdxWeaponOrShieldSolver<I>(game, item, u,
					shouldSuggestShortcuts);
			solver.solve();
			return solver.isTurnConsumed();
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
