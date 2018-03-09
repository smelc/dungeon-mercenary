package com.hgames.core.level.specialroom.assassincorridor;

import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.Utils;
import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.team.Team;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.zone.Rectangle;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors.
 */
final class AssassinCorridorEventHandler<T> implements IEventHandler<T> {

	private final Rectangle corridor;

	private boolean shouldBeRemoved = false;
	/** The Coord that was turned into a wall when the trap activated */
	private Coord closedPoint;
	private IAnimate assassin;

	private static final long serialVersionUID = 8989785949074976704L;

	AssassinCorridorEventHandler(Rectangle corridor) {
		this.corridor = corridor;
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
		if (placementOrMove) {
			/* Don't activate on arrival, it'd be weird */
			return;
		}

		assert (closedPoint == null) == (assassin == null);
		if (isActivated())
			return;
		if (!ae.isPlayer())
			/* Nothing to do */
			return;
		if (activate(game, ae, true))
			activate(game, ae, false);
	}

	@Override
	public void pickup(Game<T> game, Level<T> level, IAnimate animate, Item pickedUp, Coord where) {
		/* Nothing to do */
	}

	@Override
	public void removeAnimate(final Game<T> game, IAnimate killed, boolean kill) {
		if (shouldBeRemoved) {
			assert false;
			return;
		}
		if (!kill || (killed != assassin))
			return;
		final Level<?> level = killed.getLevel();
		if (level == null) {
			Global.errLog(Tags.GAME,
					"Assassin has no Level when dying, cannot turn wall back into floor. This is bad.");
			return;
		}
		shouldBeRemoved = true;
		final IAnimation tint = IAnimation.Tint.create(killed.getLevel(), closedPoint, Colors.WHITE, false);
		tint.setPost(new MustRunnable() {
			@Override
			protected void run0() {
				level.set(closedPoint.x, closedPoint.y, new IMapCell.Floor());
				final boolean visible = Boolean.TRUE.equals(level.getFovService().visibleByPlayersFOV(closedPoint));
				final IMessages msgs = game.getMessages();
				game.getMessageService().write(msgs.youHearAGrindingSoundAndSeeTheWallsBehindYou(visible, false));
				game.putMapsForPlayersOnScreen();
				game.putStatusPanelOfAllPlayers(false, true);
				game.requestRendering();
			}
		});
		game.getAnimationsPerformer().enqueueAnimation(tint);
	}

	@Override
	public boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

	private boolean isActivated() {
		return closedPoint != null;
	}

	/** @return Whether activation could be done */
	private boolean activate(final Game<T> game, final IAnimate player, boolean dry) {
		final Coord pc = player.toCoord();
		if (!corridor.contains(pc))
			return false;
		final Coord fste = getCorridorExtremity(true);
		final Coord snde = getCorridorExtremity(false);
		final Coord closest = getClosest(pc, fste, snde);
		assert closest == fste || closest == snde;
		final Coord farthest = closest == fste ? snde : fste;
		if (pc.equals(closest))
			return false;
		@SuppressWarnings("unchecked")
		final Level<T> level = (Level<T>) player.getLevel();
		if (level == null)
			return false;
		if (!canClose(level, closest))
			return false;
		final MKind mkind = MKind.GOBLIN_ASSASSIN;
		if (!canPutWalker(level, farthest, mkind.toMoverKind()))
			return false;
		if (!dry) {
			/* Really do it */
			assert closedPoint == null;
			assert assassin == null;
			final IAnimation addWall;
			{
				closedPoint = closest;
				addWall = IAnimation.Tint.create(level, closest, Colors.WHITE, false);
				addWall.setPost(new MustRunnable() {
					@Override
					protected void run0() {
						final IMessages msgs = game.getMessages();
						game.getMessageService().write(msgs.youHearAGrindingSoundAndSeeTheWallsBehindYou(true, true));
						level.set(closest.x, closest.y, new VanillaWall(0));
					}

					@Override
					public String toString() {
						return "Info that wall close up in assassin corridor";
					}
				});
			}
			final IAnimation apparition;
			{
				apparition = IAnimation.Tint.create(level, farthest, RunicKind.POISON.getColor(), true);
				final MonstersFactory mf = MonstersFactory.get();
				assassin = mf.create(Team.MONSTERS, mkind, AIState.WANDERING);
				assassin.setCoord(farthest);
				final Runnable r = new ApparitionAnimation.ApparitionRunnable<T>(game, level, assassin) {
					@Override
					protected void post(boolean added, boolean visible) {
						if (!added)
							return;
						final IMessages msgs = game.getMessages();
						game.getMessageService().write(msgs.youHearTheAssassinShoutAMenace(visible));
						final AI ai = assassin.getAI();
						ai.setHunting(player, true, false);
						game.putAllOnScreen();
					}

					@Override
					public String toString() {
						return "Post of apparition of goblin assassin";
					}
				};
				apparition.setPost(r);
			}

			final IAnimation seq = IAnimation.Sequence.create(addWall, apparition);
			// That's what make sure NO_SCHED_ALWAYS_ANIM_PUT is honored
			final boolean set = seq.setLockInputAndIgnoreScheduling();
			assert set;
			final IAnimationsPerformer animations = game.getAnimationsPerformer();
			animations.enqueueAnimation(seq);
		}
		return true;
	}

	private Coord getCorridorExtremity(boolean fstOrSnd) {
		final boolean horizontal = Rectangle.Utils.isHorizontal(corridor);
		if (horizontal) {
			final int y = corridor.y(true);
			assert y == corridor.y(false);
			return Coord.get(corridor.x(fstOrSnd), y);
		} else {
			final int x = corridor.x(true);
			assert x == corridor.x(false);
			return Coord.get(x, corridor.y(fstOrSnd));
		}
	}

	private static boolean canClose(Level<?> level, Coord c) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) {
			assert false;
			return false;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (floor.hasWalker())
				return false;
			final IAnimate buried = floor.getBuried();
			if (buried != null && buried.isPlayer())
				/* Do not forget this corpse */
				return false;
			if (floor.hasAnyAttribute())
				return false;
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private static boolean canPutWalker(Level<?> level, Coord c, MoverKind movek) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (floor.hasAttribute(fa)) {
					switch (fa) {
					case ITEM:
						break;
					case DOOR: /* Door could be acceptable */
					case BARREL:
					case ON_FIRE:
					case PASSIVE_TRAP: /* Passive trap could be acceptable */
					case TRAP:
						return false;
					}
				}
			}
			return floor.canPutAnimate(false, movek, false);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private static Coord getClosest(Coord c, Coord c1, Coord c2) {
		final double d1 = c.distance(c1);
		final double d2 = c.distance(c2);
		return d1 < d2 ? c1 : c2;
	}

}
