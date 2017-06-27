package com.hgames.core.dm.attack.affector;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.FireboltOrSlayingAnimateHitSpellSolver;
import com.hgames.core.dm.attack.SpellSolver;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor;
import com.hgames.core.dm.gridelement.IMapCellAffector;
import com.hgames.core.dm.gridelement.floor.FloorTerrain;
import com.hgames.core.dm.level.Level;

import squidpony.squidmath.Coord;

/**
 * Note that the affector doesn't take care of an {@link IAnimate} hit. It is
 * done by {@link FireboltOrSlayingAnimateHitSpellSolver}.
 * 
 * @author smelC
 */
public class FireboltCellAffector implements IMapCellAffector {

	private final SpellSolver<?> solver;
	private final Level<?> level;

	public FireboltCellAffector(SpellSolver<?> solver) {
		this.solver = solver;
		/* Correct, because synchronous at this point: */
		this.level = solver.getAttacker().getLevel();
	}

	@Override
	public void affect(Coord targetCoord, IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return;
		case FLOOR:
			final Floor floor = (Floor) mc;
			/* Remove grass if any */
			floor.removeStackTerrain(FloorTerrain.GRASSES_KINDS);
			final boolean writeAsap = true;
			if (floor.hasBarrel())
				solver.explodeBarrelAt(level, targetCoord, floor.getBarrelKind(), writeAsap);
			if (floor.hasDoor())
				solver.burnDoorDown(level, targetCoord, writeAsap);
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}
}