package com.hgames.gdx.dm.panel.itempanel;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ItemSolver;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.ring.RingActionKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.solvers.GdxRingSolver;

/**
 * @author smelC
 */
public class RingItemPanel extends ItemWithRunicsPanel<Ring, RingActionKind> {

	public RingItemPanel(GDXGame game, IAnimate player, Ring item, boolean reopenInventoryAtCancel) {
		super(game, player, item, actions(!player.getInventory().isOnFinger(item)), reopenInventoryAtCancel);
	}

	@Override
	protected boolean selectedButton0(RingActionKind u) {
		final ItemSolver<?, ?> solver = new GdxRingSolver(game, player, item, u, false);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected String buttonString(IMessages msgs, RingActionKind u) {
		return msgs.presentRingActionKind(u);
	}

	@Override
	protected ItemPanel<Ring, RingActionKind> recreate() {
		return new RingItemPanel(game, player, item, reopenInventoryAtCancel);
	}

	private static RingActionKind[] actions(boolean equipOrUnequip) {
		final RingActionKind[] all = RingActionKind.values();
		final RingActionKind[] result = new RingActionKind[all.length - 1];
		final RingActionKind no = equipOrUnequip ? RingActionKind.UNEQUIP : RingActionKind.EQUIP;
		int i = 0;
		for (RingActionKind a : all) {
			if (a != no)
				result[i++] = a;
		}
		return result;
	}
}
