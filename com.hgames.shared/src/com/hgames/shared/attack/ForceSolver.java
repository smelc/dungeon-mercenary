package com.hgames.shared.attack;

import com.hgames.shared.Global;
import com.hgames.shared.IGame;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public abstract class ForceSolver<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	/** The item causing force */
	protected final ItemWithRunics trigger;
	protected final IAnimate attacked;

	protected final int forceLevel;

	protected ForceSolver(IGame<T> game, Level<T> level, IAnimate attacker, ItemWithRunics trigger,
			IAnimate attacked) {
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

		final boolean attack = triggerIsAttack();
		final IAnimate hit = attack ? attacked : attacker;
		final IAnimate dealer = attack ? attacker : attacked;

		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.FORCE))
			return;

		final Global global = igame.getGlobal();
		final IMessages msgs = global.messages;

		final int probability = getProbability(forceLevel);
		final Coord dcoord = dealer.toCoord();
		final Coord hcoord = hit.toCoord();
		final Direction hitDirection;
		if (dcoord.isAdjacent(hcoord))
			hitDirection = dcoord.toGoTo(hcoord);
		else
			hitDirection = Direction.toGoTo(dcoord, hcoord);
		final Level<?> lvl = dealer.getLevel();
		final IMapCell[][] map = lvl.grid.map;
		final RNG detail = global.detailRNG;
		if (100 <= probability || detail.nextInt(101) <= probability) {
			final int flyingDistance = getForceFlyingDistance(forceLevel);

			int effectiveFlyingDistance = 0;
			Coord cur = hit.toCoord();
			final int mapWidth = map.length;
			final int mapHeight = mapWidth == 0 ? 0 : map[0].length;
			IAnimate crashedInto = null;
			boolean againstWall = false;
			loop: for (int i = 0; i < flyingDistance; i++) {
				final Coord next = cur.translate(hitDirection);
				if (next.x < 0 || next.y < 0 || mapWidth <= next.x || mapHeight <= next.y)
					/* Off grid */
					break;
				final IMapCell mc = map[next.x][next.y];
				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) mc;
					if (stack.getWalker() != null) {
						crashedInto = stack.getWalker();
						break loop;
					}
					cur = next;
					effectiveFlyingDistance++;
					continue;
				case WALL:
					againstWall = true;
					break loop;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}

			if (0 < effectiveFlyingDistance) {
				/* Force triggers! */
				final IColor forceIColor = IRunic.RunicKind.FORCE.getColor();
				final T forceColor = igame.getColorCenter().get(forceIColor);

				addAnimation(new IAnimation.Beam(lvl, 0f, hit.toCoord(), cur, false, forceIColor, false));

				final int flightDamages = (againstWall || crashedInto != null)
						? IRunic.Util.forceFlyingDamages(effectiveFlyingDistance) : 0;

				if (0 < flightDamages) {
					doDamages(dealer, hit, flightDamages, true);
					final boolean dies = hit.isDead();

					if (crashedInto != null)
						doDamages(hit, crashedInto, flightDamages, true);

					final boolean crashedIntoDies = crashedInto != null && crashedInto.isDead();

					if (crashedInto == null)
						addInfo(msgs.crashesAgainstTheWall(dealer, hit, againstWall, dies, trigger),
								forceColor);
					else
						addInfo(msgs.crashesAgainstThe(dealer, hit, crashedInto, dies, crashedIntoDies,
								trigger), forceColor);
				} else {
					switch (trigger.getIWRKind()) {
					case ARMOR:
					case SHIELD:
						addInfo(msgs.blownAwayByArmorOrShieldForce(hit, dealer, trigger), forceColor);
						break;
					case SPELL:
						addInfo(msgs.blownAwayByForceBeam(hit, dealer), forceColor);
						break;
					case WEAPON:
						msgs.blownAwayByWeapon(hit, dealer, (IWeapon) trigger);
						break;
					}
				}

				if (!hit.isDead())
					lvl.move(igame, hit, cur);
			}
		}
	}

	protected abstract int getProbability(int forceLevel);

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
