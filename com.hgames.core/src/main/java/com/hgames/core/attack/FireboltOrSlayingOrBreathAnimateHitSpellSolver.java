package com.hgames.core.attack;

import com.hgames.core.attack.affector.FireboltOrSlayingCellAffector;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunic.SlayingKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 * @param <T>
 * @see FireboltOrSlayingCellAffector
 */
@SuppressWarnings("serial")
public final class FireboltOrSlayingOrBreathAnimateHitSpellSolver<I extends ILevelIdentifier, T>
		extends BinaryAttackSolver<I, T> {

	private final Spell spell;
	private final IColor textColor;
	/* Null for a dragon breath */
	private final /* @NUllable */ ProjectileSpellKind projectile;

	/**
	 * @param game
	 * @param attacker
	 * @param spell
	 * @param hit
	 * @param textColor
	 * @param projectile
	 *            The spell kind or {@code null} for
	 *            {@link SpellKind#DRAGON_BREATH}.
	 */
	public FireboltOrSlayingOrBreathAnimateHitSpellSolver(Game<I, T> game, IAnimate attacker, Spell spell, IAnimate hit,
			IColor textColor, /* @Nullable */ ProjectileSpellKind projectile) {
		super(game, attacker, hit);
		this.spell = spell;
		this.textColor = textColor;
		this.projectile = projectile;
	}

	@Override
	public void solve() {
		if (attacked == null || attacked.isDead())
			/* Nothing to do */
			return;
		final int effectiveLevel = spell.getEffectiveLevel();
		int damages = SpellKind.getDamage(spell.getSpellKind(), effectiveLevel);
		if (projectile != null) {
			switch (projectile) {
			case FIREBOLT:
				break;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				final SlayingKind sk = projectile.toSlayingKind();
				assert sk != null;
				final RunicKind rk = sk == null ? null : sk.toRunicKind();
				assert rk != null;
				if (rk != null) {
					final RunicKind weakness = attacked.getRace().getWeakness();
					if (weakness == null || !weakness.equals(rk))
						/* A slaying spell not on a slain monster */
						damages = 0;
				}
				break;
			}
		}
		/* else a dragon breath */

		final boolean visible = isAttackedVisible();
		final IMessages msgs = game.getMessages();
		if (damages == 0) {
			if (visible)
				addInfo(msgs.theFooIsUnaffectedByTheProjectile(attacked, projectile));
		} else {
			doDamages(attacker, attacked, damages, false);
			if (visible) {
				final boolean died = attacked.isDead();
				addInfo(msgs.theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(attacked, projectile, died),
						textColor);
			}
		}
	}

	@Override
	protected /* @Nullable */ ContactSpecialAttackSolver<I, T> getSpecialSolver() {
		return null;
	}
}
