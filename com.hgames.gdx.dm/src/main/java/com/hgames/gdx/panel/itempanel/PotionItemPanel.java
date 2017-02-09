package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.solvers.GdxPotionSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.messages.IMessages;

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
	protected void selectedButton(PotionActionKind u) {
		new GdxPotionSolver<Color>(game, player, item, u, true).solve();
	}

	@Override
	protected ItemPanel<Potion, PotionActionKind> recreate() {
		return new PotionItemPanel(game, player, item, reopenInventoryAtCancel);
	}
}
