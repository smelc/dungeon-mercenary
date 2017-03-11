package com.hgames.core.dm.attack.teleportation;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Wall;
import com.hgames.core.dm.gridelement.wall.Forge;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.Level.DestroyKind;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class WallTeleporter extends ThingTeleporter<IMapCell.Wall> {

	public WallTeleporter(Game<?> game, Level<?> level, IAttackSolver toPourInto) {
		super(game, level, toPourInto);
	}

	@Override
	protected IMapCell.Wall extractFromTeleportationSource(IMapCell from) {
		switch (from.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return null;
		case WALL:
			return (IMapCell.Wall) from;
		}
		throw Utils.newUnmatchedMapCellKind(from);
	}

	@Override
	protected boolean solve(IMapCell __, IMapCell.Wall src, Coord srcCoord, Coord destCoord, IMapCell dest) {
		final LightLevelPlacement placement = new LightLevelPlacement(game, level);
		switch (src.getWallKind()) {
		case ALTAR:
			break;
		case BOOKSHELF:
			break;
		case CHEST:
			break;
		case FORGE:
			final Forge forge = (Forge) src;
			final boolean placed = placement.placeForge(forge.getForgeKind(), forge.getMeltingCharges(),
					false);
			if (placed)
				level.destroy(game.getDetailRNG(), DestroyKind.WALL, srcCoord.x, srcCoord.y);
			return placed;
		case ITEM_ON_RACK:
			break;
		case STAIR:
			break;
		case TORCH:
			break;
		case VANILLA:
			break;
		}
		throw Utils.newUnmatchedMapCellKind(src);
	}

	@Override
	protected Iterable<Coord> getCandidateDestinations(IMapCell.Wall src) {
		switch (src.getWallKind()) {
		case ALTAR:
			break;
		case BOOKSHELF:
			break;
		case CHEST:
			break;
		case FORGE:
			return new LightLevelPlacement(game, level).getForgePlacementIterable();
		case ITEM_ON_RACK:
			break;
		case STAIR:
			break;
		case TORCH:
			break;
		case VANILLA:
			break;
		}
		throw Utils.newUnmatchedISE(src.getWallKind());
	}

	@Override
	protected void addTeleportationInfo(Coord src, IMapCell.Wall t, Coord dest) {
		// TODO Auto-generated method stub
	}

}
