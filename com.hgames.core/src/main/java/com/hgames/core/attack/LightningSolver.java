package com.hgames.core.attack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Dices;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.pool.HPool;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
@SuppressWarnings("serial")
public final class LightningSolver<I extends ILevelIdentifier, T> extends BinaryAttackSolver<I, T> {

	/** The level of lightning */
	protected final int lightningLevel;

	protected final LightningTrigger trigger;

	public LightningSolver(Game<I, T> game, IAnimate attacker, int lightningLevel, IAnimate attacked,
			LightningTrigger trigger) {
		super(game, attacker, attacked);
		this.trigger = trigger;
		this.lightningLevel = lightningLevel;
	}

	@Override
	public void solve() {
		if (lightningLevel <= 0)
			/* Nothing to do */
			return;

		final boolean attack = trigger.isAttack();
		final IAnimate aeHit = attack ? attacked : attacker;

		if (aeHit.isDead() || aeHit.isImmuneTo(RunicKind.LIGHTNING, true))
			return;

		final IAnimate dealer = attack ? attacker : attacked;

		final Level<?, ?> lvl = dealer.getLevel();
		final Global global = game.getGlobal();
		final IMessages messages = game.getMessages();

		final IColor c = IRunic.RunicKind.LIGHTNING.getColor();

		final IMapCell[][] map = lvl.grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final List<IAnimation> animations = new ArrayList<IAnimation>(2);

		int max = lightningLevel;
		int roll = -1;

		final HPool pool = global.getPool();
		final HashSet<IAnimate> hit = pool.obtainSAE();

		final int proba = getHitProbability();
		final IRNG stable = game.getStableRNG();
		while (roll < max && (100 <= proba || stable.nextInt(101) <= proba)) {
			roll++;
			/* Lightning triggers! */
			IAnimate additional = null;
			if (hit.isEmpty()) {
				/* First roll */
				additional = aeHit;
			} else {
				/* Search for an element adjacent to an element already hit */
				for (IAnimate hitAlready : hit) {
					final Iterator<Coord> it = new SquidIterators.AroundCounterClockWise(width, height,
							hitAlready.toCoord());
					loop: while (it.hasNext()) {
						final Coord next = it.next();
						final IMapCell mc = map[next.x][next.y];
						switch (mc.getMapCellKind()) {
						case WALL:
							continue;
						case CHASM:
						case FLOOR:
							final IAnimate walker = ((IMapCell.ChasmOrFloor) mc).getWalker();
							if (walker != null && !hit.contains(walker) && walker != dealer) {
								additional = walker;
								break loop;
							}
							continue;
						}
						throw Utils.newUnmatchedMapCellKind(mc);
					}
				}
			}

			if (additional == null || additional.isDead())
				/* Found no additional target */
				break;
			final boolean added = hit.add(additional);
			assert added;

			final int damages = getLightningDamage(lightningLevel).deal(stable);
			assert 0 < damages;
			doDamages(dealer, aeHit, damages, false);
			animations.add(new IAnimation.Tint(lvl, additional.toCoord(), c, Boolean.FALSE));
			if (visibleByPlayersFOV(additional)) {
				if (trigger == LightningTrigger.DRAGON_BREATH)
					addInfo(messages.hitByDragonBreath(additional, attacker,
							attacker.getMonsterKind().toDragonColor()));
				else
					addInfo(IColoredString.Impl.create(messages.isHitByALightning(additional, additional.isDead()), c));
			}
		}

		addAnimation(IAnimation.Sequence.create(animations));

		pool.freeSAE(hit);
	}

	@Override
	protected /* @Nullable */ ContactSpecialAttackSolver<I, T> getSpecialSolver() {
		return null;
	}

	protected int getHitProbability() {
		switch (trigger) {
		case ARMOR:
		case SHIELD:
		case WEAPON:
			return IRunic.Util.probability(game.getTitle(), RunicKind.LIGHTNING, lightningLevel, trigger.toTrigger());
		case DRAGON_BREATH:
			return 100;
		}
		throw Exceptions.newUnmatchedISE(trigger);
	}

	/**
	 * @param level
	 * @return The damage that lightning does.
	 */
	public static IDamage getLightningDamage(int level) {
		return new Dices(1, SpellKind.getDamage(SpellKind.FIREBOLT, level) * 2, 1);
	}

	/**
	 * @author smelC
	 */
	static enum LightningTrigger {
		ARMOR, DRAGON_BREATH, SHIELD, WEAPON;

		boolean isAttack() {
			switch (this) {
			case ARMOR:
			case SHIELD:
				return false;
			case DRAGON_BREATH:
			case WEAPON:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		Trigger toTrigger() {
			switch (this) {
			case ARMOR:
				return Trigger.ARMOR;
			case DRAGON_BREATH:
				return null;
			case SHIELD:
				return Trigger.SHIELD;
			case WEAPON:
				return Trigger.WEAPON;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

}
