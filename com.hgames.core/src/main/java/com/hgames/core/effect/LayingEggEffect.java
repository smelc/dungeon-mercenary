package com.hgames.core.effect;

import com.hgames.core.Directions;
import com.hgames.core.attack.SpellPreview;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.team.Team;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class LayingEggEffect extends Effect {

	private static final long serialVersionUID = 6486722154922649042L;

	public LayingEggEffect(int duration) {
		super(EffectKind.LAYING_EGG, duration);
	}

	@Override
	public boolean shouldTickTurn(IAnimate holder) {
		// Maybe it got popped right now, we don't care of the effects' order
		return !holder.getAttributes().hasEffect(EffectKind.PARALYSIS);
	}

	@Override
	public <I extends ILevelIdentifier, T> boolean onRemove(Game<I, T> game, IAnimate holder) {
		final IRNG stable = game.getStableRNG();
		stable.shuffleInPlace(Directions.OUTWARDS);
		final Coord hcoord = holder.toCoord();
		if (hcoord == null)
			return false;
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) holder.getLevel();
		if (level == null)
			return false;
		Coord chosen = null;
		final Spell spell = new SpellImpl(1, SpellKind.LAY_EGG, false);
		for (Direction dir : Directions.OUTWARDS) {
			final Coord neighbor = hcoord.translate(dir);
			final IMapCell mc = level.getMapCellAt(neighbor);
			if (SpellPreview.mayAffect(spell, holder, mc)) {
				chosen = neighbor;
				break;
			}
		}
		if (chosen == null)
			return false;

		final HMonstersFactory hatchery = game.getTitle().getHatchery();
		final Team hteam = holder.getTeam();
		final IAnimate egg = hatchery.create(hteam == Team.PLAYER ? Team.PLAYER_ALLIES : hteam, MKind.SPIDER_EGG,
				AIState.WANDERING);
		egg.getAttributes().addEffect(EffectKind.HATCHING);
		final ILevelAddService<I, T> addService = level.getAddService();
		final boolean added = addService.addAnimateElementAtOrFallback(game, false, egg, chosen, stable,
				Direction.OUTWARDS, false) != null;
		if (!added) {
			assert false;
			return false;
		}
		game.getScheduler().schedule(new MonsterTurnEvent<>(game, egg));
		return true;
	}

}
