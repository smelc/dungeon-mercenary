package com.hgames.core.dm.attack;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.LightningSolver.LightningTrigger;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.monster.DragonColor;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 * @param <T>
 */
public final class DragonBreathSolver<T> extends BinaryAttackSolverSkeleton<T> {

	protected final Spell spell;
	protected final /* @Nullable */ DragonColor color;

	public DragonBreathSolver(Game<T> game, Level<?> level, IAnimate attacker, Spell spell,
			/* @Nullable */ DragonColor color, IAnimate hit) {
		super(game, level, attacker, hit);
		this.spell = spell;
		this.color = color;
	}

	@Override
	public void solve() {
		if (attacked == null || attacked == attacker)
			return;
		if (color == null) {
			delegateToFirebolt(Colors.WHITE);
			return;
		} else {
			final int spellLevel = spell.getEffectiveLevel();
			switch (color) {
			case GREEN:
				final boolean affected = ContactAttackSolver.handlePoison(spellLevel, global.detailRNG,
						attacked, /* hit proba */ 100);
				if (affected) {
					if (isAttackedVisible())
						addInfo(game.getMessages().hitByDragonBreath(attacked, attacker, color));
					wakeUp(attacked);
				}
				return;
			case BLUE:
				final IAttackSolver lsolver = new LightningSolver<T>(game, attacked.getLevel(), attacker,
						spellLevel, attacked, LightningTrigger.DRAGON_BREATH);
				lsolver.solve();
				lsolver.pourInto(this);
				return;
			case BLACK:
			case GOLD:
			case RED:
				delegateToFirebolt(color == null ? Colors.WHITE : color.getColor());
				return;
			}
			throw Utils.newUnmatchedISE(color);
		}
		// assert false;
	}

	private void delegateToFirebolt(IColor textColor) {
		final FireboltOrSlayingAnimateHitSpellSolver<T> delegate = new FireboltOrSlayingAnimateHitSpellSolver<>(
				game, level, attacker, spell, attacked, textColor, null);
		delegate.solve();
		delegate.pourInto(this);
	}

}
