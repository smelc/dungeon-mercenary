package com.hgames.core.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.InRightPartElement;
import com.hgames.core.MustRunnable;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.SizeManager;
import com.hgames.core.SizeManager.SizeManagerStyle;
import com.hgames.core.TryMoveResult;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.attack.ContactAttackSolver;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.attack.IAttackSolver.Spatter;
import com.hgames.core.attack.SwordSpecialAttackSolver;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.backend.IMapBackend;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryAddResult;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.MiscItemKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.BarrelNCoord;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.LevelInput;
import com.hgames.core.level.Level.ReinitLevelInput;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.level.PlacementFallbackStrategies;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.PositionedColoredString;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.MKind;
import com.hgames.core.move.BumpAnimateMoveResolution;
import com.hgames.core.move.BumpBarrelMoveResolution;
import com.hgames.core.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.core.move.BumpInanimateMoveResolution;
import com.hgames.core.move.CanGoMoveResolution;
import com.hgames.core.move.IMoveResolution;
import com.hgames.core.move.MoveOption;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.player.PlayerState;
import com.hgames.core.player.PrePlayerTurn;
import com.hgames.core.scheduling.IEvent;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.team.Team;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The part of the game that doesn't depend on the UI.
 * 
 * @author smelC
 * @param <I>
 * @param <T>
 *            The type of colors.
 */
public abstract class Game<I extends ILevelIdentifier, T> extends IGame.SkeletalGame<I, T> {

	public final PrePlayerTurn<I, T> ppt;

	protected final ArrayBuilder<T> ab;
	protected final AchievementsAndHighScoresCenter ac;

	protected HColorCenter<T> colorCenter;

	protected final transient GameExtras<T> extras;

	protected final Global global;

	protected final ItemPresenter<T> itemPresenter;

	protected transient GameLevelService<I, T> levelService;

	public final LevelGenerator<I, T> lg;

	protected /* @Nullable */ IMapBackend<T> mapBackend;

	protected final Map<InRightPartElement, Coord> rpeToCoord = new HashMap<InRightPartElement, Coord>(8);

	protected SizeManager sizeManager;

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final IRNG stable;

	protected transient /* @Nullable */ PathChoosingMode throwMode;

	/** The level of the players, and the levels before and after them */
	protected final Set<Level<I, T>> toSchedule = new HashSet<Level<I, T>>();
	private final transient GameMoveService<I, T> moveService;

	private final transient GameSolveService<I, T> solveService;

	/**
	 * @param gi
	 * @param save
	 *            Non-{@code null} if the game is loading a save.
	 * @throws UnbuildableLevel
	 */
	protected Game(GameInput<I, T> gi, /* @Nullable */Save<I, T> save) throws UnbuildableLevel {
		super(gi.title, save == null ? new Scheduler() : save.scheduler, gi.msgs, gi.stable, gi.players,
				save == null ? null : save.pstates);

		this.ac = gi.ac;
		this.ppt = new PrePlayerTurn<I, T>(this);
		this.extras = new GameExtras<T>(this, save == null ? 0 : save.score);
		this.levelService = new GameLevelService<I, T>(this);
		this.moveService = new GameMoveService<I, T>(this, save);
		this.solveService = new GameSolveService<I, T>(this);

		if (gi.global == null || gi.icf == null || gi.lg == null)
			throw new NullPointerException();

		scheduler.setPool(gi.global.pool);

		final SizeManagerStyle sty = new SizeManagerStyle(gi.title.showsPermanentInventoryPanel(),
				gi.title.showsInventoryBar(), gi.title.showsInfoPanel(), gi.statusPanelDirection);
		this.sizeManager = new SizeManager(gi.screenSize.x, gi.screenSize.y, gi.desiredMapCellSize, sty);

		this.global = gi.global;
		this.ab = gi.ab;
		this.colorCenter = gi.icf;
		this.itemPresenter = new ItemPresenter<T>(this);
		this.stable = gi.stable;

		// Corresponds to code in GameScreen::generateGame
		final boolean booting = save == null || getCurrentLevel() == null;

		final List<IAnimate> players = getPlayerService().getPlayers(false);
		if (booting) {
			if (!scheduler.isEmpty()) {
				Global.errLog(Tags.SCHEDULING, "Scheduler is not empty when booting. This is a bug (but OK when :rebuildlevel). Circumventing it.");
				scheduler.clear();
			}
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				if (!player.isDead())
					scheduler.schedule(buildPlayerTurnEvent(player));
			}
		} else
			scheduler.reinit(this);

		this.lg = (save == null || save.lg == null) ? gi.lg : save.lg;
		assert this.lg != null;
		assert this.lg.isInitialized();

