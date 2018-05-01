package com.hgames.gdx.closed.panel.itempanel;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item.WeaponOrShieldActionKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The instantiation of {@link ItemPanel} for shields.
 * 
 * @author smelC
 */
public final class ShieldItemPanel<I extends ILevelIdentifier> extends WeaponOrShieldItemPanel<I, Shield> {

	public ShieldItemPanel(GDXGame<I> game, IAnimate player, Shield item, boolean reopenInventoryAtCancel) {
		super(game, player, item, reopenInventoryAtCancel);
	}

	private ShieldItemPanel(GDXGame<I> game, IAnimate player, Shield item, WeaponOrShieldActionKind[] actions,
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected ShieldItemPanel<I> recreate() {
		return new ShieldItemPanel<I>(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected boolean isForWeaponOrForShield() {
		return false;
	}
}
