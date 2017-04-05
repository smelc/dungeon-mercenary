package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.BombSolver;
import com.hgames.core.dm.item.bomb.Bomb.BombActionKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.solvers.GdxBombSolver;

/**
 * The instantiation of {@link ItemPanel} for bombs.
 * 
 * @author smelC
 */
public class BombItemPanel extends ItemPanel<Bomb, BombActionKind> {

	public BombItemPanel(GDXGame game, IAnimate player, Bomb item, boolean reopenInventoryAtCancel) {
		super(game, player, item, BombActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, BombActionKind u) {
		return msgs.presentBombActionKind(u);
	}

	@Override
	protected boolean selectedButton(BombActionKind u) {
		final BombSolver<?> solver = new GdxBombSolver<Color>(game, player, item, u, true);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected ItemPanel<Bomb, BombActionKind> recreate() {
		return new BombItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
