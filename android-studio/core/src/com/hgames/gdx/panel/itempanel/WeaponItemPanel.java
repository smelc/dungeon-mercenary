package com.hgames.gdx.panel.itempanel;

import com.hgames.gdx.GDXGame;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;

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
