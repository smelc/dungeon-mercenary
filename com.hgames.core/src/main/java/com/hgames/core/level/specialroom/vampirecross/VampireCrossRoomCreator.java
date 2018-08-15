package com.hgames.core.level.specialroom.vampirecross;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.team.Team;
import com.hgames.rhogue.grid.DoerInACircle;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.ListZone;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class VampireCrossRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.VAMPIRE_CROSS;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.VAMPIRE_CROSS;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int minRoomSize() {
		return 7; // see getCrossAt
	}

	@Override
	public int maxRoomSize() {
		return 128;
	}

	@Override
	public int priority() {
		return Integer.MAX_VALUE;
	}

	@Override
	public int getRoomGeneratorIdentifier(I depth) {
		return -1;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return false;
	}

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		assert callIdx == 0;
		final Level<I, ?> level = input.getLevel();
		final Coord center = candidate.getCenter();
		final Zone cross = getCross(level, input.getPathBetweenStairs(), candidate, center);
		if (cross == null)
			return null;
		putCorpses(input.getStableRNG(), input.getPlacement(), input.getMonstersFactory(), center);
		final List<Coord> crossExtremities = getCrossAt(center, true);
		assert new HashSet<Coord>(crossExtremities).size() == crossExtremities.size();
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, true,
				new VampireCrossEventHandler<I, T>(new HashSet<Coord>(cross.getAll(false)), crossExtremities), null);
		result.addRedCarpetZone(cross);
		return result;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

	private void putCorpses(final IRNG stable, final LightLevelPlacement<I> placement, final HMonstersFactory mf,
			Coord center) {
		final DoerInACircle doer = new DoerInACircle() {
			@Override
			protected boolean doOnACell(int x, int y) {
				if (stable.nextBoolean()) {
					final Coord c = Coord.get(x, y);
					final MKind mkind = MKind.SKELETON;
					final MoverKind movek = mkind.toMoverKind();
					if (placement.placeCorpse(null, movek, c, true)) {
						placement.placeCorpse(mf.create(Team.MONSTERS, MKind.SKELETON, AIState.WANDERING), movek, c,
								false);
					}
				}
				return false;
			}
		};
		doer.init(center.x, center.y, 3);
		doer.doOnCells();
	}

	private /* @Nullable */ Zone getCross(Level<?, ?> level, Collection<Coord> pathBetweenStairs, Zone candidate,
			Coord center) {
		final List<Coord> result = getCrossAt(center, false);
		final int rsz = result.size();
		nextc: for (int i = 0; i < rsz; i++) {
			final Coord c = result.get(i);
			if (!candidate.contains(c))
				// The cross goes out of the candidate Zone.
				return null;
			if (pathBetweenStairs.contains(c))
				return null;
			final IMapCell mc = level.getMapCellAt(c);
			if (mc == null || !acceptableCrossCell(mc))
				return null;
			for (Direction dir : Direction.CARDINALS) {
				final Coord d = c.translate(dir);
				final IMapCell neighbor = level.getMapCellAt(d);
				if (neighbor != null) {
					switch (neighbor.getMapCellKind()) {
					case CHASM:
					case WALL:
						continue;
					case FLOOR:
						continue nextc;
					}
					throw Utils.newUnmatchedMapCellKind(neighbor);
				}
			}
			/* There's a cell in the cross that has no cardinal neighbor floor. */
			return null;
		}
		return new ListZone(result);
	}

	private static boolean acceptableCrossCell(IMapCell mc) {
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
					case ITEM:
						assert false : "There should be no barrel nor item yet in an available room";
						/* Those are okay */
						break;
					case PASSIVE_TRAP:
						/* Those are okay */
						break;
					case DOOR:
					case ON_FIRE:
					case TRAP:
						/* Don't mix things up */
						return false;
					}
				}
			}
			final FloorTerrain terrain = floor.getLiquidOrPlant();
			if (terrain != null) {
				switch (terrain.kind) {
				case GRAVAS:
				case HIGH_GRASS:
				case GRASS:
					break;
				case CHASM_NEIGHBOR:
				case BENCH:
				case DEEP_WATER:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					return false;
				}
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	// http://i.imgur.com/TthDxrx.png
	@SuppressWarnings("unused")
	private static List<Coord> getDiamondAt(Coord c) {
		final List<Coord> result = new ArrayList<Coord>(5);
		for (Direction dir : Direction.DIAGONALS)
			result.add(c.translate(dir));
		result.add(Coord.get(c.x + 2, c.y));
		result.add(Coord.get(c.x - 2, c.y));
		result.add(Coord.get(c.x, c.y + 2));
		result.add(Coord.get(c.x, c.y - 2));
		return result;
	}

	// http://i.imgur.com/J2aLUJ0.png
	private static List<Coord> getCrossAt(Coord c, boolean extremities) {
		final List<Coord> result = new ArrayList<Coord>(extremities ? 4 : 7);
		if (!extremities)
			result.add(c);
		final Coord up = c.translate(Direction.UP);
		if (!extremities)
			result.add(up);
		result.add(up.translate(Direction.UP));
		result.add(c.translate(Direction.UP_LEFT));
		result.add(c.translate(Direction.UP_RIGHT));
		final Coord down = c.translate(Direction.DOWN);
		if (!extremities)
			result.add(down);
		result.add(down.translate(Direction.DOWN));
		return result;
	}

}
