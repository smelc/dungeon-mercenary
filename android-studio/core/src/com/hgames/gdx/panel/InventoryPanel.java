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
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.messages.IMessages;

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
		final MenusManager mm = (MenusManager) game.getMenusManager();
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

		final List<IColoredString<Color>> text = getButtonsTextFor(used);

		final ItemActionPanel bp = new ItemActionPanel(game, player, text, used, text, this);
		bp.weaponOrShieldWieldProposal = weaponOrShieldWieldProposal;
		bp.armorEquipProposal = armorEquipProposal;

		bp.doNotBind = new HashSet<Integer>();
		bp.doNotBind.add(0);

		bp.buttonMargin = 0;

		final int nbb = text.size();
		bp.buttonsAlignment = new int[nbb];
		for (int k = 0; k < nbb; k++)
			/* Align to the right, except the header to the left */
			bp.buttonsAlignment[k] = k == 0 ? -1 : 1;

		mm.openMenuAtMapTopWhat(bp, true, false);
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

	/**
	 * @param item
	 * @return The buttons for {@code item}.
	 */
	private List<IColoredString<Color>> getButtonsTextFor(Item item) {
		weaponOrShieldWieldProposal = null;
		armorEquipProposal = null;

		final IMessages msgs = game.getGlobal().messages;
		final Color c = game.getColorCenter().getDefaultTextColor();
		final List<IColoredString<Color>> result = Utils.newArrayListWithCapacity(4);

		/* Header */
		final HColorCenter<Color> hcc = game.getColorCenter();
		result.add(hcc.translate(item.presentInInventory(hcc, msgs)));

		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, because runics should not make it to the
			 * inventory
			 */
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			break;
		case BOMB: {
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			for (BombActionKind action : BombActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentBombActionKind(action), c));
			break;
		}
		case POTION: {
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			for (PotionActionKind action : PotionActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentPotionActionKind(action), c));
			break;
		}
		case SHIELD:
		case WEAPON: {
			armorEquipProposal = null;
			final WeaponOrShieldActionKind first;
			if (player.getInventory().isInHand(item)) {
				first = WeaponOrShieldActionKind.UNEQUIP;
				weaponOrShieldWieldProposal = false;
			} else {
				first = WeaponOrShieldActionKind.WIELD;
				weaponOrShieldWieldProposal = true;
			}
			result.add(IColoredString.Impl.create(msgs.presentWeaponOrShieldActionKind(first), c));
			result.add(IColoredString.Impl
					.create(msgs.presentWeaponOrShieldActionKind(WeaponOrShieldActionKind.DROP), c));
			break;
		}
		case ARMOR: {
			weaponOrShieldWieldProposal = null;
			final IArmor a = (IArmor) item;
			final ArmorActionKind first;
			if (player.getInventory().wears(a)) {
				first = ArmorActionKind.UNEQUIP;
				armorEquipProposal = false;
			} else {
				first = ArmorActionKind.EQUIP;
				armorEquipProposal = true;
			}
			result.add(IColoredString.Impl.create(msgs.presentArmorActionKind(first), c));
			result.add(IColoredString.Impl.create(msgs.presentArmorActionKind(ArmorActionKind.DROP), c));
			break;
		}
		}
		result.add(IColoredString.Impl.<Color> create(msgs.description(), null));
		result.add(IColoredString.Impl.<Color> create(msgs.cancel(), null));
		return result;
	}

}
