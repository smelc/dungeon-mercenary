package com.hgames.core.level.specialroom.wizardlibrary;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.pool.HPool;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;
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
	private List<Coord> bookshelves;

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
		if (!placeBookshelfs(input, candidate)) return null;
		if (bookshelves == null || bookshelves.isEmpty()) { assert false; return null; }
		System.out.println("bookshelves: " + bookshelves);
		/* Commit */
		/* Place bookshelves */
		commitBookshelves(input);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, true,
				new WizardLibraryRoomEventHandler<I, T>(), null) {
			@Override
			public void postInstall() {
				// TODO Auto-generated method stub
			}
		};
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

	private boolean placeBookshelfs(SpecialRoomCreatorInput<I> input, Zone candidate) {
		if (bookshelves == null) bookshelves = Lists.newArrayList();
		else assert bookshelves.isEmpty();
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

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		assert false;
		return false;
	}

}
