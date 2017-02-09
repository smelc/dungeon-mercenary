package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.DropSolver;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicActionKind;
import com.hgames.shared.messages.IMessages;

/**
 * @author smelC
 */
public class IRunicItemPanel extends ItemPanel<IRunic, RunicActionKind> {

	public IRunicItemPanel(GDXGame game, IAnimate player, IRunic item, boolean reopenInventoryAtCancel) {
		super(game, player, item, RunicActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, RunicActionKind u) {
		return msgs.presentRunicActionKind(u);
	}

	@Override
	protected void selectedButton(RunicActionKind u) {
		switch (u) {
		case APPLY:
			/* Because only one level of runic is applied at once */
			/*
			 * This is also required because we remove only one level from the
			 * player's inventory when applied.
			 */
			final IRunic toPut = IRunic.Util.getReadOnlyLevel1(item.getRunicKind());
			game.getMenusManager().openFirstRunicsMenu(player, toPut, reopenInventoryAtCancel);
			return;
		case DROP:
			new DropSolver<Color>(game, player, item, true).solve();
			return;
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected ItemPanel<IRunic, RunicActionKind> recreate() {
		return new IRunicItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