		if (booting) {
			/* Create the first level */
			final I firstIdent = gi.first;
			assert firstIdent != null : "First level should be set when save is null or when starting streak of dungeons";
			colorCenter.setLevelColors(lg.getGridColors(firstIdent));
			final LevelInput<I, T> li = buildLevelInput(firstIdent);
			final Level<I, T> first = new Level<I, T>(li, lg, stable, global.detailRNG, firstIdent);
			todoAfterLevelCreation(first);
			final int nbp = players.size();
			/* Place players next to the arch/upward stair */
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				/* This call updates 'player''s position */
				/* initial==true: IEventHandler isn't notified, intended */
				final boolean put = first.getAddService().addAnimateElementAtOrFallback(this, true, player, first.start,
						stable, Direction.CARDINALS, false) != null;
				if (!put)
					throw new UnbuildableLevel("Cannot place player: " + player);
			}
		} else {
			levelService.putAll(save.depthToLevel);
			final Level<I, T> current = getCurrentLevel();
			colorCenter.setLevelColors(lg.getGridColors(current.getIdentifier()));
			/*
			 * Reinitialize the current level. Note that the level may not require
			 * initialization, in case we're coming from the RSQS screen, without any
			 * pending resize. If there are pending resizes, we MUST do this.
			 */
			current.reinit(buildReinitLevelInput(current), players, stable, global.detailRNG);
			toSchedule.add(current);
			// Not calling Level::handleScheduleChange, deserialization of Scheduler did the
			// the job (A)
			/*
			 * I prefer to reinitialize adjacent levels here, to have the invariant that
			 * levels to schedule are always initialized.
			 */
			final IGamePool<I, T> gpool = getGamePool();
			final ArrayList<Level<I, T>> adjacents = gpool.obtainLevelList();
			try {
				getLevelService().getDestinations(current, adjacents, false);
				final int nba = adjacents.size();
				for (int i = 0; i < nba; i++) {
					final Level<I, T> adjacent = adjacents.get(i);
					if (adjacent == null) { assert false; continue; }
					/* Reinitialize previous level */
					adjacent.reinit(buildReinitLevelInput(adjacent), players, stable, global.detailRNG);
					toSchedule.add(adjacent);
				}
			} finally { gpool.freeLevelList(adjacents); }
		}
	}

	public boolean canTranslateCoords() {
		return getMapBackend().getLayersDrawer().canTranslateCoords();
	}

	public abstract void fade(T c, MustRunnable changeLevel, boolean fadeOut);

	public abstract void fadeChangeLevel(MustRunnable changeLevel);

	public abstract void flyFromInventory(Level<?, ?> current, Item item, Coord dst);

	public abstract void flyToInventory(Level<I, ?> current, Coord src, Item item);

	@Override
	public final HColorCenter<T> getColorCenter() {
		return colorCenter;
	}

	@SuppressWarnings("unchecked")
	@Override
	public final/* @Nullable */Level<I, T> getCurrentLevel() {
		final PlayerService ps = getPlayerService();
		final IAnimate fplayer = ps.getFirstPlayer(false);
		return fplayer.hasLevel() ? (Level<I, T>) fplayer.getLevel() : null;
	}

	@Override
	public GameExtras<T> getExtras() {
		return extras;
	}

	@Override
	public final Global getGlobal() {
		return global;
	}

	@Override
	public final ItemPresenter<T> getItemPresenter() {
		return itemPresenter;
	}

	@Override
	public GameLevelService<I, T> getLevelService() {
		return levelService;
	}

	public IMapBackend<T> getMapBackend() {
		return mapBackend;
	}

	@Override
	public IGameMoveService<I, T> getMoveService() {
		return moveService;
	}

	@Override
	public SizeManager getSizeManager() {
		return sizeManager;
	}

	/** @return null if there's no binding */
	public abstract /* @Nullable */ String getSpellCastingShortcut(Spell spell);

	public GameSolveService<I, T> getSolveService() {
		return solveService;
	}

	@Override
	public IRNG getStableRNG() {
		return stable;
	}

	/**
	 * @return A non-{@code null} reference if
	 *         {@link GameExtras#isInPathChoosingMode()} holds.
	 */
	@Override
	public final PathChoosingMode getThrowMode() {
		return throwMode;
	}

	/**
	 * Callback done when the game has ended.
	 */
	public abstract void handleWinOrLose(IWinOrLose winOrLoose);

	@Override
	public boolean isBeingScheduled(Level<I, ?> level) {
		return toSchedule.contains(level);
	}

	public abstract void notifyOfMapViewPortChange(int deltax, int deltay);

	/**
	 * @param element
	 *            The picker
	 * @param item
	 *            The item being picked
	 * @param writePickup
	 *            Whether to write something if there's some pickup. If there's no
	 *            pickup, something is written anyway.
	 * @return Whether the item was picked
	 */
	public boolean pickup(IAnimate element, Item item, boolean writePickup) {
		final boolean player = element.isPlayer();
		if (!player)
			return false;
		/* Try to pick up */
		final IInventory inventory = element.getInventory();
		final Item.ItemKind ik = item.getItemKind();
		final Coord where = element.toCoord();
		if (inventory.acceptsAdditionals(ik, 1)) {
			/* Effectively pick up */
			final InventoryAddResult iar = inventory.add(item);
			if (writePickup)
				getMessageService()
						.write(iar.equipped() ? msgs.youEquip(element, item, iar.toHands(), title.useSpecialAttacks())
								: msgs.youPickup(element, where, item));
			return true;
		} else {
			final boolean atMax = inventory.atMax(ik);
			if (player)
				getMessageService()
						.write(msgs.cannotPickup(inventory.hasGlobalSizeBound() ? null : item, atMax ? 2 : 0));
			return false;
		}
	}

	/** Reputs all graphics components, which will get redraw soon. */
	public void putAllOnScreen() {
		putMapsForPlayersOnScreen();
		putStatusPanelOfAllPlayers(true, true);
		requestRendering();
	}

	@Override
	public final void putMapsOnScreen(DrawOptions opts) {
		@SuppressWarnings("unchecked")
		final Level<?, T> current = (Level<?, T>) opts.level;
		if (current == null || mapBackend == null)
			/* Sorry */
			return;
		final int horizontalVisibleCells = sizeManager.getVisibleHorizontalCellsOfMap(current.getWidth());
		final int verticalVisibleCells = sizeManager.getVisibleVerticalCellsOfMap(current.getHeight());
		mapBackend.putMaps(current, opts, getPerlinCounter(), horizontalVisibleCells, verticalVisibleCells);
		requestRendering();
	}

	/**
	 * Rewrites the requested parts of the status panel.
	 * 
	 * @param player
	 *            The player whose panel is being drawn
	 * @param playerPart
	 * @param monstersPart
	 */
	public abstract void putStatusPanel(IAnimate player, boolean playerPart, boolean monstersPart);

	public void putStatusPanelOfAllPlayers(boolean playerPart, boolean monstersPart) {
		final List<IAnimate> players = getPlayerService().getPlayers(false);
		final int nbp = players.size();
		for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			if (!player.isDead())
				putStatusPanel(player, playerPart, monstersPart);
		}
	}

	/** A debug only command */
	public abstract void rebuildLevel();

	@Override
	public void resolve(IAttackSolver<I, T> ias, boolean putMaps) {
		/* Pour 'ias' animations into {@code this} */
		getAnimationsPerformer().enqueueAllAnimations(ias.getAnimations());

		final IMessageService ms = getMessageService();
		for (IColoredString<IColor> info : ias.getInfos())
			ms.write(info);
		for (PositionedColoredString<IColor> info : ias.getPInfos())
			ms.write(info.getWhere(), info.getText(), info.getColor());

		final IAttacker attacker = ias.getAttacker();

		/* Stuff not done by solvers */
		for (IAnimate killed : ias.getKills())
			solveKill(attacker, killed);

		Level<I, ?> level = null;
		if (attacker != null) {
			switch (attacker.getAttackerKind()) {
			case ANIMATE_ELEMENT:
				final IAnimate attacker_ = (IAnimate) attacker;
				final Level<?, ?> rawlevel = attacker_.getLevel();
				@SuppressWarnings("unchecked") final Level<I, ?> ilevel = (Level<I, ?>) rawlevel;
				level = ilevel;
				break;
			case BARREL:
			case BOMB:
			case POISON:
			case POISONOUS_AREA:
			case TRAP:
				break;
			}
		}

		if (level != null) {
			final List<Spatter> spatters = ias.getSpatter();
			final int size = spatters.size();
			for (int i = 0; i < size; ++i)
				solveService.solveSpatter(level, spatters.get(i));
		}

		if (putMaps)
			putMapsForPlayersOnScreen();
	}

	/** Entrypoint for monsters throwing bombs */
	public abstract boolean throwBomb(IAnimate monster, BombKind bomb, IAnimate target);

	/** Entrypoint for monsters throwing potions */
	public abstract boolean throwPotion(IAnimate monster, Potion potion, IAnimate target);

	@Override
	public Save<I, T> toSave() {
		return new Save<I, T>(Global.VERSION, lg, stable.toSerializable(), scheduler, getPlayerService().getStates(),
				levelService.getSavedState(), extras.getScore(), moveService.getToAddToNewDepth());
	}

	/**
	 * This method should not be called directly for a player, call
	 * {@code GDXGame.tryMove(element, d)} instead
	 * 
	 * @throws PlayerChangeLevelException
	 */
	@Override
	public TryMoveResult tryMove(IAnimate element, Direction d, MoveOption moption, boolean dry)
			throws PlayerChangeLevelException {
		if (!toSchedule.contains(element.getLevel())) {
			Global.errLog(Tags.GAME, "The level (depth " + element.getLevel().getIdentifier()
					+ ") of the element being scheduled (" + element
					+ ") isn't marked as schedulable. This is a bug. Skipping this event and removing it asap.");
			return TryMoveResult.UNSCHEDULE_ME;
		}

		final boolean player = element.isPlayer();
		if (element.getAttributes().hasEffect(EffectKind.PARALYSIS)) {
			if (!player)
				Global.errLog(Tags.AI, "Paralyzed monsters should not call this method");
			return TryMoveResult.CONSUMED;
		}
		final IMoveResolution imr = element.getLevel().canGo(this, element, d, moption, dry);

		final AI ai = element.getAI();
		if (!dry)
			ai.setLastMoveDirection(null);

		switch (imr.getKind()) {
		case BUMP_ANIMATE:
			final BumpAnimateMoveResolution bamr = (BumpAnimateMoveResolution) imr;
			final IAnimate bumpedInto = bamr.getBumpedInto();
			final Team et = element.getTeam();
			final Team bit = bumpedInto.getTeam();
			if (et == bit || et == Team.NEUTRAL) {
				if (player && !dry)
					getMessageService().write(getMessages().yourTeammateLikesThisCaress());
				/*
				 * Because monsters should not bump into team members (or neutrals), tell caller
				 * it did nothing in case of monsters too.
				 */
				return TryMoveResult.NOT_CONSUMED;
			} else {
				final TryMoveResult tmr;
				if (et.allies(bit, true)) {
					/* Two allies bump into each other */
					if (player) {
						/* Swap positions */
						final boolean done = moveService.swap(element, bumpedInto, dry);
						tmr = done ? TryMoveResult.CONSUMED : TryMoveResult.NOT_CONSUMED;
					} else
						tmr = TryMoveResult.NOT_CONSUMED;
				} else {
					if (!dry) {
						/*
						 * This call may move 'bumpedInto' (if 'element' has a weapon of force for
						 * example).
						 */
						final IAttackSolver<I, T> ias = new ContactAttackSolver<I, T>(this, element, bumpedInto, moption);
						ias.solve();
						resolve(ias, false);
					}
					tmr = TryMoveResult.CONSUMED;
				}
				return tmr;
			}
		case BUMP_BARREL: {
			if (player && !dry) {
				final boolean keyboardAvail = isKeyboardAvailable();
				getMessageService().write(getMessages().youBumpIntoTheBarrel(element,
						((BumpBarrelMoveResolution) imr).barrelKind, keyboardAvail));
			}
			return TryMoveResult.NOT_CONSUMED;
		}
		case BUMP_CLOSED_DOOR: {
			if (player && !dry) {
				final IInventory inventory = element.getInventory();
				final int numberOfKeysYouHave = inventory == null ? 0 : inventory.getNbMiscItems(MiscItemKind.KEY);
				getMessageService()
						.write(getMessages().youSearchYourPackForAMatchingKeyButCannotFindOne(numberOfKeysYouHave));
			}
			return TryMoveResult.NOT_CONSUMED;
		}
		case BUMP_INANIMATE: {
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			final Coord src = element.toCoord();
			final boolean move = !src.equals(bimr.dest);
			if (bimr.w == null || bimr.w.getWallKind() == Wall.WallKind.VANILLA) {
				if (player && !dry)
					getMessageService().write(msgs.bumpIntoWall(bimr.dest));
				if (move && !dry) {
					/* Happens when a dash bumps into a wall */
					@SuppressWarnings("unchecked")
					final Level<I, T> current = (Level<I, T>) element.getLevel();
					if (current == null)
						Global.log(Tags.GAME, "Seeing a null Level during a move", true);
					else
						current.move(this, element, bimr.dest);
					return TryMoveResult.CONSUMED;
				}
				return TryMoveResult.NOT_CONSUMED;
			} else {
				// 'move' can be true when Happens when dashing
				final TryMoveResult result = moveService.bumpIntoWall(element, bimr.dest, bimr.w, dry);
				switch (result) {
				case CONSUMED:
				case UNSCHEDULE_ME:
					return result;
				case NOT_CONSUMED:
					return move ? TryMoveResult.CONSUMED : TryMoveResult.NOT_CONSUMED;
				}
				throw Utils.newUnmatchedISE(result);
			}
		}
		case BUMP_INANIMATE_FILLED_RACK: {
			final BumpInanimateFilledRackMoveResolution bifrmr = (BumpInanimateFilledRackMoveResolution) imr;
			return moveService.bumpIntoWall(element, Coord.get(bifrmr.wall.x, bifrmr.wall.y), bifrmr.wall, dry);
		}
		case CAN_GO: {
			if (!dry)
				ai.setLastMoveDirection(d);
			final CanGoMoveResolution cgmr = (CanGoMoveResolution) imr;
			final Coord dest = cgmr.dest;
			@SuppressWarnings("unchecked")
			final Level<I, T> current = (Level<I, T>) element.getLevel();
			/* If stuff is added here, GameMoveService::swap must be completed too */
			if (!dry) {
				pickItemOrTriggerTrapIfAny(current, element, dest);
				openLockedDoorIfAny(current, current.getMapCellAt(dest), element, dest);
			}
			lance: if (!dry && Animates.wieldsLance(element)) {
				/* Handle lance */
				final Coord enemyPosition = dest.translate(d);
				final IMapCell middle = current.getMapCellAt(dest);
				switch (middle.getMapCellKind()) {
				case WALL: assert false; break lance;
				case CHASM: break;
				case FLOOR:
					final Floor fmiddle = (Floor) middle;
					for  (FloorAttribute fa : FloorAttribute.values()) {
						if (!fmiddle.hasAttribute(fa)) continue;
						switch (fa) {
						case BARREL: case DOOR:
							// Forbidden lance usage
							break lance;
						case DECAL: case ITEM: case ON_FIRE:
						case PASSIVE_TRAP: case TRAP:
							// Doesn't forbid lance usage
							break;
						}
					}
				}
				final IMapCell enemyCell = current.getMapCellAt(enemyPosition);
				final IAnimate enemy = UnsafeMapCell.getWalker(enemyCell);
				if (enemy != null && enemy.getTeam().adversaries(element.getTeam())) {
					/* It fires */
					final ContactAttackSolver<I, T> solver =
							new ContactAttackSolver<I, T>(this, element, enemy, null);
					solver.solve(); resolve(solver, false);
					return TryMoveResult.CONSUMED;
				}
			}
			/* Do the move */
			final Coord src = element.toCoord();
			final boolean pullOrPush = cgmr.pullOrPush != null && !cgmr.pullOrPush.isEmpty();
			final boolean push = pullOrPush ? cgmr.pullOrPush.get(0).equals(dest) : false;
			final boolean pull = pullOrPush ? !push : false;
			if (!dry && pullOrPush)
				getMessageService().write(
						getMessages().youPullOrPushTheBarrels(element, pull ? true : false, cgmr.pullOrPush.size()));
			if (!dry) {
				if (!pullOrPush || pull) {
					/* Do the move first */
					current.move(this, element, dest);
					if (pull) {
						/* Then pull barrels */
						pullOrPushBarrels(current, src, cgmr.pullOrPush, dest, true, d);
					}
				} else {
					assert push;
					/* A push: Move barrels first */
					pullOrPushBarrels(current, src, cgmr.pullOrPush, dest, false, d);
					/* Then do the move */
					current.move(this, element, dest);
				}
			}
			if (!dry && !cgmr.dash && ContactAttackSolver.specialAttackRequested(moption, element, WeaponKind.SWORD)) {
				/*
				 * Sword special attack requested. We handle it after 'current.move(...)', so
				 * that if it indeed is a valid attack, 'element' is now adjacent to its
				 * opponent (which ContactAttackSolver needs).
				 */
				final IAttackSolver<I, T> cac = SwordSpecialAttackSolver.build(this, element, d, moption);
				if (cac != null) { cac.solve(); resolve(cac, false); }
			}
			return TryMoveResult.CONSUMED;
		}
		case CANNOT_GO: {
			return TryMoveResult.NOT_CONSUMED;
		}
		case CANNOT_MOVE_BARREL: {
			if (player && !dry)
				getMessageService().write(getMessages().youCannotPullOrPushTheBarrels(element));
			return TryMoveResult.NOT_CONSUMED;
		}
		case DIVE_INTO_DEPTHS_QUESTION: {
			if (player && !dry) {
				final IGameMenusManager menusManager = getMenusManager();
				if (element.getHealthAndProtection() <= GameMoveService.FALL_DAMAGES)
					menusManager.openYouCannotDiveIntoDepthsNotification();
				else
					menusManager.openDiveIntoDepthsQuestion(element, d);
			}
			return TryMoveResult.NOT_CONSUMED;
		}
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	/**
	 * @param animte
	 *            The animate doing the move, may NOT be in on {@code coord} yet!
	 * @param iot
	 * @param coord
	 *            Where to pick up/trigger
	 */
	void pickItemOrTriggerTrapIfAny(Level<I, T> level, IAnimate animate, Coord coord) {
		final IMapCell mc = level.getMapCellAt(coord);
		Item item = null;
		Trap trap = null;
		switch (mc.getMapCellKind()) {
		case CHASM: /* No item or trap here */ return;
		case WALL: assert false; return;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			item = floor.getItem();
			trap = floor.getTrap();
			break;
		}
		if (item == null && trap == null)
			/* Nothing to do */
			return;

		if (item != null) {
			if (!item.shouldAutoPick()) return;
			final boolean done = pickup(animate, item, animate.isPlayer());
			if (!done) return;
			final IMapCell.Floor floor = (IMapCell.Floor) level.getMapCellAt(coord);
			floor.removeItem();
			level.grid.update(coord.x, coord.y);
			flyToInventory(level, coord, item);
			/* Notify event handlers */
			level.getEventHandler().pickup(this, level, animate, item, coord);
		} 

		if (trap != null)
			new TrapSolver<I, T>(this, animate, trap, coord).solve();
	}

	void todoAfterLevelCreation(Level<I, T> level) {
		levelService.put(level.getIdentifier(), level);
		final boolean added = toSchedule.add(level);

		if (added)
			level.handleScheduleChange(this, true);
	}

	protected final T[][] buildFreshColorArray(int width, int height, boolean shallow) {
		return ab.build(width, height, shallow);
	}

	protected abstract void buildGDXActors(boolean nonMapPanels);

	/**
	 * This method is called during construction
	 */
	protected abstract void buildInfoPanel();

	protected abstract void buildInventoryPanel();

	/**
	 * @param depth
	 *            For which depth the data is
	 * @throws UnbuildableLevel
	 */
	/* If this method is changed, change buildReinitLevelInput too */
	protected LevelInput<I, T> buildLevelInput(I depth) throws UnbuildableLevel {
		final ILevelBuildingInstructions instructions = lg.getBuildingInstructions(global.pool, getStableRNG(), depth);
		final Dungeon dungeon = instructions.getDungeonPrepper().getDungeon();
		final int width = dungeon.getWidth();
		final int height = dungeon.getHeight();
		return new Level.LevelInput<I, T>(getTitle(), global, ab, colorCenter, width, height, instructions);
	}

	protected abstract IEvent buildPlayerTurnEvent(IAnimate player);

	protected ReinitLevelInput<I, T> buildReinitLevelInput(Level<I, T> toReinit) {
		final int width = toReinit.getWidth();
		final int height = toReinit.getHeight();
		return new Level.ReinitLevelInput<I, T>(getTitle(), global, ab, colorCenter,
				buildFreshColorArray(width, height, false));
	}

	protected abstract void buildStatusPanel(int width, int height);

	protected abstract double getPerlinCounter();

	protected List<InRightPartElement> getToPutInStatusPanelRightPart(IAnimate player) {
		@SuppressWarnings("unchecked")
		final Level<?, T> current = (Level<?, T>) player.getLevel();
		if (current == null)
			return Collections.emptyList();

		rpeToCoord.clear();

		final List<InRightPartElement> list = extras.getStatusRightBuffer();

		/*
		 * Now collect non-monsters stuff in the player's vicinity. getPlayers(false) <-
		 * to be safe.
		 */
		final Iterator<Coord> it = new SquidIterators.CenteredSquare(current.getWidth(), current.getHeight(),
				player.toCoord(), (int) Math.floor(player.getSightDistance()));
		boolean bs = false;
		final ILevelFovService fov = current.getFovService();
		while (it.hasNext()) {
			final Coord c = it.next();
			if (!fov.visibleByPlayersFOV(c))
				/* Not in the FOV */
				continue;
			assert current.grid.isInGrid(c);
			if (!current.grid.isInGrid(c))
				continue;
			final IMapCell sge = current.getMapCellAt(c.x, c.y);
			final InRightPartElement rpe = GameExtras.rightPartElementOf(colorCenter, current, sge, c, false);
			if (rpe == null)
				continue;
			boolean add = false;
			switch (rpe.getRightPartKind()) {
			case ALTAR:
			case BARREL:
			case CHEST:
			case DOOR:
			case FORGE:
			case ITEM:
			case ITEM_ON_RACK:
			case TEXT_NOTE:
			case STAIR:
			case STATUE:
				add |= true;
				break;
			case BOOKSHELF:
				if (!bs) {
					/* Put only one as they are numerous and boring */
					add |= true;
					bs = true;
				}
				break;
			case ANIMATE_ELEMENT:
				final IAnimate walker = (IAnimate) rpe;
				if (walker.getMonsterKind() == MKind.WHITE_GHOST && player.hasAttributes()
						&& !player.getAttributes().seenWhiteGhost) {
					getMessageService().write(getMessages().theGhostWandersSilently());
					player.getAttributes().seenWhiteGhost |= true;
				}
				add |= true;
				break;
			}
			if (add) {
				rpeToCoord.put(rpe, c);
				list.add(rpe);
			}
		}
		return list;
	}

	protected abstract void increasePerlinCounter(float delta);

	/**
	 * @param current
	 * @param mc
	 * @param element
	 * @param coord
	 *            The coordinate of the door (not the coordinate of {@code element}
	 *            yet)
	 * @param dry
	 */
	private void openLockedDoorIfAny(Level<I, T> current, IMapCell mc, IAnimate element, Coord coord) {
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			if (!floor.hasKeyForLockedDoor(element.getInventory()))
				return;
			final IDoor door = floor.getDoor();
			final Key<?> key = door.getKey();
			element.getInventory().removeNonStackable(key);
			assert current.equals(element.getLevel());
			if (current.getFovService().visibleByPlayersFOV(element.toCoord()))
				getMessageService().write(getMessages().theFooOpensTheLockedDoorWithAKey(element));
			/* Unlock the door */
			door.setKey(null);
			current.getEventHandler().unlocked(this, element, coord, door);
			current.fillBGColor(DungeonSymbol.DOOR, coord.x, coord.y, floor, stable, colorCenter.getLevelColors());
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @param current
	 * @param src
	 *            The starting coord of the puller/pusher
	 * @param barrels
	 *            The barrels being pushed/pulled
	 * @param dest
	 *            The destination coord of the puller/pusher
	 * @param dir
	 *            the direction to go from {@code src} to {@code dest}
	 */
	private void pullOrPushBarrels(Level<I, T> current, Coord src, List<Coord> barrels, Coord dest, boolean pullOrPush,
			Direction dir) {
		if (barrels == null || barrels.isEmpty())
			return;

		assert !pullOrPush || barrels.size() <= 1 : "At most one barrel can be pulled at a time";

		/*
		 * If it's a push, we start pushing the last barrel (the pusher will be moved
		 * afterwards). It is possible that a barrel falls through a chasm.
		 * 
		 * If it's a pull, we start pulling the first barrel (the puller has been moved
		 * already).
		 */

		final IEventHandler<I, T> eventHandler = current.getEventHandler();

		final int nbb = barrels.size();
		loop: for (int i = pullOrPush ? 0 : nbb - 1; pullOrPush ? i < nbb : 0 <= i;) {
			final Coord barrelc = barrels.get(i);
			if (!DungeonUtility.inLevel(current.grid.map, barrelc)) {
				Global.log(Tags.GAME, "Receiving an oob barrel coord: " + barrelc.x + "," + barrelc.y, true);
				break;
			}
			final IMapCell sge = current.grid.map[barrelc.x][barrelc.y];
			switch (sge.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor stack = (IMapCell.Floor) sge;
				if (!stack.hasAttribute(FloorAttribute.BARREL)) {
					Global.log(Tags.GAME, "Unexpectedly seeing a cell without barrel in a list of barrels", true);
					break loop;
				} else {
					final Coord barrelDest = barrelc.translate(dir);
					if (!DungeonUtility.inLevel(current.grid.map, barrelDest)) {
						Global.log(Tags.GAME, "Barrel destination is invalid (1): " + barrelDest.x + "," + barrelDest.y,
								true);
						break loop;
					}
					final IMapCell destSGE = current.grid.map[barrelDest.x][barrelDest.y];
					if (!LevelUtils.acceptsBarrel(destSGE)) {
						Global.log(Tags.GAME, "Barrel destination is invalid (2): " + barrelDest.x + "," + barrelDest.y,
								true);
						break loop;
					}
					final BarrelKind sbk = stack.getBarrelKind();
					switch (destSGE.getMapCellKind()) {
					case WALL:
						Global.errLog(Tags.GAME, "Unexpectedly seeing a wall as a barrel's destination");
						break loop;
					case CHASM:
						final BarrelNCoord bnc = new BarrelNCoord(sbk, barrelDest);
						switch (title.getKind()) {
						case DM:
							@SuppressWarnings("unchecked")
							final LinearTitle<I> linear = (LinearTitle<I>) title;
							final I nextID = linear.getNext(current.getIdentifier());
							final Level<?, ?> existing = moveService.addToNewDepth(nextID, bnc);
							if (existing != null) {
								/*
								 * Add the fallen barrels to the next level right away
								 */
								final List<BarrelNCoord> bncs = Lists.newSingletonArrayList(bnc);
								existing.getAddService().addBarrels(global.pool, stable, global.detailRNG, bncs,
										new PlacementFallbackStrategies.Radius(3), false);
							}
							break;
						case RVE:
							assert title.destroyFallingFrom(current.getIdentifier());
							break;
						}
						/* Barrel is removed no matter the game */
						stack.setBarrelKind(null);
						/* Record fiddling */
						eventHandler.fiddle(this, current, barrelc, bnc.bk, null);
						getMessageService().write(msgs.theWhatFallsIntoTheChasm(bnc, false));
						break;
					case FLOOR:
						((IMapCell.Floor) destSGE).setBarrelKind(sbk);
						stack.setBarrelKind(null);
						eventHandler.fiddle(this, current, barrelc, sbk, barrelDest);
						break;
					}
					i += pullOrPush ? 1 : -1;
					continue loop;
				}
			case CHASM:
			case WALL:
				Global.log(Tags.GAME, "Unexpectedly seeing a " + sge.getMapCellKind() + " in a list of barrels", true);
				break loop;
			}
			throw Utils.newUnmatchedMapCellKind(sge);
		}
	}

	private void solveKill(IAttacker attacker, IAnimate killed) {
		final MKind killedKind = killed.getMonsterKind();
		solveService.solveDeathEffect(killed);

		{
			@SuppressWarnings("unchecked")
			final Level<I, T> kl = (Level<I, T>) killed.getLevel();
			if (kl == null)
				Global.errLog(Tags.GAME, "Killed animate: " + killed + " has no level. This isn't good.");
			else
				kl.remove(this, killed, true, null, false);
		}

		if (killed.isPlayer()) {
			final PlayerState pst = getPlayerService().getPlayerState(killed);
			if (pst == null)
				assert false;
			else
				pst.setKiller(attacker);
		}

		Boolean attackerIsPlayer = null;

		switch (attacker.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			attackerIsPlayer = Boolean.valueOf(((IAnimate) attacker).isPlayer());
			break;
		case BARREL:
			getAchievementsCenter().recordAchievement(Achievement.ITS_A_TRAP);
			//$FALL-THROUGH$
		case BOMB:
			/* Because only the player can plant bombs for now */
			attackerIsPlayer = Boolean.TRUE;
			break;
		case POISON:
		case POISONOUS_AREA:
		case TRAP:
			Global.errLog(Tags.GAME,
					"Unexpected state: seeing a " + attacker.getAttackerKind() + " " + IAttacker.class.getSimpleName());
			attackerIsPlayer = Boolean.FALSE;
			break;
		}

		assert attackerIsPlayer != null;

		if (attackerIsPlayer.booleanValue()) {
			// assert attacker instanceof IAnimate; <- nope, case BOMB
			if (attacker instanceof IAnimate) {
				/* Contribute to kill list */
				/* Giving 'false': what if you just died ? */
				final IAnimate player = (IAnimate) attacker;
				final PlayerState pst = getPlayerService().getPlayerState(player);
				final boolean fstKill = pst.hasEmptyKillList();
				if (pst != null) {
					pst.addToKillList(killedKind);
					/* The first kill */
					if (fstKill)
						getMessageService().write(msgs.firstKill(), Colors.MESSAGES_REDISH);
				}

				/* Killing a monster contributes a point */
				extras.incrementScore(1);

				final AchievementsAndHighScoresCenter acenter = getAchievementsCenter();
				acenter.recordAchievement(Achievement.ROOKIE);
				final Achievement achievement = Achievement.ofKill(killedKind);
				if (achievement != null)
					acenter.recordAchievement(achievement);
			}
		}
	}

	/**
	 * A dumb container
	 * 
	 * @author smelC
	 * @param <T>
	 */
	public static final class GameInput<I extends ILevelIdentifier, T> {

		public final ArrayBuilder<T> ab;
		public final AchievementsAndHighScoresCenter ac;
		/** The size of cells */
		public final int desiredMapCellSize;
		/**
		 * The identifier of the first level <b>in this connected streak of
		 * dungeons</b>. Only used when there's no save or if the player has no level, to
		 * find the first level
		 */
		public final I first;
		public final Global global;
		public final boolean headless;
		public final HColorCenter<T> icf;
		public final LevelGenerator<I, T> lg;
		public final IMessages msgs;
		/** Null when loading a saved game or resuming a game (second constructor) */
		public /* @Nullable */ final List<PlayerInput> players;
		/** The total size of the screen, in pixels */
		public final Coord screenSize;

		public final IRNG stable;
		public final Direction statusPanelDirection;
		public final HTitle<I> title;

		public GameInput(Game<I, T> game, IMessages msgs, Coord screenSize, int desiredMapCellSize,
				Direction statusPanelDirection,
				ArrayBuilder<T> ab, HColorCenter<T> icf, I first, AchievementsAndHighScoresCenter ac,
				boolean headless) {
			/*
			 * Stuff taken from the previous Game is stuff that should be inherited from the
			 * previous game, before fiddling the options.
			 */
			this.title = game.getTitle();
			this.msgs = msgs;
			this.stable = game.getStableRNG();
			this.global = game.getGlobal();
			this.screenSize = screenSize;
			this.desiredMapCellSize = desiredMapCellSize;
			this.statusPanelDirection = statusPanelDirection;
			this.ab = ab;
			this.icf = icf;
			this.lg = game.lg;
			this.first = first;
			this.ac = ac;
			this.players = null;
			this.headless = headless;
		}

		public GameInput(HTitle<I> title, IMessages msgs, IRNG stable, Global global, Coord screenSize,
				int desiredMapCellSize, Direction statusPanelDirection, ArrayBuilder<T> ab, HColorCenter<T> icf,
				LevelGenerator<I, T> lg, I first, AchievementsAndHighScoresCenter ac,
				/* @Nullable */ List<PlayerInput> players, boolean headless) {
			this.title = title;
			this.msgs = msgs;
			this.stable = stable;
			this.global = global;
			this.screenSize = screenSize;
			this.desiredMapCellSize = desiredMapCellSize;
			this.statusPanelDirection = statusPanelDirection;
			this.ab = ab;
			this.icf = icf;
			this.lg = lg;
			this.first = first;
			this.ac = ac;
			this.players = players;
			this.headless = headless;
		}

	}

	/**
	 * Usually, the safe to handle this exception is to return asap, in order to
	 * give control back to libgdx's main loop asap.
	 * 
	 * @author smelC
	 */
	public static class PlayerChangeLevelException extends Exception {

		public final Runnable addPlayer;

		private static final long serialVersionUID = 9165225036742237747L;

		public PlayerChangeLevelException(Runnable addPlayer) {
			this.addPlayer = addPlayer;
		}

	}

	/**
	 * @author smelC
	 */
	public static class UnbuildableLevel extends Exception {

		private static final long serialVersionUID = 3581241421415170911L;

		public UnbuildableLevel(String reason) {
			super(reason);
		}

	}
}
