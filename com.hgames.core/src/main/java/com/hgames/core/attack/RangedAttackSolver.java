package com.hgames.core.attack;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.sound.Sounds;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * Attacks with bows, crossbows, etc. This class only deals with the final hit.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
@SuppressWarnings("serial")
public class RangedAttackSolver<I extends ILevelIdentifier, T> extends BinaryAttackSolver<I, T> implements Runnable {

	protected final Weapon weapon;

	/**
	 * A fresh instance.
	 * 
	 * @param game
	 * @param attacker
	 * @param attacked
	 * @param weapon
	 *            The weapon used, must be a ranged weapon.
	 */
	public RangedAttackSolver(Game<I, T> game, IAnimate attacker, IAnimate attacked, Weapon weapon) {
		super(game, attacker, attacked);
		this.weapon = weapon;
	}

	@Override
	public final void run() {
		solve();
		final boolean putMaps = true; // because I can be ran
		// as a Runnable, after the animation; where stuff like
		// playUntilPlayerTurn do not apply.
		game.resolve(this, putMaps);
	}

	@Override
	public void solve() {
		final WeaponKind wk = weapon == null ? null : weapon.getWeaponKind();
		if (wk == null || wk.toRangedWeaponKind() == null) {
			Global.errLog(Tags.COMBAT,
					"Expected a ranged weapon in " + getClass().getSimpleName() + ", but got " + weapon);
			return;
		}

		final boolean hits = hits(weapon, true);
		if (hits)
			dealDamage(weapon, true);

		addPlayerDeathInfoIfAny();
	}

	@Override
	protected /* @Nullable */ ContactSpecialAttackSolver<I, T> getSpecialSolver() {
		return null;
	}

	@Override
	protected void playHitSound() {
		playAttackedSound();
	}

	@Override
	protected void playMissSound() {
		game.getScreen().playSound(Sounds.sfx100v2_misc_04);
	}

}
