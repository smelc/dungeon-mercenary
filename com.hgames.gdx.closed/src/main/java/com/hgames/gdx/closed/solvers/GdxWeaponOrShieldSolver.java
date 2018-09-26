package com.hgames.gdx.closed.solvers;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.item.AbstractWeaponOrShieldSolver;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryEquipResult;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.IMessages.Hands;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public final class GdxWeaponOrShieldSolver<I extends ILevelIdentifier> extends AbstractWeaponOrShieldSolver<I, Color> {

	public GdxWeaponOrShieldSolver(GDXGame<I> gdxGame, ItemWithRunics item, WeaponOrShieldActionKind wak,
			boolean shouldSuggestPanelShortcut) {
		super(gdxGame, item, wak, shouldSuggestPanelShortcut);
	}

	@Override
	protected void wield() {
		/* What happens when 'wield' is chosen */
		/*
		 * If the rogue has no hand free, we open a menu to propose to unequip
		 * something.
		 */
		final IInventory inventory = ae.getInventory();
		if (inventory == null) {
			Gdx.app.log(Tags.GAME, "Unexpected state: player has no inventory, yet inventory is being shown");
			/* In doubt */
			return;
		}
		final boolean forWeapon = forWeapon();
		if (inventory.equip(item, true).equipped) {
			/* no need to unequip anything */
			final InventoryEquipResult iep = inventory.equip(item, false);
			if (iep.equipped) {
				setConsumeTurn();
				final IMessages msgs = game.getMessages();
				final Hands hands = iep.toHands();
				assert hands != null;
				final String msg = forWeapon()
						? msgs.youWield((Weapon) item, hands, game.getTitle().useSpecialAttacks())
						: msgs.youStrapOnYourArm((Shield) item);
				game.getMessageService().write(msg);
			} else {
				Global.errLog(Tags.INVENTORY, "Cannot equip " + item + ", whereas it seemed possible");
			}
			/*
			 * Close the wield/description/cancel menu that triggered {@code this}.
			 */
			game.getMenusManager().closeAnyMenu();
		} else {
			final boolean twoHanded = forWeapon && ((Weapon) item).getWeaponKind().isTwoHanded();
			final boolean choice = inventory.getFirstHand() != null && inventory.getSecondHand() != null;
			final IGameMenusManager mm = game.getMenusManager();
			if (twoHanded || !choice) {
				/*
				 * One hand, or both hands needs to be unequiped, state it and ask for
				 * confirmation
				 */
				final List<ItemWithRunics> toUnequip = new ArrayList<ItemWithRunics>();
				final Weapon firstHand = inventory.getFirstHand();
				if (firstHand != null)
					toUnequip.add(firstHand);
				final ItemWithRunics secondHand = inventory.getSecondHand();
				if (secondHand != null)
					toUnequip.add(secondHand);
				assert !toUnequip.isEmpty();
				mm.closeAnyMenu();
				mm.openUnequipStatement(ae, toUnequip, item);
			} else {
				assert !twoHanded && choice;
				/*
				 * There's a choice in unequiping. We need to propose whether to unequip the
				 * right hand or the left hand.
				 */
				mm.closeAnyMenu();
				mm.openUnequipMenu(ae, item);
			}
		}
	}

	private boolean forWeapon() {
		return item instanceof Weapon;
	}

}