package com.hgames.gdx.panel;

import com.badlogic.gdx.Gdx;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.AbstractWeaponOrShieldSolver;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Shield;

/**
 * @author smelC
 */
final class WeaponOrShieldSolver extends AbstractWeaponOrShieldSolver {

	protected final GDXGame gdxGame;

	/** The element whose inventory is being open */
	protected final IAnimateElement ae;

	WeaponOrShieldSolver(GDXGame gdxGame, IAnimateElement ae, Item item, WeaponOrShieldActionKind wak) {
		super(gdxGame, item, wak);
		this.gdxGame = gdxGame;
		this.ae = ae;
	}

	@Override
	protected void wield() {
		/* What happens when 'wield' is chosen */
		/*
		 * If the rogue has no hand free, we open a menu to propose to unequip
		 * something.
		 */
		final Inventory inventory = ae.getInventory();
		if (inventory == null) {
			Gdx.app.log(Tags.GAME, "Unexpected state: player has no inventory, yet inventory is being shown");
			/* In doubt */
			return;
		}
		final boolean rightHand = inventory.getFirstHand() == null;
		final boolean leftHand = inventory.getSecondHand() == null;
		if (forWeapon()) {
			if (rightHand || leftHand) {
				/* No need to unequip anything */
				equip(inventory, rightHand);
			} else {
				/*
				 * Need to unequip something. We need to propose whether to
				 * unequip the right hand or the left hand.
				 */
				final IGameMenusManager mm = game.getMenusManager();
				mm.closeInventory();
				gdxGame.getRenderingNeeds().stage |= true;
				/* Effectively clear the InventoryPanel */
				gdxGame.render(Gdx.app.getGraphics().getDeltaTime());
				mm.openUnequipMenu(ae, item);
			}
		} else {
			/* for shield */
			if (leftHand) {
				/* No need to unequip anything */
				equip(inventory, rightHand);
			} else {
				/*
				 * The left hand MUST be the one unequipped. Unequipping it and
				 * then wielding.
				 */
				final Item secondHand = inventory.getSecondHand();
				if (secondHand == null) {
					Global.log(Tags.GAME, "Unexpected state in WeaponOrShieldSolver for a shield");
					/* In doubt */
					gdxGame.getRenderingNeeds().setAllExceptResize(true);
					return;
				}
				final boolean unequipped = inventory.unequip(secondHand);
				if (unequipped) {
					equip(inventory, false);
				} else {
					/* Weird */
					Global.log(Tags.GAME,
							"Unexpected state in WeaponOrShieldSolver. Cannot unequip second hand.");
					/* In doubt */
					gdxGame.getRenderingNeeds().setAllExceptResize(true);
				}
			}
		}
	}

	protected boolean forWeapon() {
		return item instanceof IWeapon;
	}

	private void equip(Inventory inventory, boolean rightHand) {
		final String msg;
		if (forWeapon())
			msg = game.getGlobal().messages.youWield((IWeapon) item, rightHand);
		else
			msg = game.getGlobal().messages.youStrapOnYourArm((Shield) item, rightHand);
		game.writeInInfoPanel(msg, null);
		inventory.equip(item);
	}
}