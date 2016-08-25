package com.hgames.shared.item;

import java.util.EnumMap;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IAnimation;
import com.hgames.shared.Tags;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.Forge;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic.RunicKind;

/**
 * @author smelC
 */
public abstract class ForgeSolver<U> extends StuffSolver<U, Forge> {

	/** The item affected by the forge */
	protected final ItemWithRunics affected;

	protected ForgeSolver(Game<U> game, IAnimateElement ae, Forge forge, ItemWithRunics item) {
		super(game, ae, forge);
		this.affected = item;
	}

	/**
	 * @author smelC
	 * @param <U>
	 */
	public static class MeltSolver<U> extends ForgeSolver<U> {

		protected EnumMap<RunicKind, Integer> melt;

		public MeltSolver(Game<U> game, IAnimateElement ae, Forge forge, ItemWithRunics item) {
			super(game, ae, forge, item);
		}

		@Override
		public void solve() {
			final Inventory inventory = ae.getInventory();
			if (!inventory.containsNonRunic(affected)) {
				Global.log(Tags.GAME, "Unexpected state in ForgeSolver::solveMelt", true);
				return;
			}
			melt = melt(affected);
			int nb = 0;
			for (RunicKind rk : melt.keySet()) {
				final Integer level = melt.get(rk);
				if (level == null || level < 0)
					/* Should not happen */
					continue;
				inventory.addPositiveRunic(rk, level);
				nb += level;
			}
			if (0 < nb) {
				inventory.removeNonPotionNonRunic(affected);
				final Global global = game.getGlobal();
				game.writeInInfoPanel(global.messages.youBatterYourOnTheForgeAndExtract(affected, nb), null);
				IAnimation.Sequence.createTenSparks(ae.getLevel(), ae.toCoord(), global.detailRNG,
						getTinters());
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
					result.put(rk, level);
				}
			}
			return result;
		}
	}

}
