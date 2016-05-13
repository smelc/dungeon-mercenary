package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;

import squidpony.panel.IColoredString;

/**
 * The panel displaying the inventory.
 * 
 * @author smelC
 */
public class InventoryPanel extends ConcreteButtonsPanel {

	/** The player whose inventory is being open */
	protected final IAnimateElement player;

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

	public InventoryPanel(GDXGame game, IAnimateElement player, int maxWidth, int maxHeight,
			List<InventoryItemDisplay<Color>> content) {
		/*
		 * We want panels to be preallocated, to benefit of the scrolling
		 * facility of ButtonsPanel
		 */
		super(game, staticBuildPanel(game, maxWidth, maxHeight), staticBuildPanel(game, maxWidth, maxHeight),
				null);

		this.content = new ArrayList<InventoryItemDisplay<Color>>(content);
		this.player = player;

		final List<IColoredString<Color>> buttonTexts = Utils.newArrayListWithCapacity(content.size());
		for (InventoryItemDisplay<Color> c : this.content)
			buttonTexts.add(c.toColoredString());
		final int nbb = buttonTexts.size();

		init(buttonTexts);

		this.unbindable = new HashSet<Character>();
		/* Because 'ǿ' isn't very convenient to enter.. */
		this.unbindable.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE).toDraw());
		/* Because 'ρ' isn't very convenient to enter.. */
		this.unbindable.add(Constants.RUNIC);
		/*
		 * So that 'i' isn't bound by this panel, and can be used to toggle the
		 * inventory
		 */
		this.unbindable.add(game.getKeysInterpretation().getToggleInventory());

		final HColorCenter<Color> cc = game.getColorCenter();
		this.bgColor = cc.getInventoryBackgroundColor();
		this.borderMargin = game.getSizeManager().cellWidth / 2;
		this.borderColor = cc.getInventoryBorderColor();

		this.buttonsAlignment = new int[nbb];
		for (int i = 0; i < nbb; i++)
			/* Align to the left */
			this.buttonsAlignment[i] = -1;

		this.enableScrolling = true;
	}

	void selectedButton(Item item, boolean closeMe) {
		final MenusManager mm = game.getMenusManager();
		if (closeMe)
			mm.closeInventory();

		Item used = null;
		switch (item.getItemKind()) {
		case BOMB:
		case ARMOR:
		case RUNIC:
		case SHIELD:
		case WEAPON:
			used = item;
			break;
		case POTION:
			/* Because potions are used one at a time */
			/* Works because we don't identify potions with == */
			used = new Potion.Impl(((Potion) item).getPotionKind(), 1);
			break;
		}
		if (used == null) {
			/* Fallback.. */
			Global.log(Tags.GAME, "Unmatched value: " + item.getItemKind() + ". Recovering...");
			used = item;
		}

		final ItemActionPanel bp = new ItemActionPanel(game, player, used);

		mm.openMenuAtMapTopWhat(bp, true, false);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.INVENTORY;
	}

	@Override
	protected void selectedButton(int i) {
		if (content.size() <= i) {
			Global.log(Tags.MENUS, getClass().getSimpleName() + ": ignoring out of bounds button index: " + i
					+ "Avoiding crash . Maximum index is " + (content.size() - 1));
			return;
		}

		final InventoryItemDisplay<Color> iid = content.get(i);

		final Item item = iid.item;
		if (item == null)
			/* A placeholder */
			return;

		Global.log(Tags.MENUS, "Selected " + iid.display.toString());

		selectedButton(item, true);
	}

}
