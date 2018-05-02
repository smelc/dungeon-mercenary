package com.hgames.gdx.closed.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.BombSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxBombSolver;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The instantiation of {@link ItemPanel} for bombs.
 * 
 * @author smelC
 */
public class BombItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, Bomb, BombActionKind> {

	public BombItemPanel(GDXGame<I> game, IAnimate player, Bomb item, boolean reopenInventoryAtCancel) {
		super(game, player, item, BombActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, BombActionKind u) {
		return msgs.presentBombActionKind(u);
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

}
