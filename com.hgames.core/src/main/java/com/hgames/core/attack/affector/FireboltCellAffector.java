package com.hgames.core.attack.affector;

import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.attack.FireboltOrSlayingOrBreathAnimateHitSpellSolver;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.status.BurntKind;
import com.hgames.lib.Exceptions;

import squidpony.squidmath.Coord;

/**
 * Note that the affector doesn't take care of an {@link IAnimate} hit. It is
 * done by {@link FireboltOrSlayingOrBreathAnimateHitSpellSolver}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 * @see FireboltOrSlayingAnimateHitSpellSolver<
 */
public class FireboltCellAffector<T> implements IMapCellAffector {

	private final SpellSolver<T> solver;
	private final Level<T> level;

	@SuppressWarnings("unchecked")
	public FireboltCellAffector(SpellSolver<T> solver) {
		this.solver = solver;
		/* Correct, because synchronous at this point: */
		this.level = (Level<T>) solver.getAttacker().getLevel();
	}

	@Override
	public void affect(Coord targetCoord, IMapCell mc) {
		final boolean writeAsap = true;
		switch (mc.getMapCellKind()) {
		case CHASM:
			return;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			switch (wall.getWallKind()) {
			case TEXT_NOTE:
				solver.burnStuffDown(level, targetCoord, BurntKind.TEXT_NOTE, writeAsap);
				return;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case STATUE:
			case TORCH:
			case VANILLA:
				return;
			}
			throw Exceptions.newUnmatchedISE(wall.getWallKind());
		case FLOOR:
			final Floor floor = (Floor) mc;
			/* Remove grass if any */
			floor.removeStackTerrain(FloorTerrain.GRASSES_KINDS);
			if (floor.hasAttribute(FloorAttribute.BARREL))
				solver.explodeBarrelAt(level, targetCoord, floor.getBarrelKind(), writeAsap);
			if (floor.hasAttribute(FloorAttribute.DOOR))
				solver.burnStuffDown(level, targetCoord, BurntKind.DOOR, writeAsap);
			if (floor.hasAttribute(FloorAttribute.ITEM)) {
				final ItemOrTrap onFloor = floor.getOnFloor();
				if (onFloor != null && onFloor.isItem()) {
					final Item item = (Item) onFloor;
					if (item.canBurn())
						solver.burnStuffDown(level, targetCoord, BurntKind.ITEM, writeAsap);
				} else
					assert false;
			}
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}
}