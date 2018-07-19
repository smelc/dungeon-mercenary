package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.BombSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxBombSolver;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The instantiation of {@link ItemPanel} for bombs.
 * 
 * @author smelC
 */
public class BombItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, Bomb, BombActionKind> {

	public BombItemPanel(GDXGame<I> game, IAnimate player, Bomb item, boolean reopenInventoryAtCancel) {
		super(game, player, item, BombActionKind.values(), reopenInventoryAtCancel, createButtons(game.getMessages()));
	}

	@Override
	protected boolean selectedButton(BombActionKind u) {
		final BombSolver<?, ?> solver = new GdxBombSolver<I, Color>(game, player, item, u, true);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected ItemPanel<I, Bomb, BombActionKind> recreate() {
		return new BombItemPanel<I>(game, player, item, reopenInventoryAtCancel);
	}

	private static Map<BombActionKind, IColoredString<IColor>> createButtons(IMessages msgs) {
		final EnumMap<BombActionKind, IColoredString<IColor>> result = new EnumMap<BombActionKind, IColoredString<IColor>>(
				BombActionKind.class);
		for (BombActionKind k : BombActionKind.values())
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentBombActionKind(k)));
		return result;
	}

}
