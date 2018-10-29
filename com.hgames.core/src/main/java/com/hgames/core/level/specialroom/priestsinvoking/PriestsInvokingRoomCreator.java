package com.hgames.core.level.specialroom.priestsinvoking;

import java.util.List;

import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.BaseSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

public final class PriestsInvokingRoomCreator<I extends ILevelIdentifier, T> extends BaseSpecialRoomCreator<I, T> {

	/** true for 5, false for cardinal, null if not set yet */
	private /*@Nullable*/ Boolean pattern;

	private /*@Nullable*/ List<IAnimate> priests;
	private /*@Nullable*/ IAnimate invoked;

	public PriestsInvokingRoomCreator() {
	}

	@Override
	public SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate, int callIdx) {
		assert callIdx == 0;
		final Coord center = candidate.getCenter();
		if (!candidate.contains(center)) return null;
		final boolean foundPattern = findPattern(input, candidate, center);
		/* Check */
		if (!foundPattern) return null;
		assert pattern != null;
		/* Commit */
		/*
		 * We need to install the priests before the pattern because initially adding a
		 * walker on a decal is forbidden for separation purpose (see
		 * Floor::canPutAnimate)
		 */
		installPriests(input, center);
		installPattern(input, center);
		final I levelID = input.getLevel().getIdentifier();
		final IEventHandler<I, T> handler =
		  new PriestInvokingEventHandler<I, T>(levelID, priests, getInvoked(input, center));
		return new SpecialRoomCreatorResult<I, T>(candidate, true, true, handler, null);
	}

	@Override public int minRoomSize() { return 9; }
	@Override public int maxRoomSize() { return Integer.MAX_VALUE; }
	@Override public QuestKind getQuestKind() { return QuestKind.PRIESTS_INVOKING; }
	@Override public SpecialRoomKind getSpecialRoomKind() { return SpecialRoomKind.PRIESTS_INVOKING; }

	private boolean appropriate(Zone candidate, Level<I, ?> level, Coord c) {
		if (!candidate.contains(c)) return false;
		final IMapCell mc = level.getMapCellAt(c);
		if (!UnsafeMapCell.isFloor(mc)) return false;
		final IMapCell.Floor floor = (IMapCell.Floor) mc;
		if (floor.hasAnyAttribute()) return false;
		if (floor.hasWalker())       return false;
		final FloorTerrain terrain = floor.getLiquidOrPlant();
		if (terrain != null) {
			switch (terrain.kind) {
			case GRASS: case HIGH_GRASS:
				/* Accepted */
				break;
			case BENCH: case CHASM_NEIGHBOR: case DEEP_WATER:
			case GRAVAS: case LAVA: case MUD:
			case SHALLOW_WATER: case TOMB:
				/* Ruled out */
				return false;
			}
		}
		assert floor.isSafe();
		/* Success */ return true;
	}

	private IAnimate getInvoked(SpecialRoomCreatorInput <I> input, Coord center) {
		if (invoked == null) {
			final MKind mkind = input.getStableRNG().getRandomElement(MKind.BABY_DRAGON_KINDS);
			invoked = input.getTitle().getHatchery().create(Team.MONSTERS, mkind, AIState.WANDERING);
			final Item drop =
					input.getItemGenerator().getReward(input.getStableRNG(), input.getLevel().getIdentifier());
			if (drop != null) invoked.setDrop(drop);
		}
		invoked.setCoord(center);
		return invoked;
	}

	private void installPriests(SpecialRoomCreatorInput<I> input, Coord center) {
		{
			final HMonstersFactory hatchery = input.getTitle().getHatchery();
			if (priests == null) {
				priests = Lists.newArrayListWithExpectedSize(4);
				for (int i = 0; i < 4; i++)
					priests.add(hatchery.create(Team.MONSTERS, MKind.KOBOLD_WIZARD, AIState.PRAYING));
			}
		}
		final ILevelAddService<I, ?> addService = input.getLevel().getAddService();
		int i = 0;
		for (Direction dir : getDirections()) {
			if (i < priests.size()) {
				final Coord where = center.translate(dir);
				final IAnimate priest = priests.get(i);
				priest.setCoord(where);
				final Coord added = addService.addAnimateElementAt(null, true, priest, where, null, false);
				assert added != null;
			}
			else assert false;
			i++;
		}
	}

	private void installPattern(SpecialRoomCreatorInput<I> input, Coord center) {
		final Level<I, ?> level = input.getLevel();
		setDecal(level.getMapCellAt(center), Tile.DECAL_1);
		for (Direction dir : getDirections())
			setDecal(level.getMapCellAt(center.translate(dir)), Tile.DECAL_0);
	}

	private boolean findPattern(SpecialRoomCreatorInput<I> input, Zone candidate, Coord center) {
		return findPattern(input, candidate, center, true) || findPattern(input, candidate, center, false) ;
	}

	private Direction[] getDirections() {
		if (pattern == null) { assert false; return Direction.DIAGONALS; }
		return pattern.booleanValue() ? Direction.DIAGONALS : Direction.CARDINALS;
	}

	private boolean findPattern(SpecialRoomCreatorInput<I> input, Zone candidate, Coord center,
			boolean fiveOrCardinals) {
		pattern = Boolean.valueOf(fiveOrCardinals);
		final Level<I, ?> level = input.getLevel();
		if (!appropriate(candidate, level, center)) return false;
		for (Direction dir : getDirections()) {
			if (!appropriate(candidate, level, center.translate(dir))) 
				{ /* Failure */ pattern = null; return false; };
		}
		/* Success */
		return true;
	}

	private void setDecal(IMapCell mc, Tile decal1) {
		final IMapCell.Floor floor = (IMapCell.Floor) mc;
		assert floor.decal == null;
		floor.decal = decal1;
	}

}
