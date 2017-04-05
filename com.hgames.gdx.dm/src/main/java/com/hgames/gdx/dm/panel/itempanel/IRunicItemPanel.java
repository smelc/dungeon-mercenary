package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.DropSolver;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicActionKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;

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
	protected boolean selectedButton(RunicActionKind u) {
		switch (u) {
		case APPLY:
			/* Because only one level of runic is applied at once */
			/*
			 * This is also required because we remove only one level from the
			 * player's inventory when applied.
			 */
			final IRunic toPut = IRunic.Util.getReadOnlyLevel1(item.getRunicKind());
			game.getMenusManager().openFirstRunicsMenu(player, toPut, reopenInventoryAtCancel);
			return false;
		case DROP:
			final DropSolver<?> solver = new DropSolver<Color>(game, player, item, true);
			solver.solve();
			return solver.didDrop();
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected ItemPanel<IRunic, RunicActionKind> recreate() {
		return new IRunicItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
