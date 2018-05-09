package com.hgames.core.level;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.ItemOnWall;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.move.BumpAnimateMoveResolution;
import com.hgames.core.move.BumpBarrelMoveResolution;
import com.hgames.core.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.core.move.BumpInanimateMoveResolution;
import com.hgames.core.move.CanGoMoveResolution;
import com.hgames.core.move.CannotMoveBarrelMoveResolution;
import com.hgames.core.move.ContentLessMoveResolution;
import com.hgames.core.move.IMoveResolution;
import com.hgames.core.move.MoveOption;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

class CanGo {

	private final Level<?, ?> level;

	private IMapCell blocker;
	private MoveBlocker mblocker;

	private Coord dest;

	CanGo(Level<?, ?> level) {
		this.level = level;
	}

	private void clear() {
		blocker = null;
		mblocker = null;
		dest = null;
	}

	/**
	 * @param animate
	 * @param dir
	 *            The direction where {@code animate} is trying to go.
	 */
	IMoveResolution canGo(Game<?, ?> game, IAnimate animate, Direction dir, /* @Nullable */ MoveOption moption,
			boolean dry) {
		final IMessages msgs = game.getGlobal().messages;
		final boolean player = animate.isPlayer();
		int distance = 1;
		{
			final boolean dash = moption != null && moption.dash
					&& !animate.getAttributes().hasEffect(EffectKind.DASH_COOLDOWN);
			if (dash) {
				final int base = animate.getRace().getDashDistance();
				final int result = base - MoveOption.dashMalus(animate);
				distance += result;

				if (1 < base && result < 1 && player && !dry) {
					/* Cannot dash because of malus, tell it */
					game.getMessageService().write(msgs.youCannotDashBecauseYourEquipmentIsTooHeavy());
				}

			}
		}

		final boolean pullOrPush = moption != null && moption.pullOrPush && !moption.hasSpecial();

		final Coord src = animate.toCoord();
		final boolean dash = 1 < distance;
		try {
			clear();
			canGo(animate, dir, pullOrPush, distance, false);
			if (mblocker == null) {
				assert blocker == null;
				return noBlocker(animate, dir, pullOrPush, dash);
			} else if (dash) {
				/* There's a blocker */
				/* Is the blocker a chasm ? If yes maybe one can dash above ? */

				final IMapCell save_blocker = blocker;
				final MoveBlocker save_mblocker = mblocker;
				final Coord save_dest = dest;

				switch (mblocker) {
				case CHASM:
					while (1 < distance) {
						clear();
						canGo(animate, dir, pullOrPush, distance, true);
						if (blocker == null)
							return noBlocker(animate, dir, pullOrPush, dash);
						distance--;
					}
					break;
				case DASH_DOOR:
				case DIAGONAL:
				case NONE:
				case OTHER:
					break;
				}

				/*
				 * So that the dash above chasm trial doesn't disturb the result
				 */
				blocker = save_blocker;
				mblocker = save_mblocker;
				dest = save_dest;
			}

			return blocker(game, animate, dash);
		} finally {
			if (dash && !dest.equals(src) && !dest.isAdjacent(src)) {
				final Coord last = dest.translate(dir.opposite());
				animate.getAttributes().addTemporaryEffect(EffectKind.DASH_COOLDOWN, -1);
				final boolean filterFOV = true;
				final boolean filterWalls = false;
				game.getAnimationsPerformer().enqueueAnimation(IAnimation.Beam.create(level,
						Bresenham.line2D_(src, last), filterFOV, RunicKind.FORCE.getColor(), filterWalls));
			}

		}
	}

