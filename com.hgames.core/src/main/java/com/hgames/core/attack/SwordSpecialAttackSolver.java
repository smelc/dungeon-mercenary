package com.hgames.core.attack;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.move.MoveOption;
import com.hgames.core.team.Team;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 */
@SuppressWarnings("serial")
public class SwordSpecialAttackSolver<I extends ILevelIdentifier, T> extends ContactAttackSolver<I, T> {

	public static final int SWORD_SPECIAL_DAMAGE_PER_LEVEL = 2;

	private SwordSpecialAttackSolver(Game<I, T> game, IAnimate attacker, IAnimate attacked,
			/* @Nullable */ MoveOption moption) {
		super(game, attacker, attacked, true, moption, doHand(attacker, moption, true),
				doHand(attacker, moption, false));
	}

	public static <I extends ILevelIdentifier, T> /* @Nullable */ SwordSpecialAttackSolver<I, T> build(Game<I, T> game,
			IAnimate attacker,
			Direction moveDir, /* @Nullable */ MoveOption moption) {
		if (moption == null)
			return null;
		final Coord attackerCoord = attacker.toCoord();
		final Coord defenderCoord = attackerCoord.translate(moveDir);
		if (defenderCoord.x < 0 || defenderCoord.y < 0)
			return null;
		final Level<?, ?> level = attacker.getLevel();
		if (level == null || !level.grid.isInGrid(defenderCoord))
			return null;
		final IMapCell sge = level.grid.map[defenderCoord.x][defenderCoord.y];
		switch (sge.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final Team attackerTeam = attacker.getTeam();
			final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
			final IAnimate walker = stack.getWalker();
			if (walker == null || !walker.getTeam().adversaries(attackerTeam))
				return null;
			else
				/* Can perform special attack */
				return new SwordSpecialAttackSolver<I, T>(game, attacker, walker, moption);
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	public static int getExtraSwordDamage(Weapon w) {
		final int vanillaLevel = w.getVanillaLevel();
		final int totalLevel = 1 + (vanillaLevel < 0 ? /* sum==0 */ -1 : vanillaLevel);
		assert 0 <= totalLevel;
		return SwordSpecialAttackSolver.SWORD_SPECIAL_DAMAGE_PER_LEVEL * totalLevel;
	}

	@Override
	protected int getWeaponDamage(Weapon w) {
		final int base = super.getWeaponDamage(w);
		final int extra;
		if (w.getWeaponKind() == WeaponKind.SWORD) {
			extra = getExtraSwordDamage(w);
			if (0 < extra && Global.DEBUG)
				Global.log(Tags.COMBAT, "Sword special attack is receiving an extra " + extra + " damage", false);
		} else {
			Global.log(Tags.COMBAT, "Unexpected state in " + getClass() + "::getBaseDamage", true);
			extra = 0;
		}
		return base + extra;
	}

	private static boolean doHand(IAnimate attacker, MoveOption moption, boolean rightHand) {
		final IInventory inventory = attacker.getInventory();
		if (inventory == null)
			return false;
		final Weapon w = rightHand ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
		if (w == null || w.getWeaponKind() != WeaponKind.SWORD)
			return false;
		return ContactSpecialAttackSolver.specialRequested(moption, attacker, rightHand);
	}

}
