package com.hgames.core.attack;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public class SpellPreview {

	public static boolean mayAffect(Spell spell, IAnimate caster, /* @Nullable */ IMapCell mc) {
		if (mc == null)
			return false;
		final SpellKind sk = spell.getSpellKind();
		if (sk == null)
			/* A blank spell, should not happen but why not */
			return false;
		final Level<?, ?> level = caster.getLevel();
		if (level == null) {
			assert false;
			/* Should not happen */
			return false;
		}
		switch (sk) {
		case CRUMBLE_WALL:
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
			case WALL:
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				return wall.isVanilla();
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		case DARK_INVOCATION:
		case LAY_EGG:
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				return ((IMapCell.Floor) mc).getWalker() == null;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		case BLOOD_LUST:
		case FINGER_OF_DEATH:
		case HEALTH:
		case MAGIC_DRAIN:
		case PROTECTION:
		case SLOWNESS:
			/* walker, !door, !barrel, !item, !parchment */
			return mayAffect(level, mc, true, false, false, false, false);
		case TELEPORTATION:
			/* walker, !door, barrel, item, parchment */
			return mayAffect(level, mc, true, /* FIXME CH correct? */ false, true, true, true);
		case DRAGON_BREATH:
		case FIREBOLT:
			/* walker, door, barrel, !item, parchment */
			return mayAffect(level, mc, true, true, true, false, true);
		case LIGHTNING:
			/* walker, !door, barrel, !item, !parchment */
			return mayAffect(level, mc, true, false, true, false, false);
		case RAISE_SKELETON: {
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				for (FloorAttribute fa : FloorAttribute.values()) {
					if (floor.hasAttribute(fa)) {
						switch (fa) {
						case BARREL:
						case DOOR:
						case ITEM:
						case ON_FIRE:
							/* Because corpse isn't visible */
							return false;
						case TRAP:
						case PASSIVE_TRAP:
							continue;
						}
						throw Utils.newUnmatchedISE(fa);
					}
				}
				if (floor.getBuried() != null)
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
				return walker != null && walker.isImmuneTo(rk, true);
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
				if (walker != null) {
					final RunicKind rk = RunicKind.ofSpellKind(sk);
					assert rk != null;
					assert rk.toSlayingKind() != null;
					if (walker.getRace().getWeakness().equals(rk))
						return true;
				}
				return false;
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
	 *            If having a door at {@code mc} means the spell affects {@code c}.
	 * @param barrel
	 *            If having a barrel at {@code mc} means the spell affects
	 *            {@code mc}.
	 * @param item
	 *            If having an item at {@code mc} means the spell affects
	 *            {@code mc}.
	 * @param parchment
	 *            If having a parchment at {@code mc} means the spell affects
	 *            {@code mc}.
	 */
	private static boolean mayAffect(Level<?, ?> level, IMapCell mc, boolean walker, boolean door, boolean barrel,
			boolean item, boolean parchment) {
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
			if (door && floor.hasAttribute(FloorAttribute.DOOR))
				return true;
			if (barrel && floor.hasAttribute(FloorAttribute.BARREL))
				return true;
			if (item && floor.getItem() != null)
				return true;
			return false;
		}
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case TEXT_NOTE:
				return parchment;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case STATUE:
			case TORCH:
			case VANILLA:
				return false;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
