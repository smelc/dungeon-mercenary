package com.hgames.core.attack;

import com.hgames.core.Utils;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.move.MoveOption;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * What happens when a player/monster hits another player/monster.
 * 
 * @author smelC
 */
@SuppressWarnings("serial")
public class ContactAttackSolver<I extends ILevelIdentifier, T> extends BinaryAttackSolver<I, T> {

	/** Whether the first hand (the right one) must be done. */
	protected final boolean doFirstHand;

	/** Whether the second hand (the left one) must be done. */
	protected final boolean doSecondHand;

	/**
	 * Whether this is the root solver of not. The root solver is responsible for
	 * handling attacks that have a 1 to n correspondences (axes).
	 */
	protected final boolean root;

	private final /*@Nullable*/ ContactSpecialAttackSolver<I, T> special;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param attacker
	 * @param attacked
	 */
	public ContactAttackSolver(Game<I, T> game, IAnimate attacker, IAnimate attacked,
			/* @Nullable */ MoveOption moption) {
		this(game, attacker, attacked, true, moption, true, true);
	}

	protected ContactAttackSolver(Game<I, T> game, IAnimate attacker, IAnimate attacked, boolean root,
			/* @Nullable */ MoveOption moption, boolean doFirstHand, boolean doSecondHand) {
		super(game, attacker, attacked);
		assert attacker.getLevel() == attacked.getLevel();
		this.moption = moption;
		this.root = root;
		this.special = game.getTitle().useSpecialAttacks() ? new ContactSpecialAttackSolver<I, T>(this) : null;
		this.doFirstHand = doFirstHand;
		this.doSecondHand = doSecondHand;
	}

	@Override
	public void solve() {
		int nbHits = 0;
		if (doFirstHand) {
			final Weapon weapon = getFirstWeapon(attacker);
			final boolean fstHit = hits(weapon, true);
			if (fstHit) {
				dealDamage(weapon, true);
				nbHits++;
			}
		}

		/* Test adjacency, in case pushed by force */
		/* Test deadness, in case it got killed by the first attack */
		if (doSecondHand && attacked.toCoord().isAdjacent(attacker.toCoord()) && !attacked.isDead()) {
			final Weapon weapon = getSecondWeapon(attacker);
			if (weapon != null) {
				final boolean sndHit = hits(weapon, false);
				if (sndHit) {
					dealDamage(weapon, true);
					nbHits++;
				}
			}
		}

		if (1 <= nbHits && attacker.getMonsterKind().isOgre()) {
			final Attributes attrs = attacker.getAttributes();
			attrs.addTemporaryEffect(EffectKind.SLOWNESS, 1);
		}

		addPlayerDeathInfoIfAny();

		if (doFirstHand)
			solveAxeSwing(true);
		if (doSecondHand)
			solveAxeSwing(false);
	}

	@Override
	protected ContactSpecialAttackSolver<I, T> getSpecialSolver() {
		return special;
	}

	private void solveAxeSwing(boolean firstHand) {
		if (!root)
			/* Avoids infinite recursion */
			return;

		final Weapon w = firstHand ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
		if (w == null)
			return;

		switch (w.getWeaponKind()) {
		case BOW:
		case LONG_BOW:
		case CANON:
		case CROSSBOW:
		case DAGGER:
		case FALCHION:
		case BATTLE_HAMMER:
		case SPEAR:
		case MONSTER_ONLY:
		case MUSKET:
		case SWORD:
		case WARHAMMER:
			/* Not an axe */
			return;
		case BATTLE_AXE:
		case GREAT_AXE:
			break;
		}

		final Level<?, ?> attackerLevel = attacker.getLevel();

		final IMapCell[][] map = attackerLevel.grid.map;
		final Coord c = attacker.toCoord();

		for (Direction d : Direction.OUTWARDS) {
			assert d != Direction.NONE;
			final Coord adjacent = c.translate(d);
			if (!attackerLevel.grid.isInGrid(adjacent)
					|| (d.isDiagonal() && attackerLevel.grid.isDiagonalMoveStaticallyPossible(c.x, c.y, d) != null))
				continue;
			final IMapCell sge = map[adjacent.x][adjacent.y];
			switch (sge.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
				final IAnimate walker = stack.getWalker();
				if (walker == null || walker == attacked)
					/* Nothing, or the target of the initial blow */
					continue;
				final IAnimate toAttack = walker;
				assert toAttack != null;
				assert toAttack != attacked;
				/* Giving 'false' avoids infinite recursion */
				final IAttackSolver<I, T> ias = new ContactAttackSolver<I, T>(game, attacker, toAttack, false, moption,
						doFirstHand, doSecondHand);
				ias.solve();
				ias.pourInto(this);
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
	}

	/**
	 * @param moption
	 * @param attacker
	 * @param wk
	 * @return Whether a special attack with a weapon of kind {@code wk} is being
	 *         requested.
	 */
	public static boolean specialAttackRequested(/* @Nullable */ MoveOption moption, IAnimate attacker, WeaponKind wk) {
		if (moption == null || (!moption.lspecial && !moption.rspecial))
			/* Quick dispatch */
			return false;
		final IInventory inventory = attacker.getInventory();
		if (inventory == null)
			return false;
		final Weapon first = inventory.getFirstWieldedWeapon();
		if (first != null && first.getWeaponKind() == wk
				&& ContactSpecialAttackSolver.specialRequested(moption, attacker, true))
			return true;
		final Weapon second = inventory.getSecondWieldedWeapon();
		if (second != null && second.getWeaponKind() == wk
				&& ContactSpecialAttackSolver.specialRequested(moption, attacker, false))
			return true;
		return false;
	}

}
