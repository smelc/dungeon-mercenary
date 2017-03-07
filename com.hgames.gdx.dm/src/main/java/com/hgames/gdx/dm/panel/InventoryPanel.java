package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.IKeysInterpretation.Action;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.InventoryItemDisplay;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bombs;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.ui.ToggableMenu;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.MenusManager;

import squidpony.panel.IColoredString;

/**
 * The panel displaying the inventory.
 * 
 * @author smelC
 */
public class InventoryPanel extends InGameMenu {

	/** The player whose inventory is being open */
	protected final IAnimate player;

	protected final List<InventoryItemDisplay<Color>> content;

	/**
	 * Non-{@code null} if a submenu for a weapon or shield is opened (i.e. it
	 * only makes sense when an item has been selected already). Then
	 * {@code true} if the menu proposes to wield a weapon or shield,
	 * {@code false} if it proposes to unequip it.
	 */
	protected Boolean weaponOrShieldWieldProposal;

	/**
	 * Non-{@code null} if a submenu for an armor is opened (i.e. it only makes
	 * sense when an item has been selected already). Then {@code true} if the
	 * menu proposes to equip an armor, {@code false} if it proposes to unequip
	 * it.
	 */
	protected Boolean armorEquipProposal;

	public InventoryPanel(GDXGame game, IAnimate player, int maxWidth, int maxHeight,
			List<InventoryItemDisplay<Color>> content) {
		super(game);

		this.content = new ArrayList<InventoryItemDisplay<Color>>(content);
		this.player = player;

		final List<IColoredString<Color>> buttonTexts = new ArrayList<IColoredString<Color>>(content.size());
		for (InventoryItemDisplay<Color> c : this.content)
			buttonTexts.add(c.toColoredString());

		buttonTexts.add(IColoredString.Impl.<Color> create(game.getGlobal().messages.cancel(), null));

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the
		 * latter does bindings
		 */
		addUnbindables_(this, content);
		/*
		 * So that 'i' isn't bound by this panel, and can be used to toggle the
		 * inventory.
		 */
		addUnbindable(game.getKeysInterpretation().getShortcut(Action.TOGGLE_INVENTORY_PANEL));

		setButtons(buttonTexts);

		final HColorCenter<Color> cc = game.getColorCenter();
		this.bgColor = cc.getInventoryBackgroundColor();
	}

	public static void addUnbindables(TightTextMenu<?> menu, List<? extends Item> displayed) {
		if (displayed == null)
			return;
		final int nb = displayed.size();
		for (int i = 0; i < nb; i++) {
			final Item item = displayed.get(i);
			if (item != null)
				menu.addUnbindable(item.toDraw());
		}
	}

	public static void addUnbindables_(TightTextMenu<?> menu,
			List<? extends InventoryItemDisplay<?>> displayed) {
		if (displayed == null)
			return;
		final int nb = displayed.size();
		for (int i = 0; i < nb; i++) {
			final InventoryItemDisplay<?> item = displayed.get(i);
			if (item != null)
				menu.addUnbindable(item.item.toDraw());
		}
	}

	void selectedButton(Item item, boolean closeMe) {
		final MenusManager mm = game.getMenusManager();
		if (closeMe)
			mm.closeToggableMenu(ToggableMenu.INVENTORY);

		Item used = null;
		switch (item.getItemKind()) {
		case ARMOR:
		case RING:
		case RUNIC:
		case SHIELD:
		case SPELL:
		case WEAPON:
			used = item;
			break;
		case BOMB:
			/* Because bombs are used one at a time */
			used = Bombs.getReadOnly(((Bomb) item).getBombKind());
			break;
		case POTION:
			/* Because potions are used one at a time */
			used = Potions.getReadOnly(((Potion) item).getPotionKind());
			break;
		}
		if (used == null) {
			/* Fallback.. */
			Global.errLog(Tags.GAME, "Unmatched value: " + item.getItemKind() + ". Recovering...");
			used = item;
		}

		/* Close me */
		mm.closeToggableMenu(ToggableMenu.INVENTORY);
		/* Open next menu, to the right */
		mm.openItemActionPanel(player, used, false);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.INVENTORY;
	}

	@Override
	protected void selectedButton(int i) {
		final int csz = content.size();
		if (csz == i) {
			cancel();
			return;
		} else if (csz < i) {
			Global.errLog(Tags.MENUS, getClass().getSimpleName() + ": ignoring out of bounds button index: "
					+ i + " to avoid crashing. Maximum index is " + (content.size() - 1));
			return;
		}

		final InventoryItemDisplay<Color> iid = content.get(i);

		final Item item = iid.item;
		if (item == null)
			/* A placeholder */
			return;

		Global.infoLog(Tags.MENUS, "Selected " + iid.display.toString());

		selectedButton(item, true);
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.INVENTORY);
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		return text.isEmpty() ? -1 : 0;
	}
}
