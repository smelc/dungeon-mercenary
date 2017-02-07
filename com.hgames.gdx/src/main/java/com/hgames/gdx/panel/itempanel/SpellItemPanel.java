package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellActionKind;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.DropSolver;
import com.hgames.shared.messages.IMessages;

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
