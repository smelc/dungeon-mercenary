package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.IGame.RenderingNeeds;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.ArmorSolver;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.PotionSolver;

import squidpony.panel.IColoredString;

/**
 * The panel opened from {@link InventoryPanel}.
 * 
 * @author smelC
 */
final class ItemActionPanel extends ConcreteButtonsPanel {

	private final IAnimateElement player;
	private final Item item;
	private final List<IColoredString<Color>> text;
	Boolean weaponOrShieldWieldProposal;
	Boolean armorEquipProposal;

	ItemActionPanel(GDXGame game, IAnimateElement player, List<IColoredString<Color>> buttonTexts, Item item,
			List<IColoredString<Color>> text) {
		super(game, buttonTexts);
		this.player = player;
		this.item = item;
		this.text = text;
	}

	@Override
	protected void selectedButton(int i) {
		try {
			if (i == 0) {
				/* Selected the item's description O_o */
				Global.log(Tags.MENUS, "Unexpected button index in action menu: " + i);
				return;
			} else if (i == text.size() - 1) {
				/* The cancel button */
				Global.log(Tags.MENUS, "Selected cancel");
				final IGameMenusManager mm = game.getMenusManager();
				mm.closeAnyMenu();
				mm.openInventory(player);
			} else
				/* -1 to hide the header */
				selectedButton0(i - 1);
		} finally {
			final RenderingNeeds rn = game.getRenderingNeeds();
			rn.stage |= true;
			rn.infoPanel |= true;
		}
	}

	private void selectedButton0(int i) {
		Global.log(Tags.MENUS, "Selected button: " + text.get(i) + " (" + i + ")");
		final IGameMenusManager mm = game.getMenusManager();

		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, since runics should not make it to the
			 * inventory
			 */
			break;
		case POTION: {
			new PotionSolver(game, (Potion) item, PotionActionKind.values()[i]).solve();
			break;
		}
		case SHIELD:
		case WEAPON: {
			final WeaponOrShieldActionKind wak;
			assert weaponOrShieldWieldProposal != null;
			if (i == 0) {
				wak = weaponOrShieldWieldProposal ? WeaponOrShieldActionKind.WIELD
						: WeaponOrShieldActionKind.UNEQUIP;
			} else {
				assert i == 1;
				wak = WeaponOrShieldActionKind.DROP;
			}
			new WeaponOrShieldSolver(game, player, item, wak).solve();
			break;
		}
		case ARMOR:
			final ArmorActionKind aak;
			assert armorEquipProposal != null;
			if (i == 0)
				aak = armorEquipProposal ? ArmorActionKind.EQUIP : ArmorActionKind.UNEQUIP;
			else {
				assert i == 1;
				aak = ArmorActionKind.DROP;
			}
			new ArmorSolver(game, player, (IArmor) item, aak).solve();
			break;
		}
		/* note: maybe the menu was closed by the solver already */
		mm.closeAnyMenu();
	}

	@Override
	protected boolean y_gdxToSquid() {
		return true;
	}
}