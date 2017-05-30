package com.hgames.core.dm.attack;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.level.Level;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 * @param <T>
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
	public FireboltOrSlayingAnimateHitSpellSolver(Game<T> game, Level<?> level, IAnimate attacker,
			Spell spell, IAnimate hit, IColor textColor, Boolean fireboltOrSlayingOrBreath) {
		super(game, level, attacker, hit);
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
		final int damages = SpellKind.getDamages(
				fireboltOrSlayingOrBreath == null ? SpellKind.DRAGON_BREATH
						: (fireboltOrSlayingOrBreath ? SpellKind.FIREBOLT : SpellKind.DRAGON_SLAYING),
				effectiveLevel);
		doDamages(attacker, attacked, damages, false);
		final boolean died = attacked.isDead();
		if (isAttackedVisible())
			addInfo(game.getMessages().theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(attacked,
					fireboltOrSlayingOrBreath, died), textColor);
	}

}
