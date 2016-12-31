package com.hgames.shared.attack;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.level.Level;

/**
 * @author smelC
 */
public class SpellPreview {

	public static boolean mayAffect(ISpell spell, IAnimate caster, IMapCell mc) {
		final SpellKind sk = spell.getSpellKind();
		if (sk == null)
			/* A blank spell, should not happen but why not */
			return false;
		final Level<?> level = caster.getLevel();
		if (level == null) {
			assert false;
			/* Should not happen */
			return false;
		}
		switch (sk) {
		case BLOOD_LUST:
		case HEALTH:
		case PROTECTION:
		case SLOWNESS:
			/* walker, !door, !barrel */
			return mayAffect(level, mc, true, false, false);
		case TELEPORTATION:
			/* walker, !door, !barrel */
			// FIXME CH Allow to teleport a barrel/item
			return mayAffect(level, mc, true, false, false);
		case DRAGON_BREATH:
		case FIREBOLT:
			/* walker, door, barrel */
			return mayAffect(level, mc, true, true, true);
		case LIGHTNING:
			/* walker, !door, barrel */
			return mayAffect(level, mc, true, false, true);
		case RAISE_SKELETON: {
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.getBelowFloor() != null)
					return true;
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		case FORCE:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case VAMPIRISM: {
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
				final IAnimate walker = cof.getWalker();
				final RunicKind rk = RunicKind.ofSpellKind(sk);
				assert rk != null;
				return walker != null && walker.getRace().isImmuneTo(rk);
			case WALL:
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		case DRAGON_SLAYING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case UNDEAD_SLAYING: {
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
				final IAnimate walker = cof.getWalker();
				final RunicKind rk = RunicKind.ofSpellKind(sk);
				assert rk != null;
				assert rk.toSlayingKind() != null;
				return walker.getRace().getWeakness().equals(rk);
			case WALL:
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
		}
		throw Utils.newUnmatchedISE(spell.getSpellKind());
	}

	/**
	 * @param level
	 * @param mc
	 * @param walker
	 *            If having a walker at {@code mc} means the spell affects
	 *            {@code mc}.
	 * @param door
	 *            If having a door at {@code mc} means the spell affects
	 *            {@code c}.
	 * @param barrel
	 *            If having a barrel at {@code mc} means the spell affects
	 *            {@code mc}.
	 */
	private static boolean mayAffect(Level<?> level, IMapCell mc, boolean walker, boolean door,
			boolean barrel) {
		switch (mc.getMapCellKind()) {
		case CHASM: {
			final IMapCell.Chasm chasm = (IMapCell.Chasm) mc;
			if (walker && chasm.getWalker() != null)
				return true;
			return false;
		}
		case FLOOR: {
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (walker && floor.getWalker() != null)
				return true;
			if (door && floor.hasDoor())
				return true;
			if (barrel && floor.hasBarrel())
				return true;
			return false;
		}
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
