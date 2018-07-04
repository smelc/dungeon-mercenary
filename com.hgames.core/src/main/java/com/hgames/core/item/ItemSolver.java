package com.hgames.core.item;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.game.Game.PlayerChangeLevelException;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.LightLevelPlacement.PlacementResult;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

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
public abstract class ItemSolver<I extends ILevelIdentifier, U, T extends Item> extends StuffSolver<I, U, T> {

	/** Whether something was dropped */
	protected boolean dropped = false;
	/** Whether the actor's turn should be consumed */
	private boolean consumeTurn = false;
	protected boolean shouldSuggestPanelShortcut;

	private static final Direction[] DROP_ORDER = { Direction.NONE, Direction.RIGHT, Direction.UP, Direction.LEFT,
			Direction.DOWN, Direction.UP_RIGHT, Direction.UP_LEFT, Direction.DOWN_LEFT, Direction.DOWN_RIGHT };

	static {
		assert DROP_ORDER.length == Direction.values().length;
	}

	protected ItemSolver(Game<I, U> game, IAnimate ae, T item, boolean shouldSuggestPanelShortcut) {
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
		@SuppressWarnings("unchecked")
		final Level<I, U> level = (Level<I, U>) ae.getLevel();
		if (level == null)
			/* Weird */
			return;

		final Coord aec = ae.toCoord();

		final LightLevelPlacement<I> placement = new LightLevelPlacement<I>(game, level);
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
				 * It is required to redraw the symbol when item isn't dropped below the player
				 */
				game.putMapsForPlayersOnScreen();
				/* Because a new item is visible if not put under the player */
				game.putStatusPanel(ae, false, true);
			}
			switch (pair.snd) {
			case FALLEN:
				ms.write(msgs.youDrop(where, item, true));
				try {
					game.getMoveService().makeFallToNextLevel(level, new ItemNCoord(toPutOnFloor, aec), aec, null);
				} catch (PlayerChangeLevelException e) {
					assert false;
					Global.errLog(Tags.GAME, "A player should not change level when dropping an item");
				}
				break;
			case PLACED:
				ms.write(msgs.youDrop(where, item, false));
				break;
			case NOT_PLACED:
				assert false;
				break;
			}
		} else {
			/* Cannot drop */
			ms.write(msgs.cannotDrop(aec, item, false));
		}
	}

	/**
	 * @param c
	 * @param itemToDrop
	 *            Can be null only if dry is true.
	 * @param allowFalling
	 * @return Where the item got placed. Or null.
	 */
	private Pair<Coord, PlacementResult> drop1(LightLevelPlacement<I> placement, Coord c,
			/* @Nullable */ Item itemToDrop,
			boolean allowFalling) {
		PlacementResult result = canDropAt(placement, c, itemToDrop, allowFalling, false);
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
	 * Method used to check dropping at a single location. Implementors may rely on
	 * that in subclasses.
	 */
	protected PlacementResult canDropAt(LightLevelPlacement<I> placement, Coord c, /* @Nullable */
			Item itemToDrop, boolean allowFalling, boolean dry) {
		return placement.placeItem(c, itemToDrop, allowFalling, dry);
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
		final IMessages msgs = game.getMessages();
		final IInventory inventory = ae.getInventory();
		/*
		 * In both cases, we need to redraw the map, because it is behind the inventory
		 * that is getting closed
		 */
		final IMessageService ms = game.getMessageService();
		if (inventory == null) {
			ms.write(msgs.youCannotUnequip(ae, item));
			return;
		}
		final boolean unequipped = inventory.unequip(item);
		if (unequipped) {
			ms.write(msgs.youUnequip(ae, item));
			setConsumeTurn();
		} else
			ms.write(msgs.youCannotUnequip(ae, item));
		game.getMenusManager().closeAnyMenu();
	}

	protected void setConsumeTurn() {
		consumeTurn |= true;
	}

	/**
	 * Removes {@link #item} from {@code ae}'s inventory.
	 */
	protected final void removeFromInventory() {
		final IInventory inventory = ae.getInventory();
		switch (item.getItemKind()) {
		case ARMOR:
		case MISC:
		case RING:
		case SHIELD:
		case SPELL:
		case WEAPON:
			inventory.removeNonStackable(item);
			return;
		case BOMB:
			inventory.removeOne(((Bomb) item).getBombKind());
			return;
		case POTION:
			inventory.removeOne((Potion) item);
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
		case MISC:
		case POTION:
		case RING:
		case SHIELD:
		case SPELL:
		case WEAPON:
			return item;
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
}
