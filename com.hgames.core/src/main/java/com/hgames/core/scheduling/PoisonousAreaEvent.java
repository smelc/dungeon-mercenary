package com.hgames.core.scheduling;

import java.util.BitSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.level.specialroom.poisonous.PoisonousArea;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Event that trigger poisonous smokes from {@link Level}'s poisonous areas.
 * Only applies to scheduled levels.
 * 
 * @author smelC
 *
 * @param <T>
 */
public final class PoisonousAreaEvent<I extends ILevelIdentifier, T> extends AttackEvent<I, T, PoisonousAreaKind> {

	/** The level to which {@link #area} belongs */
	protected final Level<I, T> level;
	protected final PoisonousArea area;

	protected transient BitSet triggers;

	private static final long serialVersionUID = 375182463440846578L;

	/**
	 * @param game
	 * @param level
	 * @param zone
	 *            The poisonous zone.
	 */
	public PoisonousAreaEvent(Game<I, T> game, Level<I, T> level, PoisonousArea area) {
		super(game, area.getPoisonousAreaKind());
		this.level = level;
		this.area = area;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.POISONOUS_AREA;
	}

	@Override
	public IEvent next() {
		final Zone zone = area.getZone();
		if (zone.isEmpty()) {
			/* Should not happen, but why not */
			Global.errLog(Tags.SCHEDULING, "Unscheduling " + getClass().getSimpleName());
			return null;
		} else
			return this;
	}

	@Override
	public int getDelay() {
		return area.getDelay();
	}

	@Override
	public void run() {
		solve();
	}

	@Override
	public void solve() {
		if (!game.isBeingScheduled(level)) {
			assert false;
			Global.errLog(Tags.SCHEDULING, getClass().getSimpleName() + " should not executed because its level ("
					+ level.getIdentifier() + ") isn't being scheduled.");
			return;
		}

		clear();

		final Zone zone = area.getZone();
		final int zsz = zone.size();
		if (zsz == 0)
			return;
		if (triggers == null)
			triggers = new BitSet();
		final IRNG stable = game.getStableRNG();
		final List<Coord> coords = zone.getAll(false);
		final int proba = area.getPoisonousAreaKind().getTriggerProbability();
		for (int i = 0; i < zsz; i++) {
			if (stable.nextInt(101) <= proba)
				triggers.set(i);
		}
		float currentDelay = 0;
		boolean effect = false;
		while (!triggers.isEmpty()) {
			/* The number of cells to do simultaneously */
			int nbTriggers = stable.between(1, 4);
			for (int i = triggers.nextSetBit(0); i >= 0 && 0 < nbTriggers; i = triggers.nextSetBit(i + 1)) {
				final Coord coord = coords.get(i);
				effect |= doDamage(coord);
				effect |= doAnimationAndMessage(coord, currentDelay);
				triggers.clear(i);
				nbTriggers--;
			}
			currentDelay += 0.10f;
		}

		if (effect)
			game.resolve(this, false);
	}

	public Level<I, T> getLevel() {
		return level;
	}

	private boolean doAnimationAndMessage(Coord coord, float delay) {
		final boolean writeMessage;
		if (!Global.OMNISCIENT) {
			if (!level.getFovService().visibleByPlayersFOV(coord))
				return false;
			writeMessage = true;
		} else
			/* Do not write message, to avoid spamming, but show animation */
			writeMessage = false;

		final PoisonousAreaKind pak = area.getPoisonousAreaKind();

		/* Write message */
		if (writeMessage)
			addInfo(game.getMessages().youSeeFumesComingOutTheFloor(pak));

		/* Do animation */
		final float slowTintDuration = IAnimation.AtomicAnimation.DEFAULT_DURATION * 3;

		final IColor color = pak.getIColor();
		final IAnimation tint = new IAnimation.Tint(level, slowTintDuration, coord, color, Boolean.FALSE);
		final IAnimation sent;
		if (delay == 0f)
			sent = tint;
		else {
			/* Honor the delay */
			final IAnimation fst = new IAnimation.Nop(delay);
			sent = IAnimation.Sequence.create(fst, tint);
		}
		final IAnimationsPerformer animator = game.getAnimationsPerformer();
		animator.enqueueAnimation(sent);
		return true;
	}

	/**
	 * @param coord
	 * @return Whether an animation should be done.
	 */
	private boolean doDamage(Coord coord) {
		final IMapCell mc = level.getMapCellAt(coord);
		if (mc == null) {
			assert false;
			return false;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			assert false;
			Global.errLog(Tags.GAME,
					"Unexpectedly seeing a " + mc.getMapCellKind() + " cell triggering " + area.getPoisonousAreaKind());
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final IAnimate walker = floor.getWalker();
			return doDamage(walker);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private boolean doDamage(/* @Nullable */ IAnimate walker) {
		if (walker == null)
			return false;

		/*
		 * Those calls to super methods was the point of subclassing
		 * IAttackSolver.Skeleton
		 */

		final PoisonousAreaKind pak = area.getPoisonousAreaKind();
		final int effectLevel = pak.getLevel();

		switch (pak) {
		case POISON:
			handlePoison(effectLevel, walker, /* always hits */ 100, null);
			return true;
		case PARALYSIS:
			handleParalysis(null, effectLevel, walker, /* always hits */ 100, null);
			return true;
		}
		throw Exceptions.newUnmatchedISE(pak);
	}

}
