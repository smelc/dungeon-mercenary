package com.hgames.gdx.closed.panel.itempanel;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.gdx.closed.GDXGame;

/**
 * The instantiation of {@link ItemPanel} for weapons.
 * 
 * @author smelC
 */
public final class WeaponItemPanel extends WeaponOrShieldItemPanel<Weapon> {

	public WeaponItemPanel(GDXGame game, IAnimate player, Weapon item, boolean reopenInventoryAtCancel) {
		super(game, player, item, reopenInventoryAtCancel);
	}

	private WeaponItemPanel(GDXGame game, IAnimate player, Weapon item, WeaponOrShieldActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected WeaponItemPanel recreate() {
		return new WeaponItemPanel(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected boolean isForWeaponOrForShield() {
		return true;
	}
}
