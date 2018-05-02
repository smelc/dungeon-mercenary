package com.hgames.gdx.closed.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxPotionSolver;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The instantiation of {@link ItemPanel} for potions.
 * 
 * @author smelC
 */
public final class PotionItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, Potion, PotionActionKind> {

	public PotionItemPanel(GDXGame<I> game, IAnimate player, Potion item, boolean reopenInventoryAtCancel) {
		super(game, player, item, PotionActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, PotionActionKind u) {
		return msgs.presentPotionActionKind(u);
	}

	@Override
	protected boolean selectedButton(PotionActionKind u) {
		final PotionSolver<?, ?> solver = new GdxPotionSolver<I, Color>(game, player, item, u, true);
		solver.solve();
		return solver.isTurnConsumed();
	}

	@Override
	protected ItemPanel<I, Potion, PotionActionKind> recreate() {
		return new PotionItemPanel<I>(game, player, item, reopenInventoryAtCancel);
	}
}
