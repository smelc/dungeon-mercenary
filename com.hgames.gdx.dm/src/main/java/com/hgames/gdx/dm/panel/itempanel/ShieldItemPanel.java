package com.hgames.gdx.dm.panel.itempanel;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.gdx.dm.GDXGame;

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
