package com.hgames.core.item;

import java.util.EnumMap;

import com.hgames.core.Global;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * @param <U>
 */
public final class ForgeMeltSolver<I extends ILevelIdentifier, U> extends StuffSolver<I, U, Forge> {

	/** The item affected by the forge */
	protected final ItemWithRunics affected;
	protected EnumMap<RunicKind, Integer> melt;

	public ForgeMeltSolver(Game<I, U> game, IAnimate ae, Forge forge, ItemWithRunics item) {
		super(game, ae, forge);
		this.affected = item;
	}

	@Override
	public void solve() {
		final IInventory inventory = ae.getInventory();
		if (!inventory.containsNonRunic(affected)) {
			Global.log(Tags.GAME, "Unexpected state in ForgeSolver::solveMelt", true);
			return;
		}
		melt = melt(affected);
		int nb = 0;
		for (RunicKind rk : melt.keySet()) {
			final Integer level = melt.get(rk);
			if (level == null || level.intValue() < 0)
				/* Should not happen */
				continue;
			final int ilevel = level.intValue();
			inventory.addPositiveRunic(rk, ilevel);
			nb += ilevel;
		}
		if (0 < nb) {
			inventory.removeNonStackable(affected);
			final Global global = game.getGlobal();
			game.getMessageService().write(game.getMessages().youBatterYourOnTheForgeAndExtract(affected, nb));
			IAnimation.Sequence.createTenSparks(ae.getLevel(), ae.toCoord(), global.detailRNG, false, null, getTinters());
			item.consumeOneMeltingCharge();
		}
	}

	/**
	 * Must be called after {@link #solve()}.
	 */
	public /* @Nullable */ EnumMap<RunicKind, Integer> getMelt() {
		return melt;
	}

	private IColor[] getTinters() {
		final RunicKind[] values = RunicKind.values();
		final IColor[] result = new IColor[values.length];
		for (int i = 0; i < values.length; i++)
			result[i] = values[i].getColor();
		return result;
	}

	public static boolean meltable(/* @Nullable */ IRunics runics) {
		if (runics == null)
			return false;
		final EnumMap<RunicKind, IRunic> rks = runics.getRunics();
		for (RunicKind rk : rks.keySet()) {
			final IRunic r = rks.get(rk);
			if (0 < r.getLevel())
				return true;
		}
		return false;
	}

	/**
	 * @return All values are > 0.
	 */
	private static EnumMap<RunicKind, Integer> melt(ItemWithRunics iwr) {
		final EnumMap<RunicKind, Integer> result = new EnumMap<RunicKind, Integer>(RunicKind.class);
		final IRunics runics = iwr.getRunics();
		if (runics != null) {
			for (RunicKind rk : RunicKind.values()) {
				final int level = runics.getLevel(rk);
				if (level <= 0)
					/* Negative runics are discarded */
					continue;
				result.put(rk, Integer.valueOf(level));
			}
		}
		return result;
	}
}
