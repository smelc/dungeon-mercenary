package com.hgames.core.attack.teleportation;

import java.util.Collections;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ItemOnRack;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.Torch;
import com.hgames.core.level.AltarAffectedPerlinCells.PatternKind;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.messages.IMessages;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class WallTeleporter<I extends ILevelIdentifier, T> extends ThingTeleporter<I, T, IMapCell.Wall> {

	public WallTeleporter(Game<I, T> game, Level<I, T> level, IAttackSolver<I, T> toPourInto) {
		super(game, level, toPourInto);
	}

	@Override
	protected IMapCell.Wall extractFromTeleportationSource(Coord src, IMapCell atSrc) {
		switch (atSrc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return null;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) atSrc;
			if (wall.getWallKind() != WallKind.VANILLA)
				return wall;
			/*
			 * We don't allow to teleport vanilla walls on edges of the map. It would allow
			 * to duplicate walls.
			 */
			return level.grid.isOnEdge(src.x, src.y) ? null : wall;
		}
		throw Utils.newUnmatchedMapCellKind(atSrc);
	}

	@Override
	protected Iterable<Coord> getCandidateDestinations(Coord srcCoord, IMapCell.Wall atSrc) {
		final LightLevelPlacement<I> llp = new LightLevelPlacement<I>(game, level);
		switch (atSrc.getWallKind()) {
		case ALTAR:
			return llp.getAltarsPlacementIterable(PatternKind.SQUARE, 16);
		case BOOKSHELF:
			return llp.getBookshelfPlacementIterable(128);
		case CHEST:
			return llp.getChestPlacementIterable(512);
		case FORGE:
			return llp.getForgePlacementIterable(128);
		case ITEM_ON_RACK:
			return llp.getItemOnRackPlacementIterable(128);
		case STAIR:
			final Boolean upOrDown = level.isStartOrExit(srcCoord);
			if (upOrDown == null) {
				Global.errLog(Tags.GAME,
						getClass().getSimpleName() + "::getCandidateDestinations for case STAIR. Received coord ("
								+ srcCoord + ") is neither entry nor exit of the level");
				return Collections.emptyList();
			}
			return llp.getStairPlacementIterable(upOrDown.booleanValue(), 256);
		case STATUE:
			// Shuffle even if placing a single Statue, to avoid all statues to teleport in
			// the same room.
			return llp.getStatues().getPlacementIterable(true);
		case TEXT_NOTE:
			// Shuffle even if placing a single TextNote, to avoid all notes to teleport in
			// the same room.
			return llp.getTextNotes().getPlacementIterable(true);
		case TORCH:
			return llp.getTorchPlacementIterable(128);
		case VANILLA:
			return llp.getVanillaWallPlacementIterable();
		}
		throw Utils.newUnmatchedISE(atSrc.getWallKind());
	}

	private Set<Coord> mandatoryPath = null;

	@Override
	protected boolean solve(IMapCell __, IMapCell.Wall src, Coord srcCoord, Coord destCoord, IMapCell dest) {
		switch (src.getWallKind()) {
		case ALTAR: {
			final Altar a = (Altar) src;
			final boolean placed = placement.placeAltar(destCoord, PatternKind.SQUARE, a.ak, a.isActive(), false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		case BOOKSHELF: {
			final Bookshelf bs = (Bookshelf) src;
			final boolean placed = placement.placeBookshelfAt(destCoord.x, destCoord.y, bs.getItem(), false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		case CHEST: {
			final Chest chest = (Chest) src;
			final boolean placed = placement.placeChest(destCoord, /* being nice */true, chest.getItem(), false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		case FORGE: {
			final Forge forge = (Forge) src;
			final boolean placed = placement.placeForge(forge.getForgeKind(),
					Integer.valueOf(forge.getMeltingCharges()), false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		case ITEM_ON_RACK: {
			final ItemOnRack itemOnRack = (ItemOnRack) src;
			final boolean placed = placement.placeItemOnRack(destCoord.x, destCoord.y, itemOnRack.getItem(), false,
					false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		case STAIR: {
			final Boolean upOrDown = level.isStartOrExit(srcCoord);
			final HTitle<I> title = game.getTitle();
			final boolean works = upOrDown != null
					&& placement.placeStair(title, destCoord.x, destCoord.y, upOrDown.booleanValue(), true);
			if (works) {
				/* Update level#{start,exit} */
				placement.placeStair(title, destCoord.x, destCoord.y, upOrDown.booleanValue(), false);
				/*
				 * Stair was moved already, but let's place rubble where the old stair was.
				 * Doesn't affect level#{start,exit}
				 */
				destroyWall(srcCoord);
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, "Destroying stair at " + srcCoord);
			}
			return works;
		}
		case STATUE: {
			final Statue statue = (Statue) src;
			final boolean placed = placement.getStatues().place(destCoord, statue, false);
			if (placed) {
				assert destCoord.equals(statue.toCoord());
				destroyWall(srcCoord);
			}
			return placed;
		}
		case TEXT_NOTE: {
			final TextNote tn = (TextNote) src;
			final boolean placed = placement.getTextNotes().place(destCoord, tn, false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		case TORCH: {
			final Torch torch = (Torch) src;
			final boolean placed = placement.placeTorch(destCoord.x, destCoord.y, torch.isLit(), false);
			if (placed)
				/*
				 * As this call doesn't destroy the wall if on the map's edge, we created a
				 * wall. But it's harmless, since the torch was moved so you cannot create an
				 * infinite number of walls easily.
				 */
				destroyWall(srcCoord);
			return placed;
		}
		case VANILLA: {
			if (mandatoryPath == null) {
				// This is likely to be useless, because this.mandatoryPath
				// was obtained in this way. But it's cheap anyway and we're
				// trying to recover no matter what.
				mandatoryPath = level.getMapService().getMandatoryPath();
				if (mandatoryPath == null) {
					// Then try harder
					final Queue<Coord> path = level.getMapService().getPathBetweenWalls(level.start.x, level.start.y,
							level.exit.x, level.exit.y, true);
					if (path == null) {
						assert false;
						return false;
					}
					mandatoryPath = Utils.toHashSet(path);
				}
			}
			final boolean placed = placement.placeVanillaWall(mandatoryPath, destCoord.x, destCoord.y, false);
			if (placed)
				destroyWall(srcCoord);
			return placed;
		}
		}
		throw Utils.newUnmatchedMapCellKind(src);
	}

	@Override
	protected void addTeleportationInfo(Coord src, IMapCell.Wall t, Coord dest) {
		final IMessages messages = game.getMessages();
		final ILevelFovService fov = level.getFovService();
		if (fov.visibleByPlayersFOV(src))
			toPourInto.addInfo(messages.theWallTeleportsInABlueHaze(src, true, t.getWallKind()));
		if (fov.visibleByPlayersFOV(dest))
			toPourInto.addInfo(messages.theWallTeleportsInABlueHaze(dest, false, t.getWallKind()));
	}

	private void destroyWall(Coord c) {
		level.destroy(game.getDetailRNG(), DestroyKind.WALL, c.x, c.y, FloorTerrain.GRAVAS);
	}

}
