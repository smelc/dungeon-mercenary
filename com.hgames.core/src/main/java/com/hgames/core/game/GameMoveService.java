package com.hgames.core.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Colors;
import com.hgames.core.Coords;
import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.MustRunnable;
import com.hgames.core.TryMoveResult;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game.PlayerChangeLevelException;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ItemOnWall;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Stair.StairKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemNCoord;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryAddResult;
import com.hgames.core.level.BarrelNCoord;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.LevelInput;
import com.hgames.core.level.LevelEventHandler;
import com.hgames.core.level.Movable;
import com.hgames.core.level.Movable.MovableKind;
import com.hgames.core.level.PlacementFallbackStrategies;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.move.IMoveResolution;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class GameMoveService<I extends ILevelIdentifier, T> implements IGameMoveService<I, T> {

	protected final Game<I, T> game;

	/**
	 * A map from uncreated depths, to the monsters that should be added to these
	 * depths, when created. Used to handle monsters that fall from an earlier
	 * level.
	 */
	private final Map<I, List<Movable>> toAddToNewDepth;

	public static final int FALL_DAMAGES = 10;

	GameMoveService(Game<I, T> game, /* @Nullable */ Save<I, T> save) {
		this.game = game;
		/*
		 * It should not be null when there's a Save, but this helps transitioning
		 */
		final Map<I, List<Movable>> available = save == null ? null : save.toAddToNewDepth;
		this.toAddToNewDepth = available == null ? new HashMap<I, List<Movable>>() : available;
	}

	@Override
	public void jumpToNextLevel(final IAnimate animate, Coord where) {
		if (animate.isPlayer()) {
			try {
				changeLevel_(animate, true, where, true, 3, /* avoid locked rooms */ true, false);
			} catch (final PlayerChangeLevelException e) {
				game.fadeChangeLevel(new MustRunnable() {
					@Override
					public void run0() {
						e.addPlayer.run();
						game.rightAfterPlayerTurn(animate);
					}
				});
			}
		} else
			makeMonsterFallToNextLevel(animate, false);
	}

	@Override
	public void makeMonsterFallToNextLevel(IAnimate animate, boolean swoop) {
		@SuppressWarnings("unchecked")
		final Level<I, T> current = (Level<I, T>) animate.getLevel();
		if (current == null) {
			Global.errLog(Tags.GAME, "Element is levelless: " + animate + ". Cannot make it fall to next level");
			return;
		}
		if (animate.isPlayer()) {
			Global.errLog(Tags.GAME, "Not expecting a player in makeMonsterFallToNextLevel. Not doing it.");
			return;
		}

		final HTitle<I> title = game.getTitle();
		final I currentLevelID = current.getIdentifier();
		final boolean fallIntoTheAbyss = title.fallIntoTheAbyss(currentLevelID);

		if (fallIntoTheAbyss || title.destroyFallingFrom(currentLevelID)) {
			/* (A) */
			current.remove(game, animate, true, null, false);
			return;
		}

		Global.infoLog(Tags.GAME, animate + " is falling from depth " + current.getIdentifier());
		final IMessages messages = game.getMessages();
		current.remove(game, animate, false, null, false);
		final IGamePool<I, ?> gpool = game.getGamePool();
		final ArrayList<I> nextDepths = gpool.obtainLevelIDList();
		title.addConnections(current.getIdentifier(), false, nextDepths, true);
		if (nextDepths.isEmpty()) {
			assert false;
			/* (A) */
			current.remove(game, animate, true, null, false);
		}
		assert nextDepths.size() == 1 : "Game not destroying faller at level " + currentLevelID
				+ " should have a single successor level";
		final I targetDepth = nextDepths.get(0);
		gpool.freeLevelIDList(nextDepths);
		final Level<I, T> levelAtDepth = game.getLevelService().getLevelAtDepth(targetDepth);
		if (levelAtDepth == null) {
			Global.infoLog(Tags.GAME,
					"As level " + targetDepth + " doesn't exist, recording it for the level's creation");
			/* Record for future addition */
			final Level<I, T> existing = addToNewDepth(targetDepth, animate);
			assert existing == null;
			game.getScheduler().stripMonster(animate);
			/* Maybe write a message */
			if (game.extras.visibleFromAPlayer(current, animate.toCoord()))
				game.getMessageService().write(messages.theWhatFallsIntoTheChasm(animate, swoop));
		} else {
			final Coord start = animate.toCoord();
			final boolean added = levelAtDepth.getAddService().addAnimateElementAtOrFallback(game, true, animate, start,
					game.getStableRNG(), Direction.OUTWARDS, false) != null;
			final Coord end = animate.toCoord();
			if (added) {
				Global.infoLog(Tags.GAME, "Added " + animate + " to level " + targetDepth);
				if (!swoop)
					/* true: protection protects from fall damages */
					animate.dealDamage(FALL_DAMAGES, true);
				final boolean dies = animate.isDead();
				if (dies)
					levelAtDepth.remove(game, animate, true, null, false);
				/* Maybe write a message */
				if (game.extras.visibleFromAPlayer(levelAtDepth, end)) {
					/* Player sees it appearing */
					game.getMessageService().write(messages.aFooFallsFromTheRoof(animate, dies, swoop));
				} else if (game.extras.visibleFromAPlayer(current, start)) {
					/* Player sees it falling */
					game.getMessageService().write(messages.theWhatFallsIntoTheChasm(animate, swoop));
				}
			} else {
				if (Global.DEBUG)
					Global.errLog(Tags.GAME, "Could not add falling monster to next level (" + targetDepth + "): "
							+ animate + ". Just removed it.");
			}
		}
	}

	@Override
	public void makeFallToNextLevel(Level<I, T> fallingFrom, Movable toAdd, Coord dest,
			/* @Nullable */ Coord locationToRemoveFrom) throws PlayerChangeLevelException {
		final I fallingFromID = fallingFrom.getIdentifier();
		final HTitle<I> title = game.getTitle();
		final boolean destroy = title.fallIntoTheAbyss(fallingFromID) || title.destroyFallingFrom(fallingFromID);
		switch (toAdd.getMovableKind()) {
		case ANIMATE:
			final IAnimate animate = (IAnimate) toAdd;
			if (animate.isPlayer()) {
				final boolean deadBefore = animate.isDead();
				assert !deadBefore;
				if (deadBefore) {
					if (locationToRemoveFrom != null)
						fallingFrom.remove(game, animate, false, locationToRemoveFrom, true);
					return;
				}
				changeLevel_(animate, true, dest, true, 3, /* avoid locked rooms */ true, false);
				if (!deadBefore && animate.isDead()) {
					assert destroy;
					return;
				}
				/* Because PlayerChangeLevelException should have been thrown */
				assert false;
			} else
				makeMonsterFallToNextLevel(animate, false);
			return;
		case BARREL:
		case ITEM:
			if (!destroy) {
				final IGamePool<I, ?> gpool = game.getGamePool();
				final ArrayList<I> nextDepths = gpool.obtainLevelIDList();
				title.addConnections(fallingFromID, false, nextDepths, true);
				if (nextDepths.isEmpty()) {
					assert false;
				} else {
					assert nextDepths.size() == 1 : "Game not destroying faller at level " + fallingFromID
							+ " should have a single successor level";
					final I destinationDepth = nextDepths.get(0);
					assert destinationDepth != null;
					final Level<I, T> toAddTo = addToNewDepth(destinationDepth, toAdd);
					if (toAddTo != null) {
						assert toAdd.getMovableKind() != MovableKind.ANIMATE || !((IAnimate) toAdd).isPlayer();
						addToLevelApproximatelyAt(true, dest, toAddTo, toAdd);
					}
					/*
					 * else the next level doesn't exist yet, the call to 'addToNewDepth' recorded
					 * 'toAdd' for later addition.
					 */
				}
				gpool.freeLevelIDList(nextDepths);
			}
			/* else falling from the last level/destroying, nothing to add */
			if (locationToRemoveFrom != null)
				fallingFrom.extras.removeMovable(game, locationToRemoveFrom, toAdd, false);
			return;
		}
	}

	@Override
	public boolean swap(IAnimate a1, IAnimate a2, boolean dry) {
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) a1.getLevel();
		if (level != a2.getLevel()) {
			Global.errLog(Tags.GAME, "Cannot swap animates that aren't in the same level (" + a1 + " and " + a2 + ")");
			return false;
		}

		final Coord c1 = a1.toCoord();
		final Coord c2 = a2.toCoord();

		if (!level.grid.isInGrid(c1) || !level.grid.isInGrid(c2)) {
			Global.errLog(Tags.GAME,
					"Seeing OOB coords in " + getClass().getSimpleName() + "::swap. Either " + c1 + " or " + c2);
			return false;
		}

		if (c1.isAdjacent(c2)) {
			final Direction d = c1.toGoTo(c2);
			/* This check is c1/c2 symmetric */
			if (d.isDiagonal() && level.grid.isDiagonalMoveStaticallyPossible(c1.x, c1.y, d) != null) {
				if (!dry) {
					if (a1.isPlayer() || a2.isPlayer())
						/*
						 * We do not use visibility, coz we don't want this message on a failed swap of
						 * monsters, even if visible from players (because nothing will happen, as it's
						 * failing).
						 */
						game.getMessageService().write(game.getMessages().bumpIntoWall(c1.translate(d)));
				}
				return false;
			}
		}

		/* Whether 'a1' would fall */
		final boolean fall1 = a1.getMonsterKind().toMoverKind() != MoverKind.FLYER
				&& level.extras.getMapCellKindAt(c2.x, c2.y) == MapCellKind.CHASM;
		/* Whether 'a2' would fall */
		final boolean fall2 = a2.getMonsterKind().toMoverKind() != MoverKind.FLYER
				&& level.extras.getMapCellKindAt(c1.x, c1.y) == MapCellKind.CHASM;

		if ((fall1 && a1.isPlayer()) || (fall2 && a2.isPlayer())) {
			/*
			 * A player would fall, we have to check that the whole team can fall
			 */
			if (!allPlayersCanJump())
				return false;
		}

		if (dry)
			return true;

		final LevelEventHandler<I, T> eventHandler = level.getEventHandler();
		eventHandler.turnOFF();
		try {
			/* Make the place for a2 */
			level.remove(game, a1, false, null, false);

			final boolean added2 = level.getAddService().addAnimateElementAt(game, false, a2, c1, null, true) != null;
			if (!added2) {
				/* Rollback */
				level.getAddService().addAnimateElementAt(game, false, a1, c1, null, false);
				return false;
			}
			final boolean done = level.move(game, a2, c1);
			if (!done) {
				/* Rollback */
				level.getAddService().addAnimateElementAt(game, false, a1, c1, null, false);
				return false;
			}

			final boolean added1 = level.getAddService().addAnimateElementAt(game, false, a1, c2, null, true) != null;
			if (!added1) {
				/* Rollback */
				level.getAddService().addAnimateElementAt(game, false, a1, c1, null, false);
				level.getAddService().addAnimateElementAt(game, false, a2, c2, null, false);
				return false;
			}
			final boolean added1_ = level.getAddService().addAnimateElementAt(game, false, a1, c2, null, false) != null;
			assert added1_;

			// Let's issue notifications now
			eventHandler.turnON();

			/* In the same order as above */
			eventHandler.preMove(game, a2, c1, false);
			eventHandler.preMove(game, a1, c2, false);
			eventHandler.postPlacement(game, a2, c1, false);
			eventHandler.postPlacement(game, a1, c2, false);

			/* If stuff is added here, Game::tryMove case CAN_GO must be completed too */
			game.pickItemOrTriggerTrapIfAny(level, a2, UnsafeMapCell.getItemOrTrap(level.getMapCellAt(c1)), c1, false);
			game.pickItemOrTriggerTrapIfAny(level, a1, UnsafeMapCell.getItemOrTrap(level.getMapCellAt(c2)), c2, false);

			return true;
		} finally {
			/* Redundant if done in 'try' already, but we don't care */
			eventHandler.turnON();
		}
	}

	/** @return Whether {@code toAdd} got added */
	private boolean addToLevelApproximatelyAt(boolean initial, Coord destination, Level<I, T> toAddTo, Movable toAdd) {
		final IRNG detail = game.getGlobal().detailRNG;
		switch (toAdd.getMovableKind()) {
		case ANIMATE:
			final IAnimate animate = (IAnimate) toAdd;
			assert !animate.isPlayer();
			if (animate.isPlayer()) {
				Global.errLog(Tags.GAME, "A player should not be added to a new depth. The current depth must change.");
				return false;
			}
			return toAddTo.getAddService().addAnimateCloseToOrAtRandomLocation(game, initial, game.getStableRNG(),
					animate, destination) != null;
		case BARREL:
			final BarrelNCoord bnc = (BarrelNCoord) toAdd;
			return toAddTo.getAddService().addBarrelCloseTo(game.getStableRNG(), detail, bnc.bk, destination, false);
		case ITEM:
			final ItemNCoord inc = (ItemNCoord) toAdd;
			return toAddTo.getAddService().addItemCloseTo(game.getStableRNG(), detail, inc.item, destination, false);
		}
		throw Utils.newUnmatchedISE(toAdd.getMovableKind());
	}

	/**
	 * @param where
	 *            Where to (try to) set {@code element} in the new level or null to
	 *            use the destination level's stair
	 * @param crash
	 *            Whether it's falling from the previous level.
	 * @param radiusFallback
	 *            Anything > 0 to try setting the element in a radius around the
	 *            location where it is initially tried to be added.
	 * @param forbidLockedRooms
	 *            Whether to forbid to fall in locked rooms
	 * @throws PlayerChangeLevelException
	 */
	TryMoveResult changeLevel_(final IAnimate element, final boolean down, final /* @Nullable */ Coord where,
			final boolean crash, final int radiusFallback, final boolean forbidLockedRooms, boolean dry)
			throws PlayerChangeLevelException {
		final boolean player = element.isPlayer();
		/* Location in current level */
		final Coord c = element.toCoord();
		if (player) {
			if (dry)
				return TryMoveResult.CONSUMED;

			final Level<I, T> novel;
			try {
				novel = getNextLevel(down, element, crash);
			} catch (DeathByFallingIntoTheAbyss e) {
				element.kill();
				game.getMessageService().write(game.getMessages().youDieByFallingIntoTheAbyss(),
						Colors.MESSAGES_REDISH);
				return TryMoveResult.CONSUMED;
			}
			/* This call updates element's position */
			/*
			 * Should be kinda coherent with getNextLevel0. If falling, the placement trial
			 * isn't the same, but this one is more liberal, so this is fine.
			 */
			final Runnable r = new Runnable() {
				@Override
				public void run() {
					final List<Coord> alts = alternativePlacementCells(element, novel, where, radiusFallback, down);
					final Coord aimed = crash ? element.toCoord() : (down ? novel.start : novel.exit);
					final boolean put = novel.getAddService().addAnimateElementAtOrFallback(game, true, element, aimed,
							game.getStableRNG(), alts, forbidLockedRooms, false) != null;
					if (!put)
						/* Should not happen, coz checked in changeLevel0 */
						throw new IllegalStateException("Cannot place player: " + element + " in new level.");
					if (crash)
						/* true: protection protects from fall damages */
						element.dealDamage(FALL_DAMAGES, true);
					final IMessageService ms = game.getMessageService();
					final IMessages msgs = game.getMessages();
					final HTitle<I> title = game.getTitle();
					switch (title.getKind()) {
					case DM:
						final I novelIID = novel.getIdentifier();
						final IntegerLevelIdentifier novelID = (IntegerLevelIdentifier) novelIID;
						final int novelDepth = novelID.getDepth().intValue();
						ms.write(msgs.depth(title, novelIID, game.extras.getScore(), crash, element.isDead()),
								crash ? Colors.MESSAGES_REDISH : null);
						final Achievement a = com.hgames.core.achievements.Achievement.getDepthReach(novelDepth);
						if (a != null)
							game.ac.recordAchievement(a);
						break;
					case RVE:
						/* No depth achievement, because levels are named */
						break;
					}
					final String extraWelcome = msgs.welcome(novel.levelKind);
					if (extraWelcome != null)
						ms.write(extraWelcome);
					game.putAllOnScreen();
				}
			};
			throw new Game.PlayerChangeLevelException(r);
		} else {
			@SuppressWarnings("unchecked")
			final Level<I, T> now = (Level<I, T>) element.getLevel();
			I destDepth = null;
			final HTitle<I> title = game.getTitle();
			switch (title.getKind()) {
			case DM: {
				final IntegerLevelIdentifier nowID = (IntegerLevelIdentifier) now.getIdentifier();
				final int destInt = nowID.getDepth().intValue() + (down ? 1 : -1);
				final IntegerLevelIdentifier destID = IntegerLevelIdentifier.get(Integer.valueOf(destInt));
				@SuppressWarnings("unchecked")
				final I destID_ = (I) destID;
				if (!title.exists(destID_)) {
					Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName()
							+ "::tryMove when about to change level");
					return TryMoveResult.NOT_CONSUMED;
				}
				@SuppressWarnings("unchecked")
				final I iDestID = (I) destID;
				destDepth = iDestID;
				break;
			}
			case RVE:
				final RVELevelIdentifier nowID = (RVELevelIdentifier) now.getIdentifier();
				final RVELevelIdentifier nextID = down ? nowID.getMoreDifficult() : nowID.getLessDifficult();
				if (nowID == nextID)
					/* Cannot take this stair */
					return TryMoveResult.NOT_CONSUMED;
				@SuppressWarnings("unchecked")
				final I iDestID = (I) nextID;
				destDepth = iDestID;
			}
			if (destDepth == null)
				throw Utils.newUnmatchedTitle(title);
			final Level<I, T> dest = game.getLevelService().getLevelAtDepth(destDepth);
			if (dest == null) {
				Global.logIfDebug(Tags.GAME, "monster " + element + " is trying to get to an uncreated level!", false);
				return TryMoveResult.NOT_CONSUMED;
			}
			final List<Coord> alts = alternativePlacementCells(element, dest, where, radiusFallback, down);
			final boolean put = dest.getAddService().addAnimateElementAtOrFallback(game, true, element,
					down ? dest.start : dest.exit, game.getStableRNG(), alts, forbidLockedRooms, dry) != null;
			if (put) {
				final boolean destIsScheduled = game.isBeingScheduled(dest);
				if (!dry) {
					assert element.getLevel() == dest;
					/*
					 * Cannot use 'element's location, that has been changed by
					 * 'addAnimateElementAtOrFallback'.
					 */
					now.remove(game, element, false, c, false);
					if (destIsScheduled && dest.getFovService().visibleByPlayersFOV(element.toCoord()))
						game.getMessageService().write(game.getMessages().comesFromTheStair(element, down));
					if (Global.DEBUG)
						Global.infoLog(Tags.GAME, element + " took a stair " + (down ? "down" : "up") + " (depth "
								+ now.getIdentifier() + "->" + dest.getIdentifier() + ")");
				}
				if (!destIsScheduled)
					return TryMoveResult.UNSCHEDULE_ME;
			}
			return put ? TryMoveResult.CONSUMED : TryMoveResult.NOT_CONSUMED;
		}
	}

	/**
	 * @param dest
	 *            Where the wall is
	 */
	TryMoveResult bumpIntoWall(IAnimate element, Coord dest, Wall wall, boolean dry) throws PlayerChangeLevelException {
		final Wall.WallKind ik = wall.getWallKind();
		final boolean player = element.isPlayer();
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		switch (ik) {
		case ALTAR: {
			if (player && !dry) {
				final Altar altar = (Altar) wall;
				if (altar.isActive()) {
					final IGameMenusManager mm = game.getMenusManager();
					mm.openAltarMenu(element, altar);
				} else {
					ms.write(msgs.bumpIntoAltar(dest, altar));
					return TryMoveResult.NOT_CONSUMED;
				}
			}
			/*
			 * else monster bumping into an altar, can happen as fallback of pathfinding
			 */
			return TryMoveResult.NOT_CONSUMED;
		}
		case CHEST: {
			if (!element.isPlayer())
				return TryMoveResult.NOT_CONSUMED;
			final Chest chestState = (Chest) wall;
			assert chestState != null;
			final/* @Nullable */Item item = chestState.getItem();
			final boolean wasOpenedBefore = chestState.openedByPlayer();

			@SuppressWarnings("unchecked")
			final Level<I, ?> current = (Level<I, ?>) element.getLevel();

			if (!dry) {
				if (item != null) {
					final Coord chestc = Coord.get(chestState.x, chestState.y);
					final boolean pickedUp = game.pickup(element, item, /* don't write pickup, done here */false);
					if (!wasOpenedBefore) {
						ms.write(msgs.slowlyOpenTheChestAndFind(item));
						/* Opening a chest contributes to the score */
						game.extras.incrementScore(32);
					}
					if (pickedUp) {
						game.flyToInventory(current, chestc, item);
						chestState.removeItemFromChest();
						if (wasOpenedBefore && !game.useBriefs())
							ms.write(msgs.youPickup(dest, item));
					} else
						ms.write(msgs.cannotPickup(element.getInventory().hasGlobalSizeBound() ? null : item, -1));
				} else {
					ms.write(wasOpenedBefore ? msgs.theChestIsEmpty() : msgs.slowlyOpenTheChestAndFind(item));
				}
			}

			if (!dry)
				chestState.addOpenedBy(element.getTeam());
			final boolean change = (!wasOpenedBefore && chestState.openedByPlayer()) || (item != chestState.getItem());
			return change ? TryMoveResult.CONSUMED : TryMoveResult.NOT_CONSUMED;
		}
		case FORGE: {
			if (player && !dry) {
				final Forge forge = (Forge) wall;
				final IGameMenusManager mm = game.getMenusManager();
				mm.openForgeMenu(element, forge);
			}
			/*
			 * else monster bumping into a forge, can happen as fallback of pathfinding
			 */
			return TryMoveResult.NOT_CONSUMED;
		}
		case BOOKSHELF:
		case ITEM_ON_RACK: {
			final ItemOnWall ior = (ItemOnWall) wall;
			final Item item = ior.getItem();
			final IInventory inventory = element.getInventory();
			final boolean bookshelf = ik == WallKind.BOOKSHELF;
			assert inventory != null;
			if (item != null && item.shouldAutoPick()) {
				final ItemKind itemKind = item.getItemKind();
				if (inventory.acceptsAdditionals(itemKind, 1)) {
					if (!dry) {
						final InventoryAddResult iar = inventory.add(item);
						@SuppressWarnings("unchecked")
						final Level<I, ?> current = (Level<I, ?>) element.getLevel();
						if (bookshelf && /* should always be true */ior instanceof Bookshelf) {
							/* Empty the shelf */
							((Bookshelf) ior).removeItem();
							current.grid.update(ior.x, ior.y);
						} else {
							assert !(ior instanceof Bookshelf);
							/* Remove the ItemOnRack instance */
							current.set(ior.x, ior.y, new VanillaWall((short) 0));
						}
						if (element.isPlayer()) {
							if (iar.equipped())
								ms.write(msgs.youEquip(element, item, iar.toHands(),
										game.getTitle().useSpecialAttacks()));
							else {
								ms.write(msgs.pickUpOnRackOrBookshelf(game.getPlayerService().players.size() == 1,
										element.getName(), item, bookshelf));
							}
							if (iar.added())
								/* Record animation */
								game.flyToInventory(current, Coord.get(ior.x, ior.y), item);
						}
					}
					return TryMoveResult.CONSUMED;
				} else {
					if (!dry && element.isPlayer())
						ms.write(msgs.cannotPickup(item, 2));
					return TryMoveResult.NOT_CONSUMED;
				}
			} else {
				if (bookshelf && player && !dry)
					ms.write(msgs.theBookshelfIsEmpty());
				return TryMoveResult.NOT_CONSUMED;
			}
		}
		case STAIR: {
			final Stair stair = (Stair) wall;
			final StairKind stairKind = stair.getStairKind();
			switch (stairKind) {
			case ARCH:
				if (player && !dry)
					ms.write(game.getMessages().bumpIntoArch(dest));
				return TryMoveResult.NOT_CONSUMED;
			case ESCAPE: {
				if (player) {
					/* We've got a winner */
					if (!dry)
						game.handleWinOrLose(new IWinOrLose.Win(game.extras.getScore()));
					return TryMoveResult.CONSUMED;
				} else
					/* Monster bumping into the arch. Weird. */
					return TryMoveResult.NOT_CONSUMED;
			}
			case DOWN:
			case UP:
				return changeLevel_(element, stairKind == StairKind.DOWN, null, false, 3, /* shouldn't matter */ false,
						dry);
			}
			throw Utils.newUnmatchedISE(stair.getStairKind());
		}
		case STATUE:
			final Statue statue = (Statue) wall;
			if (player && !dry)
				ms.write(msgs.bumpIntoStatue(dest, statue));
			return TryMoveResult.NOT_CONSUMED;
		case TEXT_NOTE:
			final TextNote textNote = (TextNote) wall;
			if (player && !dry) {
				if (!dry) {
					final List<IColoredString<IColor>> text = msgs.bumpIntoTextNote(textNote.getTextNodeType(),
							textNote.getUnreadable());
					final IGameMenusManager mm = game.getMenusManager();
					mm.openOKPanel(text);
				}
				return TryMoveResult.CONSUMED;
			} else
				return TryMoveResult.NOT_CONSUMED;
		case TORCH:
		case VANILLA:
			return TryMoveResult.NOT_CONSUMED;
		}
		throw Utils.newUnmatchedISE(ik);
	}

	Map<I, List<Movable>> getToAddToNewDepth() {
		return toAddToNewDepth;
	}

	/**
	 * @return null if level at {@code depth} doesn't exist (in which case the
	 *         caller has nothing to do). Otherwise the existing level, to which you
	 *         should add {@code addable} yourself.
	 */
	Level<I, T> addToNewDepth(I depth, Movable addable) {
		final HTitle<I> title = game.getTitle();

		if (!title.getAllLevelIDs().contains(depth))
			/* Nothing to do, fall beyond last level */
			return null;

		final Level<I, T> existing = game.getLevelService().getLevelAtDepth(depth);
		if (existing == null) {
			List<Movable> list = toAddToNewDepth.get(depth);
			if (list == null) {
				list = new ArrayList<Movable>();
				toAddToNewDepth.put(depth, list);
			}
			list.add(addable);
			return null;
		} else {
			/* Caller should do some work */
			return existing;
		}
	}

	/**
	 * @param player
	 * @param fall
	 *            Whether {@code player} is falling.
	 * @return The new level
	 * @throws DeathByFallingIntoTheAbyss
	 */
	private Level<I, T> getNextLevel(boolean down, IAnimate player, boolean fall) throws DeathByFallingIntoTheAbyss {
		int frustration = 0;
		final int bound = 32;
		while (frustration < bound) {
			try {
				return getNextLevel0(down, player, fall);
			} catch (UnbuildableLevel e) {
				Global.infoLog(Tags.GENERATION, "Skipping an invalid level: " + e.getLocalizedMessage());
				frustration++;
			}
		}
		throw Utils.newLevelBuildingFailure(bound);
	}

	/**
	 * The {@link Game#colorCenter} {@link HColorCenter#getLevelColors()} method
	 * must be working already.
	 * 
	 * <b>The caller is in charge of calling
	 * {@link ILevelAddService#addAnimateElementAtOrFallback(boolean, IAnimate, Coord, IRNG, Direction[], boolean)}
	 * .</b>
	 * 
	 * @param down
	 * @param trigger
	 *            The player triggering the level change.
	 * @param fall
	 *            Whether {@code trigger} is falling
	 * @return The new level
	 * @throws UnbuildableLevel
	 * @throws DeathByFallingIntoTheAbyss
	 */
	private Level<I, T> getNextLevel0(boolean down, IAnimate trigger, boolean fall)
			throws UnbuildableLevel, DeathByFallingIntoTheAbyss {
		assert trigger.isPlayer();

		final HTitle<I> title = game.getTitle();

		@SuppressWarnings("unchecked")
		final Level<I, T> current = (Level<I, T>) trigger.getLevel();
		final I depthNow = current.getIdentifier();

		I nextDepth = null;

		switch (title.getKind()) {
		case DM:
			@SuppressWarnings("unchecked")
			final LinearTitle<I> linear = (LinearTitle<I>) title;
			nextDepth = down ? linear.getNext(depthNow) : linear.getPrevious(depthNow);
			if (nextDepth == null)
				throw new DeathByFallingIntoTheAbyss();
			break;
		case RVE:
			final RVELevelIdentifier nowID = (RVELevelIdentifier) depthNow;
			final RVELevelIdentifier nextID = down ? nowID.getMoreDifficult() : nowID.getLessDifficult();
			if (down && nowID == nextID)
				throw new DeathByFallingIntoTheAbyss();
			Global.errLog(Tags.GAME, "One should not go up one level in " + title.getName());
			if (nowID == nextID) {
				assert !down;
				Global.errLog(Tags.GAME, "Fact that going up leads to the same level should likely be handled before");
				return current;
			}
			@SuppressWarnings("unchecked")
			final I next = (I) nextID;
			nextDepth = next;
		}

		if (nextDepth == null)
			throw Utils.newUnmatchedTitle(title);

		final HColorCenter<T> colorCenter = game.colorCenter;

		colorCenter.setLevelColors(game.lg.getGridColors(nextDepth));

		final Level<I, T> next;

		Level<I, T> toReschedule = null;
		final Level<I, T> existing = game.getLevelService().getLevelAtDepth(nextDepth);
		if (existing == null) {
			/* Need to create a new level */
			assert down;
			final LevelInput<I, T> levelInput = game.buildLevelInput(nextDepth);

			next = new Level<I, T>(levelInput, game.lg, game.stable, game.global.detailRNG, nextDepth);
			/* Should not be null, but helps transitioning */
			if (toAddToNewDepth != null) {
				final I nextID = next.getIdentifier();
				addAddables(next, toAddToNewDepth.get(nextID));
				toAddToNewDepth.remove(nextID);
			}
			/* dry call */
			final Coord dest = fall ? trigger.toCoord() : (down ? next.start : next.exit);
			if (next.getAddService().addAnimateElementAtOrFallback(game, true, trigger, dest, game.getStableRNG(),
					Direction.CARDINALS, true) == null)
				throw new UnbuildableLevel("Player cannot be placed");
		} else {
			/* Level was existing already. Nothing to do. */
			next = existing;
			/* Holds, because the level was adjacent to 'current' */
			assert game.toSchedule.contains(next);

			final GameLevelService<I, T> gls = game.getLevelService();

			switch (title.getKind()) {
			case DM:
				@SuppressWarnings("unchecked")
				final LinearTitle<I> linear = (LinearTitle<I>) title;
				final I prevDepthID = linear.getPrevious(depthNow);
				final I nextDepthID = linear.getNext(depthNow);
				if (down && nextDepthID != null && gls.hasLevelAtDepth(nextDepthID))
					/* Reschedule level after the destination level */
					toReschedule = gls.getLevelAtDepth(nextDepthID);
				else if (!down && prevDepthID != null && gls.hasLevelAtDepth(prevDepthID))
					/* Reschedule level before the destination level */
					toReschedule = gls.getLevelAtDepth(prevDepthID);
				else
					toReschedule = null;
				break;
			case RVE:
				/* Levels are not connected */
				toReschedule = null;
			}
		}

		if (next.needReinit())
			next.reinit(game.buildReinitLevelInput(next), game.getPlayerService().getPlayers(false), game.stable,
					game.global.detailRNG);
		if (toReschedule != null && toReschedule.needReinit())
			toReschedule.reinit(game.buildReinitLevelInput(toReschedule), game.getPlayerService().getPlayers(false),
					game.stable, game.global.detailRNG);

		/*
		 * So that, if the players change the zoom level, then goes back to this level;
		 * the layers get rebuilt.
		 */
		current.tini();

		List<Level<I, T>> toUnschedule = null;
		switch (title.getKind()) {
		case DM:
			/* Works for any linear title */
			final DMTitle dm = (DMTitle) title;
			final IntegerLevelIdentifier intDepthNow = (IntegerLevelIdentifier) depthNow;
			@SuppressWarnings("unchecked")
			final I farAway = (I) (down ? dm.getPrevious(intDepthNow) : dm.getNext(intDepthNow));
			toUnschedule = Lists.newArrayListWithExpectedSize(1);
			final Level<I, T> levelFarAway = game.getLevelService().getLevelAtDepth(farAway);
			if (levelFarAway != null)
				toUnschedule.add(levelFarAway);
			break;
		case RVE:
			/* Works for any non linear title */
			final List<I> acc = Lists.<I>newArrayListWithExpectedSize(1);
			/*
			 * Put in 'acc' the level before the level before 'depthNow' (if down) else the
			 * level after the level after 'depthNow' (if up).
			 */
			title.addConnections2(depthNow, down, acc);
			final int sz = acc.size();
			toUnschedule = Lists.newArrayListWithExpectedSize(1);
			for (int i = 0; i < sz; i++) {
				final Level<I, T> atDistance2 = game.getLevelService().getLevelAtDepth(acc.get(i));
				if (atDistance2 != null)
					toUnschedule.add(atDistance2);
			}
		}

		current.remove(game, trigger, false, /* valid coz 'trigger's position hasn't been changed yet */ null, false);

		if (toUnschedule != null) {
			final int sz = toUnschedule.size();
			for (int i = 0; i < sz; i++) {
				final Level<I, T> tu = toUnschedule.get(i);
				game.toSchedule.remove(tu);
				/*
				 * One level away from the current level, so two levels away from the next
				 * level.
				 */
				tu.handleScheduleChange(game, false);
				/* Free some memory */
				tu.tini();
			}
		}

		game.todoAfterLevelCreation(next);
		if (toReschedule != null) {
			game.toSchedule.add(toReschedule);
			toReschedule.handleScheduleChange(game, true);
		}

		return next;
	}

	/**
	 * @return {@code true} if all living players are on or adjacent to a chasm.
	 */
	private boolean allPlayersCanJump() {
		final List<IAnimate> players = game.getPlayerService().getPlayers(true);
		final int nbp = players.size();
		nextPlayer: for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			/* Level is the same for all players */
			final Level<?, ?> level = player.getLevel();
			final Coord c = player.toCoord();
			if (level.extras.getMapCellKindAt(c.x, c.y) == MapCellKind.CHASM)
				/* On a chasm */
				continue;
			for (Direction outward : Direction.OUTWARDS) {
				final IMoveResolution imr = level.canGo(game, player, outward, null, true);
				switch (imr.getKind()) {
				case BUMP_ANIMATE:
				case BUMP_BARREL:
				case BUMP_CLOSED_DOOR:
				case BUMP_INANIMATE:
				case BUMP_INANIMATE_FILLED_RACK:
				case CANNOT_GO:
				case CANNOT_MOVE_BARREL:
					return false;
				case DIVE_INTO_DEPTHS_QUESTION:
					continue nextPlayer;
				case CAN_GO:
					if (level.extras.getMapCellKindAt(c.x + outward.deltaX, c.y + outward.deltaY) == MapCellKind.CHASM)
						continue nextPlayer;
					return false;
				}
				throw Utils.newUnmatchedISE(imr.getKind());
			}
			/* Tried all directions */
			return false;
		}
		return true;
	}

	private void addAddables(Level<I, T> next, List<Movable> list) {
		if (list == null)
			return;
		assert !list.isEmpty() : "Useless call";

		final int bound = list.size();
		final Global global = game.getGlobal();
		final IRNG stable = game.getStableRNG();
		final IRNG detail = global.detailRNG;
		List<BarrelNCoord> bbuf = null;
		List<ItemNCoord> ibuf = null;

		for (int i = 0; i < bound; i++) {
			final Movable addable = list.get(i);
			if (addable == null) {
				Global.errLog(Tags.GAME,
						"Skipping a null element in " + GameMoveService.class.getSimpleName() + "::addAddables");
				continue;
			}

			switch (addable.getMovableKind()) {
			case ANIMATE: {
				final IAnimate animate = (IAnimate) addable;
				final boolean placed = next.getAddService().addAnimateElementAtOrFallback(game, true, animate,
						animate.toCoord(), stable, Direction.OUTWARDS, false) != null;
				if (!placed && Global.DEBUG)
					Global.infoLog(Tags.GAME, "Could not place monster that fell to depth " + next.getIdentifier()
							+ ": " + animate + ". About to forget him forever.");
				continue;
			}
			case BARREL: {
				if (bbuf == null)
					bbuf = new ArrayList<BarrelNCoord>(2);
				/* Record for addition after the enclosing loop */
				bbuf.add((BarrelNCoord) addable);
				continue;
			}
			case ITEM:
				if (ibuf == null)
					ibuf = new ArrayList<ItemNCoord>(2);
				/* Record for addition after the enclosing loop */
				ibuf.add((ItemNCoord) addable);
				continue;
			}
			throw Utils.newUnmatchedISE(addable.getMovableKind());
		}

		if (bbuf != null) {
			/* Place barrels */
			final int nbplaceds = next.getAddService().addBarrels(global.pool, game.stable, detail, bbuf,
					new PlacementFallbackStrategies.Radius(3), false);
			final int diff = bbuf.size() - nbplaceds;
			if (0 < diff && Global.DEBUG) {
				Global.infoLog(Tags.GENERATION,
						"Could not place " + diff + " (previously fallen) barrel" + (diff == 1 ? "" : "s")
								+ " after generating the level. About to forget " + (diff == 1 ? "it" : "them")
								+ " forever");
			}
		}

		if (ibuf != null) {
			/* Place items */
			final int nbplaceds = next.getAddService().addItems(global.pool, game.stable, detail, ibuf, false,
					new PlacementFallbackStrategies.Radius(3), false);
			final int diff = ibuf.size() - nbplaceds;
			if (0 < diff && Global.DEBUG) {
				Global.infoLog(Tags.GENERATION,
						"Could not place " + diff + " (previously fallen) item" + (diff == 1 ? "" : "s")
								+ " after generating the level. About to forget " + (diff == 1 ? "it" : "them")
								+ " forever");
			}
		}
	}

	/**
	 * @param animate
	 * @param destination
	 * @param where
	 *            Where to place {@code animate}, or {@code null} to use
	 *            {@code destination}'s stair.
	 * @param radiusFallback
	 *            How ot build the fallback.
	 * @param downOrUp
	 *            Whether {@code animate} is going down or up.
	 * @return The cells where to place {@code animate} if it cannot be placed.
	 */
	private static List<Coord> alternativePlacementCells(IAnimate animate, Level<?, ?> destination, Coord where,
			int radiusFallback, boolean downOrUp) {
		final Coord center = where == null ? (downOrUp ? destination.start : destination.exit) : where;
		assert center != null;
		if (radiusFallback <= 0)
			return Directions.neighbors(center, animate.isPlayer() ? Direction.CARDINALS : Direction.OUTWARDS, null);
		else {
			final List<Coord> circle = DungeonUtility.circle(center.x, center.y, radiusFallback, null);
			Collections.sort(circle, Coords.comparatorForDistanceFrom(center, true));
			return circle;
		}
	}

	/**
	 * @author smelC
	 */
	private static class DeathByFallingIntoTheAbyss extends Exception {

		private static final long serialVersionUID = 138883416670500492L;

		private DeathByFallingIntoTheAbyss() {
			super();
		}

	}

}
