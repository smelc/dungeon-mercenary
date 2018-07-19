package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.hgames.core.Utils;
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

	protected final boolean isForWeaponOrShield;

	protected WeaponOrShieldItemPanel(GDXGame<I> game, IAnimate player, T item,
			boolean reopenInventoryAtCancel, boolean weaponOrShield) {
		this(game, player, item, actions(player.getInventory().isEquipped(item)), reopenInventoryAtCancel,
				weaponOrShield);
	}

	protected WeaponOrShieldItemPanel(GDXGame<I> game, IAnimate player, T item,
			WeaponOrShieldActionKind[] actions, boolean reopenInventoryAtCancel, boolean weaponOrShield) {
		super(game, player, item, actions, reopenInventoryAtCancel, createButtons(game.getMessages(), weaponOrShield));
		this.isForWeaponOrShield = weaponOrShield;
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

	private static Map<WeaponOrShieldActionKind, IColoredString<IColor>> createButtons(IMessages msgs,
			boolean weaponOrShield) {
		final EnumMap<WeaponOrShieldActionKind, IColoredString<IColor>> result = new EnumMap<WeaponOrShieldActionKind, IColoredString<IColor>>(
				WeaponOrShieldActionKind.class);
		for (WeaponOrShieldActionKind k : WeaponOrShieldActionKind.values())
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentWeaponOrShieldActionKind(k, weaponOrShield)));
		return result;
	}

}
