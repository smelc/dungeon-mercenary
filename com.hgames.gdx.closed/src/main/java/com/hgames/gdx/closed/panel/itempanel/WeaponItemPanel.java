package com.hgames.gdx.closed.panel.itempanel;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The instantiation of {@link ItemPanel} for weapons.
 * 
 * @author smelC
 */
public final class WeaponItemPanel<I extends ILevelIdentifier> extends WeaponOrShieldItemPanel<I, Weapon> {

	public WeaponItemPanel(GDXGame<I> game, IAnimate player, Weapon item, boolean reopenInventoryAtCancel) {
		super(game, player, item, reopenInventoryAtCancel);
	}

	private WeaponItemPanel(GDXGame<I> game, IAnimate player, Weapon item, WeaponOrShieldActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected WeaponItemPanel<I> recreate() {
		return new WeaponItemPanel<I>(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected boolean isForWeaponOrForShield() {
		return true;
	}
}
