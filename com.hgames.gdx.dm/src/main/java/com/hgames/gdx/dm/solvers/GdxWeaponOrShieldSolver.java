package com.hgames.gdx.dm.solvers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.IGameMenusManager;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.item.AbstractWeaponOrShieldSolver;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.gdx.dm.GDXGame;

/**
 * @author smelC
 */
public final class GdxWeaponOrShieldSolver extends AbstractWeaponOrShieldSolver<Color> {

	protected final GDXGame gdxGame;

	public GdxWeaponOrShieldSolver(GDXGame gdxGame, ItemWithRunics item, WeaponOrShieldActionKind wak,
			boolean shouldSuggestPanelShortcut) {
		super(gdxGame, item, wak, shouldSuggestPanelShortcut);
		this.gdxGame = gdxGame;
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
				setConsumeTurn();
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
				setConsumeTurn();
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
					setConsumeTurn();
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
		return item instanceof Weapon;
	}

	private void equip(Inventory inventory, boolean rightHand) {
		final String msg;
		if (forWeapon())
			msg = game.getGlobal().messages.youWield((Weapon) item, rightHand);
		else
			msg = game.getGlobal().messages.youStrapOnYourArm((Shield) item, rightHand);
		game.getMessageService().write(msg);
		inventory.equip(item);
	}
}