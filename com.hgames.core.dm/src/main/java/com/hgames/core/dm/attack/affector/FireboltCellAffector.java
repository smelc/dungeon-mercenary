package com.hgames.core.dm.attack.affector;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.SpellSolver;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCellAffector;
import com.hgames.core.dm.gridelement.IMapCell.Floor;
import com.hgames.core.dm.gridelement.floor.FloorTerrain;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class FireboltCellAffector implements IMapCellAffector {

	private final SpellSolver<?> solver;

	public FireboltCellAffector(SpellSolver<?> solver) {
		this.solver = solver;
	}

	@Override
	public void affect(Coord targetCoord, IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return;
		case FLOOR:
			final Floor floor = (Floor) mc;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null) {
				switch (lop.kind) {
				case GRASS:
				case HIGH_GRASS:
					/* Remove it */
					floor.setStackTerrain(null);
					break;
				case BENCH:
				case CHASM_NEIGHBOR:
				case DEEP_WATER:
				case GRAVAS:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					break;
				}
			}
			if (floor.hasBarrel())
				solver.explodeBarrelAt(solver.getLevel(), targetCoord, floor.getBarrelKind());
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}
}