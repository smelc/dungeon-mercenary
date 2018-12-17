package com.hgames.gdx.closed.panel.items;

import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.input.IKeysInterpretation.Action;
import com.hgames.core.item.Item;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryItemDisplay;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The panel displaying the inventory.
 * 
 * @author smelC
 */
public final class InventoryPanel<I extends ILevelIdentifier> extends ItemsInInventoryPanel<I, Item> {

	/** The player whose inventory is being open */
	protected final IAnimate player;

	/**
	 * Non-{@code null} if a submenu for a weapon or shield is opened (i.e. it only
	 * makes sense when an item has been selected already). Then {@code true} if the
	 * menu proposes to wield a weapon or shield, {@code false} if it proposes to
	 * unequip it.
	 */
	protected Boolean weaponOrShieldWieldProposal;

	/**
	 * Non-{@code null} if a submenu for an armor is opened (i.e. it only makes
	 * sense when an item has been selected already). Then {@code true} if the menu
	 * proposes to equip an armor, {@code false} if it proposes to unequip it.
	 */
	protected Boolean armorEquipProposal;

	/**
	 * @param game
	 * @param player
	 * @param items
	 *            A list forgotten by the caller.
	 */
	private InventoryPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, IAnimate player, List<Item> items,
			MenuShortcutsHelper shelper) {
		super(game, buttons, shelper, items);
		this.player = player;

		setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.INVENTORY));
	}

	public static <I extends ILevelIdentifier> InventoryPanel<I> create(GDXGame<I> game, IAnimate player) {
		final HColorCenter<Color> hcc = game.getColorCenter();

		final List<IColoredString<Color>> buttons;
		final List<Item> items;

		boolean skipFirstEntry = false;

		/* Header is written in SkeletalInventory::present */

		final IInventory inventory = player.getInventory();
		final List<InventoryItemDisplay<Color>> iids;
		if (inventory == null) {
			iids = Collections.<InventoryItemDisplay<Color>>emptyList();
			buttons = Collections.<IColoredString<Color>>emptyList();
			items = Collections.<Item>emptyList();
		} else {
			final boolean showItemCharacter = game.getTitle().showItemCharacter();
			final List<InventoryItemDisplay<IColor>> iidsIC = inventory.present(game.getItemPresenter(),
					showItemCharacter);
			final int sz = iidsIC.size();
			iids = Lists.newArrayListWithExpectedSize(sz);
			buttons = Lists.newArrayListWithExpectedSize(sz);
			items = Lists.newArrayListWithExpectedSize(Math.max(0, sz - 1));
			for (int i = 0; i < sz; i++) {
				final InventoryItemDisplay<IColor> iid = iidsIC.get(i);
				buttons.add(hcc.translate(iid.display));
				if (iid.item != null)
					items.add(iid.item);
				else {
					/* The header */
					assert i == 0;
					skipFirstEntry = true;
				}
			}
		}

		assert skipFirstEntry;

		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		{
			final int idx = buttons.size();
			buttons.add(IColoredString.Impl.<Color>create(game.getMessages().bundle_get("Cancel")));
			shelper.addPredefinedShortcut(Integer.valueOf(idx),
					Character.valueOf(CommonMenuAction.CANCEL.getShortcut()));
		}

		final int nbb = buttons.size();

		if (skipFirstEntry)
			shelper.addDoNotBind(0);

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the latter does
		 * bindings
		 */
		addUnbindables_(shelper, iids);
		/*
		 * So that 'i' isn't bound by this panel, and can be used to toggle the
		 * inventory.
		 */
		shelper.addUnbindables(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_INVENTORY_PANEL));

		switch (nbb) {
		case 0:
			break;
		case 1:
			if (!skipFirstEntry)
				shelper.setFocusedIndex(nbb, 0);
			break;
		default:
			shelper.setFocusedIndex(nbb, skipFirstEntry ? 1 : 0);
			break;
		}

		final InventoryPanel<I> result = new InventoryPanel<I>(game, buttons, player, items, shelper);
		result.backgroundColor = hcc.getInventoryBackgroundColor();
		return result;
	}

	public static void addUnbindables(MenuShortcutsHelper shelper, List<? extends Item> displayed) {
		if (displayed == null)
			return;
		final int nb = displayed.size();
		for (int i = 0; i < nb; i++) {
			final Item item = displayed.get(i);
			if (item != null)
				shelper.addUnbindable(item.toDraw());
		}
	}

	public static void addUnbindables_(MenuShortcutsHelper shelper, List<? extends InventoryItemDisplay<?>> displayed) {
		if (displayed == null)
			return;
		final int nb = displayed.size();
		for (int i = 0; i < nb; i++) {
			final InventoryItemDisplay<?> item = displayed.get(i);
			if (item != null && item.item != null)
				shelper.addUnbindable(item.item.toDraw());
		}
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.INVENTORY;
	}

	protected void selectedButton(Item item, boolean closeMe) {
		final GameMenusManager<?> mm = game.getMenusManager();
		if (closeMe)
			mm.closeToggableMenu(ToggableMenu.INVENTORY);

		Item used = null;
		switch (item.getItemKind()) {
		case ARMOR:
		case MISC:
		case RING:
		case RUNIC:
		case POTION:
		case SHIELD:
		case SPELL:
		case WEAPON:
			used = item;
			break;
		case BOMB:
			/* Because bombs are used one at a time */
			used = Bombs.getReadOnly(((Bomb) item).getBombKind());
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
		mm.openItemActionPanel(player, used, true);
	}

	@Override
	protected void selectedButton(int i) {
		final int jdx = toItemIndex(i);
		switch (jdx) {
		case -2:
			return;
		case -1:
			back();
			return;
		default:
			final Item item = items.get(jdx);
			Global.infoLog(Tags.MENUS, "Selected " + item);
			selectedButton(item, true);
			return;
		}
	}

	@Override
	protected void back() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.INVENTORY);
	}
}
