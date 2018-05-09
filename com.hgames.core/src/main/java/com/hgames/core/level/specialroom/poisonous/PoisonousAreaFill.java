package com.hgames.core.level.specialroom.poisonous;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelFloodFill;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class PoisonousAreaFill extends LevelFloodFill {

	public PoisonousAreaFill(Level<?, ?> level) {
		super(level);
	}

	@Override
	protected boolean canBeFloodOn(Coord c) {
		final IMapCell mc = level.getMapCellAt(c);
		if (mc == null) {
			assert false;
			return false;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null) {
				switch (lop.kind) {
				case BENCH:
				case DEEP_WATER:
				case GRASS:
					/* Color of poison would be too close to grass */
				case HIGH_GRASS:
				case LAVA:
				case SHALLOW_WATER:
					return false;
				case CHASM_NEIGHBOR:
				case GRAVAS:
				case MUD:
				case TOMB:
					break;
				}
			}
			for (FloorAttribute attribute : FloorAttribute.values()) {
				switch (attribute) {
				case DOOR:
				case ON_FIRE:
				case PASSIVE_TRAP:
				case TRAP:
					if (floor.hasAttribute(attribute))
						return false;
					continue;
				case BARREL:
				case ITEM:
					continue;
				}
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
