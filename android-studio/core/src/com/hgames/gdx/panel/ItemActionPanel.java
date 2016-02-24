package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
import com.hgames.gdx.input.UniformInputListener;
import com.hgames.shared.Global;
import com.hgames.shared.IGame.RenderingNeeds;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.ArmorSolver;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.BombSolver;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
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
final class ItemActionPanel extends ConcreteButtonsPanel {

	private final IAnimateElement player;
	private final Item item;
	private final List<IColoredString<Color>> text;
	Boolean weaponOrShieldWieldProposal;
	Boolean armorEquipProposal;

	private final InventoryPanel caller;

	ItemActionPanel(GDXGame game, IAnimateElement player, List<IColoredString<Color>> buttonTexts, Item item,
			List<IColoredString<Color>> text, InventoryPanel caller) {
		super(game, buttonTexts);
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
				final MenusManager mm = (MenusManager) game.getMenusManager();
				/* Close 'this' */
				mm.closeAnyMenu();
				final IMessages msgs = game.getGlobal().messages;
				final List<IColoredString<Color>> desc = game.getColorCenter()
						.translate(msgs.getDescriptions().describe(player, item));
				if (desc.isEmpty()) {
					desc.add(IColoredString.Impl.<Color> create("", null));
					desc.add(IColoredString.Impl.<Color> create("Sorry this item has no description yet :-(",
							null));
					desc.add(IColoredString.Impl.<Color> create("", null));
				}
				final ConcreteTextPanel ctp = new ConcreteTextPanel(game);
				ctp.init(desc);
				mm.openTextPanel(ctp, true);

				ctp.addListener(new UniformInputListener() {

					boolean first = true;

					@Override
					public boolean keyUp(InputEvent event, int keycode) {
						if (first) {
							/*
							 * I don't get why, but this is received right after
							 * opening the panel. We need to skip it to avoid
							 * closing it right away.
							 */
							first = false;
							return true;
						} else
							return super.keyUp(event, keycode);
					}

					@Override
					public boolean mouseMoved(InputEvent event, float x, float y) {
						/* Don't do anything */
						return false;
					}

					@Override
					protected void doIt() {
						/* Close ctp */
						game.getMenusManager().closeAnyMenu();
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
			if (i == 0) {
				wak = weaponOrShieldWieldProposal ? WeaponOrShieldActionKind.WIELD
						: WeaponOrShieldActionKind.UNEQUIP;
			} else {
				assert i == 1;
				wak = WeaponOrShieldActionKind.DROP;
			}
			new WeaponOrShieldSolver(game, item, wak).solve();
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
			new ArmorSolver<Color>(game, player, (IArmor) item, aak).solve();
			break;
		}
	}
}