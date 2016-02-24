package com.hgames.gdx.panel;

import com.hgames.gdx.GDXGame;
import com.hgames.shared.IAnimation;
import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.Level;

import squidpony.squidmath.Coord;

/**
 * Code that is shared among the two "add runics" panel (see subtypes).
 * 
 * @author smelC
 */
public abstract class AbstractAddRunicPanel extends ConcreteButtonsPanel {

	protected final IAnimateElement player;
	protected final IRunic toPut;
	/** Where {@link #toPut} is */
	protected final Coord where;

	protected AbstractAddRunicPanel(GDXGame game, IAnimateElement player, IRunic toPut, Coord where) {
		super(game, null);

		this.player = player;
		this.toPut = toPut;
		this.where = where;
	}

	/**
	 * @param anim
	 *            The runic whose animation and text must be shown.
	 */
	protected void addRunics(Item item, Item updated, RunicKind anim) {
		/* Do the change */
		player.getInventory().replace(item, updated);
		/* Then remove runic from grid */
		final Level<?> level = player.getLevel();
		final Grid grid = level.grid;
		final IStackedGridElements[][] map = grid.getMap();
		final IStackedGridElements sge = map[where.x][where.y];
		final boolean rmed;
		final IStackedGridElements new_;
		if (sge.isWall()) {
			/* In a chest */
			final IStackedGridElements.Wall w = (IStackedGridElements.Wall) sge;
			w.ge.removeItemFromChest();
			rmed = true;
			new_ = w;
		} else {
			/* On the floor */
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			final ItemOrTrap onFloor = stack.getOnFloor();
			if (onFloor.isItem() && onFloor == toPut) {
				new_ = stack.remove(false, false, false, true, false);
				rmed = true;
			} else {
				rmed = false;
				new_ = null;
			}
		}

		if (rmed) {
			grid.set(where.x, where.y, new_);
			game.writeInInfoPanel(game.getGlobal().messages.aHazeCoalescesAround(item, anim), null);
			game.addAnimation(new IAnimation.Nine(level, 0f, player.toCoord(), anim.getColor()));
		} else
			System.err.println("Cannot remove runic being consumed. This a bug that is nice for the player.");
	}
}
