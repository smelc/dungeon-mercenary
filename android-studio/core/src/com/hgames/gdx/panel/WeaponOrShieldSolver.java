package com.hgames.gdx.panel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.item.AbstractWeaponOrShieldSolver;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Shield;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
final class WeaponOrShieldSolver extends AbstractWeaponOrShieldSolver<Color> {

	protected final GDXGame gdxGame;

	WeaponOrShieldSolver(GDXGame gdxGame, ItemWithRunics item, WeaponOrShieldActionKind wak) {
		super(gdxGame, item, wak);
		this.gdxGame = gdxGame;
	}

	@Override
	public void doThrow(Coord where) {
		Global.log(Tags.GAME, "Weapons and shield should not be thrown for the moment. This is a bug.", true);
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
				/*
				 * Close the wield/description/cancel menu that triggered {@code
				 * this}.
				 */
				game.getMenusManager().closeAnyMenu();
			} else {
				/*
				 * Need to unequip something. We need to propose whether to
				 * unequip the right hand or the left hand.
				 */
				final IGameMenusManager mm = game.getMenusManager();
				mm.closeAnyMenu();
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
					Global.errLog(Tags.GAME, "Unexpected state in WeaponOrShieldSolver for a shield");
					/* In doubt */
					gdxGame.requestRendering();
					return;
				}
				final boolean unequipped = inventory.unequip(secondHand);
				if (unequipped) {
					equip(inventory, false);
				} else {
					/* Weird */
					Global.errLog(Tags.GAME,
							"Unexpected state in WeaponOrShieldSolver. Cannot unequip second hand.");
					/* In doubt */
					gdxGame.requestRendering();
				}
			}
			game.getMenusManager().closeAnyMenu();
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