package com.hgames.core.level.specialroom.wizardlibrary;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Coords;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.Item;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.ListZone;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Room creator that creates a cell which spawns an animate when a player lefts it.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class WizardLibraryRoomCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	/** The position of bookshelves, if they can be placed */
	private /*@Nullable*/ List<Coord> bookshelves;

	/** The position of the table if any. Of size 1, 2, or 3 */
	private /*@Nullable*/ List<Coord> table;

	/** The position of the cauldron if any */
	private /*@Nullable*/ Coord cauldron;

	/** The position of the candles if any */
	private /*@Nullable*/ List<Coord> candles;

	@Override
	public QuestKind getQuestKind() {
		return QuestKind.WIZARD_LIBRARY;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.WIZARD_LIBRARY;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int minRoomSize() {
		return 16;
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

		/* Dry install */
		/*
		 * Do not change the order: bookshelves, table, cauldron, candles. Methods may
		 * assumptions about the order (to only check conflicts with stuff that can have
		 * been put already)
		 */
		if (!placeBookshelfs(input, candidate)) return null; // Bookshelf is required
		if (bookshelves == null || bookshelves.isEmpty()) { assert false; return null; }
		if (!placeTable(input, candidate)) return null; // Table is required
		assert !table.isEmpty();
		final boolean bcauldron = placeCauldron(input, candidate);
		assert !bcauldron || cauldron != null;
		final boolean bcandles = placeCandles(input, candidate);
		assert !bcandles || !candles.isEmpty();
		if (!(bcandles || bcauldron)) return null; /* cauldron||candles is required */

		/* Perform install: Commit */
		commitBookshelves(input);
		commitTable(input);
		commitCauldron(input); /* Note that this makes the Zone slightly invalid, since it consumes a floor */
		commitCandles(input);

		final Zone apparition;
		if (cauldron == null)
			apparition = candidate;
		else {
			final List<Coord> coords = new ArrayList<Coord>(candidate.getAll(false));
			final boolean change = coords.remove(cauldron);
			assert change;
			apparition = new ListZone(coords);
		}

		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, true,
				new KoboldWizardApparitionEventHandler<I, T>(apparition, Potion.TELEPATHY.getIColor()), null);

		return result;
	}

	private void commitBookshelves(SpecialRoomCreatorInput<I> input) {
		final Level<I, ?> level = input.getLevel();
		final LightLevelPlacement<I> placement = input.getPlacement();
		final IRNG stable = input.getStableRNG();
		Item reward = input.getItemGenerator().getReward(stable, level.getIdentifier());
		for (Coord coord : bookshelves) {
			final boolean placed = placement.placeBookshelfAt(coord.x, coord.y, reward, false);
			assert placed;
			if (placed && reward != null)
				reward = null;
		}
	}

	private void commitCandles(SpecialRoomCreatorInput<I> input) {
		if (candles == null) return;
		final LightLevelPlacement<I> placement = input.getPlacement();
		final int nbc = candles.size();
		for (int i = 0; i < nbc; i++) {
			final boolean placed = placement.placeCandle(candles.get(i), false);
			assert placed;
		}
	}

	private void commitCauldron(SpecialRoomCreatorInput<I> input) {
		if (cauldron == null) return;
		final Level<I, ?> level = input.getLevel();
		final VanillaWall wall = new VanillaWall((short) 0);
		wall.alternateTile = Tile.CAULDRON;
		level.set(cauldron.x, cauldron.y, wall);
	}

	private void commitTable(SpecialRoomCreatorInput<I> input) {
		final int tsz = table.size();
		if (tsz == 0) return;
		assert 1 <= tsz && tsz <= 3;
		final Level<I, ?> level = input.getLevel();
		final LightLevelPlacement<I> placement = input.getPlacement();
		final IRNG detail = input.getDetailRNG();
		final boolean dry = false;
		for (int i = 0; i < tsz; i++) {
			final Coord coord = table.get(i);
			final boolean placed = placement.placeBench(coord, dry);
			assert placed;
			final Tile terrain;
			if (tsz == 1) terrain = Tile.TABLE_STANDALONE;
			else if (tsz == 2) {
				if (i == 0) terrain = detail.nextBoolean() ? Tile.TABLE_LEFT_0 : Tile.TABLE_LEFT_1;
				else { assert i == 1; terrain = detail.nextBoolean() ? Tile.TABLE_RIGHT_0 : Tile.TABLE_RIGHT_1; }
			} else {
				assert tsz == 3;
				if (i == 0)           terrain = detail.nextBoolean() ? Tile.TABLE_LEFT_0   : Tile.TABLE_LEFT_1;
				else if (i == 1) 	  terrain = detail.nextBoolean() ? Tile.TABLE_MIDDLE_0 : Tile.TABLE_MIDDLE_1;
				else { assert i == 2; terrain = detail.nextBoolean() ? Tile.TABLE_RIGHT_0  : Tile.TABLE_RIGHT_1; }
			}
			final IMapCell.Floor floor = (IMapCell.Floor) level.getMapCellAt(coord);
			floor.terrainOverride = terrain;
		}
	}

	private boolean placeBookshelfs(SpecialRoomCreatorInput<I> input, Zone candidate) {
		if (bookshelves == null) bookshelves = Lists.newArrayList();
		else { bookshelves.clear(); }
		final HPool pool = input.getPool();
		final IRNG stable = input.getStableRNG();
		final int nb = 1 + (stable.nextBoolean() ? 1 : 0) + (stable.nextBoolean() ? 1 : 0);
		final ArrayList<Coord> externalBorder = pool.obtainALC();
		try {
			externalBorder.addAll(candidate.getExternalBorder());
			stable.shuffleInPlace(externalBorder);
			final int ebsz = externalBorder.size();
			int dones = 0;
			for (int i = 0; i < ebsz; i++) {
				final Coord center = externalBorder.get(i);
				final boolean placed = placeBookshelfAt(input, center, bookshelves, true);
				if (placed) {
					dones++;
					if (nb <= dones)
						return true;
				}
			}
		}
		finally {
			pool.freeALC(externalBorder);
		}
		return false;
	}

	private boolean placeBookshelfAt(SpecialRoomCreatorInput<I> input, Coord center, /*@Nullable*/ List<Coord> acc, boolean dry) {
		assert !bookshelves.contains(center); // Because all centers are tried one after the other
		assert (acc != null) == dry;
		final LightLevelPlacement<I> placement = input.getPlacement();
		final IRNG stable = input.getStableRNG();
		// We must filter neighbors in case the neighbor cell has been filled previously
		final boolean left = !bookshelves.contains(center.translate(Direction.LEFT)) && stable.nextBoolean();
		final boolean right = !bookshelves.contains(center.translate(Direction.RIGHT)) && stable.nextBoolean();
		return placement.placeBookshelfAround(center, left, right, null, acc, dry);
	}

	private boolean placeCandles(SpecialRoomCreatorInput<I> input, Zone candidate) {
		if (candles == null) candles = Lists.newArrayList();
		else candles.clear();
		int nbCandles = 4;
		final List<Coord> shrink = candidate.shrink().getAll(false);
		final IRNG stable = input.getStableRNG();
		while (1 <= nbCandles) {
			for (Coord coord : stable.getRandomStartIterable(shrink)) {
				if (placeCandlesAround(input, candidate, coord, nbCandles)) {
					assert !candles.isEmpty();
					assert candles.size() == nbCandles;
					return true;
				}
				assert candles.isEmpty();
			}
			nbCandles--;
		}
		return false;
	}

	private boolean placeCandlesAround(SpecialRoomCreatorInput<I> input, Zone candidate, Coord coord, int nbCandles) {
		final boolean success = placeCandlesAround0(input, candidate, coord, nbCandles);
		if (!success) return false;
		/* Now check that candles aren't adjacent to bookshelves, table, and cauldron */
		final int nbc = candles.size();
		for (int i = 0; i < nbc; i++) {
			final Coord candle = candles.get(i);
			boolean valid = true;
			if (Coords.isAdjacentToAny(candle, bookshelves)) valid = false;
			else if (Coords.isAdjacentToAny(candle, table)) valid = false;
			else if (cauldron != null && cauldron.isAdjacent(coord)) valid = false;
			if (!valid) {
				candles.clear();
				return false;
			}
		}
		assert success;
		return true;
	}

	private boolean placeCandlesAround0(SpecialRoomCreatorInput<I> input, Zone candidate, Coord coord, int nbCandles) {
		/*
		 * When placing candles, we always try to go DOWN_LEFT. It doesn't matter not to
		 * try other directions; because we try all cells of the zone.
		 */
		assert candles.isEmpty();
		assert candidate.contains(coord);
		final LightLevelPlacement<I> placement = input.getPlacement();
		if (!placement.placeCandle(coord, true)) return false;
		candles.add(coord);
		if (nbCandles == 1) return true;
		final Coord left = coord.translate(Direction.LEFT);
		if (candidate.contains(left) && placement.placeCandle(left, true)) {
			candles.add(left);
			if (candles.size() == nbCandles) return true;
		}
		final Coord down = coord.translate(Direction.DOWN);
		if (candidate.contains(down) && placement.placeCandle(down, true)) {
			candles.add(down);
			if (candles.size() == nbCandles) return true;
		}
		final Coord downLeft = coord.translate(Direction.DOWN_LEFT);
		if (candidate.contains(downLeft) && placement.placeCandle(downLeft, true)) {
			candles.add(downLeft);
			if (candles.size() == nbCandles) return true;
		}
		assert candles.size() < nbCandles;
		candles.clear();
		return false;
	}

	private boolean placeCauldron(SpecialRoomCreatorInput<I> input, Zone candidate) {
		cauldron = null;
		final Level<I, ?> level = input.getLevel();
		final IRNG stable = input.getStableRNG();
		nextCauldronPosition: for (Coord coord : stable.getRandomStartIterable(candidate.shrink().getAll(false))) {
			if (table != null && table.contains(coord)) continue;
			if (Coords.isAdjacentToAny(coord, table)) continue;
			assert candles == null || candles.isEmpty(); // cauldron is put before candles
			for (Direction dir : Direction.OUTWARDS) {
				final Coord adjacent = coord.translate(dir);
				final IMapCell neighbor = level.getMapCellAt(adjacent);
				if (neighbor == null) continue nextCauldronPosition;
				switch (neighbor.getMapCellKind()) {
				case CHASM: case WALL: continue nextCauldronPosition;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) neighbor;
					if (!floor.isSafe())  continue nextCauldronPosition;
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(neighbor);
			}
			/* Success: all neighbor cells are safe floors */
			cauldron = coord;
			return true;
		}
		return false;
	}

	private boolean placeTable(SpecialRoomCreatorInput<I> input, Zone candidate) {
		if (table == null) table = Lists.newArrayList();
		else table.clear();
		/* first shrink: To avoid being on the border of the room */
		/* second shrink: To avoid having to check whether left/right of center is on border of room */
		final List<Coord> shrink = candidate.shrink().shrink().getAll(true);
		input.getStableRNG().shuffleInPlace(shrink);
		/* Try size 2-3 table, then size 1 */
		return placeTable0(input, shrink, false) || placeTable0(input, shrink, true);
	}

	/**
	 * @param small Whether a table of size 1 must be put
	 */
	private boolean placeTable0(SpecialRoomCreatorInput<I> input, List<Coord> coords, boolean small) {
		assert table.isEmpty();
		final int sz = coords.size();
		final LightLevelPlacement<I> placement = input.getPlacement();
		final boolean dry = true;
		for (int i = 0; i < sz; i++) {
			final Coord c = coords.get(i);
			if (!placement.placeBench(c, dry)) continue;
			if (small) { /* Success */ table.add(c); return true; }
			final Coord left = c.translate(Direction.LEFT);
			final boolean lplaced = placement.placeBench(left, dry);
			final Coord right = c.translate(Direction.RIGHT);
			final boolean rplaced = placement.placeBench(right, dry);
			if (lplaced || rplaced) {
				/* Success */
				if (lplaced) table.add(left);
				table.add(c);
				if (rplaced) table.add(right);
				assert 2 <= table.size() && table.size() <= 3;
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

	private static final class KoboldWizardApparitionEventHandler<I extends ILevelIdentifier, T>
			extends WizardLibraryRoomEventHandler<I, T> {

		private static final long serialVersionUID = -7364222767961215357L;

		private KoboldWizardApparitionEventHandler(Zone room, IColor tint) {
			super(room, tint);
		}

		@Override
		protected List<IAnimate> getMonsters(Game<I, T> game, Level<I, T> level) {
			final HMonstersFactory hatchery = game.getTitle().getHatchery();
			final List<IAnimate> result = Lists.newArrayListWithExpectedSize(3);
			final Team team = Team.MONSTERS;
			final AIState ais = AIState.WANDERING;
			final IAnimate wizard = hatchery.create(team, MKind.KOBOLD_WIZARD, ais);
			final I levelID = level.getIdentifier();
			final Item drop = game.lg.getItemGenerator(levelID).getReward(game.getStableRNG(), levelID);
			if (drop != null) wizard.setDrop(drop);
			result.add(wizard);
			result.add(hatchery.create(team, MKind.KOBOLD, ais));
			result.add(hatchery.create(team, MKind.KOBOLD, ais));
			return result;
		}
	}

}
