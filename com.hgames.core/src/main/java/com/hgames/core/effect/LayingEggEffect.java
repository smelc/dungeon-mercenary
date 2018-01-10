package com.hgames.core.effect;

import com.hgames.core.Directions;
import com.hgames.core.attack.SpellPreview;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.core.team.Team;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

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
		final Attributes attrs = holder.getAttributes();
		/* Puttin <= 1, because we don't know whether paralysis was ticked already */
		return attrs.getLevel(EffectKind.PARALYSIS) <= 1;
	}

	@Override
	public <T> boolean onRemove(Game<T> game, IAnimate holder) {
		final RNG stable = game.getStableRNG();
		stable.shuffleInPlace(Directions.OUTWARDS);
		final Coord hcoord = holder.toCoord();
		if (hcoord == null)
			return false;
		@SuppressWarnings("unchecked")
		final Level<T> level = (Level<T>) holder.getLevel();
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

		final MonstersFactory mf = MonstersFactory.get();
		final Team hteam = holder.getTeam();
		final IAnimate egg = mf.create(hteam == Team.PLAYER ? Team.PLAYER_ALLIES : hteam, MKind.SPIDER_EGG,
				AIState.WANDERING);
		egg.getAttributes().addEffect(EffectKind.HATCHING);
		final ILevelAddService<T> addService = level.getAddService();
		final RNG detail = game.getDetailRNG();
		final boolean added = addService.addAnimateElementAtOrFallback(game, false, egg, chosen, detail,
				Direction.OUTWARDS, false);
		if (!added) {
			assert false;
			return false;
		}
		game.getScheduler().schedule(new MonsterTurnEvent<>(game, egg));
		return true;
	}

}
