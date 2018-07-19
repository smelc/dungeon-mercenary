package com.hgames.gdx.closed.panel.itempanel;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DropSolver;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class SpellItemPanel<I extends ILevelIdentifier> extends ItemWithRunicsPanel<I, Spell, SpellActionKind> {

	public SpellItemPanel(GDXGame<I> game, IAnimate player, Spell item, boolean reopenInventoryAtCancel) {
		super(game, player, item, SpellActionKind.values(), reopenInventoryAtCancel, createButtons(game.getMessages()));
	}

	@Override
	protected boolean selectedButton0(SpellActionKind u) {
		switch (u) {
		case CAST:
			if (!item.isBlank() && item.isReady())
				game.togglePathChoosingMode(new SpellCastingSolver<I, Color>(game, player, item, true));
			else {
				final int cooldown = item.getActualCooldown();
				game.getMessageService()
						.write(game.getMessages().youCannotCastThisSpellYet(item.getSpellKind(), cooldown));
				game.getExtras().turnPathChoosingModeOFF();
			}
			return false;
		case DROP:
			final ItemSolver<?, ?, ?> solver = new DropSolver<I, Color>(game, player, item, true);
			solver.drop();
			return solver.isTurnConsumed();
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected ItemPanel<I, Spell, SpellActionKind> recreate() {
		return new SpellItemPanel<I>(game, player, item, reopenInventoryAtCancel);
	}

	private static Map<SpellActionKind, IColoredString<IColor>> createButtons(IMessages msgs) {
		final EnumMap<SpellActionKind, IColoredString<IColor>> result = new EnumMap<SpellActionKind, IColoredString<IColor>>(
				SpellActionKind.class);
		for (SpellActionKind k : SpellActionKind.values())
			result.put(k, IColoredString.Impl.<IColor>create(msgs.presentSpellActionKind(k)));
		return result;
	}

}
