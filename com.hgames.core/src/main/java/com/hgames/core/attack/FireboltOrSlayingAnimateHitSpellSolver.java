package com.hgames.core.attack;

import com.hgames.core.attack.affector.FireboltCellAffector;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 * @param <T>
 * @see FireboltCellAffector
 */
public final class FireboltOrSlayingAnimateHitSpellSolver<T> extends BinaryAttackSolverSkeleton<T> {

	private final Spell spell;
	private final IColor textColor;
	private final Boolean fireboltOrSlayingOrBreath;

	/**
	 * @param fireboltOrSlayingOrBreath
	 *            true for firebolt, false for a slaying projectile, null for a
	 *            breath.
	 */
	public FireboltOrSlayingAnimateHitSpellSolver(Game<T> game, IAnimate attacker, Spell spell, IAnimate hit,
			IColor textColor, Boolean fireboltOrSlayingOrBreath) {
		super(game, attacker, hit);
		this.spell = spell;
		this.textColor = textColor;
		this.fireboltOrSlayingOrBreath = fireboltOrSlayingOrBreath;
	}

	@Override
	public void solve() {
		if (attacked == null || attacked.isDead())
			/* Nothing to do */
			return;
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damages = SpellKind.getDamages(fireboltOrSlayingOrBreath == null ? SpellKind.DRAGON_BREATH
				: (fireboltOrSlayingOrBreath ? SpellKind.FIREBOLT : SpellKind.DRAGON_SLAYING), effectiveLevel);
		doDamages(attacker, attacked, damages, false);
		final boolean died = attacked.isDead();
		if (isAttackedVisible())
			addInfo(game.getMessages().theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(attacked,
					fireboltOrSlayingOrBreath, died), textColor);
	}

}
