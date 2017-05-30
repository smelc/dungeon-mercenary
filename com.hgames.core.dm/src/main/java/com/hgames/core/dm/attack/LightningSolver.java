package com.hgames.core.dm.attack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.weapon.IWeaponDamage;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class LightningSolver<T> extends IAttackSolver.Skeleton<T, IAnimate> {

	/** The level of lightning */
	protected final int lightningLevel;

	protected final IAnimate attacked;

	protected final LightningTrigger trigger;

	public LightningSolver(Game<T> game, Level<?> level, IAnimate attacker, int lightningLevel,
			IAnimate attacked, LightningTrigger trigger) {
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
		final IAnimate aeHit = attack ? attacked : attacker;

		if (aeHit.isDead() || aeHit.getRace().isImmuneTo(RunicKind.LIGHTNING))
			return;

		final IAnimate dealer = attack ? attacker : attacked;

		final Level<?> lvl = dealer.getLevel();
		final IMessages messages = game.getGlobal().messages;

		final IColor c = IRunic.RunicKind.LIGHTNING.getColor();

		final IMapCell[][] map = lvl.grid.map;
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final List<IAnimation> animations = new ArrayList<IAnimation>(2);

		int max = lightningLevel;
		int roll = -1;

		final Set<IAnimate> hit = new HashSet<>(2);

		final int proba = getHitProbability();
		while (roll < max && global.detailRNG.nextInt(101) <= proba) {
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

			final int damages = getLightningDamages(lightningLevel).deal(global.detailRNG);
			assert 0 < damages;
			doDamages(dealer, aeHit, damages, true);
			animations.add(new IAnimation.Tint(lvl, 0f, additional.toCoord(), c, false));
			if (visibleByPlayersFOV(additional)) {
				if (trigger == LightningTrigger.DRAGON_BREATH)
					addInfo(messages.hitByDragonBreath(additional, attacker,
							attacker.getMonsterKind().toDragonColor()));
				else
					addInfo(IColoredString.Impl
							.create(messages.isHitByALightning(additional, additional.isDead()), c));
			}
		}

		addAnimation(IAnimation.Sequence.create(lvl, animations));
	}

	protected int getHitProbability() {
		switch (trigger) {
		case ARMOR:
		case SHIELD:
		case WEAPON:
			return IRunic.Util.probability(RunicKind.LIGHTNING, lightningLevel);
		case DRAGON_BREATH:
			return 100;
		}
		throw Utils.newUnmatchedISE(trigger);
	}

	/**
	 * @param level
	 * @return The damage that lightning does.
	 */
	public static IWeaponDamage getLightningDamages(int level) {
		return new IWeaponDamage.Dices(1, SpellKind.getDamages(SpellKind.FIREBOLT, level) * 2, 1);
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
