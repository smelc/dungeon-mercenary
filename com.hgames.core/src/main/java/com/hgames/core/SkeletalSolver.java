package com.hgames.core;

import java.util.Collections;
import java.util.List;

import com.hgames.core.IRace.Intelligence;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameSolvable;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.PositionedColoredString;
import com.hgames.core.monster.AI;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * A partial implementation of {@link ISkeletalSolver}.
 * 
 * @author smelC
 */
public abstract class SkeletalSolver<I extends ILevelIdentifier, T> implements GameSolvable, ISkeletalSolver {

	/* /!\ If a field is added, extend clear() */

	protected Game<I, T> game; // Not final for deserialized solvers

	/** Lazily allocated */
	protected /* @Nullable */List<IColoredString<IColor>> infos;

	/** Lazily allocated */
	protected /* @Nullable */List<PositionedColoredString<IColor>> pinfos;

	private final boolean asyncMessages;

	protected SkeletalSolver(Game<I, T> game, boolean asyncMessages) {
		this.game = game;
		this.asyncMessages = asyncMessages;
	}

	@Override
	public final void addInfo(IColoredString<IColor> info) {
		if (info == null)
			return;

		if (asyncMessages) {
			if (game.useBriefs()) {
				addPInfo(info.present());
			} else {
				ensureInfos();
				infos.add(info);
			}
		} else
			game.getMessageService().write(info);
	}

	@Override
	public final void addInfo(String info) {
		addInfo(info, null);
	}

	@Override
	public final void addInfo(String info, IColor color) {
		if (info == null)
			return;

		if (asyncMessages) {
			if (game.useBriefs()) {
				addPInfo(info);
			} else {
				ensureInfos();
				infos.add(IColoredString.Impl.create(info, color));
			}
		} else
			game.getMessageService().write(info, color);
	}

	@Override
	public final void addInfos(List<? extends IColoredString<IColor>> others) {
		if (others == null)
			return;

		if (asyncMessages) {
			final int sz = others.size();
			for (int i = 0; i < sz; i++) {
				final IColoredString<IColor> ics = others.get(i);
				addInfo(ics);
			}
		} else
			game.getMessageService().write(others);
	}

	@Override
	public final void addPInfo(Coord where, String info, IColor color) {
		if (info == null)
			return;

		if (asyncMessages) {
			ensurePInfos();
			pinfos.add(new PositionedColoredString<IColor>(where, info, color));
		} else
			game.getMessageService().write(where, info, color);
	}

	/** Resets internal state, so that this solver can be reused later on. */
	protected void clear() {
		com.hgames.lib.collection.Collections.clear(infos);
		com.hgames.lib.collection.Collections.clear(pinfos);
	}

	public Game<I, T> getGame() {
		return game;
	}

	@Override
	public List<IColoredString<IColor>> getInfos() {
		if (infos == null) return Collections.emptyList();
		else return infos;
	}

	@Override
	public List<PositionedColoredString<IColor>> getPInfos() {
		if (pinfos == null) return Collections.emptyList();
		else return pinfos;
	}

	@Override
	public final boolean visibleByPlayersFOV(IAnimate a) {
		if (a.isPlayer())
			return true;
		final Coord c = a.toCoord();
		if (c == null)
			return false;
		final Level<?, ?> l = a.getLevel();
		if (l == null)
			return false;
		final ILevelFovService fov = l.getFovService();
		return fov.visibleByPlayersFOV(c);
	}

	@Override
	public final boolean visibleByPlayersFOV(Level<?, ?> level, Coord c) {
		if (c == null)
			return false;
		if (level == null)
			return false;
		final ILevelFovService fov = level.getFovService();
		return fov.visibleByPlayersFOV(c);
	}

	@Override
	public void wakeUp(IAnimate animate, IAttacker cause) {
		if (animate.isPlayer())
			return;
		final AI woundedAI = animate.getAI();
		final boolean sleeping = woundedAI.getState() == AI.AIState.SLEEPING;
		if (sleeping && visibleByPlayersFOV(animate))
			addInfo(game.getMessages().wakesUp(animate));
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

	private void addPInfo(String info) {
		if (info == null)
			return;

		ensurePInfos();
		final IMessages msgs = game.getMessages();
		pinfos.add(new PositionedColoredString<IColor>(msgs.getWhere(), info, msgs.getColor()));
		msgs.clearData();
	}

	private void ensureInfos() {
		if (infos == null)
			infos = Lists.newArrayList();
	}

	private void ensurePInfos() {
		if (pinfos == null)
			pinfos = Lists.newArrayList();
	}

}
