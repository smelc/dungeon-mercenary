package com.hgames.core.attack.force;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.force.Affected.AffectedKind;
import com.hgames.core.game.Game;
import com.hgames.core.game.Game.PlayerChangeLevelException;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.BarrelNCoord;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.LightLevelPlacement.PlacementResult;
import com.hgames.core.level.Movable;
import com.hgames.core.level.Movable.MovableKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.title.HTitle;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
@SuppressWarnings("serial")
public abstract class ForceSolver<I extends ILevelIdentifier, T> extends IAttackSolver.Skeleton<I, T, IAnimate> {

	/** The item causing force */
	protected final ItemWithRunics trigger;
	protected final Coord attacked;

	protected final int forceLevel;

	public ForceSolver(Game<I, T> game, IAnimate attacker, ItemWithRunics trigger, Coord attacked) {
		super(game, attacker);
		this.trigger = trigger;
		this.attacked = attacked;

		Integer forceLevel_ = null;
		switch (trigger.getIWRKind()) {
		case ARMOR:
		case SHIELD:
		case WEAPON:
			forceLevel_ = Integer.valueOf(trigger.getLevel(RunicKind.FORCE));
			break;
		case SPELL:
			final Spell s = (Spell) trigger;
			forceLevel_ = Integer.valueOf(s.getSpellKind() == SpellKind.FORCE ? s.getEffectiveLevel() : 0);
			break;
		case RING:
			Global.errLog(Tags.GAME, "Ring " + trigger + " shouldn't be a trigger of force");
			forceLevel_ = Integer.valueOf(0);
			break;
		}
		if (forceLevel_ == null)
			throw Utils.newUnmatchedISE(trigger.getIWRKind());
		this.forceLevel = forceLevel_.intValue();
		if (this.forceLevel <= 0)
			Global.errLog(Tags.COMBAT, "Building a useless instance of " + getClass().getSimpleName());
	}

	/**
	 * {@inheritDoc}
	 * 
	 * The player can change level during this call.
	 */
	@Override
	public void solve() {
		fsolve();
	}

	/**
	 * @return Whether there was an effect.
	 */
	public boolean fsolve() {
		if (forceLevel == 0)
			return false;

		IAnimate dealer = null;
		Affected affected = null;
		Coord affectedCoord = null;

		if (triggerIsAttack()) {
			affected = getAffected(attacked);
			affectedCoord = attacked;
			dealer = attacker;
		} else {
			affectedCoord = attacker.toCoord();
			affected = getAffected(affectedCoord);
			dealer = attacker.getLevel().extras.getWalkerAt(attacked);
		}

		if (affected == null)
			/* Nothing to do */
			return false;

		if (dealer == null) {
			assert false;
			Global.errLog(Tags.GAME, "Seeing a null dealer in ForceSolver.");
			return false;
		}

		final IRNG detail = game.getDetailRNG();
		final int probability = getProbability(forceLevel);

		if (probability < 100 && probability < detail.nextInt(101))
			/* Doesn't trigger */
			return false;

		final Level<?, ?> lvl = dealer.getLevel();
		final IMapCell[][] map = lvl.grid.map;
		final Coord dealerCoord = dealer.toCoord();
		Coord hcoord = affectedCoord;
		/* Can be Direction.NONE */
		final Direction hitDirection;
		if (dealerCoord.isAdjacent(hcoord))
			hitDirection = dealerCoord.toGoTo(hcoord);
		else if (dealerCoord.equals(hcoord)) {
			/* Force cast on itself. Take a random non-blocking direction. */
			final Direction[] outwards = new Direction[Direction.OUTWARDS.length];
			game.getDetailRNG().shuffle(Direction.OUTWARDS, outwards);
			Direction chosen = null;
			for (Direction d : outwards) {
				final Coord close = dealerCoord.translate(d);
				if (!lvl.grid.isInGrid(close))
					continue;
				final IMapCell mc = map[close.x][close.y];
				if (ForceBlocker.getBlocker(mc) == null) {
					chosen = d;
					break;
				}
			}
			hitDirection = chosen == null ? Direction.NONE : chosen;
		} else
			hitDirection = Direction.toGoTo(dealerCoord, hcoord);

		final int flyingDistance = getForceFlyingDistance(game.getTitle(), forceLevel);

		int effectiveFlyingDistance = 0;
		Coord cur = hcoord;
		final int mapWidth = map.length;
		final int mapHeight = mapWidth == 0 ? 0 : map[0].length;
		ForceBlocker blocker = null;
		for (int i = 0; i < flyingDistance; i++) {
			assert blocker == null;
			final Coord next = cur.translate(hitDirection);
			if (next.x < 0 || next.y < 0 || mapWidth <= next.x || mapHeight <= next.y)
				/* Off grid */
				break;
			final IMapCell mc = map[next.x][next.y];
			blocker = ForceBlocker.getBlocker(mc);
			if (blocker == null) {
				/* 'mc' isn't a blocking cell */
				cur = next;
				effectiveFlyingDistance++;
			} else {
				blocker.location = next;
				break;
			}
		}

		assert blocker == null || blocker.getLocation() != null;

		/* Force triggers! */
		final IColor forceIColor = IRunic.RunicKind.FORCE.getColor();
		final boolean filterFOV = true;
		final boolean filterWalls = false; /* There should be no walls in the beam already */
		addAnimation(IAnimation.Beam.create(lvl, Bresenham.line2D_(hcoord, cur), filterFOV, forceIColor, filterWalls));

		switch (affected.getKind()) {
		case ANIMATE:
			if (0 < effectiveFlyingDistance)
				solveAnimateFlight(effectiveFlyingDistance, dealer, (IAnimate) affected.get(), blocker, cur);
			return true;
		case ITEM:
			if (0 == effectiveFlyingDistance)
				return false;
			//$FALL-THROUGH$
		case BARREL:
			solveBarrelOrItemFlight(hcoord, effectiveFlyingDistance, affected, blocker, cur, hitDirection);
			return true;
		}
		throw Utils.newUnmatchedISE(affected.getKind());
	}

