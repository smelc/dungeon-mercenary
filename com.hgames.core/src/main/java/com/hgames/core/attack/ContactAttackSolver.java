package com.hgames.core.attack;

import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.backend.IMapBackend;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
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
import com.hgames.core.sound.Sounds;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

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

		this.useCritics = true;
	}

	@Override
	public void solve() {
		int nbHits = 0;

		if ((doFirstHand || doSecondHand) && attacker.hasCoord() && attacked.hasCoord()) {
			final IMapBackend<T> mbackend = game.getMapBackend();
			if (mbackend != null)
				mbackend.slidenback(attacker, Direction.toGoTo(attacker.toCoord(), attacked.toCoord()));
		}

		if (doFirstHand) {
			final Weapon weapon = getFirstWeapon(attacker);
			final boolean fstHit = hits(weapon, true);
			if (fstHit) {
				dealDamage(weapon, true);
				nbHits++;
			}
		}

		/* Test adjacency, in case pushed by force */
		final Weapon sndw = getSecondWeapon(attacker);
		final boolean sndspear = sndw != null && sndw.getWeaponKind() == WeaponKind.SPEAR;
		/* Test deadness, in case it got killed by the first attack */
		if (doSecondHand && !attacked.isDead() && sndw != null &&
				(attacked.toCoord().isAdjacent(attacker.toCoord()) || sndspear)) {
			final boolean sndHit = hits(sndw, false);
			if (sndHit) {
				dealDamage(sndw, true);
				nbHits++;
			}
		}

		if (1 <= nbHits && attacker.getMonsterKind().isOgre()) {
			final Attributes attrs = attacker.getAttributes();
			attrs.addTemporaryEffect(EffectKind.SLOWNESS, 1);
		}

		addPlayerDeathInfoIfAny();

		if (doFirstHand) solveAxeSwing(true);
		if (doSecondHand) solveAxeSwing(false);
	}

	@Override protected ContactSpecialAttackSolver<I, T> getSpecialSolver() { return special; }

	@Override
	protected boolean hits(Weapon weapon, boolean first) {
		final boolean result = super.hits(weapon, first);

		if (weapon != null && weapon.getWeaponKind() == WeaponKind.SPEAR) {
			/* Add spear animation, if applicable */
			final Coord src = attacker.toCoord();
			final Coord dest = attacked.toCoord();
			if (src != null && dest != null && attacker.hasLevel() && !src.isAdjacent(dest)) {
				final Direction dir = Direction.toGoTo(src, dest);
				final Coord middle = src.translate(dir);
				final Level<?, ?> level = attacker.getLevel();
				final IColor c = Colors.WHITE;
				final IAnimation anim;
				final Boolean filterWalls = Boolean.FALSE;
				if (game.isBackendAsciiOrPixels()) {
					final IAnimation.Tint fst = new IAnimation.Tint(level, middle, c, filterWalls);
					final IAnimation.Tint snd = new IAnimation.Tint(level, dest, c, filterWalls);
					anim = IAnimation.Sequence.create(fst, snd);
							
				} else {
					final float rotation = -((float) Coord.degrees(src, dest) - 90);
					final StandaloneTileMachine machine = StandaloneTileMachine.create(game.getTitle(),
							Tile.ANIMATION_SPEAR_0);
					machine.rotation = rotation;
					final IAnimation.Tint fst = new IAnimation.Tint(level,
							IAnimation.AtomicAnimation.FRAME_DURATION / 2f, middle, c, machine, filterWalls);
					anim = IAnimation.Sequence.create(fst,
							fst.copyWith(Tile.ANIMATION_SPEAR_1),
							fst.copyWith(Tile.ANIMATION_SPEAR_2),
							fst.copyWith(Tile.ANIMATION_SPEAR_3));
				}
				game.getAnimationsPerformer().enqueueAnimation(anim);
			}
		}
		return result;
	}

	@Override
	protected void playHitSound() {
		final IRNG detail = game.getDetailRNG();
		String sound = null;
		if (attacker.isPlayer()) {
			switch (detail.nextInt(2)) {
			case 0: sound = Sounds.sfx100v2_metal_01; break;
			case 1: sound = Sounds.sfx100v2_metal_04; break;
			}
		} else {
			switch (detail.nextInt(2)) {
			case 0: sound = Sounds.sfx100v2_wood_hit_01; break;
			case 1: sound = Sounds.sfx100v2_wood_hit_02; break;
			case 2: sound = Sounds.sfx100v2_wood_hit_03; break;
			}
		}
		game.getScreen().playSound(sound);
	}

	private void solveAxeSwing(boolean firstHand) {
		if (!root) /* Avoids infinite recursion */ return;

		final Weapon w = firstHand ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
		if (w == null)
			return;

		switch (w.getWeaponKind()) {
		case BOW: case LONG_BOW: case CANON: case CROSSBOW: case DAGGER: case FALCHION:
		case BATTLE_HAMMER: case SPEAR: case MONSTER_ONLY: case MUSKET: case SWORD:
		case WARHAMMER:
			/* Not an axe */
			return;
		case BATTLE_AXE: case GREAT_AXE:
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
