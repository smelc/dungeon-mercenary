package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.DropSolver;
import com.hgames.core.dm.item.ItemSolver;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellActionKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;

/**
 * @author smelC
 */
public class SpellItemPanel extends ItemWithRunicsPanel<Spell, SpellActionKind> {

	public SpellItemPanel(GDXGame game, IAnimate player, Spell item, boolean reopenInventoryAtCancel) {
		super(game, player, item, SpellActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected boolean selectedButton0(SpellActionKind u) {
		switch (u) {
		case CAST:
			if (!item.isBlank() && item.isReady())
				game.togglePathChoosingMode(new SpellCastingSolver<Color>(game, player, item, true));
			else {
				final int cooldown = item.getActualCooldown();
				game.getMessageService().write(
						game.getGlobal().messages.youCannotCastThisSpellYet(item.getSpellKind(), cooldown));
				game.getExtras().turnPathChoosingModeOFF();
			}
			return false;
		case DROP:
			final ItemSolver<?, ?> solver = new DropSolver<Color>(game, player, item, true);
			solver.drop();
			return solver.isTurnConsumed();
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected boolean isDisabled(SpellActionKind u) {
		if (super.isDisabled(u))
			return true;
		switch (u) {
		case CAST:
			return item.isBlank() || !item.isReady();
		case DROP:
			/* Because of super.isDisabled */
			assert !item.isCursed();
			return false;
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected String buttonString(IMessages msgs, SpellActionKind u) {
		return msgs.presentSpellActionKind(u);
	}

	@Override
	protected ItemPanel<Spell, SpellActionKind> recreate() {
		return new SpellItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