	private void canGo(IAnimate e, Direction d, boolean pullOrPush, int distance,
			boolean ignoreChasmBlockersExceptTheDestination) {
		final Coord src = e.toCoord();
		int done = 0;
		dest = src;
		final Dungeon dungeon = level.getMapService().getDungeon();
		loop: while (done < distance) {
			final Coord next = dest.translate(d);
			final IMapCell sge = level.grid.map[next.x][next.y];
			if (!dungeon.isValid(next)) {
				blocker = sge;
				mblocker = MoveBlocker.OTHER;
				return;
			}

			final MoveBlocker mb = isMoveBlocking(e, sge, pullOrPush, 1 < distance);
			switch (mb) {
			case DIAGONAL:
				assert false;
				Global.errLog(Tags.GAME, "Unexpected state: isMoveBlocking returns DIAGONAL");
				//$FALL-THROUGH$
			case DASH_DOOR:
			case OTHER:
				blocker = sge;
				mblocker = mb;
				return;
			case CHASM:
			case NONE:
				if (d.isDiagonal()) {
					final Direction diagBlocker = level.grid.isDiagonalMoveStaticallyPossible(dest.x, dest.y, d);
					if (diagBlocker != null) {
						final Coord cblocker = dest.translate(diagBlocker);
						mblocker = MoveBlocker.OTHER;
						blocker = level.getMapCellAt(cblocker);
						break loop;
					}
				}
				/* rhs: consider destination as blocking even if flag is set */
				if (mb == MoveBlocker.CHASM && (!ignoreChasmBlockersExceptTheDestination || done == distance - 1)) {
					blocker = sge;
					mblocker = mb;
					return;
				}
				/* No blocker: continue loop */
				dest = next;
				done++;
				continue;
			}
			throw Utils.newUnmatchedISE(mb);
		}
	}

	/**
	 * @param e
	 * @param dir
	 *            The direction where {@code e} is trying to go.
	 * @param pullOrPush
	 *            Whether a pull or push has been requested.
	 */
	private IMoveResolution noBlocker(IAnimate e, Direction dir, boolean pullOrPush, boolean dash) {
		assert blocker == null;

		ItemOrTrap picked = null;
		IDoor unlock = null;
		final IMapCell mc = level.getMapCellAt(dest);
		switch (mc.getMapCellKind()) {
		case CHASM:
			/* No item there */
			break;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			picked = floor.getOnFloor();
			final IDoor door = floor.getDoor();
			if (door != null && door.requiresKey() && floor.hasKeyForLockedDoor(e.getInventory()))
				unlock = door;
			break;
		case WALL:
			Global.errLog(Tags.GAME, "Going to a WALL cell");
			break;
		}

		final List<Coord> barrels = pullOrPush ? LevelUtils.pullOrPush(level, e, dir) : null;
		if (pullOrPush && barrels == null) {
			/*
			 * Because there'll be no move after all. At the time of writing this, this has
			 * for sole effect to disable dash when trying a barrel pull/push when there's
			 * no barrel.
			 */
			dest = e.toCoord();
			return new CannotMoveBarrelMoveResolution(pullOrPush);
		} else
			return new CanGoMoveResolution(picked, unlock, dest, dash, barrels);
	}

