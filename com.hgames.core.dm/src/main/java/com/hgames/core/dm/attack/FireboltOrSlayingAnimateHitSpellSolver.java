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
public final class FireboltOrSlayingAnimateHitSpellSolver<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	private final Spell spell;
	private final IAnimate hit;
	private final IColor textColor;
	private final Boolean fireboltOrSlayingOrBreath;

	/**
	 * @param fireboltOrSlayingOrBreath
	 *            true for firebolt, false for a slaying projectile, null for a
	 *            breath.
	 */
	public FireboltOrSlayingAnimateHitSpellSolver(Game<T> game, Level<?> level, IAnimate attacker,
			Spell spell, IAnimate hit, IColor textColor, Boolean fireboltOrSlayingOrBreath) {
		super(game, level, attacker);
		this.spell = spell;
		this.hit = hit;
		this.textColor = textColor;
		this.fireboltOrSlayingOrBreath = fireboltOrSlayingOrBreath;
	}

	@Override
	public void solve() {
		if (hit == null || hit.isDead())
			/* Nothing to do */
			return;
		final Level<?> level = hit.getLevel();
		final int effectiveLevel = spell.getEffectiveLevel();
		final int damages = SpellKind.getDamages(
				fireboltOrSlayingOrBreath == null ? SpellKind.DRAGON_BREATH
						: (fireboltOrSlayingOrBreath ? SpellKind.FIREBOLT : SpellKind.DRAGON_SLAYING),
				effectiveLevel);
		doDamages(attacker, hit, damages, false);
		final boolean died = hit.isDead();
		if (hit.isPlayer()
				|| (level != null && Boolean.TRUE.equals(level.visibleByPlayersFOV(hit.toCoord())))) {
			addInfo(global.messages.theFooSkinBurnsAsHesHitByFireboltOrSlayingProjectile(hit,
					fireboltOrSlayingOrBreath, died), textColor);
		}
	}

}
