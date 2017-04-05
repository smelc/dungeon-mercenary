package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ItemSolver;
import com.hgames.core.dm.item.armor.Armor;
import com.hgames.core.dm.item.armor.Armor.ArmorActionKind;
import com.hgames.core.dm.item.armor.ArmorSolver;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;

/**
 * @author smelC
 */
public final class ArmorItemPanel extends ItemWithRunicsPanel<Armor, ArmorActionKind> {

	public ArmorItemPanel(GDXGame game, IAnimate player, Armor item, boolean reopenInventoryAtCancel) {
		this(game, player, item, actions(!player.getInventory().isWorn(item)), reopenInventoryAtCancel);
	}

	private ArmorItemPanel(GDXGame game, IAnimate player, Armor item, ArmorActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, ArmorActionKind u) {
		return msgs.presentArmorActionKind(u);
	}

	@Override
	protected boolean selectedButton0(ArmorActionKind u) {
		final ItemSolver<?, ?> solver = new ArmorSolver<Color>(game, player, item, u, true);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected ItemPanel<Armor, ArmorActionKind> recreate() {
		return new ArmorItemPanel(game, player, item, actions, reopenInventoryAtCancel);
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

}
