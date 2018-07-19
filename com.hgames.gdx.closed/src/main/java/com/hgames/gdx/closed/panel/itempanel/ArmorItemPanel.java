package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.armor.Armor.ArmorActionKind;
import com.hgames.core.item.armor.ArmorSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ArmorItemPanel<I extends ILevelIdentifier> extends ItemWithRunicsPanel<I, Armor, ArmorActionKind> {

	public ArmorItemPanel(GDXGame<I> game, IAnimate player, Armor item, boolean reopenInventoryAtCancel) {
		this(game, player, item, actions(!player.getInventory().isWorn(item)), reopenInventoryAtCancel);
	}

	private ArmorItemPanel(GDXGame<I> game, IAnimate player, Armor item, ArmorActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel, createButtons(game.getMessages(), actions));
	}

	@Override
	protected boolean selectedButton0(ArmorActionKind u) {
		final ItemSolver<?, ?, ?> solver = new ArmorSolver<I, Color>(game, player, item, u, true);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected ItemPanel<I, Armor, ArmorActionKind> recreate() {
		return new ArmorItemPanel<I>(game, player, item, actions, reopenInventoryAtCancel);
	}

	private static ArmorActionKind[] actions(boolean equipOrUnequip) {
		final ArmorActionKind[] all = ArmorActionKind.values();
		final ArmorActionKind[] result = new ArmorActionKind[all.length - 1];
		final ArmorActionKind no = equipOrUnequip ? ArmorActionKind.UNEQUIP : ArmorActionKind.EQUIP;
		int i = 0;
		for (ArmorActionKind a : all) {
			if (a != no)
				result[i++] = a;
		}
		return result;
	}

	private static Map<ArmorActionKind, IColoredString<IColor>> createButtons(IMessages msgs,
			ArmorActionKind[] actions) {
		final EnumMap<ArmorActionKind, IColoredString<IColor>> result = new EnumMap<ArmorActionKind, IColoredString<IColor>>(
				ArmorActionKind.class);
		for (ArmorActionKind k : actions)
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentArmorActionKind(k)));
		return result;
	}

}
