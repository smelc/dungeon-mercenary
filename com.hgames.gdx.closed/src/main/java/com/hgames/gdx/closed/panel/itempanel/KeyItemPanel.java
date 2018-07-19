package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DropSolver;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.Key.KeyActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The instantiation of {@link ItemPanel} for keys.
 * 
 * @author smelC
 */
public class KeyItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, Key<I>, KeyActionKind> {

	public KeyItemPanel(GDXGame<I> game, IAnimate player, Key<I> item, boolean reopenInventoryAtCancel) {
		super(game, player, item, KeyActionKind.values(), reopenInventoryAtCancel, createButtons(game.getMessages()));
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

	private static Map<KeyActionKind, IColoredString<IColor>> createButtons(IMessages msgs) {
		final EnumMap<KeyActionKind, IColoredString<IColor>> result = new EnumMap<KeyActionKind, IColoredString<IColor>>(
				KeyActionKind.class);
		for (KeyActionKind k : KeyActionKind.values())
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentKeyActionKind(k)));
		return result;
	}

}
