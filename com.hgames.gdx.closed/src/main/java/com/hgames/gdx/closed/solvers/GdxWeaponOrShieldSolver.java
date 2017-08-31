package com.hgames.gdx.closed.solvers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.item.AbstractWeaponOrShieldSolver;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.inventory.Inventory;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;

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
		final boolean rightHandFree = inventory.getFirstHand() == null;
		final boolean leftHandFree = inventory.getSecondHand() == null;
		final boolean forWeapon = forWeapon();
		if ((forWeapon && (rightHandFree || leftHandFree))
				|| (!forWeapon && (leftHandFree || inventory.getSecondHand() instanceof Shield))) {
			if (!forWeapon && inventory.getSecondHand() instanceof Shield) {
				/* Unequip current shield, to give space for the second one */
				final boolean unequiped = inventory.unequip(inventory.getSecondHand());
				assert unequiped;
			}
			/* else no need to unequip anything */
			equip(inventory, forWeapon() ? rightHandFree : false);
			setConsumeTurn();
			/*
			 * Close the wield/description/cancel menu that triggered {@code
			 * this}.
			 */
			game.getMenusManager().closeAnyMenu();
		} else {
			/*
			 * Need to unequip something. We need to propose whether to unequip
			 * the right hand or the left hand.
			 */
			final IGameMenusManager mm = game.getMenusManager();
			mm.closeAnyMenu();
			mm.openUnequipMenu(ae, item);
		}
	}

	protected boolean forWeapon() {
		return item instanceof Weapon;
	}

	private void equip(Inventory inventory, boolean rightHand) {
		final IMessages msgs = game.getMessages();
		final String msg = forWeapon() ? msgs.youWield((Weapon) item, rightHand)
				: msgs.youStrapOnYourArm((Shield) item, rightHand);
		game.getMessageService().write(msg);
		inventory.equip(item);
	}
}