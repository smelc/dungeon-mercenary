package com.hgames.gdx.closed.panel.itempanel;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxRingSolver;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class RingItemPanel<I extends ILevelIdentifier> extends ItemWithRunicsPanel<I, Ring, RingActionKind> {

	public RingItemPanel(GDXGame<I> game, IAnimate player, Ring item, boolean reopenInventoryAtCancel) {
		super(game, player, item, actions(!player.getInventory().isOnFinger(item)), reopenInventoryAtCancel);
	}

	@Override
	protected boolean selectedButton0(RingActionKind u) {
		final ItemSolver<?, ?, ?> solver = new GdxRingSolver<I>(game, player, item, u, false);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected String buttonString(IMessages msgs, RingActionKind u) {
		return msgs.presentRingActionKind(u);
	}

	@Override
	protected ItemPanel<I, Ring, RingActionKind> recreate() {
		return new RingItemPanel<I>(game, player, item, reopenInventoryAtCancel);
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
