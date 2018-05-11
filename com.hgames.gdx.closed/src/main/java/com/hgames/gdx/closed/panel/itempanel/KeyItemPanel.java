package com.hgames.gdx.closed.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DropSolver;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.Key.KeyActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The instantiation of {@link ItemPanel} for keys.
 * 
 * @author smelC
 */
public class KeyItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, Key<I>, KeyActionKind> {

	public KeyItemPanel(GDXGame<I> game, IAnimate player, Key<I> item, boolean reopenInventoryAtCancel) {
		super(game, player, item, KeyActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, KeyActionKind u) {
		switch (u) {
		case DROP:
			return msgs.presentKeyItemActionKind(u);
		}
		throw Exceptions.newUnmatchedISE(u);
	}

	@Override
	protected boolean selectedButton(KeyActionKind u) {
		switch (u) {
		case DROP:
			final DropSolver<?, ?> solver = new DropSolver<I, Color>(game, player, item, true);
			solver.drop();
			return solver.isTurnConsumed();
		}
		throw Exceptions.newUnmatchedISE(u);
	}

	@Override
	protected ItemPanel<I, Key<I>, KeyActionKind> recreate() {
		return new KeyItemPanel<I>(game, player, item, reopenInventoryAtCancel);
	}

}
