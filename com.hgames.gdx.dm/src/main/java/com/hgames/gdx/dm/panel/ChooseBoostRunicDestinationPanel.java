package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.MenusManager;

import squidpony.panel.IColoredString;

/**
 * The panel opened by {@link AddRunicPanel} when a vanilla runic is added on an
 * item where there's a non-vanilla runic already, i.e. where the user has to
 * choose what to boost.
 * 
 * @author smelC
 * 
 * @see AddRunicPanel
 * @see MenusManager
 */
public class ChooseBoostRunicDestinationPanel extends AbstractAddRunicPanel {

	/** The item on which to add */
	protected final ItemWithRunics item;

	protected final Map<Integer, IRunic.RunicKind> indexToBoost = new HashMap<Integer, IRunic.RunicKind>();

	protected final boolean inventoryPanelRoot;

	public ChooseBoostRunicDestinationPanel(GDXGame game, IAnimate player, ItemWithRunics item, IRunic runic,
			boolean inventoryPanelRoot) {
		super(game, player, runic);
		this.inventoryPanelRoot = inventoryPanelRoot;

		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>(4);

		final IMessages msgs = game.getGlobal().messages;

		int i = 0;

		text.add(IColoredString.Impl.<Color> create(msgs.boostHeader(), null));
		i++;

		String vanillaBoostText = null;

		switch (item.getItemKind()) {
		case BOMB:
		case POTION:
		case RING:
		case RUNIC:
		case SPELL:
			/* Should not happen */
			Global.errLog(Tags.MENUS,
					getClass().getSimpleName() + ": " + item.getItemKind() + " should not be there");
			vanillaBoostText = null;
			break;
		case ARMOR:
		case SHIELD:
			vanillaBoostText = msgs.defense();
			break;
		case WEAPON:
			vanillaBoostText = msgs.attack();
			break;
		}

		if (vanillaBoostText != null) {
			text.add(IColoredString.Impl.<Color> create(vanillaBoostText, null));
			indexToBoost.put(i, IRunic.RunicKind.VANILLA);
			i++;
		}

		final HColorCenter<Color> hcc = game.getColorCenter();

		final IRunics runics = item.getRunics();
		if (runic != null) {
			/* Using this order for stability */
			for (IRunic.RunicKind rk : IRunic.RunicKind.values()) {
				if (rk == RunicKind.VANILLA)
					/* Proposed first */
					continue;
				if (runics.hasKind(rk)) {
					text.add(IColoredString.Impl.create(msgs.presentRunicKind(rk), hcc.get(rk.getColor())));
					indexToBoost.put(i, rk);
					i++;
				}
			}
		} else
			Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName());

		text.add(IColoredString.Impl.<Color> create(msgs.cancel(), null));

		/* Do not bind header */
		addDoNotBind(0);

		setButtons(text);

		this.item = item;
	}

	@Override
	protected void selectedButton(int i) {
		if (i == 0)
			/* The header has been selected */
			return;
		else if (!indexToBoost.containsKey(i)) {
			/* The cancel button. */
			cancel();
		} else {
			/* A runic */
			final RunicKind rk = indexToBoost.get(i);
			if (rk == null)
				Global.errLog(Tags.GAME, "Unexpected state when button " + i + " has been selected in "
						+ getClass().getSimpleName());
			else {
				final ItemWithRunics pimped = item.addToRunicKindLevel(rk, 1);
				addRunics(item, pimped, rk, toPut.getRunicKind());
			}

			game.getMenusManager().closeSecondRunicsMenu();
			/* Required when runics is in chest, as the chest's icon changes. */
			game.putMapsForPlayersOnScreen();
			game.requestRendering();
		}
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		assert !text.isEmpty();
		/* Skip header */
		return text.isEmpty() ? -1 : 1;
	}

	@Override
	protected void cancel() {
		final MenusManager mm = game.getMenusManager();
		/* Close me */
		mm.closeSecondRunicsMenu();
		/* Go back to previous menu. */
		mm.openFirstRunicsMenu(player, toPut, inventoryPanelRoot);
	}
}
