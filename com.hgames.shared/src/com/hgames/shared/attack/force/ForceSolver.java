package com.hgames.shared.attack.force;

import com.hgames.shared.Game;
import com.hgames.shared.Game.PlayerChangeLevelException;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.force.Affected.AffectedKind;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.BarrelAboutToBlow;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemNCoord;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.level.AddableToUncreatedLevel;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.level.BarrelNCoord;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LightLevelPlacement;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.scheduling.BombOrBarrelEvent;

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
			final ISpell s = (ISpell) trigger;
			forceLevel = s.getSpellKind() == SpellKind.FORCE ? s.getEffectiveLevel() : 0;
			break;
		}
		if (forceLevel == null)
			throw Utils.newUnmatchedISE(trigger.getIWRKind());
		this.forceLevel = forceLevel;
		if (this.forceLevel <= 0)
			Global.errLog(Tags.COMBAT, "Building a useless instance of " + getClass().getSimpleName());
	}

	@Override
	public void solve() {
		if (forceLevel == 0)
			return;

		final Coord c = attacked;
		if (!level.grid.isInGrid(attacked))
			return;

		final IMapCell cell = level.grid.getCellAt(c);
		final Affected affected = getAffected(cell);

		if (affected == null)
			/* Nothing to do */
			return;

		IAnimate dealer = null;
		switch (affected.getKind()) {
		case ANIMATE:
			final boolean attack = triggerIsAttack();
			final IAnimate hitAnimate = (IAnimate) affected.get();
			if (hitAnimate.isDead() || hitAnimate.getRace().isImmuneTo(RunicKind.FORCE))
				/* Nothing to do */
				return;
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
			return;
		}

		final RNG detail = global.detailRNG;

		final int probability = getProbability(forceLevel);

		if (probability < 100 && probability < detail.nextInt(101))
			/* Doesn't trigger */
			return;

		final Coord dcoord = dealer.toCoord();
		Coord hcoord = c;
		final Direction hitDirection;
		if (dcoord.isAdjacent(hcoord))
			hitDirection = dcoord.toGoTo(hcoord);
		else
			hitDirection = Direction.toGoTo(dcoord, hcoord);
		final Level<?> lvl = dealer.getLevel();
		final IMapCell[][] map = lvl.grid.map;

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
			switch (mc.getMapCellKind()) {
			case CHASM: {
				final IMapCell.Chasm chasm = (IMapCell.Chasm) mc;
				if (chasm.hasWalker())
					blocker = ForceBlocker.get(chasm.getWalker());
				break;
			}
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasWalker())
					blocker = ForceBlocker.get(floor.getWalker());
				else if (floor.hasBarrel())
					blocker = ForceBlocker.get(floor.getBarrelKind());
				break;
			case WALL:
				blocker = ForceBlocker.get((IMapCell.Wall) mc);
				break;
			}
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

		if (0 == effectiveFlyingDistance)
			return;

		/* Force triggers! */
		final IColor forceIColor = IRunic.RunicKind.FORCE.getColor();
		addAnimation(new IAnimation.Beam(lvl, 0f, hcoord, cur, false, forceIColor, false));

		switch (affected.getKind()) {
		case ANIMATE:
			solveAnimateFlight(effectiveFlyingDistance, dealer, (IAnimate) affected.get(), blocker, cur);
			return;
		case BARREL:
		case ITEM:
			solveBarrelOrItemFlight(hcoord, effectiveFlyingDistance, dealer, affected, blocker, cur,
					hitDirection);
			return;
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

	/** Method called when an animate is pushed */
	private void solveAnimateFlight(int effectiveFlyingDistance, IAnimate dealer, IAnimate flyer,
			/* @Nullable */ ForceBlocker blocker, Coord dest) {
		final IMessages msgs = global.messages;
		final HColorCenter<T> hcc = igame.getColorCenter();
		final T forceColor = hcc.get(RunicKind.FORCE.getColor());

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
				addInfo(msgs.crashesAgainstThe(dealer, flyer, crashedInto, dies, crashedIntoDies, trigger),
						forceColor);
				break;
			case BARREL:
				final BarrelKind bk = (BarrelKind) blocker.get();
				switch (bk) {
				case DYNAMITE:
				case PARALYSIS:
				case POISON:
					final Coord location = blocker.getLocation();
					assert location != null;
					if (location != null) {
						igame.getScheduler().schedule(
								new BombOrBarrelEvent<>(igame, level, new BarrelAboutToBlow(location, bk)));
					}
					break;
				case VANILLA:
					break;
				}
				//$FALL-THROUGH$
			case WALL:
				addInfo(msgs.crashesAgainstTheWhat(dealer, flyer, blocker, dies, trigger), forceColor);
				break;
			}
		} else {
			switch (trigger.getIWRKind()) {
			case ARMOR:
			case SHIELD:
				addInfo(msgs.blownAwayByArmorOrShieldForce(flyer, dealer, trigger), forceColor);
				break;
			case SPELL:
				addInfo(msgs.blownAwayByForceBeam(flyer, dealer), forceColor);
				break;
			case WEAPON:
				msgs.blownAwayByWeapon(flyer, dealer, (IWeapon) trigger);
				break;
			}
		}

		if (!flyer.isDead())
			// FIXME CH Handle possible player fall
			level.move(igame, flyer, dest);
	}

	/**
	 * @param src
	 *            Where {@code flyer} is now.
	 */
	private void solveBarrelOrItemFlight(Coord src, int effectiveFlyingDistance, IAnimate dealer,
			Affected flyer, /* @Nullable */ ForceBlocker blocker, Coord dest, Direction flyingDirection) {
		if (!level.grid.isInGrid(dest)) {
			Global.errLog(Tags.GAME,
					"Seeing an oob coord in " + getClass().getSimpleName() + "::solveBarrelOrItemFlight");
			return;
		}

		AddableToUncreatedLevel toAdd = null;
		switch (flyer.getKind()) {
		case ANIMATE:
			Global.errLog(Tags.GAME,
					AffectedKind.ANIMATE + " should have been handled in solveAnimateFlight");
			return;
		case BARREL:
			final BarrelKind bk = (BarrelKind) flyer.get();
			toAdd = new BarrelNCoord(bk, src);
			break;
		case ITEM:
			toAdd = new ItemNCoord((Item) flyer.get(), src);
			break;
		}

		final IMapCell mc = level.grid.getCellAt(dest);
		switch (mc.getMapCellKind()) {
		case CHASM:
			/*
			 * Having a barrel or item on a chasm is impossible: it falls to the
			 * next Level.
			 */
			try {
				igame.moveResolutioner.makeFallToNextLevel(level, toAdd, dest, src);
			} catch (PlayerChangeLevelException e) {
				// Because of check on 'flyer.getKind()' above
				assert false;
				Global.log(Tags.GAME, "Player should not change level when moving a barrel or item", e);
			}
			return;
		case FLOOR:
			final LightLevelPlacement placement = new LightLevelPlacement(igame, level);
			Coord finally_ = dest;
			while (!finally_.equals(src)) {
				final boolean placed = placeBarrelOrItemAt(placement, finally_, toAdd);
				if (placed) {
					if (Global.DEBUG)
						Global.infoLog(Tags.GAME, "Moved " + toAdd + " from " + src + " to " + finally_);
					final boolean rmed = level.extras.removeMovable(src, toAdd, false);
					assert rmed;
					return;
				}
				assert false;
				finally_ = finally_.translate(flyingDirection.opposite());
			}
			Global.errLog(Tags.GAME, "Could not force-pushed barrel/item from " + src);
			return;
		case WALL:
			Global.errLog(Tags.GAME, "Invalid destination of force-pushed barrel/item: wall at " + dest);
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param placement
	 * @param at
	 *            The position to use (do not use the position within
	 *            {@code toAdd}).
	 * @param toAdd
	 */
	private boolean placeBarrelOrItemAt(LightLevelPlacement placement, Coord at,
			AddableToUncreatedLevel toAdd) {
		switch (toAdd.getAddableToUncreatedLevelKind()) {
		case ANIMATE:
			Global.errLog(Tags.GAME,
					"Not expecting a " + toAdd.getAddableToUncreatedLevelKind() + " kind here");
			return false;
		case BARREL:
			final BarrelNCoord bnc = (BarrelNCoord) toAdd;
			return placement.placeBarrel(null, at, bnc.bk, false);
		case ITEM:
			final ItemNCoord inc = (ItemNCoord) toAdd;
			return placement.placeItem(at, inc.item, false);
		}
		throw Utils.newUnmatchedISE(toAdd.getAddableToUncreatedLevelKind());
	}

	private boolean triggerIsAttack() {
		switch (trigger.getIWRKind()) {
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
