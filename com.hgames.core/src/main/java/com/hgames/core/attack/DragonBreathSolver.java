package com.hgames.core.attack;

import com.hgames.core.Utils;
import com.hgames.core.attack.LightningSolver.LightningTrigger;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 * @param <T>
 */
@SuppressWarnings("serial")
public final class DragonBreathSolver<T> extends BinaryAttackSolver<T> {

	protected final Spell spell;
	protected final /* @Nullable */ DragonColor color;

	public DragonBreathSolver(Game<T> game, IAnimate attacker, Spell spell, /* @Nullable */ DragonColor color,
			IAnimate hit) {
		super(game, attacker, hit);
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
				final boolean affected = handlePoison(spellLevel, game.getStableRNG(), attacked, /* hit proba */ 100);
				if (affected) {
					if (isAttackedVisible())
						addInfo(game.getMessages().hitByDragonBreath(attacked, attacker, color));
					wakeUp(attacked);
				}
				return;
			case BLUE:
				final IAttackSolver lsolver = new LightningSolver<T>(game, attacker, spellLevel, attacked,
						LightningTrigger.DRAGON_BREATH);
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

	@Override
	protected ContactSpecialAttackSolver<T> getSpecialSolver() {
		return null;
	}

	private void delegateToFirebolt(IColor textColor) {
		final FireboltOrSlayingOrBreathAnimateHitSpellSolver<T> delegate = new FireboltOrSlayingOrBreathAnimateHitSpellSolver<>(
				game, attacker, spell, attacked, textColor, null);
		delegate.solve();
		delegate.pourInto(this);
	}

}
