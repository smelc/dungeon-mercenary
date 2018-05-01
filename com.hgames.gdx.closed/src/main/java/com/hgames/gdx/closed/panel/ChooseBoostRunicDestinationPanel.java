package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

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
public class ChooseBoostRunicDestinationPanel<I extends ILevelIdentifier> extends AbstractAddRunicPanel<I> {

	/** The item on which to add */
	protected final ItemWithRunics item;

	protected final Map<Integer, IRunic.RunicKind> indexToBoost = new HashMap<Integer, IRunic.RunicKind>();

	protected final boolean inventoryPanelRoot;

	public ChooseBoostRunicDestinationPanel(GDXGame<I> game, IAnimate player, ItemWithRunics item, IRunic runic,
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
		case MISC:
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
			indexToBoost.put(Integer.valueOf(i), IRunic.RunicKind.VANILLA);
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
					indexToBoost.put(Integer.valueOf(i), rk);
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
		else if (!indexToBoost.containsKey(Integer.valueOf(i))) {
			/* The cancel button. */
			cancel();
		} else {
			/* A runic */
			final RunicKind rk = indexToBoost.get(Integer.valueOf(i));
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
		final MenusManager<I> mm = game.getMenusManager();
		/* Close me */
		mm.closeSecondRunicsMenu();
		/* Go back to previous menu. */
		mm.openFirstRunicsMenu(player, toPut, inventoryPanelRoot);
	}
}
