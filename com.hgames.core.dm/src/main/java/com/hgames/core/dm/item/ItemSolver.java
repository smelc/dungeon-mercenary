package com.hgames.core.dm.item;

import java.util.Iterator;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;

import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;

/**
 * The generic specialization of {@link StuffSolver} for items.
 * 
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 * @param <T>
 *            The type of item
 */
public abstract class ItemSolver<U, T extends Item> extends StuffSolver<U, T> {

	/** Whether something was dropped */
	protected boolean dropped = false;
	/** Whether the actor's turn should be consumed */
	private boolean consumeTurn = false;
	protected boolean shouldSuggestPanelShortcut;

	protected ItemSolver(Game<U> game, IAnimate ae, T item, boolean shouldSuggestPanelShortcut) {
		super(game, ae, item);
		this.shouldSuggestPanelShortcut = shouldSuggestPanelShortcut;
	}

	/**
	 * Drops an item, closing any menu afterwards.
	 */
	/* Ideally, this method should not be public. But hey. */
	public void drop() {
		try {
			drop0();
			if (dropped) {
				setConsumeTurn();
				if (shouldSuggestPanelShortcut)
					game.extras.maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.DROP, item);
			}
		} finally {
			game.getMenusManager().closeAnyMenu();
		}
	}

	/**
	 * This method should only be called after {@link #solve()}.
	 * 
	 * @return Whether the actor's turn should be consumed.
	 */
	public boolean isTurnConsumed() {
		return consumeTurn;
	}

	private void drop0() {
		final Level<?> level = ae.getLevel();
		if (level == null)
			/* Weird */
			return;

		IMapCell[][] map = level.grid.map;

		final Coord aec = ae.toCoord();
		boolean first = true;
		final Iterator<Coord> it = new SquidIterators.AroundCounterClockWise(map.length,
				map.length == 0 ? 0 : map[0].length, aec);
		while (first || it.hasNext()) {
			final Coord now;
			if (first) {
				first = false;
				now = aec;
			} else
				now = it.next();
			final int x = now.x;
			final int y = now.y;
			final IMapCell sge = map[x][y];
			switch (sge.getMapCellKind()) {
			case WALL:
				/* Do not put on rack for now. It'd be weird. */
				continue;
			case CHASM:
				/* Do not drop on chasm */
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) sge;
				if (floor.getOnFloor() != null)
					continue;
				/* Can do */
				removeFromInventory();
				game.flyFromInventory(level, item, now);
				floor.add(null, toPutOnFloorWhenDropping(), null);
				level.grid.update(x, y);
				game.getMessageService().write(game.getGlobal().messages.youDrop(item));
				dropped |= true;
				/*
				 * It is required to redraw the symbol when item isn't dropped
				 * below the player
				 */
				game.putMapsForPlayers(!first);
				if (!first)
					/* Because a new item is visible */
					game.putStatusPanel(ae, false, true);
				return;
			}
			throw Utils.newUnmatchedMapCellKind(sge);
		}

		/* Cannot drop */
		game.getMessageService().write(game.getGlobal().messages.cannotDrop(item.getItemKind(), false));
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
			game.getMessageService().write(msgs.youCannotUnequip(item));
			return;
		}
		final boolean unequipped = inventory.unequip(item);
		if (unequipped) {
			game.getMessageService().write(msgs.youUnequip(item));
			setConsumeTurn();
		} else
			game.getMessageService().write(msgs.youCannotUnequip(item));
		game.getMenusManager().closeAnyMenu();
	}

	protected void setConsumeTurn() {
		consumeTurn |= true;
	}

	/**
	 * Removes {@link #item} from {@code ae}'s inventory.
	 */
	protected final void removeFromInventory() {
		final Inventory inventory = ae.getInventory();
		switch (item.getItemKind()) {
		case ARMOR:
		case RING:
		case SHIELD:
		case SPELL:
		case WEAPON:
			inventory.removeNonPotionNonBombNonRunic(item);
			return;
		case BOMB:
			inventory.removeOne(((Bomb) item).getBombKind());
			return;
		case POTION:
			inventory.removeOne(((Potion) item).getPotionKind());
			return;
		case RUNIC:
			inventory.removeOne(((IRunic) item).getRunicKind());
			return;
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	private Item toPutOnFloorWhenDropping;

	protected final Item toPutOnFloorWhenDropping() {
		switch (item.getItemKind()) {
		case ARMOR:
		case RING:
		case SHIELD:
		case SPELL:
		case WEAPON:
			return item;
		case POTION:
			return Potions.getReadOnly(((Potion) item).getPotionKind());
		case RUNIC:
			return IRunic.Util.getReadOnlyLevel1(((IRunic) item).getRunicKind());
		case BOMB:
			/* Trick required by BombSolver */
			if (toPutOnFloorWhenDropping == null)
				toPutOnFloorWhenDropping = new Bomb.Impl(((Bomb) item).getBombKind(), null);
			return toPutOnFloorWhenDropping;
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	protected boolean canDropAt(IMapCell[][] map, Coord c) {
		final IMapCell sge = map[c.x][c.y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) sge;
			return stack.getOnFloor() == null;
		case CHASM:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}
}
