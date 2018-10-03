package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.panel.items.InventoryPanel;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The concrete implementation of the panel to add a runic to an item.
 * 
 * @author smelC
 */
public class AddRunicPanel<I extends ILevelIdentifier> extends AbstractAddRunicPanel<I> {

	protected final List<ItemWithRunics> applicable;
	protected final boolean inventoryPanelRoot;

	/**
	 * @param game
	 * @param player
	 *            The player picking up {@code toPut}.
	 * @param toPut
	 */
	private AddRunicPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, IAnimate player, IRunic toPut,
			boolean inventoryPanelRoot, List<ItemWithRunics> applicable, MenuShortcutsHelper shelper) {
		super(game, buttons, shelper, player, toPut);
		this.applicable = applicable;
		this.inventoryPanelRoot = inventoryPanelRoot;
	}

	public static <I extends ILevelIdentifier> AddRunicPanel<I> create(GDXGame<I> game, IAnimate player, IRunic toPut,
			boolean inventoryPanelRoot) {
		final List<ItemWithRunics> applicable = player.getInventory().getItemsEligibleToRune(toPut.getRunicKind());

		final HColorCenter<Color> cc = game.getColorCenter();

		/* The number of buttons */
		final int nbb = 1 + applicable.size() + 1;

		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>(nbb);

		final IMessages msgs = game.getMessages();
		final boolean showSymbol = game.getTitle().showItemCharacter();
		{

			/* Add header */
			final IColoredString<IColor> putRunicOn = msgs.putRunicOfOn(toPut.getRunicKind());
			putRunicOn.append(":");
			text.add(cc.translate(putRunicOn));
			final ItemPresenter<Color> ip = game.getItemPresenter();

			for (Item i : applicable)
				/* Add eligible item */
				text.add(ip.present(i, 1, showSymbol));
		}

		final HColorCenter<Color> hcc = game.getColorCenter();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		{
			/* Cancel */
			final int idx = text.size();
			text.add(IColoredString.Impl.<Color>create(game.getMessages().bundle_get("Cancel")));
			shelper.addPredefinedShortcut(Integer.valueOf(idx),
					Character.valueOf(CommonMenuAction.CANCEL.getShortcut()));
		}

		assert text.size() == nbb;

		/* Do not bind header */
		shelper.addDoNotBind(0);
		shelper.setFocusedIndex(nbb, 1);

		InventoryPanel.addUnbindables(shelper, applicable);

		return new AddRunicPanel<I>(game, text, player, toPut, inventoryPanelRoot, applicable, shelper);
	}

	@Override
	protected void selectedButton(int i) {
		if (i == 0)
			/* The header has been selected. Do nothing */
			return;
		else if (i == applicable.size() + 1) {
			/* Cancel */
			back();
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
	protected void back() {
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
