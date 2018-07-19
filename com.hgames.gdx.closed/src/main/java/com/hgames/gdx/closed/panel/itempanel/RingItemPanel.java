package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxRingSolver;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class RingItemPanel<I extends ILevelIdentifier> extends ItemWithRunicsPanel<I, Ring, RingActionKind> {

	public RingItemPanel(GDXGame<I> game, IAnimate player, Ring item, boolean reopenInventoryAtCancel) {
		this(game, player, item, actions(!player.getInventory().isOnFinger(item)), reopenInventoryAtCancel);
	}

	private RingItemPanel(GDXGame<I> game, IAnimate player, Ring item, RingActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel, createButtons(game.getMessages(), actions));
	}

	@Override
	protected boolean selectedButton0(RingActionKind u) {
		final ItemSolver<?, ?, ?> solver = new GdxRingSolver<I>(game, player, item, u, false);
		solver.solve();
		return solver.isTurnConsumed();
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

	private static Map<RingActionKind, IColoredString<IColor>> createButtons(IMessages msgs, RingActionKind[] actions) {
		final EnumMap<RingActionKind, IColoredString<IColor>> result = new EnumMap<RingActionKind, IColoredString<IColor>>(
				RingActionKind.class);
		for (RingActionKind k : actions)
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentRingActionKind(k)));
		return result;
	}

}
