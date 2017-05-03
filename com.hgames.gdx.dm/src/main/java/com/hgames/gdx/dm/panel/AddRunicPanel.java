package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.IGameMenusManager;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;

import squidpony.panel.IColoredString;

/**
 * The concrete implementation of the panel to add a runic to an item.
 * 
 * @author smelC
 */
public class AddRunicPanel extends AbstractAddRunicPanel {

	protected final List<ItemWithRunics> applicable;
	protected final boolean inventoryPanelRoot;

	/**
	 * @param game
	 * @param player
	 *            The player picking up {@code toPut}.
	 * @param toPut
	 */
	public AddRunicPanel(GDXGame game, IAnimate player, IRunic toPut, boolean inventoryPanelRoot) {
		super(game, player, toPut);

		this.applicable = player.getInventory().getItemsEligibleToRune(toPut.getRunicKind());
		this.inventoryPanelRoot = inventoryPanelRoot;

		final HColorCenter<Color> cc = game.getColorCenter();

		/* The number of buttons */
		final int nbb = 1 + applicable.size() + 1;

		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>(nbb);

		final IMessages msgs = game.getGlobal().messages;
		{

			/* Add header */
			text.add(cc.translate(msgs.putRunicOfOn(toPut.getRunicKind())));
			final ItemPresenter<Color> ip = game.getItemPresenter();

			for (Item i : applicable)
				/* Add eligible item */
				text.add(ip.present(i, 1));
		}

		text.add(IColoredString.Impl.<Color> create(msgs.cancel()));

		this.doNotBind = new HashSet<Integer>();
		/* Do not bind header */
		this.doNotBind.add(0);

		InventoryPanel.addUnbindables(this, applicable);

		setButtons(text);
	}

	@Override
	protected void selectedButton(int i) {
		if (i == 0)
			/* The header has been selected. Do nothing */
			return;
		else if (i == applicable.size() + 1) {
			/* Cancel */
			cancel();
		} else {
			final int j = i - 1;
			if (j < 0 || applicable.size() <= j)
				/* Weird */
				return;

			Gdx.app.log(Tags.GAME, "Selected (" + i + "/" + j + "): " + applicable.get(j));

			boolean openSnd = false;

			final ItemWithRunics item = applicable.get(j);
			if (item.eligibleToReceiveRunics()) {
				/* Craft new item */
				if (needToOpenChooseBoostRunicDestinationPanel(item))
					openSnd = true;
				else {
					final RunicKind tprk = toPut.getRunicKind();
					addRunics(item, item.addToRunicKindLevel(tprk, toPut.getLevel()), tprk, tprk);
					game.rightAfterPlayerTurn(player);
				}
			}
			/* else weird */

			final IGameMenusManager mm = game.getMenusManager();

			mm.closeFirstRunicsMenu();

			if (openSnd) {
				game.requestRendering();
				/* Effectively close this panel */
				game.render(Gdx.app.getGraphics().getDeltaTime());
				mm.openSecondRunicsMenu(player, item, toPut, inventoryPanelRoot);
			}
			/* else: animation got registered before, nothing more to do */
		}
		game.requestRendering();
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		assert !text.isEmpty();
		return text.isEmpty() ? -1 : 1;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().openItemActionPanel(player, toPut, inventoryPanelRoot);
	}

	protected boolean needToOpenChooseBoostRunicDestinationPanel(Item item) {
		if (toPut.getRunicKind() != RunicKind.VANILLA)
			return false;
		final IRunics runics = item.getRunics();
		if (runics == null)
			return false;
		return runics.getNonVanillaRunics().iterator().hasNext();
	}
}
