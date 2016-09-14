package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.hgames.shared.IGame;
import com.hgames.shared.Utils;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeaponDamage;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class LightningSolver<T> extends IAttackSolver.Skeleton<T, IAnimateElement> {

	/** The level of lightning */
	protected final int lightningLevel;

	protected final IAnimateElement attacked;

	protected final LightningTrigger trigger;

	public LightningSolver(IGame<T> game, Level<T> level, IAnimateElement attacker, int lightningLevel,
			IAnimateElement attacked, LightningTrigger trigger) {
		super(game, level, attacker);
		this.attacked = attacked;
		this.trigger = trigger;
		this.lightningLevel = lightningLevel;
	}

	@Override
	public void solve() {
		if (lightningLevel <= 0)
			/* Nothing to do */
			return;

		final boolean attack = trigger.isAttack();
		final IAnimateElement aeHit = attack ? attacked : attacker;

		if (aeHit.isDead() || aeHit.getRace().isImmuneTo(RunicKind.LIGHTNING))
			return;

		final IAnimateElement dealer = attack ? attacker : attacked;

		final Level<?> lvl = dealer.getLevel();
		final IMessages messages = igame.getGlobal().messages;

		final IColor c = IRunic.RunicKind.LIGHTNING.getColor();
		final T tc = igame.getColorCenter().get(c);

		final IMapCell[][] map = lvl.grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final List<IAnimation> animations = new ArrayList<IAnimation>(2);

		int max = lightningLevel;
		int roll = -1;

		final Set<IAnimateElement> hit = new HashSet<>(2);

		final int proba = getHitProbability();
		while (roll < max && global.detailRNG.nextInt(101) <= proba) {
			roll++;
			/* Lightning triggers! */
			IAnimateElement additional = null;
			if (hit.isEmpty()) {
				/* First roll */
				additional = aeHit;
			} else {
				/* Search for an element adjacent to an element already hit */
				for (IAnimateElement hitAlready : hit) {
					final Iterator<Coord> it = new SquidIterators.AroundCounterClockWise(width, height,
							hitAlready.toCoord());
					loop: while (it.hasNext()) {
						final Coord next = it.next();
						final IMapCell mc = map[next.x][next.y];
						switch (mc.getKind()) {
						case WALL:
							continue;
						case CHASM:
						case FLOOR:
							final IAnimateElement walker = ((IMapCell.ChasmOrFloor) mc).getWalker();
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

			final int damages = getLightningDamages(lightningLevel).deal(global.detailRNG);
			assert 0 < damages;
			doDamages(dealer, aeHit, damages, true);
			animations.add(new IAnimation.Tint(lvl, 0f, additional.toCoord(), c, false));
			if (trigger == LightningTrigger.DRAGON_BREATH)
				addInfo(messages.hitByDragonBreath(additional, attacker.getMonsterKind().toDragonColor()));
			else
				addInfo(IColoredString.Impl
						.create(messages.isHitByALightning(additional, additional.isDead()), tc));
		}

		addAnimation(IAnimation.Sequence.create(lvl, animations, false));
	}

	protected int getHitProbability() {
		switch (trigger) {
		case ARMOR:
		case SHIELD:
		case WEAPON:
			return IRunic.Util.probability(RunicKind.LIGHTNING, lightningLevel);
		case DRAGON_BREATH:
			return 50;
		}
		throw Utils.newUnmatchedISE(trigger);
	}

	/**
	 * @param level
	 * @return The damage that lightning does.
	 */
	public static IWeaponDamage getLightningDamages(int level) {
		/* The damages: 1 + level D2 */
		return new IWeaponDamage.Dices(1, 2, level);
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
	}

}
