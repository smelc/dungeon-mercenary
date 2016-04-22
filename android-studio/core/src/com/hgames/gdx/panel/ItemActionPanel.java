package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.IGame.RenderingNeeds;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.ArmorSolver;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.BombSolver;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * The panel opened from {@link InventoryPanel}.
 * 
 * @author smelC
 */
final class ItemActionPanel extends StuffPanel {

	private final IAnimateElement player;
	private final Item item;
	private final List<IColoredString<Color>> text;
	Boolean weaponOrShieldWieldProposal;
	Boolean armorEquipProposal;

	private final InventoryPanel caller;

	ItemActionPanel(GDXGame game, IAnimateElement player, List<IColoredString<Color>> text, Item item,
			InventoryPanel caller) {
		super(game, text);
		this.player = player;
		this.item = item;
		this.text = text;

		this.caller = caller;
	}

	@Override
	protected void selectedButton(int i) {
		try {
			final int tsz = text.size();
			if (i == 0) {
				/* Selected the item's description O_o */
				Global.log(Tags.MENUS, "Unexpected button index in action menu: " + i);
				return;
			} else if (i == tsz - 2) {
				/* The description button */
				Global.log(Tags.MENUS, "Selected description");
				final IMessages msgs = game.getGlobal().messages;
				final List<IColoredString<IColor>> desc = msgs.getDescriptions().describe(player, item);
				if (desc.isEmpty()) {
					desc.add(IColoredString.Impl.<IColor> create("", null));
					desc.add(IColoredString.Impl.<IColor> create("Sorry this item has no description yet :-(",
							null));
					desc.add(IColoredString.Impl.<IColor> create("", null));
				}
				DescriptionPanel.openDescriptionPanel(game, new DescriptionPanel(desc, game) {
					@Override
					protected void atClosing() {
						/* Reopen item action dialog */
						caller.selectedButton(item, false);
					}
				});
			} else if (i == tsz - 1) {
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

		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, since runics should not make it to the
			 * inventory
			 */
			break;
		case BOMB: {
			new BombSolver<Color>(game, player, (Bomb) item, BombActionKind.values()[i]).solve();
			break;
		}
		case POTION: {
			new PotionSolver<Color>(game, (Potion) item, PotionActionKind.values()[i]).solve();
			break;
		}
		case SHIELD:
		case WEAPON: {
			final WeaponOrShieldActionKind wak;
			assert weaponOrShieldWieldProposal != null;
			final ItemWithRunics iwr = (ItemWithRunics) item;
			if (i == 0) {
				wak = weaponOrShieldWieldProposal ? WeaponOrShieldActionKind.WIELD
						: WeaponOrShieldActionKind.UNEQUIP;
			} else {
				assert i == 1;
				wak = WeaponOrShieldActionKind.DROP;
			}
			if (wak == WeaponOrShieldActionKind.UNEQUIP && iwr.isCursed())
				/* Haha you won't escape */
				openUnequidCursedDialog();
			else
				new WeaponOrShieldSolver(game, iwr, wak).solve();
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
			if (aak == ArmorActionKind.UNEQUIP && ((ItemWithRunics) item).isCursed())
				openUnequidCursedDialog();
			else
				new ArmorSolver<Color>(game, player, (IArmor) item, aak).solve();
			break;
		}
	}

	private void openUnequidCursedDialog() {
		final List<IColoredString<IColor>> text = new ArrayList<>(1);
		text.add(IColoredString.Impl.<IColor> create(game.getGlobal().messages.youCannotUnequip(item, true),
				null));
		DescriptionPanel.openWarningDescriptionPanel(game, new DescriptionPanel(text, game) {
			@Override
			protected void atClosing() {
				final ItemActionPanel fresh = new ItemActionPanel(game, player, ItemActionPanel.this.text,
						item, caller);
				game.getMenusManager().openMenuAtMapTopWhat(fresh, true, false);
			}
		});
	}
}