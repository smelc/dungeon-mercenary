package com.hgames.core.effect;

import java.util.EnumSet;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.SpiderKind;
import com.hgames.core.scheduling.MonsterTurnEvent;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class HatchingEggEffect extends Effect {

	private static final MKind[] HATCH_INTO;

	private static final long serialVersionUID = -2596638445113447912L;

	static {
		final EnumSet<MKind> set = EnumSet.noneOf(MKind.class);
		for (SpiderKind sk : SpiderKind.values()) {
			switch (sk) {
			case BLACK:
			case GREEN:
			case PINK:
			case WHITE:
				set.add(sk.toMKind());
				continue;
			case EGG:
			case MOTHER:
				continue;
			}
			throw Exceptions.newUnmatchedISE(sk);
		}
		HATCH_INTO = set.toArray(new MKind[set.size()]);
		assert 0 < HATCH_INTO.length;
		assert !Arrays.anyNull(HATCH_INTO);
	}

	public HatchingEggEffect(int duration) {
		super(EffectKind.HATCHING, duration);
	}

	@Override
	public boolean shouldTickTurn(IAnimate holder) {
		// Maybe it got popped right now, we don't care of the effects' order
		return !holder.getAttributes().hasEffect(EffectKind.PARALYSIS);
	}

	@Override
	public <I extends ILevelIdentifier, T> boolean onRemove(Game<I, T> game, IAnimate holder) {
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) holder.getLevel();
		if (level == null) {
			assert false;
			return false;
		}
		final Coord coord = holder.toCoord();
		if (coord == null) {
			assert false;
			return false;
		}
		level.remove(game, holder, false, null, false);
		final ILevelAddService<I, T> addService = level.getAddService();
		final HMonstersFactory mfactory = game.getTitle().getHatchery();
		final IRNG stable = game.getStableRNG();
		final MKind mk = stable.getRandomElement(HATCH_INTO);
		final IAnimate replacer = mfactory.create(holder.getTeam(), mk, AIState.WANDERING);
		final boolean added = addService.addAnimateElementAt(game, false, replacer, coord, Direction.OUTWARDS,
				false) != null;
		if (!added) {
			assert false;
			return false;
		}
		game.getScheduler().schedule(new MonsterTurnEvent<I, T>(game, replacer));
		/* Record deletion */
		holder.setLevel(null);
		final IMessageService ms = game.getMessageService();
		if (level.getFovService().visibleByPlayersFOV(coord))
			ms.write(game.getMessages().theEggHatchesAndAFooAppears(replacer));
		return true;
	}

}
