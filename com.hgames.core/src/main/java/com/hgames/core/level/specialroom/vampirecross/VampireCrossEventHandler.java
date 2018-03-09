package com.hgames.core.level.specialroom.vampirecross;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.team.Team;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
final class VampireCrossEventHandler<T> implements IEventHandler<T> {

	private final Set<Coord> cross;
	private final Set<Coord> apparitionsSpots;
	private boolean shouldBeRemoved = false;

	private static final long serialVersionUID = -6407397690214314540L;

	VampireCrossEventHandler(Set<Coord> cross, List<Coord> crossExtremities) {
		this.cross = cross;
		this.apparitionsSpots = new LinkedHashSet<Coord>(crossExtremities);
	}

	@Override
	public void fiddle(Game<T> game, Level<T> level, Coord src, Fiddled fiddled, Coord dest) {
		/* Nothing to do */
	}

	@Override
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
		return;
	}

	@Override
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (!ae.isPlayer() || placementOrMove)
			return;
		if (!cross.contains(cdest))
			return;
		assert !shouldBeRemoved;
		if (shouldBeRemoved) {
			Global.errLog(Tags.GAME,
					"Observing an instance of " + getClass().getName() + " that should have been removed");
			return;
		}
		@SuppressWarnings("unchecked")
		final Level<T> level = (Level<T>) ae.getLevel();
		if (level == null)
			/* Cannot do */
			return;
		/* The kind of mover we wanna put */
		final MoverKind movek = MoverKind.WALKER;
		final int busySpots = nbBusySpots(level, movek);
		if (busySpots == apparitionsSpots.size())
			/* Cannot do */
			return;
		final int nba = apparitionsSpots.size() - busySpots;
		assert 0 < nba;
		if (0 == nba)
			return;
		/* Nothing should stop us now */
		final MonstersFactory mf = MonstersFactory.get();
		final List<IAnimate> apparitions = new ArrayList<IAnimate>(nba);
		IAnimate vampire = null;
		{
			int i = 0;
			for (Coord spot : apparitionsSpots) {
				if (!isCoordBusy(level, spot, movek)) {
					final IAnimate monster = mf.create(Team.MONSTERS, i == 0 ? MKind.YOUNG_VAMPIRE : MKind.SKELETON,
							AIState.WANDERING);
					if (vampire == null)
						vampire = monster;
					monster.setCoord(spot);
					apparitions.add(monster);
					i++;
				}
			}
		}
		if (apparitions.isEmpty()) {
			assert false;
			return;
		}
		{
			final IGroup group = new IGroup.Impl(new HashSet<IAnimate>(apparitions));
			final int nba_ = apparitions.size();
			for (int i = 0; i < nba_; i++) {
				final IAnimate put = apparitions.get(i);
				assert put.getMonsterKind().toMoverKind() == movek;
				put.setGroup(group);
			}
		}
		assert vampire != null;
		shouldBeRemoved = true;
		final HColorCenter<T> hcc = game.getColorCenter();
		final IColor end = hcc == null ? Colors.WHITE : com.hgames.core.Colors.YOUNG_VAMPIRE;
		final IAnimation apparition = ApparitionAnimation.createNineCircle(game, level, apparitions, Colors.WHITE, end,
				null);
		final IMessages msgs = game.getMessages();
		game.getMessageService().write(msgs.asYouStepOnTheCarpetYouFeelAMalevolentForceIsWatchingYou());
		game.getAnimationsPerformer().enqueueAnimation(apparition);
	}

	@Override
	public void pickup(Game<T> game, Level<T> level, IAnimate animate, Item pickedUp, Coord where) {
		/* Nothing to do */
	}

	@Override
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
		/* Nothing to do */
	}

	@Override
	public boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

	private int nbBusySpots(Level<?> level, MoverKind movek) {
		int result = 0;
		for (Coord c : apparitionsSpots) {
			if (isCoordBusy(level, c, movek))
				result++;
		}
		return result;
	}

	/**
	 * A cell is busy if no monster can be put on it
	 * 
	 * @param movek
	 *            The kind of monster we want to put on {@code c}.
	 */
	private boolean isCoordBusy(Level<?> level, Coord c, MoverKind movek) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return true;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return true;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return !floor.canPutAnimate(true, movek, false);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
