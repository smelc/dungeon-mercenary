package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potion.PotionActionKind;
import com.hgames.core.dm.item.potion.PotionSolver;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.solvers.GdxPotionSolver;

/**
 * The instantiation of {@link ItemPanel} for potions.
 * 
 * @author smelC
 */
public final class PotionItemPanel extends ItemPanel<Potion, PotionActionKind> {

	public PotionItemPanel(GDXGame game, IAnimate player, Potion item, boolean reopenInventoryAtCancel) {
		super(game, player, item, PotionActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, PotionActionKind u) {
		return msgs.presentPotionActionKind(u);
	}

	@Override
	protected boolean selectedButton(PotionActionKind u) {
		final PotionSolver<?> solver = new GdxPotionSolver<Color>(game, player, item, u, true);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected ItemPanel<Potion, PotionActionKind> recreate() {
		return new PotionItemPanel(game, player, item, reopenInventoryAtCancel);
	}
}
