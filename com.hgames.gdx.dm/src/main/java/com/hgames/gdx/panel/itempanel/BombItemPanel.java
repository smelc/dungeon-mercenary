package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.solvers.GdxBombSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.messages.IMessages;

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
	protected void selectedButton(BombActionKind u) {
		new GdxBombSolver<Color>(game, player, item, u, true).solve();
	}

	@Override
	protected ItemPanel<Bomb, BombActionKind> recreate() {
		return new BombItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
