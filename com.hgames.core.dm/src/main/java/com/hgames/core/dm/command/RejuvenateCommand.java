package com.hgames.core.dm.command;

import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.Attributes;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.panel.IPermanentInventoryPanel;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.inventory.BoundedList;

/**
 * @author smelC
 */
public class RejuvenateCommand extends AbstractCommand {

	public RejuvenateCommand(String text) {
		super(CommandKind.REJUVENATE, true, text);
	}

	@Override
	protected void execute0(Game<?> game, IAnimate animate) {
		final Inventory inventory = animate.getInventory();
		if (inventory == null)
			return;
		final BoundedList<Spell> spells = inventory.getSpells();
		if (spells == null)
			return;
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		final IPermanentInventoryPanel pip = game.getPermanentInventoryPanel();
		for (Spell spell : spells) {
			if (spell == null || spell.isBlank() || spell.isReady())
				continue;
			while (!spell.isReady())
				/* many colors not needed and we don't want the drain */
				spell.tickTurn(0, null);
			ms.write(msgs.yourSpellIsReady(spell.getSpellKind()));
			if (pip != null)
				pip.addSpellCooldownEndAnimation(spell);
		}
		final Attributes attrs = animate.getAttributes();
		if (attrs != null)
			attrs.removeEffect(EffectKind.DASH_COOLDOWN);
	}

}
