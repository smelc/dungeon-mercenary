package com.hgames.core.attack;

import com.hgames.core.attack.affector.FireboltOrSlayingCellAffector;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunic.SlayingKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * Solving a firebolt/slaying hit on a single cell.
 * 
 * @author smelC
 * @param <T>
 * @see FireboltOrSlayingCellAffector
 */
@SuppressWarnings("serial")
public final class FireboltOrSlayingOrBreathAnimateHitSpellSolver<I extends ILevelIdentifier, T, U extends com.hgames.core.attack.attacker.IAttacker>
		extends IAttackSolver.Skeleton<I, T, U> {

	private final Spell spell;
	private final /*@Nullable*/ IColor textColor;
	/* Null for a dragon breath */
	private final /* @Nullable */ ProjectileSpellKind projectile;
	private final IAnimate hit;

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
	public FireboltOrSlayingOrBreathAnimateHitSpellSolver(Game<I, T> game, U attacker, Spell spell, IAnimate hit,
			/* @Nullable */ IColor textColor, /* @Nullable */ ProjectileSpellKind projectile) {
		super(game, attacker);
		this.spell = spell;
		this.textColor = textColor;
		this.projectile = projectile;
		this.hit = hit;
	}

	@Override
	public void solve() {
		if (hit == null || hit.isDead())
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
					final RunicKind weakness = hit.getRace().getWeakness();
					if (weakness == null || !weakness.equals(rk))
						/* A slaying spell not on a slain monster */
						damages = 0;
				}
				break;
			}
		}
		/* else a dragon breath */

		boolean trap = false;
		switch (attacker.getAttackerKind()) {
		case TRAP:
			trap = true;
			break;
		case ANIMATE_ELEMENT:
			break;
		case BARREL: case BOMB: case POISON: case POISONOUS_AREA:
			assert false;
			break;
		}

		final boolean visible = visibleByPlayersFOV(hit);
		final IMessages msgs = game.getMessages();
		if (damages == 0) {
			if (visible && !trap)
				addInfo(msgs.theFooIsUnaffectedByTheProjectile(hit, projectile));
		} else {
			doDamages(attacker, hit, damages, false);
			if (visible) {
				if (trap)
					addInfo(msgs.theFooIsHitByTheTrap(hit, (Trap) attacker));
				else {
					final boolean died = hit.isDead();
					addInfo(msgs.theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(hit, projectile, died),
							textColor);
				}
			}
		}
	}
}
