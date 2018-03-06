package com.hgames.core;

import com.hgames.core.IRace.Intelligence;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;

import squidpony.squidmath.Coord;

/**
 * A partial implementation of {@link ISkeletalSolver}.
 * 
 * @author smelC
 */
public abstract class SkeletalSolver implements ISkeletalSolver {

	@Override
	public final boolean visibleByPlayersFOV(IAnimate a) {
		if (a.isPlayer())
			return true;
		final Coord c = a.toCoord();
		if (c == null)
			return false;
		final Level<?> l = a.getLevel();
		if (l == null)
			return false;
		final ILevelFovService fov = l.getFovService();
		return Boolean.TRUE.equals(fov.visibleByPlayersFOV(c));
	}

	@Override
	public final boolean visibleByPlayersFOV(Level<?> level, Coord c) {
		if (c == null)
			return false;
		if (level == null)
			return false;
		final ILevelFovService fov = level.getFovService();
		return Boolean.TRUE.equals(fov.visibleByPlayersFOV(c));
	}

	@Override
	public void wakeUp(IAnimate animate, IAttacker cause) {
		if (animate.isPlayer())
			return;
		final AI woundedAI = animate.getAI();
		final boolean sleeping = woundedAI.getState() == AI.AIState.SLEEPING;
		if (sleeping && visibleByPlayersFOV(animate))
			addInfo(getMessages().wakesUp(animate));
		/*
		 * Hitting a guarding monster can make him non-guarding (if non SMART). In any
		 * case, it'll hunt the attacker (see below).
		 */

		switch (cause.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			final IAnimate attackerAE = (IAnimate) cause;
			/*
			 * We need this conditional, because sometimes monsters of the same team hit
			 * each other (bounce of Force runic).
			 */
			if (!attackerAE.getTeam().equals(animate.getTeam()) && attackerAE.getTeam() != Team.NEUTRAL)
				woundedAI.startHunting(attackerAE,
						/* change state? */
						sleeping || animate.getRace().getIntelligence() != Intelligence.SMART);
			if (attackerAE.isPlayer() && animate.getTeam() != Team.NEUTRAL) {
				/* So that allies of players can use this information */
				final AI ai = attackerAE.getAI();
				ai.startHunting(animate, true);
			}
			return;
		case BOMB:
		case BARREL:
		case POISON:
		case POISONOUS_AREA:
			/*
			 * Cannot make 'wounded' attack the bomb/barrel/poison.. but wake it up
			 * nonetheless
			 */
			if (sleeping)
				woundedAI.setWandering(null);
			return;
		}
		throw Exceptions.newUnmatchedISE(cause.getAttackerKind());
	}

	protected abstract IMessages getMessages();
}
