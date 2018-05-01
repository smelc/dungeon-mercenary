package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation.Action;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.InventoryItemDisplay;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * The panel displaying the inventory.
 * 
 * @author smelC
 */
public class InventoryPanel<I extends ILevelIdentifier> extends InGameMenu<I> {

	/** The player whose inventory is being open */
	protected final IAnimate player;

	protected final List<InventoryItemDisplay<Color>> content;

	protected final boolean skipFirstEntry;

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
	 * @param content
	 *            A list forgotten by the caller.
	 */
	public InventoryPanel(GDXGame<I> game, IAnimate player, List<InventoryItemDisplay<Color>> content) {
		super(game);

		this.content = content;
		this.player = player;

		boolean sfe = false;

		/* Header is written in SkeletalInventory::present */

		final int csz = content.size();
		final List<IColoredString<Color>> buttonTexts = Lists.newArrayListWithExpectedSize(csz);
		for (int i = 0; i < csz; i++) {
			final InventoryItemDisplay<Color> c = content.get(i);
			if (c.item == null) {
				/* A placeholder. Should be the first or the last item. */
				assert i == 0 || i == csz - 1;
				if (i == 0)
					sfe = true;
			}
			buttonTexts.add(c.toColoredString());
		}

		buttonTexts.add(IColoredString.Impl.<Color>create(game.getMessages().cancel()));

		this.skipFirstEntry = sfe;
		if (sfe)
			addDoNotBind(0);

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the latter does
		 * bindings
		 */
		addUnbindables_(this, content);
		/*
		 * So that 'i' isn't bound by this panel, and can be used to toggle the
		 * inventory.
		 */
		addUnbindable(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_INVENTORY_PANEL));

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

	public static void addUnbindables_(TightTextMenu<?> menu, List<? extends InventoryItemDisplay<?>> displayed) {
		if (displayed == null)
			return;
		final int nb = displayed.size();
		for (int i = 0; i < nb; i++) {
			final InventoryItemDisplay<?> item = displayed.get(i);
			if (item != null && item.item != null)
				menu.addUnbindable(item.item.toDraw());
		}
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.INVENTORY;
	}

	protected void selectedButton(Item item, boolean closeMe) {
		final MenusManager<?> mm = game.getMenusManager();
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
		final int csz = content.size();
		if (csz == i) {
			cancel();
			return;
		} else if (csz < i) {
			Global.errLog(Tags.MENUS, getClass().getSimpleName() + ": ignoring out of bounds button index: " + i
					+ " to avoid crashing. Maximum index is " + (content.size() - 1));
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
		switch (text.size()) {
		case 0:
			return -1;
		case 1:
			return skipFirstEntry ? -1 : 0;
		default:
			return skipFirstEntry ? 1 : 0;
		}
	}
}
