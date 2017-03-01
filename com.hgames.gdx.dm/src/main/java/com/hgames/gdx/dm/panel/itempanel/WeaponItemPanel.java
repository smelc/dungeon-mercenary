package com.hgames.gdx.dm.panel.itempanel;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.dm.item.weapon.IWeapon;
import com.hgames.gdx.dm.GDXGame;

/**
 * The instantiation of {@link ItemPanel} for weapons.
 * 
 * @author smelC
 */
public final class WeaponItemPanel extends WeaponOrShieldItemPanel<IWeapon> {

	public WeaponItemPanel(GDXGame game, IAnimate player, IWeapon item, boolean reopenInventoryAtCancel) {
		super(game, player, item, reopenInventoryAtCancel);
	}

	private WeaponItemPanel(GDXGame game, IAnimate player, IWeapon item, WeaponOrShieldActionKind[] actions,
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
