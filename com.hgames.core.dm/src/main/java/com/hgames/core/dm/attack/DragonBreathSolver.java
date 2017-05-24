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
public final class DragonBreathSolver<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	protected final Spell spell;
	protected final /* @Nullable */ DragonColor color;
	protected final IAnimate hit;

	public DragonBreathSolver(Game<T> game, Level<?> level, IAnimate attacker, Spell spell,
			/* @Nullable */ DragonColor color, IAnimate hit) {
		super(game, level, attacker);
		this.spell = spell;
		this.hit = hit;
		this.color = color;
	}

	@Override
	public void solve() {
		if (hit == null || hit == attacker)
			return;
		if (color == null) {
			delegateToFirebolt(Colors.WHITE);
			return;
		} else {
			final int level = spell.getEffectiveLevel();
			switch (color) {
			case GREEN:
				final boolean affected = ContactAttackSolver.handlePoison(level, global.detailRNG, hit,
						/* hit proba */ 100);
				if (affected)
					addInfo(global.messages.hitByDragonBreath(hit, attacker, color));
				return;
			case BLUE:
				final IAttackSolver lsolver = new LightningSolver<T>(game, hit.getLevel(), attacker, level,
						hit, LightningTrigger.DRAGON_BREATH);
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
		final FireboltOrSlayingAnimateHitSpellSolver<T> delegate = new FireboltOrSlayingAnimateHitSpellSolver<>(game, level,
				attacker, spell, hit, textColor, null);
		delegate.solve();
		delegate.pourInto(this);
	}

}
