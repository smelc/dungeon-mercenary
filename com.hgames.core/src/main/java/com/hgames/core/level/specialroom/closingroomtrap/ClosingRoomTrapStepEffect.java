package com.hgames.core.level.specialroom.closingroomtrap;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.core.messages.IMessages;
import com.hgames.core.pool.HPool;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
final class ClosingRoomTrapStepEffect<T> implements IEventHandler<T> {

	private static final long serialVersionUID = 8737343558602569460L;

	private boolean activated;
	private boolean left;

	private final Zone zone;
	/**
	 * Doors adjacent to {@link #zone}, that are replaced by walls when the trap
	 * activates
	 */
	private transient Set<Coord> doors;

	ClosingRoomTrapStepEffect(Zone zone) {
		this.activated = false;
		this.left = false;
		this.zone = zone;
	}

	@Override
	public void fiddle(Game<T> game, Level<T> level, Coord src, Fiddled fiddled, Coord dest) {
		/* Nothing to do */
	}

	@Override
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
		/* Nothing to do */
	}

	@Override
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (!ae.isPlayer() || placementOrMove)
			return;
		final Level<?> level = ae.getLevel();
		if (level == null)
			return;
		final boolean now;
		final HPool pool = game.getGlobal().getPool();
		if (!activated && activate(pool, game, level, cdest, true)) {
			assert doors == null;
			activate(pool, game, level, cdest, false);
			activated = true;
			now = true;
			assert doors != null;
		} else
			now = false;
		if (!now && activated && !zone.contains(cdest))
			left = true;
	}

	@Override
	public void pickup(Game<T> game, Level<T> level, IAnimate animate, Item pickedUp, Coord where) {
		/* Nothing done */
	}

	@Override
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
		/* Nothing to do */
	}

	@Override
	public boolean shouldBeRemoved() {
		assert !left || activated;
		return activated && left;
	}

	private boolean activate(HPool pool, final Game<?> game, final Level<?> level, Coord cdest, boolean dry) {
		assert !activated;
		if (!zone.contains(cdest))
			return false;
		final HashSet<Coord> affectedDoors = pool.obtainSC();
		try {
			final HashSet<Coord> border = pool.obtainSC();
			try {
				for (Coord neighbor : Zones.externalBorder(zone, border)) {
					final IMapCell mc = level.getMapCellAt(neighbor.x, neighbor.y);
					if (mc == null)
						continue;
					switch (mc.getMapCellKind()) {
					case CHASM:
					case WALL:
						continue;
					case FLOOR:
						final IMapCell.Floor floor = (IMapCell.Floor) mc;
						if (floor.hasAttribute(FloorAttribute.DOOR)) {
							if (floor.hasWalker())
								return false;
							affectedDoors.add(neighbor);
						}
						continue;
					}
					throw Utils.newUnmatchedMapCellKind(mc);
				}
			} finally {
				pool.freeSC(border);
			}
			final int doorsTurned = affectedDoors.size();
			final boolean result = 0 < doorsTurned;
			if (result && !dry) {
				final IMessageService ms = game.getMessageService();
				final IMessages msgs = game.getMessages();
				ms.write(msgs.asYouStepInsideTheRoomTheDoorsTurnIntoWalls(doorsTurned));
				final IColor tint;
				final HColorCenter<?> hcc = game.getColorCenter();
				final ILevelColors<?> ilc = hcc.getLevelColors();
				if (ilc == null)
					tint = Colors.WHITE;
				else
					tint = hcc.unsafeToIColor(ilc.getWalls(Layer.FG).get(0));
				final List<IAnimation> subs = new ArrayList<IAnimation>(doorsTurned);
				for (final Coord affectedDoor : affectedDoors) {
					final IAnimation.Tint anim = new IAnimation.Tint(level, affectedDoor, tint, Boolean.FALSE);
					anim.setPost(createReplaceDoorByWallRunnable(game, level, affectedDoor));
					subs.add(anim);
					anim.setLockInputAndIgnoreScheduling(true);
				}
				final IAnimationsPerformer animator = game.getAnimationsPerformer();
				animator.enqueueAnimation(IAnimation.Parallel.create(subs));
			}
			return result;
		} finally {
			if (!dry)
				doors = new HashSet<Coord>(affectedDoors);
			pool.freeSC(affectedDoors);
		}
	}

	private MustRunnable createReplaceDoorByWallRunnable(final Game<?> game, final Level<?> level,
			final Coord affectedDoor) {
		return new MustRunnable() {
			@Override
			protected void run0() {
				final int x = affectedDoor.x;
				final int y = affectedDoor.y;
				final IMapCell mc = level.getMapCellAt(x, y);
				if (mc == null)
					return;
				switch (mc.getMapCellKind()) {
				case CHASM:
				case WALL:
					Global.infoLog(Tags.GAME, "Expected a floor at " + affectedDoor + ", but it's okay");
					return;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					if (!floor.hasAttribute(FloorAttribute.DOOR)) {
						Global.infoLog(Tags.GAME, "Expected a door at " + affectedDoor + ", but it's okay");
						return;
					}
					if (floor.hasWalker()) {
						assert false;
						Global.infoLog(Tags.GAME, "Not replacing door by wall when there's a walker on it");
						/* Unexpected */
						return;
					}
					level.destroy(game.getDetailRNG(), DestroyKind.DOOR, x, y, null);
					level.set(x, y, new VanillaWall(0));
					game.putAllOnScreen();
				}
			}

			@Override
			public String toString() {
				return "Runnable to transform a door into a wall";
			}
		};
	}
}
