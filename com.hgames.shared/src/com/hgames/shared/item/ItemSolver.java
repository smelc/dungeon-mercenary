package com.hgames.shared.item;

import java.util.Iterator;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;

import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;

/**
 * The super class of solvers for items, i.e. of classes that handles actions
 * concerning items.
 * 
 * @author smelC
 */
public abstract class ItemSolver<U, T extends Item> {

	protected final Game<U> game;
	protected final IAnimateElement ae;

	protected final T item;

	/** Whether something was dropped */
	protected boolean dropped = false;

	/**
	 * @param game
	 * @param ae
	 *            The element manipulating {@code item}.
	 * @param item
	 */
	public ItemSolver(Game<U> game, IAnimateElement ae, T item) {
		this.game = game;
		this.ae = ae;
		this.item = item;
	}

	/**
	 * It is this method's responsibility to close menus.
	 */
	public abstract void solve();

	/**
	 * Drops an item, closing any menu afterwards.
	 */
	/* Ideally, this method should not be public. But hey. */
	public void drop() {
		try {
			drop0();
		} finally {
			game.getMenusManager().closeAnyMenu();
		}
	}

	private void drop0() {
		final Level<?> level = game.getCurrentLevel();
		if (level == null)
			/* Weird */
			return;

		IStackedGridElements[][] map = level.grid.getMap();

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
			final Item removed = removeFromInventory();
			final IStackedGridElements novel = stack.add(null, null, null, removed, null);
			level.grid.set(x, y, novel);
			game.writeInInfoPanel(game.getGlobal().messages.youDrop(removed), null);
			dropped |= true;
			/*
			 * It is required to redraw the symbol when item isn't dropped below
			 * the player
			 */
			game.putMapsForPlayers(!first);
			if (!first)
				/* Because a new item is visible */
				game.putStatusPanel(false, true);
			return;
		}

		/* Cannot drop */
		game.writeInInfoPanel(game.getGlobal().messages.cannotDrop(item.getItemKind(), false), null);
	}

	/**
	 * @return {@code true} if this solver dropped an item so far.
	 */
	/* Yeah this is kinda ad hoc */
	public boolean didDrop() {
		return dropped;
	}

	/**
	 * This method closes all menu.
	 */
	protected void unequip() {
		final IMessages msgs = game.getGlobal().messages;
		final Inventory inventory = ae.getInventory();
		/*
		 * In both cases, we need to redraw the map, because it is behind the
		 * inventory that is getting closed
		 */
		if (inventory == null) {
			game.writeInInfoPanel(msgs.youCannotUnequip(item), null);
			return;
		}
		final boolean unequipped = inventory.unequip(item);
		if (unequipped)
			game.writeInInfoPanel(msgs.youUnequip(item), null);
		else
			game.writeInInfoPanel(msgs.youCannotUnequip(item), null);
		game.getMenusManager().closeAnyMenu();
	}

	/**
	 * Removes {@link #item} from {@code ae}'s inventory.
	 * 
	 * @return The item that should be put on the floor.
	 */
	protected Item removeFromInventory() {
		if (item.getItemKind() == ItemKind.POTION)
			Global.log(Tags.GAME, "Unexpected state " + getClass().getSimpleName() + ".removeFromInventory");
		ae.getInventory().removeNonPotion(item);
		return item;
	}

	protected boolean canDropAt(IStackedGridElements[][] map, Coord c) {
		final IStackedGridElements sge = map[c.x][c.y];
		switch (sge.getKind()) {
		case STACKABLE:
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			return stack.getOnFloor() == null;
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
	}
}
