package com.hgames.core.dm.attack.force;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.attack.force.Affected.AffectedKind;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.Game.PlayerChangeLevelException;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemNCoord;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.BarrelNCoord;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.LightLevelPlacement.PlacementResult;
import com.hgames.core.dm.level.Movable;
import com.hgames.core.dm.level.Movable.MovableKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.color.IColor;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public abstract class ForceSolver<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	/** The item causing force */
	protected final ItemWithRunics trigger;
	protected final Coord attacked;

	protected final int forceLevel;

	public ForceSolver(Game<T> game, Level<T> level, IAnimate attacker, ItemWithRunics trigger,
			Coord attacked) {
		super(game, level, attacker);
		this.trigger = trigger;
		this.attacked = attacked;

		Integer forceLevel = null;
		switch (trigger.getIWRKind()) {
		case ARMOR:
		case SHIELD:
		case WEAPON:
			forceLevel = trigger.getLevel(RunicKind.FORCE);
			break;
		case SPELL:
			final Spell s = (Spell) trigger;
			forceLevel = s.getSpellKind() == SpellKind.FORCE ? s.getEffectiveLevel() : 0;
			break;
		case RING:
			Global.errLog(Tags.GAME, "Ring " + trigger + " shouldn't be a trigger of force");
			forceLevel = 0;
			break;
		}
		if (forceLevel == null)
			throw Utils.newUnmatchedISE(trigger.getIWRKind());
		this.forceLevel = forceLevel;
		if (this.forceLevel <= 0)
			Global.errLog(Tags.COMBAT, "Building a useless instance of " + getClass().getSimpleName());
	}

	@Override
	/** You should never call that */
	public void solve() {
		solve0(true);
	}

	/**
	 * You should call that if applying this solver on something that isn't a
	 * player
	 * 
	 * @return Whether there was an effect.
	 */
	public boolean solveOnNonPlayer() {
		return solve0(false);
	}

	/**
	 * @param printWarning
	 * @return Whether there was an effect.
	 */
	private boolean solve0(boolean printWarning) {
		if (printWarning)
			Global.errLog(Tags.GAME, "Don't call " + getClass().getSimpleName()
					+ "::solve, call fsolve instead. But I'll recover for you.");
		try {
			return fsolve();
		} catch (PlayerChangeLevelException e) {
			Global.errLog(Tags.GAME, "Ignoring " + e + ". Let's pray for the best.");
			e.printStackTrace();
			return true;
		}
	}

	/**
	 * Safe API
	 * 
	 * @return Whether there was an effect.
	 */
	public boolean fsolve() throws PlayerChangeLevelException {
		if (forceLevel == 0)
			return false;

		final Coord c = attacked;
		if (!level.grid.isInGrid(attacked))
			return false;

		final IMapCell cell = level.grid.getCellAt(c);
		final Affected affected = getAffected(cell);

		if (affected == null)
			/* Nothing to do */
			return false;

		IAnimate dealer = null;
		switch (affected.getKind()) {
		case ANIMATE:
			final boolean attack = triggerIsAttack();
			final IAnimate hitAnimate = (IAnimate) affected.get();
			if (hitAnimate.isDead() || hitAnimate.getRace().isImmuneTo(RunicKind.FORCE))
				/* Nothing to do */
				return false;
			dealer = attack ? attacker : hitAnimate;
			break;
		case BARREL:
		case ITEM:
			dealer = attacker;
			break;
		}

		if (dealer == null) {
			assert false;
			Global.errLog(Tags.GAME, "Seeing a null dealer in ForceSolver.");
			return false;
		}

		final RNG detail = global.detailRNG;

		final int probability = getProbability(forceLevel);

		if (probability < 100 && probability < detail.nextInt(101))
			/* Doesn't trigger */
			return false;

		final Level<?> lvl = dealer.getLevel();
		final IMapCell[][] map = lvl.grid.map;
		final Coord dcoord = dealer.toCoord();
		Coord hcoord = c;
		/* Can be Direction.NONE */
		final Direction hitDirection;
		if (dcoord.isAdjacent(hcoord))
			hitDirection = dcoord.toGoTo(hcoord);
		else if (dcoord.equals(hcoord)) {
			/* Force cast on itself. Take a random non-blocking direction. */
			final Direction[] outwards = new Direction[Direction.OUTWARDS.length];
			game.getDetailRNG().shuffle(Direction.OUTWARDS, outwards);
			Direction chosen = null;
			for (Direction d : outwards) {
				final Coord close = dcoord.translate(d);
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
			hitDirection = Direction.toGoTo(dcoord, hcoord);

		final int flyingDistance = getForceFlyingDistance(forceLevel);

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
		addAnimation(new IAnimation.Beam(lvl, -1f, hcoord, cur, false, forceIColor, false));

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
			solveBarrelOrItemFlight(hcoord, effectiveFlyingDistance, dealer, affected, blocker, cur,
					hitDirection);
			return true;
		}
		throw Utils.newUnmatchedISE(affected.getKind());
	}

	protected abstract int getProbability(int forceLevel);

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
	 * 
	 * @throws PlayerChangeLevelException
	 */
	private void solveAnimateFlight(int effectiveFlyingDistance, IAnimate dealer, IAnimate flyer,
			/* @Nullable */ ForceBlocker blocker, Coord dest) throws PlayerChangeLevelException {
		final IMessages msgs = global.messages;
		final IColor forceColor = RunicKind.FORCE.getColor();

		/*
		 * Note: a 0 force animate push doesn't explode the blocking barrel if
		 * any. It'd be weird. We only do it for item and barrel pushing,
		 * because only the player can do it; and it is fun.
		 */

		if (blocker != null && 0 < effectiveFlyingDistance) {
			final int flightDamages = IRunic.Util.forceFlyingDamages(effectiveFlyingDistance);

			doDamages(dealer, flyer, flightDamages, true);
			final boolean dies = flyer.isDead();

			switch (blocker.getKind()) {
			case ANIMATE:
				/* Do damages to blocker */
				final IAnimate crashedInto = (IAnimate) blocker.get();
				doDamages(flyer, crashedInto, flightDamages, true);
				final boolean crashedIntoDies = crashedInto.isDead();
				if (visibleByPlayersFOV(flyer))
					addInfo(msgs.crashesAgainstThe(dealer, flyer, crashedInto, dies, crashedIntoDies,
							trigger), forceColor);
				break;
			case BARREL:
				final BarrelKind bk = (BarrelKind) blocker.get();
				if (bk.isExplosive()) {
					/* An explosive barrel */
					final Coord location = blocker.getLocation();
					assert location != null;
					if (location != null)
						explodeBarrelAt(level, location, bk, true);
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
			final Level<?> flevel = flyer.getLevel();
			final IMapCell dmc = flevel.grid.getCellAt(dest);
			switch (dmc.getMapCellKind()) {
			case CHASM:
				if (!flyer.isFlying()) {
					/* Make it fall to the next level */
					game.moveResolutioner.makeFallToNextLevel(flevel, flyer, dest, flyer.toCoord());
					/* Executes if it's a monster, in which case we're done */
					return;
				}
				//$FALL-THROUGH$
			case FLOOR:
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
	private void solveBarrelOrItemFlight(Coord src, int effectiveFlyingDistance, IAnimate dealer,
			Affected flyer, /* @Nullable */ ForceBlocker blocker_, Coord dest, Direction flyingDirection) {
		ForceBlocker blocker = blocker_;
		if (!level.grid.isInGrid(dest)) {
			Global.errLog(Tags.GAME,
					"Seeing an oob coord in " + getClass().getSimpleName() + "::solveBarrelOrItemFlight");
			return;
		}

		Movable toAdd = null;
		switch (flyer.getKind()) {
		case ANIMATE:
			assert 0 < effectiveFlyingDistance;
			Global.errLog(Tags.GAME,
					AffectedKind.ANIMATE + " should have been handled in solveAnimateFlight");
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
			break;
		case ITEM:
			assert 0 < effectiveFlyingDistance;
			toAdd = new ItemNCoord((Item) flyer.get(), src);
			break;
		}

		assert 0 < effectiveFlyingDistance;

		final IMapCell mc = level.grid.getCellAt(dest);
		switch (mc.getMapCellKind()) {
		case CHASM:
			/*
			 * Having a barrel or item on a chasm is impossible: it falls to the
			 * next Level.
			 */
			makeItemOrBarrelFallToNextLevel(toAdd, dest, src);
			/* Blocker doesn't count in this case */
			blocker = null;
			break;
		case FLOOR:
			final LightLevelPlacement placement = new LightLevelPlacement(game, level);
			Coord finally_ = dest;
			loop: while (!finally_.equals(src)) {
				final PlacementResult placed = placeBarrelOrItemAt(placement, finally_, toAdd);
				switch (placed) {
				case FALLEN: {
					makeItemOrBarrelFallToNextLevel(toAdd, finally_, src);
					/* Blocker doesn't count in this case */
					assert blocker == null;
					blocker = null;
					break loop;
				}
				case PLACED:
					if (Global.DEBUG)
						Global.infoLog(Tags.GAME, "Moved " + toAdd + " from " + src + " to " + finally_);
					final boolean rmed = level.extras.removeMovable(game, src, toAdd, false);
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

	private boolean makeItemOrBarrelFallToNextLevel(Movable m, Coord dst, Coord toRemoveFrom) {
		switch (m.getMovableKind()) {
		case ANIMATE:
			assert false;
			return false;
		case BARREL:
		case ITEM:
			try {
				if (Global.DEBUG)
					Global.infoLog(Tags.GAME, m + " falls from the level at " + dst);
				game.moveResolutioner.makeFallToNextLevel(level, m, dst, toRemoveFrom);
				if (Boolean.TRUE.equals(level.visibleByPlayersFOV(toRemoveFrom)))
					addInfo(game.getMessages().theWhatFallsIntoTheChasm(m));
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
	private PlacementResult placeBarrelOrItemAt(LightLevelPlacement placement, Coord at, Movable toAdd) {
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
	public static int getForceFlyingDistance(int forceLevel) {
		return forceLevel;
	}
}
