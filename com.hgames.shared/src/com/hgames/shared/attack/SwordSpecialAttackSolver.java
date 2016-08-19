package com.hgames.shared.attack;

import com.hgames.shared.Global;
import com.hgames.shared.IGame;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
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

	private SwordSpecialAttackSolver(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked,
			/* @Nullable */ MoveOption moption) {
		super(game, attacker, attacked, true, moption, doHand(attacker, moption, true),
				doHand(attacker, moption, false));
	}

	public static <T> /* @Nullable */ SwordSpecialAttackSolver<T> build(IGame<T> game,
			IAnimateElement attacker, Direction moveDir, /* @Nullable */ MoveOption moption) {
		if (moption == null)
			return null;
		final Coord attackerCoord = attacker.toCoord();
		final Coord defenderCoord = attackerCoord.translate(moveDir);
		if (defenderCoord.x < 0 || defenderCoord.y < 0)
			return null;
		final Level<?> level = attacker.getLevel();
		if (level == null || !level.grid.isInGrid(defenderCoord))
			return null;
		final IStackedGridElements sge = level.grid.map[defenderCoord.x][defenderCoord.y];
		switch (sge.getKind()) {
		case STACKABLE:
			final Team attackerTeam = attacker.getTeam();
			final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
			final IAnimateElement walker = stack.getWalker();
			final IAnimateElement rider = stack.getRider();
			if ((walker == null || !walker.getTeam().adversaries(attackerTeam))
					&& (rider == null || !rider.getTeam().adversaries(attackerTeam)))
				return null;
			else
				/* Can perform special attack */
				return new SwordSpecialAttackSolver<T>(game, attacker, walker == null ? rider : walker,
						moption);
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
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

	private static boolean doHand(IAnimateElement attacker, MoveOption moption, boolean rightHand) {
		final Inventory inventory = attacker.getInventory();
		if (inventory == null)
			return false;
		final IWeapon w = rightHand ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
		if (w == null || w.getWeaponKind() != WeaponKind.SWORD)
			return false;
		return ContactSpecialAttackSolver.specialRequested(moption, attacker, rightHand);
	}

}
