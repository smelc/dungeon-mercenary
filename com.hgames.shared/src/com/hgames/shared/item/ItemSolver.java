package com.hgames.shared.item;

import java.util.Iterator;

import com.hgames.shared.Game;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.SizeManager;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;

/**
 * The super class of solvers for items, i.e. of classes that handles actions
 * concerning items.
 * 
 * @author Clément Hurlin
 */
public abstract class ItemSolver<T extends Item> {

	protected final Game<?> game;
	protected final IAnimateElement ae;

	protected final T item;

	/**
	 * @param game
	 * @param ae
	 *            The element manipulating {@code item}.
	 * @param item
	 */
	protected ItemSolver(Game<?> game, IAnimateElement ae, T item) {
		this.game = game;
		this.ae = ae;
		this.item = item;
	}

	protected RedrawNeeds drop() {
		final Level<?> level = game.getCurrentLevel();
		if (level == null)
			/* Weird */
			return RedrawNeeds.NONE;

		/* We need to find a position where to drop the item */
		final Grid grid = level.getGrid();
		IStackedGridElements[][] map = grid.getMap();

		final Coord aec = ae.toCoord();
		boolean first = true;
		final Iterator<Coord> it = new SquidIterators.AroundCounterClockWise(SizeManager.MAP_WIDTH,
				SizeManager.MAP_HEIGHT, aec);
		while (first || it.hasNext()) {
			final Coord now;
			if (first) {
				first = false;
				now = aec;
			} else
				now = it.next();
			final int x = now.x;
			final int y = now.y;
			final IStackedGridElements sge = map[x][y];
			if (sge.isWall())
				/* Do not put on rack for now. It'd be weird. */
				continue;
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			if (stack.getOnFloor() != null)
				continue;
			/* Can do */
			final IStackedGridElements novel = stack.add(null, null, null, item, null);
			grid.set(x, y, novel);
			removeFromInventory();
			game.writeInInfoPanel(game.getGlobal().messages.youDrop(item), null);
			return new RedrawNeeds(true, !first, false);
		}

		/* Cannot drop */
		game.writeInInfoPanel(game.getGlobal().messages.cannotDrop(item.getItemKind()), null);
		return new RedrawNeeds(true, false, false);
	}

	/**
	 * Removes {@code item} from {@code ae}'s inventory.
	 */
	protected void removeFromInventory() {
		ae.getInventory().removeNonPotion(item);
	}

}
