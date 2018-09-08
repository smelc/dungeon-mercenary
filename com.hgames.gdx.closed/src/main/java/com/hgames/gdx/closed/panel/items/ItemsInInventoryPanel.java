package com.hgames.gdx.closed.panel.items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.hgames.core.Global;
import com.hgames.core.item.Item;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.panel.StuffPanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * Panel concerning items that are in an animate's inventory.
 * 
 * @author smelC
 *
 * @param <I>
 */
public abstract class ItemsInInventoryPanel<I extends ILevelIdentifier, T extends Item> extends StuffPanel<I> {

	protected final List<T> items;

	protected ItemsInInventoryPanel(GDXGame<I> game, /* @Nullable */ List<IColoredString<Color>> buttonTexts,
			MenuShortcutsHelper shelper, List<T> items) {
		super(game, buttonTexts, shelper);
		this.items = items;

		setInventoryPanelShortcutsSubscripts();

		/*
		 * Trigger the call to 'highlight' that would be done by the ChangeListener if
		 * it was plugged.
		 */
		{
			final int focusedIdx = shortcutsHelper.getFocusedIdx();
			final int idx = toItemIndex(focusedIdx);
			switch (idx) {
			case -1:
			case -2:
				break;
			default:
				highlight(items.get(idx));
				break;
			}
		}

		addListener(new ChangeListener() {
			@Override
			public void changed(ChangeEvent event, Actor actor) {
				if (!(actor instanceof TextButton))
					return;
				final int idx = getChildren().indexOf(actor, true);
				if (idx == 0)
					/* The header */
					return;
				final int tsz = ItemsInInventoryPanel.this.items.size();
				final int jdx = idx - 1;
				if (jdx == tsz) {
					/* The cancel button */
					highlight(null);
					return;
				}
				if (jdx < 0) {
					assert false;
					return;
				}
				highlight(ItemsInInventoryPanel.this.items.get(jdx));
			}
		});
	}

	@Override
	public void dispose() {
		final com.hgames.core.panel.InventoryPanel inv = game.getInventoryPanel();
		if (inv != null) {
			inv.setHighlight(null);
			inv.setShortcutsSubscripts(null);
		}
	}

	/**
	 * @return -2 if invalid, -1 for the cancel button, otherwise an index in
	 *         {@link #items}.
	 */
	protected int toItemIndex(int index) {
		if (index == 0) {
			/* The header */
			return -2;
		}

		final int tsz = items.size();
		final int jdx = index - 1;
		if (jdx == tsz)
			/* The cancel button */
			return -1;

		if (jdx < 0) {
			Global.errLog(Tags.MENUS, "Unexpected index in menu: " + index + "(" + getClass().getSimpleName() + ")");
			return -2;
		}

		return jdx;
	}

	protected void highlight(/* @Nullable */ Item item) {
		final com.hgames.core.panel.InventoryPanel inv = game.getInventoryPanel();
		if (inv != null)
			inv.setHighlight(item);
	}

	private void setInventoryPanelShortcutsSubscripts() {
		final InventoryPanel invPanel = game.getInventoryPanel();
		if (invPanel == null)
			return;
		final Map<Integer, Character> stuctrohs = shortcutsHelper.getStuctrohs();
		if (stuctrohs == null)
			return;
		final Map<Item, Character> subscripts = new HashMap<Item, Character>(stuctrohs.size());
		for (Integer index : stuctrohs.keySet()) {
			final int itemIndex = toItemIndex(index.intValue());
			switch (itemIndex) {
			case -2:
			case -1:
				continue;
			default:
				final T item = items.get(itemIndex);
				if (!subscripts.containsKey(item))
					subscripts.put(item, stuctrohs.get(index));
				continue;
			}
		}
		invPanel.setShortcutsSubscripts(subscripts);
	}

}
