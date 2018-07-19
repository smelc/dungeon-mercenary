package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DropSolver;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class IRunicItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, IRunic, RunicActionKind> {

	public IRunicItemPanel(GDXGame<I> game, IAnimate player, IRunic item, boolean reopenInventoryAtCancel) {
		super(game, player, item, RunicActionKind.values(), reopenInventoryAtCancel, createButtons(game.getMessages()));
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
			final DropSolver<?, ?> solver = new DropSolver<I, Color>(game, player, item, true);
			solver.solve();
			return solver.didDrop();
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected ItemPanel<I, IRunic, RunicActionKind> recreate() {
		return new IRunicItemPanel<I>(game, player, item, reopenInventoryAtCancel);
	}

	private static Map<RunicActionKind, IColoredString<IColor>> createButtons(IMessages msgs) {
		final EnumMap<RunicActionKind, IColoredString<IColor>> result = new EnumMap<RunicActionKind, IColoredString<IColor>>(
				RunicActionKind.class);
		for (RunicActionKind k : RunicActionKind.values())
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentRunicActionKind(k)));
		return result;
	}
}
