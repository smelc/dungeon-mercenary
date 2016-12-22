package com.hgames.gdx.panel.itempanel;

import com.hgames.gdx.GDXGame;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Shield;

/**
 * The instantiation of {@link ItemPanel} for shields.
 * 
 * @author smelC
 */
public final class ShieldItemPanel extends WeaponOrShieldItemPanel<Shield> {

	public ShieldItemPanel(GDXGame game, IAnimate player, Shield item, boolean reopenInventoryAtCancel) {
		super(game, player, item, reopenInventoryAtCancel);
	}

	private ShieldItemPanel(GDXGame game, IAnimate player, Shield item, WeaponOrShieldActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected ShieldItemPanel recreate() {
		return new ShieldItemPanel(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected boolean isForWeaponOrForShield() {
		return false;
	}
}
