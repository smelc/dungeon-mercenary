package com.hgames.gdx.closed.panel.textandchoices;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryEquipResult;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.game.IMessageService;

import squidpony.panel.IColoredString;

/**
 * Panel to unequip a list of items (requesting confirmation), and optionally to
 * equip one afterwards.
 * 
 * @author smelC
 */
public final class UnequipNeedPanel extends com.hgames.gdx.closed.widget.YesNoPanel {

	protected final IAnimate animate;
	protected final GDXGame<?> game;
	protected final Item toEquipInCaseOfYes;
	protected List<ItemWithRunics> toUnequip;

	public UnequipNeedPanel(GDXGame<?> game, float width, IAnimate animate, List<ItemWithRunics> toUnequip,
			/* @Nullable */ ItemWithRunics toEquipInCaseOfYes) {
		super(game, width, buildQuestion(game, toUnequip, toEquipInCaseOfYes));
		this.game = game;
		this.animate = animate;
		this.toUnequip = toUnequip;
		this.toEquipInCaseOfYes = toEquipInCaseOfYes;
	}

	@Override
	protected void back() {
		/* Close this menu */
		game.getMenusManager().closeAnyMenu();
	}

	@Override
	protected void no() {
		/* Close this menu */
		game.getMenusManager().closeAnyMenu();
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
				ms.write(
						msgs.youEquip(animate, toEquipInCaseOfYes, ier.toHands(), game.getTitle().useSpecialAttacks()));
			else
				assert false;
		}
		game.getMenusManager().closeAnyMenu();
	}

	private static List<? extends IColoredString<Color>> buildQuestion(GDXGame<?> game, List<ItemWithRunics> toUnequip,
			/* @Nullable */ ItemWithRunics toEquipInCaseOfYes) {
		final IMessages msgs = game.getMessages();
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final boolean showSymbol = game.getTitle().showItemCharacter();

		final int nbu = toUnequip.size();
		final List<IColoredString<Color>> result = Lists.newArrayListWithExpectedSize(nbu + 1);
		result.add(IColoredString.Impl.<Color>create(msgs.youNeedToUnequip(nbu == 1, toEquipInCaseOfYes)));
		for (int i = 0; i < nbu; i++) {
			final Item item = toUnequip.get(i);
			result.add(IColoredString.Impl.<Color>create("  " + ip.present(item, 1, showSymbol)));
		}
		result.add(IColoredString.Impl.<Color>create(msgs.isThatOkayWithYou()));
		return result;
	}

}
