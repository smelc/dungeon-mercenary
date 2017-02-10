package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.DropSolver;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.InventoryEquipResult;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.MenusManager;

import squidpony.panel.IColoredString;

/**
 * Panel that proposes to unequip on of the item on the hand.
 * 
 * @author smelC
 */
public class UnequipPanel extends InGameMenu {

	protected final IAnimate ae;
	protected final Item toEquip;

	protected final/* @Nullable */Item firstHand;
	protected final/* @Nullable */Item secondHand;

	/**
	 * @param game
	 * @param ae
	 *            The player that must unequip something.
	 * @param toEquip
	 */
	public UnequipPanel(GDXGame game, IAnimate ae, Item toEquip) {
		super(game);

		this.ae = ae;
		this.toEquip = toEquip;

		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>(3);

		final Inventory inventory = ae.getInventory();
		if (inventory == null) {
			/* should not happen */
			firstHand = null;
			secondHand = null;
		} else {
			final IMessages msgs = game.getGlobal().messages;
			text.add(IColoredString.Impl.<Color> create(msgs.unequip(), null));
			firstHand = inventory.getFirstHand();
			final ItemPresenter<Color> ip = game.getItemPresenter();
			if (firstHand != null)
				text.add(ip.present(firstHand, 1));
			/* else weird */
			secondHand = inventory.getSecondHand();
			if (secondHand != null)
				text.add(ip.present(secondHand, 1));
		}

		/* Do not bind header */
		addDoNotBind(0);
		this.focusIndex = 1;

		setButtons(text);
	}

	@Override
	protected void selectedButton(int i) {
		if (i == 0) {
			/* The header has been selected, do nothing */
			return;
		} else if (i == 1)
			unequip(ae.getInventory().getFirstHand());
		else if (i == 2)
			unequip(ae.getInventory().getSecondHand());
		else {
			/* Weird */
			Gdx.app.log(Tags.MENUS, "unexpected button index in unequip menu: " + i);
		}

	}

	@Override
	protected void cancel() {
		final MenusManager mm = game.getMenusManager();
		/* Close me */
		mm.closeUnequipMenu();
		/* Open previous menu */
		mm.openItemActionPanel(ae, toEquip,
				mm.rootPanelIsTemporaryInventory == null ? false : !mm.rootPanelIsTemporaryInventory);
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		assert !text.isEmpty();
		return text.isEmpty() ? -1 : 0;
	}

	private void unequip(Item i) {
		try {
			unequip0(i);
		} finally {
			/*
			 * try..finally just to be robust and not to leave the game in a
			 * state with an uncloseable menu.
			 */

			/* Bye bye */
			game.getMenusManager().closeUnequipMenu();
			/* Required when item gets dropped (should not happen but hey) */
			game.putMapsForPlayers(false);
			game.requestRendering();
		}
	}

	private void unequip0(Item i) {
		final Inventory inventory = ae.getInventory();
		if (i == null || inventory == null) {
			/* Weird */
			Gdx.app.log(Tags.MENUS, "Unexpected state in unequip menu");
			return;
		}

		final boolean unequiped = ae.getInventory().unequip(i);

		final boolean canEquip;

		final IMessages msgs = game.getGlobal().messages;

		if (unequiped)
			canEquip = true;
		else {
			/* Weird, let's try to drop the item instead */
			final DropSolver<Color> is = new DropSolver<Color>(game, ae, toEquip, false);
			/* This call closes all menus */
			is.solve();
			final boolean dropped = is.didDrop();
			canEquip = dropped;
			if (dropped)
				game.writeInInfoPanel(msgs.youDrop(toEquip), null);
			else
				/* Sorry can't do */
				game.writeInInfoPanel(msgs.youCannotUnequipNorDrop(toEquip, false), null);
		}

		if (canEquip) {
			final InventoryEquipResult res = inventory.equip(toEquip);
			if (res.equipped)
				game.writeInInfoPanel(msgs.youEquip(toEquip, res.rightHand), null);
			else
				game.writeInInfoPanel(msgs.youCannotEquip(toEquip), null);
		}
	}

}
