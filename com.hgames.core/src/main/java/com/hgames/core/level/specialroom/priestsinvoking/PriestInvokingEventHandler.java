package com.hgames.core.level.specialroom.priestsinvoking;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.level.IEventHandler.NopEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.AbstractTickingEvent;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <I>
 * @param <T>
 */
public class PriestInvokingEventHandler<I extends ILevelIdentifier, T> extends NopEventHandler<I, T> {

	private boolean shouldBeRemoved = false;

	/** The initial positions of the priests */
	private final List<Coord> positions;
	private final I levelID;
	private final List<IAnimate> priests;
	private final IAnimate spawned;

	private static final long serialVersionUID = -3037291096361312776L;

	public PriestInvokingEventHandler(I levelID, List<IAnimate> priests, IAnimate invoked) {
		this.levelID = levelID;
		this.priests = priests;
		final int nbp = priests.size();
		this.positions = new ArrayList<Coord>(nbp);
		for (int i = 0 ; i < nbp; i++)
			this.positions.add(priests.get(i).toCoord());
		assert invoked.getX() != 0 && invoked.getY() != 0;
		this.spawned = invoked;
	}

	@Override
	public void revealed(Game<I, T> game, IMapCell mc, int mapx, int mapy) {
		if (shouldBeRemoved) return;
		if (!UnsafeMapCell.isFloor(mc)) return;
		if (priests.isEmpty()) { assert false; return; }

		final IAnimate player = game.getPlayerService().getFirstPlayer(true);
		if (player == null || !player.hasLevel() || !player.hasCoord()) return;
		final Level<?, ?> level = player.getLevel();
		if (!level.equals(priests.get(0).getLevel())) return;

		final Coord viewed = Coord.get(mapx, mapy);
		if (!Animates.anyIsAt(priests, viewed)) return;

		System.out.println("Starting the prayer");

		final Coord viewer = player.toCoord();

		final Queue<Coord> path = level.getMapService().getAStarSearch(player).path(viewer, viewed);
		if (path == null || path.isEmpty()) return;

		final int delay = path.size() + /* time to slay the 4 priests */ priests.size() * 3; 
		game.getScheduler().schedule(new PriestInvokationEvent(game, delay));
		shouldBeRemoved = true;
	}

	@Override
	public boolean shouldBeRemoved() {
		shouldBeRemoved |= priestsAreInvalid();
		return shouldBeRemoved;
	}

	private boolean priestsAreInvalid() {
		final int size = priests.size();
		boolean alive = false;
		for (int i = 0; i < size; i++) {
			final IAnimate priest = priests.get(i);
			if (!priest.hasLevel()) return true;
			if (!levelID.equals(priest.getLevel().getIdentifier())) return true;
			if (!positions.get(i).equals(priest.toCoord()))
				/* A priest was moved */
				return true;
			alive |= !priest.isDead();
		}
		return !alive;
	}

	/*nonstatic*/ class PriestInvokationEvent extends AbstractTickingEvent<I, T> {

		protected PriestInvokationEvent(Game<I, T> game, int delay) {
			super(game, delay);
		}

		private static final long serialVersionUID = -6839387151244506885L;

		@Override
		public EventKind getEventKind() {
			return EventKind.PRIESTS_INVOCATION;
		}

		@Override
		protected void run0(boolean last) {
			if (!last)
				return;
			final Level<I, T> lvl = game.getLevelService().getLevelAtDepth(levelID);
			if (lvl == null) {
				assert false;
				return;
			}
			final Coord where = lvl.getAddService().addAnimateElementAt(game, false, spawned, spawned.toCoord(), Direction.OUTWARDS, false);
			if (where != null) {
				final IAnimation hl = IAnimation.Sequence.createHighlight(game, lvl, where, Colors.WHITE, Boolean.FALSE);
				game.getAnimationsPerformer().enqueueAnimation(hl);
			}
			final int nbp = priests.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimate priest = priests.get(i);
				if (!priest.isDead())
					/* Finish the prayer */
					priest.getAI().setWandering(null);
			}
		}

		@Override
		protected boolean continues() {
			return !priestsAreInvalid();
		}

		@Override
		protected AbstractTickingEvent<I, T> withNewDelay(int d) {
			return new PriestInvokationEvent(game, d);
		}
		
	}
}
