package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.IRunic.RunicKind;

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

		final HColorCenter<U> hcc = game.getColorCenter();
		game.writeInInfoPanel(game.getGlobal().messages.youTransmute(hcc, item, out));

		game.getAnimationsPerformer()
				.enqueueAnimation(IAnimation.Sequence.createNineCircleGradient(ae.getLevel(),
						IAnimation.Sequence.DEFAULT_NINE_CIRCLE_DURATION, ae.toCoord(), item.getColor(),
						out.getColor(), false));
	}

}
