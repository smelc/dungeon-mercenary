package com.hgames.core.item;

import com.hgames.core.Global;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * @param <U>
 */
public abstract class AltarSolver<I extends ILevelIdentifier, U> extends StuffSolver<I, U, Altar> {

	public AltarSolver(Game<I, U> game, IAnimate ae, Altar item) {
		super(game, ae, item);
	}

	/**
	 * @author smelC
	 */
	public static class WarOrChaosAltarSolver<I extends ILevelIdentifier, U> extends AltarSolver<I, U> {

		/** The item to boost. Must be a weapon if this a war solver. */
		protected final ItemWithRunics iwr;

		/** The runic to add +3 to. */
		protected final RunicKind runic;

		protected boolean warOrChaos;

		public WarOrChaosAltarSolver(Game<I, U> game, IAnimate ae, Altar item, ItemWithRunics w, RunicKind runic,
				boolean warOrChaos) {
			super(game, ae, item);
			this.iwr = w;
			this.runic = runic;
			this.warOrChaos = warOrChaos;
		}

		@Override
		public void solve() {
			Global.infoLog(Tags.GAME, "Applying war altar on: " + iwr + " and " + runic);

			/* Add +2 or +3 */
			ItemWithRunics novel = iwr.addToRunicKindLevel(runic, getRunicIncrease(warOrChaos));

			if (novel != iwr) {
				Global.infoLog(Tags.GAME, "Altar war solving: change weapon from " + iwr + " to " + novel);
				final IInventory inventory = ae.getInventory();
				inventory.replace(iwr, novel);
				if (warOrChaos) {
					/* Cut life by 33% */
					final int fh = ae.getFullHealth();
					final int newFH = (int) Math.ceil(fh * 0.66f);
					final int currentHealth = ae.getHealth();
					if (newFH < currentHealth) {
						ae.setHealth(newFH);
						Global.infoLog(Tags.GAME,
								"Altar war solving: reduced health from " + currentHealth + " to " + newFH);
					}
					ae.setFullHealth(newFH);
					Global.infoLog(Tags.GAME, "Altar war solving: reduced full health from " + fh + " to " + newFH);
				} else {
					/* Curse item */
					final ItemWithRunics novelnovel = novel.curse();
					inventory.replace(novel, novelnovel);
				}
				final Level<?, ?> level = ae.getLevel();
				game.getAnimationsPerformer()
						.enqueueAnimation(new IAnimation.Nine(level, 1f, ae.toCoord(), runic.getColor(), false));

				final Global global = game.getGlobal();

				level.deactivateAltar(global.detailRNG, item);

				final IMessages msgs = game.getMessages();
				final IMessageService ms = game.getMessageService();

				if (warOrChaos)
					ms.write(msgs.youFeelThatYourWeaponAbsorbsYourVitalEnergy(((Weapon) iwr).getWeaponKind()));
				else
					ms.write(msgs.yourFooMergesWithYourBody(novel));

				game.getMenusManager().closeAnyMenu();
			} else {
				Global.errLog(Tags.GAME,
						"Unexpected state in " + getClass().getSimpleName() + "::solveWar1(IWeapon, IRunic)");
			}
		}

		public static int getRunicIncrease(boolean warOrChaos) {
			return warOrChaos ? 3 : 2;
		}

	}

}