	protected abstract int getProbability(int forceLevel_);

	private Affected getAffected(Coord c) {
		final IMapCell mc = attacker.getLevel().getMapCellAt(c);
		return mc == null ? null : getAffected(mc);
	}

	private Affected getAffected(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM: {
			final IMapCell.Chasm chasm = (IMapCell.Chasm) mc;
			final IAnimate walker = chasm.getWalker();
			if (walker != null)
				return Affected.get(walker);
			return null;
		}
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final IAnimate walker = floor.getWalker();
			if (walker != null)
				return Affected.get(walker);
			/* (FA-ORDER) we rely on Barrel being before Item */
			for (FloorAttribute fa : FloorAttribute.values()) {
				switch (fa) {
				case BARREL:
					if (floor.hasAttribute(fa))
						return Affected.get(floor.getBarrelKind());
					continue;
				case ITEM:
					if (floor.hasAttribute(fa))
						return Affected.get((Item) floor.getOnFloor());
					continue;
				case DOOR:
				case ON_FIRE:
				case PASSIVE_TRAP:
				case TRAP:
					continue;
				}
			}
			return null;
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * Method called when an animate is pushed
	 */
	private void solveAnimateFlight(int effectiveFlyingDistance, IAnimate dealer, IAnimate flyer,
			/* @Nullable */ ForceBlocker blocker, Coord dest) {
		final IMessages msgs = game.getMessages();
		final IColor forceColor = RunicKind.FORCE.getColor();

		/*
		 * Note: a 0 force animate push doesn't explode the blocking barrel if any. It'd
		 * be weird. We only do it for item and barrel pushing, because only the player
		 * can do it; and it is fun.
		 */

		if (blocker != null && 0 < effectiveFlyingDistance) {
			final int flightDamages = IRunic.Util.forceFlyingDamages(effectiveFlyingDistance);

			doDamages(dealer, flyer, flightDamages, false);
			final boolean dies = flyer.isDead();

			switch (blocker.getKind()) {
			case ANIMATE:
				/* Do damages to blocker */
				final IAnimate crashedInto = (IAnimate) blocker.get();
				doDamages(flyer, crashedInto, flightDamages, true);
				final boolean crashedIntoDies = crashedInto.isDead();
				if (visibleByPlayersFOV(flyer))
					addInfo(msgs.crashesAgainstThe(dealer, flyer, crashedInto, dies, crashedIntoDies, trigger),
							forceColor);
				break;
			case BARREL:
				final BarrelKind bk = (BarrelKind) blocker.get();
				if (bk.isExplosive()) {
					/* An explosive barrel */
					final Coord location = blocker.getLocation();
					assert location != null;
					if (location != null) {
						@SuppressWarnings("unchecked")
						final Level<I, T> level = (Level<I, T>) attacker.getLevel();
						explodeBarrelAt(level, location, bk, true);
					}
				}
				//$FALL-THROUGH$
			case WALL:
				if (visibleByPlayersFOV(flyer))
					addInfo(msgs.crashesAgainstTheWhat(dealer, flyer, blocker, dies, trigger), forceColor);
				break;
			}
		} else {
			// No blocker
			switch (trigger.getIWRKind()) {
			case RING:
				assert false;
				break;
			case ARMOR:
			case SHIELD:
				if (visibleByPlayersFOV(flyer))
					addInfo(msgs.blownAwayByArmorOrShieldForce(flyer, dealer, trigger), forceColor);
				break;
			case SPELL:
				if (visibleByPlayersFOV(flyer))
					addInfo(msgs.blownAwayByForceBeam(flyer, dealer), forceColor);
				break;
			case WEAPON:
				msgs.blownAwayByWeapon(flyer, dealer, (Weapon) trigger);
				break;
			}
		}

		if (!flyer.isDead()) {
			@SuppressWarnings("unchecked")
			final Level<I, T> flevel = (Level<I, T>) flyer.getLevel();
			final IMapCell dmc = flevel.grid.getCellAt(dest);
			switch (dmc.getMapCellKind()) {
			case CHASM:
				switch (flyer.getMonsterKind().toMoverKind()) {
				case WALKER:
				case WATERBORN:
					/* Make it fall to the next level */
					try {
						game.getMoveService().makeFallToNextLevel(flevel, flyer, dest, flyer.toCoord());
					} catch (PlayerChangeLevelException e) {
						game.getMessageService().write(game.getMessages().theWhatFallsIntoTheChasm(flyer, false),
								forceColor);
						game.enqueueChangeLevelRunnable(e.addPlayer);
					}
					return;
				case FLYER:
					break;
				}
				//$FALL-THROUGH$
			case FLOOR:
				@SuppressWarnings("unchecked")
				final Level<I, T> level = (Level<I, T>) attacker.getLevel();
				level.move(game, flyer, dest);
				break;
			case WALL:
				Global.errLog(Tags.GAME, "Invalid animate destination : " + dmc);
				break;
			}
		}
	}

	/**
	 * @param effectiveFlyingDistance
	 *            Can only be {@code 0} for {@link MovableKind#BARREL}.
	 * @param src
	 *            Where {@code flyer} is now.
	 */
	private void solveBarrelOrItemFlight(Coord src, int effectiveFlyingDistance, Affected flyer,
			/* @Nullable */ ForceBlocker blocker_, Coord dest, Direction flyingDirection) {
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) attacker.getLevel();
		if (level == null) {
			assert false;
			return;
		}
		ForceBlocker blocker = blocker_;
		if (!level.grid.isInGrid(dest)) {
			Global.errLog(Tags.GAME,
					"Seeing an oob coord in " + getClass().getSimpleName() + "::solveBarrelOrItemFlight");
			return;
		}

		Movable toAdd = null;
		Fiddled fiddled = null;

		switch (flyer.getKind()) {
		case ANIMATE:
			assert 0 < effectiveFlyingDistance;
			Global.errLog(Tags.GAME, AffectedKind.ANIMATE + " should have been handled in solveAnimateFlight");
			return;
		case BARREL:
			final BarrelKind bk = (BarrelKind) flyer.get();
			if (0 == effectiveFlyingDistance) {
				/* A blocked barrel is forced, it explodes if relevant */
				if (bk.isExplosive()) {
					assert src.equals(dest);
					/* Make the barrel explode */
					explodeBarrelAt(level, src, bk, true);
					// No need to explode the nearby barrel if any
					// It'll be done by the event
					return;
				}
			}
			toAdd = new BarrelNCoord(bk, src);
			fiddled = bk;
			break;
		case ITEM:
			assert 0 < effectiveFlyingDistance;
			final Item item = (Item) flyer.get();
			toAdd = new ItemNCoord(item, src);
			fiddled = item;
			break;
		}

		assert 0 < effectiveFlyingDistance;

		final IMapCell mc = level.grid.getCellAt(dest);
		switch (mc.getMapCellKind()) {
		case CHASM:
			/*
			 * Having a barrel or item on a chasm is impossible: it falls to the next Level.
			 */
			makeItemOrBarrelFallToNextLevel(level, src, toAdd, fiddled, dest);
			/* Blocker doesn't count in this case */
			blocker = null;
			break;
		case FLOOR:
			final LightLevelPlacement<?> placement = new LightLevelPlacement<I>(game, level);
			Coord finally_ = dest;
			loop: while (!finally_.equals(src)) {
				final PlacementResult placed = placeBarrelOrItemAt(placement, finally_, toAdd);
				switch (placed) {
				case FALLEN: {
					makeItemOrBarrelFallToNextLevel(level, src, toAdd, fiddled, finally_);
					/* Blocker doesn't count in this case */
					assert blocker == null;
					blocker = null;
					break loop;
				}
				case PLACED:
					if (Global.DEBUG)
						Global.infoLog(Tags.GAME, "Moved " + toAdd + " from " + src + " to " + finally_);
					final boolean rmed = level.extras.removeMovable(game, src, toAdd, false);
					level.getEventHandler().fiddle(game, level, src, fiddled, finally_);
					assert rmed;
					if (blocker != null) {
						switch (flyer.getKind()) {
						case ANIMATE:
						case ITEM:
							break;
						case BARREL:
							final BarrelKind bk = (BarrelKind) flyer.get();
							if (bk.isExplosive())
								explodeBarrelAt(level, finally_, bk, true);
							break;
						}
					}
					return;
				case NOT_PLACED:
					finally_ = finally_.translate(flyingDirection.opposite());
					continue;
				}
				throw Utils.newUnmatchedISE(placed);
			}
			break;
		case WALL:
			Global.errLog(Tags.GAME, "Invalid destination of force-pushed barrel/item: wall at " + dest);
			break;
		}

		if (blocker != null) {
			switch (blocker.getKind()) {
			case ANIMATE:
			case WALL:
				break;
			case BARREL:
				final BarrelKind bk = ((BarrelNCoord) blocker.get()).bk;
				if (bk.isExplosive())
					/* An explosive barrel blocks a force, it explodes */
					explodeBarrelAt(level, src, bk, true);
				break;
			}
		}
	}

