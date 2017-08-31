package com.hgames.core.item;

import com.hgames.core.Global;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.Inventory;
import com.hgames.core.item.inventory.InventoryAddResult;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public final class ForgeTransmuteSolver<U> extends StuffSolver<U, RunicKind> {

	protected final RunicKind out;

	public ForgeTransmuteSolver(Game<U> game, IAnimate ae, RunicKind in, RunicKind out) {
		super(game, ae, in);
		this.out = out;
	}

	@Override
	public void solve() {
		Global.infoLog(Tags.GAME, "Transmuting " + item + " into " + out);

		final Inventory inventory = ae.getInventory();
		if (!inventory.containsRunic(item, 1)) {
			Global.errLog(Tags.GAME,
					"Trying to transmute " + item + ", but it isn't available. Not doing it.");
			return;
		}
		final boolean rmed = inventory.removeOne(item);
		assert rmed;

		final InventoryAddResult res = inventory.add(IRunic.Util.getReadOnlyLevel1(out));
		assert res.added();

		game.getMessageService().write(game.getGlobal().messages.youTransmute(item, out));

		game.getAnimationsPerformer().enqueueAnimation(IAnimation.Sequence.createNineCircleGradient(
				ae.getLevel(), ae.toCoord(), item.getColor(), out.getColor(), false));
	}

}
