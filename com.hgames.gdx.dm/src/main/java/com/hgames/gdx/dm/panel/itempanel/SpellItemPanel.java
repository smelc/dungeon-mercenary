package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.ISpell;
import com.hgames.core.dm.attack.ISpell.SpellActionKind;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.DropSolver;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;

import squidpony.panel.IColoredString;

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
			if (item.isReady())
				game.toggleThrowMode(new SpellCastingSolver<Color>(game, player, item, true));
			else {
				final int cooldown = item.getActualCooldown();
				final HColorCenter<Color> hcc = game.getColorCenter();
				final IColoredString<Color> text = hcc.translate(game.getGlobal().messages
						.youCannotCastThisSpellBecauseYouJustCastedIt(item.getSpellKind(), cooldown));
				game.writeInInfoPanel(text);
				game.extras.turnThrowModeOFF();
			}
			return;
		case DROP:
			new DropSolver<Color>(game, player, item, true).drop();
			return;
		}
		throw Utils.newUnmatchedISE(u);
	}

	@Override
	protected boolean isDisabled(SpellActionKind u) {
		if (super.isDisabled(u))
			return true;
		switch (u) {
		case CAST:
			return !item.isReady();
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
	protected ItemPanel<ISpell, SpellActionKind> recreate() {
		return new SpellItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
