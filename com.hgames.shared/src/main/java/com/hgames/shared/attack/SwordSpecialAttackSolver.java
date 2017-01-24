package com.hgames.shared.attack;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IGame;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.WeaponKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.level.Level;
import com.hgames.shared.move.MoveOption;
import com.hgames.shared.team.Team;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 * @param <T>
 */
public class SwordSpecialAttackSolver<T> extends ContactAttackSolver<T> {

	private SwordSpecialAttackSolver(Game<T> game, IAnimate attacker, IAnimate attacked,
			/* @Nullable */ MoveOption moption) {
		super(game, attacker, attacked, true, moption, doHand(attacker, moption, true),
				doHand(attacker, moption, false));
	}

	public static <T> /* @Nullable */ SwordSpecialAttackSolver<T> build(Game<T> game,
			IAnimate attacker, Direction moveDir, /* @Nullable */ MoveOption moption) {
		if (moption == null)
			return null;
		final Coord attackerCoord = attacker.toCoord();
		final Coord defenderCoord = attackerCoord.translate(moveDir);
		if (defenderCoord.x < 0 || defenderCoord.y < 0)
			return null;
		final Level<?> level = attacker.getLevel();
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
				return new SwordSpecialAttackSolver<T>(game, attacker, walker, moption);
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}

	public static int getExtraSwordDamage(IWeapon w) {
		final int vanillaLevel = w.getVanillaLevel();
		final int totalLevel = 1 + (vanillaLevel < 0 ? /* sum==0 */ -1 : vanillaLevel);
		assert 0 <= totalLevel;
		return ContactAttackSolver.SWORD_SPECIAL_DAMAGE_PER_LEVEL * totalLevel;
	}

	@Override
	protected int getBaseDamage(RNG detail, IWeapon w) {
		final int base = super.getBaseDamage(detail, w);
		final int extra;
		if (w.getWeaponKind() == WeaponKind.SWORD) {
			extra = getExtraSwordDamage(w);
			if (0 < extra && Global.DEBUG)
				Global.log(Tags.COMBAT, "Sword special attack is receiving an extra " + extra + " damage",
						false);
		} else {
			Global.log(Tags.COMBAT, "Unexpected state in " + getClass() + "::getBaseDamage", true);
			extra = 0;
		}
		return base + extra;
	}

	private static boolean doHand(IAnimate attacker, MoveOption moption, boolean rightHand) {
		final Inventory inventory = attacker.getInventory();
		if (inventory == null)
			return false;
		final IWeapon w = rightHand ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
		if (w == null || w.getWeaponKind() != WeaponKind.SWORD)
			return false;
		return ContactSpecialAttackSolver.specialRequested(moption, attacker, rightHand);
	}

}
