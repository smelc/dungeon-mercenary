package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DropSolver;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryEquipResult;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.IMessages.Hands;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * Panel that proposes to unequip on of the item on the hand.
 * 
 * @author smelC
 */
public class UnequipPanel<I extends ILevelIdentifier> extends InGameMenu<I> {

	protected final IAnimate ae;
	protected final Item toEquip;

	protected final List<Item> toUnequip;

	/**
	 * @param game
	 * @param ae
	 *            The player that must unequip something.
	 * @param toEquip
	 */
	public UnequipPanel(GDXGame<I> game, IAnimate ae, Item toEquip) {
		super(game);

		this.ae = ae;
		this.toEquip = toEquip;
		this.toUnequip = new ArrayList<Item>(2);

		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>(3);

		final IInventory inventory = ae.getInventory();
		final IMessages msgs = game.getMessages();
		text.add(IColoredString.Impl.<Color>create(msgs.unequip() + ":", null));
		switch (toEquip.getItemKind()) {
		case ARMOR:
		case BOMB:
		case MISC:
		case POTION:
		case RUNIC:
		case SPELL:
			Global.errLog(Tags.MENUS, "Unexpected item triggering unequip menu: " + toEquip);
			break;
		case RING:
			final List<Ring> wornRings = inventory.getWornRings();
			if (wornRings != null) {
				final ItemPresenter<Color> ip = game.getItemPresenter();
				final int nbr = wornRings.size();
				for (int i = 0; i < nbr; i++) {
					final Ring wornRing = wornRings.get(i);
					if (wornRing != null) {
						text.add(ip.present(wornRing, 1, true));
						toUnequip.add(wornRing);
					}
				}
			}
			break;
		case SHIELD:
		case WEAPON: {
			final Item firstHand = inventory.getFirstHand();
			final ItemPresenter<Color> ip = game.getItemPresenter();
			if (firstHand != null) {
				text.add(ip.present(firstHand, 1, true));
				toUnequip.add(firstHand);
			}
			/* else weird */
			final Item secondHand = inventory.getSecondHand();
			/* rhs: avoid proposing to unequip two-handed weapon twice */
			if (secondHand != null && (firstHand == null || secondHand != firstHand)) {
				text.add(ip.present(secondHand, 1, true));
				toUnequip.add(secondHand);
			}
			break;
		}
		}

		text.add(IColoredString.Impl.<Color>create(game.getMessages().cancel()));

		InventoryPanel.addUnbindables(this, toUnequip);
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
		} else if (i <= toUnequip.size())
			unequip(toUnequip.get(i - 1));
		else if (i == toUnequip.size() + 1) {
			/* Cancel */
			cancel();
		} else {
			/* Weird */
			Global.infoLog(Tags.MENUS, "unexpected button index in unequip menu: " + i);
		}
	}

	@Override
	protected void cancel() {
		final MenusManager<I> mm = game.getMenusManager();
		/* Close me */
		mm.closeUnequipMenu();
		/* Open previous menu */
		mm.openItemActionPanel(ae, toEquip,
				mm.rootPanelIsTemporaryInventory == null ? false : mm.rootPanelIsTemporaryInventory.booleanValue());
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
			 * try..finally just to be robust and not to leave the game in a state with an
			 * uncloseable menu.
			 */

			/* Bye bye */
			game.getMenusManager().closeUnequipMenu();
			/* Required when item gets dropped (should not happen but hey) */
			game.putMapsForPlayersOnScreen();
			game.requestRendering();
		}
	}

	private void unequip0(Item i) {
		final IInventory inventory = ae.getInventory();
		if (i == null || inventory == null) {
			/* Weird */
			Global.errLog(Tags.MENUS, "Unexpected state in unequip menu");
			return;
		}

		final boolean unequiped = inventory.unequip(i);
		/*
		 * If equipping a Shield, no need to switch the equipped weapon from left to
		 * right hand if the right hand was unequipped; Inventory does it on its own in
		 * two ways: when unequipping the Weapon (switching left hand to right hand if
		 * possible) and when equipping the shield (putting left hand weapon into right
		 * hand).
		 */
		final boolean canEquip;

		final IMessages msgs = game.getMessages();
		final IMessageService ms = game.getMessageService();

		if (unequiped)
			canEquip = true;
		else {
			/* Weird, let's try to drop the item instead */
			final DropSolver<I, Color> is = new DropSolver<I, Color>(game, ae, toEquip, false);
			/* This call closes all menus */
			is.solve();
			final boolean dropped = is.didDrop();
			canEquip = dropped;
			if (!dropped)
				ms.write(msgs.youCannotUnequipNorDrop(ae, toEquip, false));
		}

		if (canEquip) {
			final InventoryEquipResult res = inventory.equip(toEquip, false);
			if (res.equipped) {
				final Hands hands = res.toHands();
				assert hands != null;
				ms.write(msgs.youEquip(ae, toEquip, res.toHands()));
			}
			else
				ms.write(msgs.youCannotEquip(ae, toEquip));
		}
	}

}
