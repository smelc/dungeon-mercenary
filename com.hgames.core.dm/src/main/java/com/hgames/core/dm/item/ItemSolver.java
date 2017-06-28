package com.hgames.core.dm.item;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.Game.PlayerChangeLevelException;
import com.hgames.core.dm.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.LightLevelPlacement.PlacementResult;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.Pair;
import com.hgames.rhogue.game.IMessageService;

import squidpony.squidgrid.Direction;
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

	private static final Direction[] DROP_ORDER = { Direction.NONE, Direction.RIGHT, Direction.UP,
			Direction.LEFT, Direction.DOWN, Direction.UP_RIGHT, Direction.UP_LEFT, Direction.DOWN_LEFT,
			Direction.DOWN_RIGHT };

	static {
		assert DROP_ORDER.length == Direction.values().length;
	}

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
					game.getExtras().maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.DROP, item);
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

		final Coord aec = ae.toCoord();

		final LightLevelPlacement placement = new LightLevelPlacement(game, level);
		final Item toPutOnFloor = toPutOnFloorWhenDropping();
		Pair<Coord, PlacementResult> pair = drop1(placement, aec, toPutOnFloor, false);
		if (pair == null)
			/* Allow dropping to next level */
			pair = drop1(placement, aec, toPutOnFloor, true);
		assert pair == null || pair.snd != PlacementResult.NOT_PLACED;

		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();

		if (pair != null) {
			/* Item got dropped */
			final Coord where = pair.fst;

			/* Remove from the inventory */
			removeFromInventory();
			/* Add animation */
			game.flyFromInventory(level, item, where);
			dropped |= true;
			if (!where.equals(aec)) {
				/*
				 * It is required to redraw the symbol when item isn't dropped
				 * below the player
				 */
				game.putMapsForPlayersOnScreen();
				/* Because a new item is visible if not put under the player */
				game.putStatusPanel(ae, false, true);
			}
			switch (pair.snd) {
			case FALLEN:
				ms.write(msgs.youDrop(item, true));
				try {
					game.moveResolutioner.makeFallToNextLevel(level, new ItemNCoord(toPutOnFloor, aec), aec,
							null);
				} catch (PlayerChangeLevelException e) {
					assert false;
					Global.errLog(Tags.GAME, "A player should not change level when dropping an item");
				}
				break;
			case PLACED:
				ms.write(msgs.youDrop(item, false));
				break;
			case NOT_PLACED:
				assert false;
				break;
			}
		} else {
			/* Cannot drop */
			ms.write(msgs.cannotDrop(item.getItemKind(), false));
		}
	}

	/**
	 * @param c
	 * @param itemToDrop
	 *            Can be null only if dry is true.
	 * @param allowFalling
	 * @return Where the item got placed. Or null.
	 */
	private Pair<Coord, PlacementResult> drop1(LightLevelPlacement placement, Coord c,
			/* @Nullable */ Item itemToDrop, boolean allowFalling) {
		PlacementResult result = placement.placeItem(c, itemToDrop, allowFalling, false);
		switch (result) {
		case FALLEN:
			if (allowFalling)
				return Pair.of(c, result);
			//$FALL-THROUGH$
		case NOT_PLACED:
			for (Direction dir : DROP_ORDER) {
				if (dir == Direction.NONE)
					/* Tried before */
					continue;
				final Coord d = c.translate(dir);
				result = placement.placeItem(d, itemToDrop, allowFalling, false);
				switch (result) {
				case FALLEN:
					if (allowFalling)
						return Pair.of(d, result);
					continue;
				case NOT_PLACED:
					continue;
				case PLACED:
					return Pair.of(d, result);
				}
			}
			return null;
		case PLACED:
			return Pair.of(c, result);
		}
		throw Utils.newUnmatchedISE(result);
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
