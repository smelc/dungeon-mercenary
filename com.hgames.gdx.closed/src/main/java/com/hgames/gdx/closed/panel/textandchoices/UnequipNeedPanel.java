package com.hgames.gdx.closed.panel.textandchoices;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryEquipResult;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;

/**
 * Panel to unequip a list of items (requesting confirmation), and optionally to
 * equip one afterwards.
 * 
 * @author smelC
 */
public final class UnequipNeedPanel<I extends ILevelIdentifier> extends YesNoPanel<I> {

	protected final IAnimate animate;
	protected List<ItemWithRunics> toUnequip;
	protected final Item toEquipInCaseOfYes;

	public UnequipNeedPanel(GDXGame<I> game, BitmapFont font, IAnimate animate, List<ItemWithRunics> toUnequip,
			/* @Nullable */ ItemWithRunics toEquipInCaseOfYes) {
		super(game, font);
		this.animate = animate;
		this.toUnequip = toUnequip;
		this.toEquipInCaseOfYes = toEquipInCaseOfYes;

		final IMessages msgs = game.getMessages();
		final ItemPresenter<Color> ip = game.getItemPresenter();

		final ColoredStringList<Color> textToPut = ColoredStringList.create();
		final int nbu = toUnequip.size();
		textToPut.addText(msgs.youNeedToUnequip(nbu == 1, toEquipInCaseOfYes));
		for (int i = 0; i < nbu; i++) {
			final Item item = toUnequip.get(i);
			textToPut.addTextOnNewLine("  ");
			textToPut.addText(ip.present(item, 1, true));
		}
		textToPut.addTextOnNewLine(msgs.isThatOkayWithYou());
		init(false, textToPut);
	}

	@Override
	protected void yes() {
		final int nbu = toUnequip.size();
		final IInventory inventory = animate.getInventory();
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		for (int i = 0; i < nbu; i++) {
			final Item item = toUnequip.get(i);
			if (item != null) {
				final boolean done = inventory.unequip(item);
				if (done)
					ms.write(msgs.youUnequip(animate, item));
				else
					assert false;
			}

		}
		if (toEquipInCaseOfYes != null) {
			final InventoryEquipResult ier = inventory.equip(toEquipInCaseOfYes, false);
			if (ier.equipped)
				ms.write(msgs.youEquip(animate, toEquipInCaseOfYes, ier.toHands()));
			else
				assert false;
		}
		game.getMenusManager().closeAnyMenu();
	}

	@Override
	protected void no() {
		/* Close this menu */
		game.getMenusManager().closeAnyMenu();
	}

}