	/** Method called when {@link #blocker} is not null */
	private IMoveResolution blocker(Game<?, ?> game, IAnimate animate, boolean dash) {
		assert blocker != null;
		/* When blocked you don't unlock the door */
		final /* @Nullable */ IDoor unlock = null;

		final boolean player = animate.isPlayer();

		/* Code must be coherent with 'isMoveBlocking' */
		switch (blocker.getMapCellKind()) {
		case CHASM: {
			final IMapCell.Chasm stack = (IMapCell.Chasm) blocker;
			final IAnimate walking = stack.getWalker();
			/* We don't care about dashs */
			if (walking == null) {
				/* Can go if flying */
				final MoverKind movek = animate.getMonsterKind().toMoverKind();
				switch (movek) {
				case FLYER:
					return new CanGoMoveResolution(null, unlock, dest, false);
				case WALKER:
				case WATERBORN:
					return player ? ContentLessMoveResolution.DIVE_INTO_DEPTHS_QUESTION
							: ContentLessMoveResolution.CANNOT_GO;
				}
				throw Exceptions.newUnmatchedISE(movek);
			} else {
				/* A regular attack */
				return new BumpAnimateMoveResolution(walking);
			}
		}
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) blocker;
			final IAnimate walking = stack.getWalker();
			if (dash) {
				/* You do not attack at the end of a blocked dash! */
				/* But you pickup the cell's item, if any */
				return new CanGoMoveResolution(UnsafeMapCell.getItem(level.getMapCellAt(dest)), unlock, dest, true);
			} else {
				/* No dash */
				if (walking == null) {
					for (FloorAttribute fa : FloorAttribute.values()) {
						switch (fa) {
						case DOOR:
							if (stack.hasAttribute(FloorAttribute.DOOR)
									&& !stack.hasKeyForLockedDoor(animate.getInventory()))
								/* Bump into closed door */
								return ContentLessMoveResolution.BUMP_CLOSED_DOOR;
							/* Not blocking */
							continue;
						case BARREL:
							return new BumpBarrelMoveResolution(stack.getBarrelKind());
						case ITEM:
						case ON_FIRE:
						case PASSIVE_TRAP:
						case TRAP:
							continue;
						}
					}
					return new CanGoMoveResolution(UnsafeMapCell.getItem(level.getMapCellAt(dest)), unlock, dest,
							false);
				} else {
					/* A regular attack */
					return new BumpAnimateMoveResolution(walking);
				}
			}
		case WALL:
			final IMapCell.Wall w = (IMapCell.Wall) blocker;
			if (dash) {
				final IMapCell.ChasmOrFloor sdest = (IMapCell.ChasmOrFloor) level.getMapCellAt(dest);
				/* You do not bump when a dash is stopped, but you pickup on the last cell */
				return new CanGoMoveResolution(sdest.getOnFloor(), unlock, dest, true);
			} else {
				/* No dash */
				if (player && w.getWallKind() == Wall.WallKind.ITEM_ON_RACK)
					return new BumpInanimateFilledRackMoveResolution((ItemOnWall) w);
				else {
					final IMapCell.Wall bumpedInto;
					if (player)
						bumpedInto = w;
					else
						/*
						 * So that a monster doesn't take a stair when blocked by a stair, when trying
						 * an impossible diagonal move.
						 */
						bumpedInto = mblocker == MoveBlocker.DIAGONAL ? null : w;
					final Global global = game.getGlobal();
					return new BumpInanimateMoveResolution(bumpedInto,
							global.detailRNG.getRandomElement(global.messages.bumpIntoWall()), dest);
				}
			}
		}
		throw Utils.newUnmatchedISE(blocker.getMapCellKind());
	}

	/**
	 * @author smelC
	 */
	public static enum MoveBlocker {
		NONE, CHASM, DASH_DOOR, DIAGONAL, OTHER;
	}

	/** Postcondition: doesn't return {@link MoveBlocker#DIAGONAL}. */
	private MoveBlocker isMoveBlocking(IAnimate goer, IMapCell sge, boolean pullOrPush, boolean dash) {
		/* Code must be coherent with 'canGo' */
		switch (sge.getMapCellKind()) {
		case CHASM: {
			final IMapCell.Chasm chasm = (IMapCell.Chasm) sge;
			final MoverKind movek = goer.getMonsterKind().toMoverKind();
			switch (movek) {
			case WATERBORN:
			case WALKER:
				return MoveBlocker.CHASM;
			case FLYER:
				final IAnimate walker = chasm.getWalker();
				if (walker != null && handleBlockingWalker(walker))
					return MoveBlocker.OTHER;
				return MoveBlocker.NONE;
			}
			throw Exceptions.newUnmatchedISE(movek);
		}
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			final IAnimate walker = stack.getWalker();
			if (walker != null && handleBlockingWalker(walker))
				return MoveBlocker.OTHER;
			for (FloorAttribute fa : FloorAttribute.values()) {
				switch (fa) {
				case BARREL:
					if (stack.hasAttribute(fa)) {
						if (stack.getBarrelKind() != null && !pullOrPush)
							return MoveBlocker.OTHER;
					}
					continue;
				case DOOR:
					if (stack.hasAttribute(fa)) {
						if (dash)
							return MoveBlocker.DASH_DOOR;
						final IDoor ids = stack.getDoor();
						if (ids != null && ids.requiresKey() && !ids.openedBy(goer.getInventory()))
							return MoveBlocker.OTHER;
					}
					continue;
				case ITEM:
				case ON_FIRE:
				case PASSIVE_TRAP:
				case TRAP:
					continue;
				}
			}
			return MoveBlocker.NONE;
		case WALL:
			return MoveBlocker.OTHER;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	/** @return Whether {@code walker} is really blocking */
	private boolean handleBlockingWalker(IAnimate walker) {
		if (walker.isDead()) {
			Global.errLog(Tags.GAME, "Seeing a dead walker: " + walker
					+ ". It should have been removed beforehand. Recovering, but this is a really bad bug. Please report me.");
			level.recoveryRemoveWalker(walker);
			return false;
		} else
			return true;
	}
}
