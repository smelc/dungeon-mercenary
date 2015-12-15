package com.hgames.gdx.panel;

import java.util.HashSet;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * Panel that proposes to unequip on of the item on the hand.
 * 
 * @author smelC
 */
public class UnequipPanel extends ConcreteButtonsPanel {

	protected final IAnimateElement ae;
	protected final Item toEquip;

	protected final @Nullable Item firstHand;
	protected final @Nullable Item secondHand;

	/**
	 * @param game
	 * @param ae
	 *            The player that must unequip something.
	 * @param toEquip
	 */
	public UnequipPanel(GDXGame game, IAnimateElement ae, Item toEquip) {
		super(game, null);

		this.ae = ae;
		this.toEquip = toEquip;

		final List<IColoredString<Color>> text = Utils.newArrayListWithCapacity(3);

		final IMessages msgs = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();

		final Inventory inventory = ae.getInventory();
		if (inventory == null) {
			/* should not happen */
			firstHand = null;
			secondHand = null;
		} else {
			text.add(IColoredString.Impl.create(msgs.unequip(), null));
			firstHand = inventory.getFirstHand();
			if (firstHand != null)
				text.add(hcc.translate(firstHand.presentInInventory(hcc, msgs, false)));
			/* else weird */
			secondHand = inventory.getSecondHand();
			if (secondHand != null)
				text.add(hcc.translate(secondHand.presentInInventory(hcc, msgs, false)));
		}

		final int nbb = text.size();

		this.buttonsAlignment = new int[nbb];
		for (int i = 0; i < nbb; i++)
			/* Align header to left (-1) and other buttons to right (1) */
			this.buttonsAlignment[i] = i == 0 ? -1 : 1;

		this.doNotBind = new HashSet<Integer>();
		/* Do not bind header */
		this.doNotBind.add(0);

		init(text);
	}

	@Override
	protected boolean y_gdxToSquid() {
		return true;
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
			game.rNeeds.global |= true;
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
			final ItemSolver<Item> is = new ItemSolver<Item>(game, ae, toEquip) {
				@Override
				public RedrawNeeds solve() {
					throw new IllegalStateException("I should not be called");
				}
			};
			is.drop();
			final boolean dropped = is.didDrop();
			canEquip = dropped;
			if (dropped)
				game.writeInInfoPanel(msgs.youDrop(toEquip), null);
			else
				/* Sorry can't do */
				game.writeInInfoPanel(msgs.youCannotUnequipNorDrop(toEquip), null);
		}

		if (canEquip) {
			final Item.ItemKind ik = toEquip.getItemKind();
			final boolean secondHand = ik == Item.ItemKind.WEAPON && firstHand != null;
			final boolean equiped = inventory.equip(toEquip);
			if (equiped)
				game.writeInInfoPanel(msgs.youEquip(toEquip, !secondHand), null);
			else
				game.writeInInfoPanel(msgs.youCannotEquip(toEquip), null);
		}
	}

}
