package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.level.Level;

/**
 * @author smelC
 * @param <U>
 */
public abstract class AltarSolver<U> extends StuffSolver<U, Altar> {

	public AltarSolver(Game<U> game, IAnimateElement ae, Altar item) {
		super(game, ae, item);
	}

	/**
	 * @author smelC
	 */
	public static class WarOrChaosAltarSolver<U> extends AltarSolver<U> {

		/** The item to boost. Must be a weapon if this a war solver. */
		protected final ItemWithRunics iwr;

		/** The runic to double. It belongs to {@link #iwr}. */
		protected final IRunic runic;

		protected boolean warOrChaos;

		public WarOrChaosAltarSolver(Game<U> game, IAnimateElement ae, Altar item, ItemWithRunics w,
				IRunic runic, boolean warOrChaos) {
			super(game, ae, item);
			this.iwr = w;
			this.runic = runic;
			this.warOrChaos = warOrChaos;
		}

		@Override
		public void solve() {
			Global.infoLog(Tags.GAME, "Applying war altar on: " + iwr + " and " + runic);

			final RunicKind rk = runic.getRunicKind();
			ItemWithRunics novel = iwr.changeRunicKindLevel(rk, /* Double it */ runic.getLevel());

			if (novel != iwr) {
				Global.infoLog(Tags.GAME, "Altar war solving: change weapon from " + iwr + " to " + novel);
				final Inventory inventory = ae.getInventory();
				inventory.replace(iwr, novel);
				if (warOrChaos) {
					/* Cut life by 33% */
					final int fh = ae.getFullHealth();
					final int newFH = (int) Math.ceil(fh * 0.66f);
					final int currentHealth = ae.getHealth();
					if (currentHealth < newFH) {
						ae.setHealth(newFH);
						Global.infoLog(Tags.GAME,
								"Altar war solving: reduced health from " + currentHealth + " to " + newFH);
					}
					ae.setFullHealth(newFH);
					Global.infoLog(Tags.GAME,
							"Altar war solving: reduced full health from " + fh + " to " + newFH);
				} else {
					/* Curse item */
					final ItemWithRunics novelnovel = novel.curse();
					inventory.replace(novel, novelnovel);
				}
				final Level<?> level = ae.getLevel();
				game.addAnimation(new IAnimation.Nine(level, 1f, ae.toCoord(), rk.getColor(), false));

				final Global global = game.getGlobal();

				level.deactivateAltar(global.detailRNG, item);

				if (warOrChaos)
					game.writeInInfoPanel(global.messages.youFeelThatYourWeaponAbsorbsYourVitalEnergy(
							((IWeapon) iwr).getWeaponKind()), null);
				else
					game.writeInInfoPanel(global.messages.yourFooMergesWithYourBody(novel), null);

				game.getMenusManager().closeAnyMenu();
			} else {
				Global.errLog(Tags.GAME,
						"Unexpected state in " + getClass().getSimpleName() + "::solveWar1(IWeapon, IRunic)");
			}
		}

	}

}
