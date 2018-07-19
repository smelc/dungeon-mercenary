package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.solvers.GdxPotionSolver;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The instantiation of {@link ItemPanel} for potions.
 * 
 * @author smelC
 */
public final class PotionItemPanel<I extends ILevelIdentifier> extends ItemPanel<I, Potion, PotionActionKind> {

	public PotionItemPanel(GDXGame<I> game, IAnimate player, Potion item, boolean reopenInventoryAtCancel) {
		super(game, player, item, PotionActionKind.values(), reopenInventoryAtCancel,
				createButtons(game.getMessages()));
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

	private static Map<PotionActionKind, IColoredString<IColor>> createButtons(IMessages msgs) {
		final EnumMap<PotionActionKind, IColoredString<IColor>> result = new EnumMap<PotionActionKind, IColoredString<IColor>>(
				PotionActionKind.class);
		for (PotionActionKind k : PotionActionKind.values())
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentPotionActionKind(k)));
		return result;
	}

}