	/**
	 * @param level
	 * @param src
	 * @param src
	 * @param m
	 * @param fiddled
	 *            The view of {@code m} as an instance of {@link Fiddled}.
	 * @param dst
	 * @return
	 */
	private boolean makeItemOrBarrelFallToNextLevel(Level<I, T> level, Coord src, Movable m, Fiddled fiddled,
			Coord dst) {
		switch (m.getMovableKind()) {
		case ANIMATE:
			assert false;
			return false;
		case BARREL:
		case ITEM:
			try {
				if (Global.DEBUG)
					Global.infoLog(Tags.GAME, m + " falls from the level at " + dst);
				game.getMoveService().makeFallToNextLevel(level, m, dst, src);
				level.getEventHandler().fiddle(game, level, src, fiddled, null);
				if (level.getFovService().visibleByPlayersFOV(src))
					addInfo(game.getMessages().theWhatFallsIntoTheChasm(m, false));
				return true;
			} catch (PlayerChangeLevelException e) {
				assert false;
				Global.log(Tags.GAME, "Player should not change level when moving a barrel or item", e);
				return false;
			}
		}
		throw Utils.newUnmatchedISE(m.getMovableKind());
	}

	/**
	 * @param placement
	 * @param at
	 *            The position to use (do not use the position within
	 *            {@code toAdd}).
	 * @param toAdd
	 */
	private PlacementResult placeBarrelOrItemAt(LightLevelPlacement<?> placement, Coord at, Movable toAdd) {
		switch (toAdd.getMovableKind()) {
		case ANIMATE:
			Global.errLog(Tags.GAME, "Not expecting a " + toAdd.getMovableKind() + " kind here");
			return PlacementResult.NOT_PLACED;
		case BARREL:
			final BarrelNCoord bnc = (BarrelNCoord) toAdd;
			return placement.placeBarrel(null, at, bnc.bk, true, false);
		case ITEM:
			final ItemNCoord inc = (ItemNCoord) toAdd;
			return placement.placeItem(at, inc.item, true, false);
		}
		throw Utils.newUnmatchedISE(toAdd.getMovableKind());
	}

	private boolean triggerIsAttack() {
		switch (trigger.getIWRKind()) {
		case RING:
			assert false;
			return false;
		case ARMOR:
		case SHIELD:
			return false;
		case SPELL:
		case WEAPON:
			return true;
		}
		throw Utils.newUnmatchedISE(trigger.getIWRKind());
	}

	/**
	 * @param forceLevel
	 * @return The distance to which a monster can be pushed back by force.
	 */
	public static int getForceFlyingDistance(HTitle<?> title, int forceLevel) {
		switch (title.getKind()) {
		case DM:
			return forceLevel;
		case RVE:
			return forceLevel * 2;
		}
		throw Utils.newUnmatchedTitle(title);
	}
}
