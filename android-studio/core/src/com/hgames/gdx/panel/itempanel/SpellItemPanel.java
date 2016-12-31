package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellActionKind;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.DropSolver;
import com.hgames.shared.messages.IMessages;

/**
 * @author smelC
 */
public class SpellItemPanel extends ItemWithRunicsPanel<ISpell, SpellActionKind> {

	public SpellItemPanel(GDXGame game, IAnimate player, ISpell item, boolean reopenInventoryAtCancel) {
		super(game, player, item, SpellActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected void selectedButton0(SpellActionKind u) {
		switch (u) {
		case CAST:
			game.toggleThrowMode(new SpellCastingSolver<>(game, player, item));
			return;
		case DROP:
			new DropSolver<Color>(game, player, item).drop();
			return;
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected String buttonString(IMessages msgs, SpellActionKind u) {
		return msgs.presentSpellActionKind(u);
	}

	@Override
	protected ItemPanel<ISpell, SpellActionKind> recreate() {
		return new SpellItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
