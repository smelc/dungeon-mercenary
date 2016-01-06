package com.hgames.gdx.panel;

import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * The concrete implementation of the panel to add a runic to an item.
 * 
 * @author smelC
 */
public class AddRunicPanel extends AbstractAddRunicPanel {

	protected final List<Item> applicable;

	/**
	 * @param game
	 * @param player
	 *            The player picking up {@code toPut}.
	 * @param toPut
	 * @param c
	 *            Where the runic is.
	 */
	public AddRunicPanel(GDXGame game, IAnimateElement player, IRunic toPut, Coord c) {
		super(game, player, toPut, c);

		this.applicable = player.getInventory().getEligibleToRunicsItems();

		final HColorCenter<Color> cc = game.getColorCenter();

		/* The number of buttons */
		final int nbb = applicable.size() + 1;

		final List<IColoredString<Color>> text = Utils.newArrayListWithCapacity(nbb);

		{
			final IMessages msgs = game.getGlobal().messages;

			/* Add header */
			text.add(cc.translate(msgs.putRunicOfOn(toPut.getRunicKind())));

			for (Item i : applicable)
				/* Add eligible item */
				text.add(cc.translate(i.presentInInventory(cc, msgs)));

			assert text.size() == nbb;
		}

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
		if (i == 0)
			/* The header has been selected. Do nothing */
			return;
		final int j = i - 1;
		if (j < 0 || applicable.size() <= j)
			/* Weird */
			return;

		Gdx.app.log(Tags.GAME, String.format("Selected (%d/%d): %s", i, j, applicable.get(j)));

		boolean openSnd = false;

		final Item item = applicable.get(j);
		if (item.eligibleToReceiveRunics()) {
			/* Craft new item */
			if (needToOpenChooseBoostRunicDestinationPanel(item))
				openSnd = true;
			else
				addRunics(item, item.addRunics(new IRunics.Impl(toPut)), toPut.getRunicKind());
		}
		/* else weird */

		final IGameMenusManager mm = game.getMenusManager();

		mm.closeFirstRunicsMenu();

		if (openSnd) {
			game.rNeeds.stage = true;
			/* Effectively close this panel */
			game.render(Gdx.app.getGraphics().getDeltaTime());
			mm.openSecondRunicsMenu(player, item, toPut, where);
		} else {
			/* Required when runics is in chest, as the chest's icon changes. */
			game.putMapsForPlayers(false);
			game.rNeeds.stage |= true;
		}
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
