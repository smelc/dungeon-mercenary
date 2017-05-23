package com.hgames.core.dm.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.dm.Colors;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.IGameMenusManager;
import com.hgames.core.dm.IRace;
import com.hgames.core.dm.InRightPartElement;
import com.hgames.core.dm.ItemOrTrap;
import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.SizeManager;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.PathChoosingMode;
import com.hgames.core.dm.TryMoveResult;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.achievements.Achievement;
import com.hgames.core.dm.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.dm.attack.ContactAttackSolver;
import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.attack.IAttackSolver.Spatter;
import com.hgames.core.dm.attack.IAttacker;
import com.hgames.core.dm.attack.SwordSpecialAttackSolver;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.dm.grid.DrawOptions;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.gridelement.IMapCell.MapCellKind;
import com.hgames.core.dm.gridelement.IMapCell.Wall;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.InventoryAddResult;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.weapon.Weapon.WeaponKind;
import com.hgames.core.dm.level.BarrelNCoord;
import com.hgames.core.dm.level.IEventHandler;
import com.hgames.core.dm.level.ILevelBuildingInstructions;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.Level.Layers;
import com.hgames.core.dm.level.Level.LevelInput;
import com.hgames.core.dm.level.Level.ReinitLevelInput;
import com.hgames.core.dm.level.LevelGenerator;
import com.hgames.core.dm.level.LevelUtils;
import com.hgames.core.dm.level.PlacementFallbackStrategies;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.move.BumpAnimateMoveResolution;
import com.hgames.core.dm.move.BumpBarrelMoveResolution;
import com.hgames.core.dm.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.core.dm.move.BumpInanimateMoveResolution;
import com.hgames.core.dm.move.CanGoMoveResolution;
import com.hgames.core.dm.move.IMoveResolution;
import com.hgames.core.dm.move.MoveOption;
import com.hgames.core.dm.persistent.ITextMapInAssetsLoader;
import com.hgames.core.dm.persistent.Save;
import com.hgames.core.dm.player.IWinOrLose;
import com.hgames.core.dm.player.KillList;
import com.hgames.core.dm.player.Players;
import com.hgames.core.dm.player.PrePlayerTurn;
import com.hgames.core.dm.scheduling.IEvent;
import com.hgames.core.dm.scheduling.MonsterTurnEvent;
import com.hgames.core.dm.scheduling.Scheduler;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.game.IMessageService;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * The part of the game that doesn't depend on the UI.
 * 
 * @author smelC
 */
public abstract class Game<T> extends IGame.SkeletalGame<T> {

	protected SizeManager sizeManager;

	protected HColorCenter<T> colorCenter;

	protected final Global global;

	protected final ItemPresenter<T> itemPresenter;

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final RNG stable;

	protected final LevelGenerator lg;

	protected final AchievementsAndHighScoresCenter ac;

	protected MapPanels<T> map;

	/** Members of this list can be {@link IAnimate#isDead() dead}. */
	protected final List<IAnimate> players = new ArrayList<IAnimate>();

	protected final Map<Integer, Level<T>> depthToLevel = new HashMap<Integer, Level<T>>();

	/** The level of the players, and the levels before and after them */
	protected final Set<Level<T>> toSchedule = new HashSet<Level<T>>();

	// FIXME CH Make me protected
	public final transient GameExtras<T> extras;

	public final PrePlayerTurn<T> ppt;

	protected transient /* @Nullable */ PathChoosingMode throwMode;
	public final transient /* @Nullable */ MoveResolutioner<T> moveResolutioner;

	/**
	 * @param gi
	 * @param save
	 *            Non-{@code null} if the game is loading a save.
	 * @throws UnbuildableLevel
	 */
	protected Game(GameInput<T> gi, /* @Nullable */Save<T> save) throws UnbuildableLevel {
		super(save == null ? new Scheduler() : save.scheduler, save == null ? null : save.killLists);

		this.ac = gi.ac;
		this.ppt = new PrePlayerTurn<T>(this);
		this.extras = new GameExtras<T>(this, save == null ? 0 : save.score,
				save == null || save.killers == null ? new HashMap<IAnimate, IAttacker>() : save.killers);
		this.moveResolutioner = new MoveResolutioner<T>(this, save);

		if (gi.global == null || gi.icf == null || gi.lg == null)
			throw new NullPointerException();

		scheduler.setPool(gi.global.pool);

		this.sizeManager = new SizeManager(gi.screenSize.x, gi.screenSize.y, gi.desiredMapCellSize);

		this.global = gi.global;
		this.colorCenter = gi.icf;
		this.itemPresenter = new ItemPresenter<T>(this);
		this.stable = gi.stable;

		{
			if (save == null) {
				assert gi.clazz != null;
				this.players.add(Players.createPlayer(this.stable, IRace.HUMAN, "tchoubitchou", 0, 0,
						Team.PLAYER, Level.STARTING_DEPTH,
						gi.clazz == null ? com.hgames.core.dm.player.Class.OPTIMIST : gi.clazz));
			} else
				this.players.addAll(save.players);

			if (this.players.isEmpty())
				throw new IllegalStateException("There must be at least one player");
		}

		if (save == null) {
			for (IAnimate player : players)
				scheduler.schedule(buildPlayerTurnEvent(player));
		} else
			scheduler.reinit(this);

		if (save == null)
			this.lg = new DMLevelGenerator(gi.textMaploader, stable);
		else {
			this.lg = save.lg;
			assert this.lg.isInitialized();
		}

		if (save == null) {
			/* Create the first level */
			colorCenter.setLevelColors(lg.getGridColors(Level.STARTING_DEPTH));
			final LevelInput<T> li = buildLevelInput(Level.STARTING_DEPTH);
			final Level<T> first = new Level<T>(li, lg, stable, global.detailRNG, Level.STARTING_DEPTH);
			todoAfterLevelCreation(first);
			/*
			 * Place the players next to the arch (first level)/upward stair
			 * (next levels).
			 */
			for (IAnimate player : players) {
				/* This call updates 'player''s position */
				final boolean put = first.addAnimateElementAtOrFallback(true, player, first.start, stable,
						Direction.CARDINALS, false);
				if (!put)
					throw new UnbuildableLevel("Cannot place player: " + player);
			}
		} else {
			this.depthToLevel.putAll(save.depthToLevel);
			final Level<T> current = getCurrentLevel();
			colorCenter.setLevelColors(lg.getGridColors(current.depth));
			/*
			 * Reinitialize the current level. Note that the level may not
			 * require initialization, in case we're coming from the RSQS
			 * screen, without any pending resize. If there are pending resizes,
			 * we MUST do this.
			 */
			current.reinit(buildReinitLevelInput(current.depth, current.getWidth(), current.getHeight()),
					players, stable, global.detailRNG);
			toSchedule.add(current);
			/*
			 * I prefer to reinitialize adjacent levels here, to have the
			 * invariant that levels to schedule are always initialized.
			 */
			if (Level.STARTING_DEPTH < current.depth) {
				/* Reinitialize previous level */
				final Level<T> prev = this.depthToLevel.get(current.depth - 1);
				if (prev != null) {
					prev.reinit(buildLevelInput(prev.depth), players, stable, global.detailRNG);
					toSchedule.add(prev);
				}
			}
			if (current.depth < Level.MAX_DEPTH) {
				/* Reinitialize next level */
				final Level<T> next = this.depthToLevel.get(current.depth + 1);
				if (next != null) {
					next.reinit(buildLevelInput(next.depth), players, stable, global.detailRNG);
					toSchedule.add(next);
				}
			}
		}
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
			Global.errLog(Tags.GAME, "The level (depth " + element.getLevel().depth
					+ ") of the element being scheduled (" + element
					+ ") isn't marked as schedulable. This is a bug. Skipping this event and removing it asap.");
			return TryMoveResult.UNSCHEDULE_ME;
		}

		final boolean player = element.isPlayer();
		if (element.getAttributes().isParalyzed()) {
			if (!player)
				Global.errLog(Tags.AI, "Paralyzed monsters should not call this method");
			return TryMoveResult.CONSUMED;
		}
		final IMoveResolution imr = element.getLevel().canGo(this, element, d, moption, dry);

		switch (imr.getKind()) {
		case BUMP_ANIMATE:
			final BumpAnimateMoveResolution bamr = (BumpAnimateMoveResolution) imr;
			final IAnimate bumpedInto = bamr.getBumpedInto();
			final Team et = element.getTeam();
			final Team bit = bumpedInto.getTeam();
			if (et == bit || et == Team.NEUTRAL) {
				if (player && !dry)
					getMessageService().write(global.messages.yourTeammateLikesThisCaress());
				/*
				 * Because monsters should not bump into team members (or
				 * neutrals), tell caller it did nothing in case of monsters
				 * too.
				 */
				return TryMoveResult.NOT_CONSUMED;
			} else {
				final TryMoveResult tmr;
				if (et.allies(bit, true)) {
					/* Two allies bump into each other */
					if (player) {
						/* Swap positions */
						final boolean done = moveResolutioner.swap(element, bumpedInto, dry);
						tmr = done ? TryMoveResult.CONSUMED : TryMoveResult.NOT_CONSUMED;
					} else
						tmr = TryMoveResult.NOT_CONSUMED;
				} else {
					if (!dry) {
						/*
						 * This call may move 'bumpedInto' (if 'element' has a
						 * weapon of force for example).
						 */
						final IAttackSolver ias = new ContactAttackSolver<T>(this, element, bumpedInto,
								moption);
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
				getMessageService().write(global.messages
						.youBumpIntoTheBarrel(((BumpBarrelMoveResolution) imr).barrelKind, keyboardAvail));
			}
			return TryMoveResult.NOT_CONSUMED;
		}
		case BUMP_CLOSED_DOOR: {
			if (player && !dry)
				getMessageService().write(global.messages.youBumpIntoTheClosedDoor());
			return TryMoveResult.NOT_CONSUMED;
		}
		case BUMP_INANIMATE: {
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			final Coord src = element.toCoord();
			final boolean move = !src.equals(bimr.dest);
			if (bimr.w == null || bimr.w.getWallKind() == Wall.WallKind.VANILLA) {
				if (player && bimr.message != null && !dry)
					getMessageService().write(bimr.message);
				if (move && !dry) {
					/* Happens when a dash bumps into a wall */
					final Level<?> current = element.getLevel();
					if (current == null)
						Global.log(Tags.GAME, "Seeing a null Level during a move", true);
					else
						current.move(this, element, bimr.dest);
					return TryMoveResult.CONSUMED;
				}
				return TryMoveResult.NOT_CONSUMED;
			} else {
				// 'move' can be true when Happens when dashing
				final TryMoveResult result = moveResolutioner.bumpIntoWall(element, bimr.w, dry);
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
			return moveResolutioner.bumpIntoWall(element, bifrmr.wall, dry);
		}
		case CAN_GO:
			final CanGoMoveResolution cgmr = (CanGoMoveResolution) imr;
			final Coord dest = cgmr.dest;
			final Level<?> current = element.getLevel();
			if (!dry && cgmr.iot != null) {
				if (cgmr.iot.isItem()) {
					final Item item = (Item) cgmr.iot;
					if (item.shouldAutoPick()) {
						final boolean done = pickup(element, item, element.isPlayer());
						if (done) {
							{
								final List<IEventHandler> ehs = current.getEventHandlers();
								final int sz = ehs.size();
								for (int i = 0; i < sz; i++)
									ehs.get(i).pickup(this, current, element, item, dest);
							}
							{
								final IMapCell.Floor stack = (IMapCell.Floor) current.grid.map[dest.x][dest.y];
								assert stack.getOnFloor() == item;
								stack.remove(false, true, false);
								current.grid.update(dest.x, dest.y);
								flyToInventory(current, dest, item);
							}
						}
					}
				} else {
					assert cgmr.iot.isTrap();
					throw Utils.newImplementMeISE();
				}
			}
			/* Do the move */
			final Coord src = element.toCoord();
			final boolean pullOrPush = cgmr.pullOrPush != null && !cgmr.pullOrPush.isEmpty();
			final boolean push = pullOrPush ? cgmr.pullOrPush.get(0).equals(dest) : false;
			final boolean pull = pullOrPush ? !push : false;
			if (!dry && pullOrPush)
				getMessageService().write(
						global.messages.youPullOrPushTheBarrels(pull ? true : false, cgmr.pullOrPush.size()));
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
			if (!dry && cgmr.iot == null && !cgmr.dash
					&& ContactAttackSolver.specialAttackRequested(moption, element, WeaponKind.SWORD)) {
				/*
				 * Sword special attack requested. We handle it after
				 * 'current.move(...)', so that if it indeed is a valid attack,
				 * 'element' is now adjacent to its opponent (which
				 * ContactAttackSolver needs).
				 */
				final SwordSpecialAttackSolver<T> cac = SwordSpecialAttackSolver.build(this, element, d,
						moption);
				if (cac != null) {
					cac.solve();
					resolve(cac, false);
				}
			}
			return TryMoveResult.CONSUMED;
		case CANNOT_GO: {
			return TryMoveResult.NOT_CONSUMED;
		}
		case CANNOT_MOVE_BARREL: {
			if (player && !dry)
				getMessageService().write(global.messages.youCannotPullOrPushTheBarrels());
			return TryMoveResult.NOT_CONSUMED;
		}
		case DIVE_INTO_DEPTHS_QUESTION: {
			if (player && !dry) {
				final IGameMenusManager menusManager = getMenusManager();
				if (element.getHealthAndProtection() <= MoveResolutioner.FALL_DAMAGES)
					menusManager.openYouCannotDiveIntoDepthsNotification();
				else
					menusManager.openDiveIntoDepthsQuestion(element, d);
			}
			return TryMoveResult.NOT_CONSUMED;
		}
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	public void jumpToNextLevel(final IAnimate animate, Coord where) {
		if (animate.isPlayer()) {
			try {
				moveResolutioner.changeLevel_(animate, true, where, true, 3, false);
			} catch (final PlayerChangeLevelException e) {
				fadeChangeLevel(new MustRunnable() {
					@Override
					public void run0() {
						e.addPlayer.run();
						rightAfterPlayerTurn(animate);
					}
				});
			}
		} else
			moveResolutioner.makeMonsterFallToNextLevel(animate);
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
	private void pullOrPushBarrels(Level<?> current, Coord src, List<Coord> barrels, Coord dest,
			boolean pullOrPush, Direction dir) {
		if (barrels == null || barrels.isEmpty())
			return;

		assert !pullOrPush || barrels.size() <= 1 : "At most one barrel can be pulled at a time";

		/*
		 * If it's a push, we start pushing the last barrel (the pusher will be
		 * moved afterwards). It is possible that a barrel falls through a
		 * chasm.
		 * 
		 * If it's a pull, we start pulling the first barrel (the puller has
		 * been moved already).
		 */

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
				if (!stack.hasBarrel()) {
					Global.log(Tags.GAME, "Unexpectedly seeing a cell without barrel in a list of barrels",
							true);
					break loop;
				} else {
					final Coord barrelDest = barrelc.translate(dir);
					if (!DungeonUtility.inLevel(current.grid.map, barrelDest)) {
						Global.log(Tags.GAME,
								"Barrel destination is invalid (1): " + barrelDest.x + "," + barrelDest.y,
								true);
						break loop;
					}
					final IMapCell destSGE = current.grid.map[barrelDest.x][barrelDest.y];
					if (!LevelUtils.acceptsBarrel(destSGE)) {
						Global.log(Tags.GAME,
								"Barrel destination is invalid (2): " + barrelDest.x + "," + barrelDest.y,
								true);
						break loop;
					}
					switch (destSGE.getMapCellKind()) {
					case WALL:
						Global.errLog(Tags.GAME, "Unexpectedly seeing a wall as a barrel's destination");
						break loop;
					case CHASM:
						final BarrelNCoord bnc = new BarrelNCoord(stack.getBarrelKind(), barrelDest);
						final Level<?> existing = moveResolutioner.addToNewDepth(current.depth + 1, bnc);
						if (existing != null) {
							/*
							 * Add the fallen barrels to the next level right
							 * away
							 */
							final List<BarrelNCoord> bncs = Lists.newSingletonArrayList(bnc);
							existing.addBarrels(global.pool, stable, global.detailRNG, bncs,
									new PlacementFallbackStrategies.Radius(3), false);
						}
						stack.setBarrelKind(null);
						getMessageService().write(global.messages.theWhatFallsIntoTheChasm(bnc));
						break;
					case FLOOR:
						((IMapCell.Floor) destSGE).setBarrelKind(stack.getBarrelKind());
						stack.setBarrelKind(null);
						break;
					}
					i += pullOrPush ? 1 : -1;
					continue loop;
				}
			case CHASM:
			case WALL:
				Global.log(Tags.GAME,
						"Unexpectedly seeing a " + sge.getMapCellKind() + " in a list of barrels", true);
				break loop;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
	}

	@Override
	public void resolve(IAttackSolver ias, boolean putMaps) {
		final IAttacker attacker = ias.getAttacker();

		final Level<?> level = ias.getLevel();

		/* Pour 'ias' animations into {@code this} */
		getAnimationsPerformer().enqueueAllAnimations(ias.getAnimations());

		final IMessageService ms = getMessageService();
		for (IColoredString<IColor> info : ias.getInfos())
			ms.write(info);

		/* Stuff not done by solvers */
		for (IAnimate killed : ias.getKills())
			solveKill(attacker, killed);

		final List<Spatter> spatters = ias.getSpatter();
		final int size = spatters.size();
		for (int i = 0; i < size; ++i)
			solveSpatter(level, spatters.get(i));

		if (putMaps)
			putMapsForPlayers(true);
	}

	public void solveKill(IAttacker attacker, IAnimate killed) {
		{
			final Level<?> kl = killed.getLevel();
			kl.remove(this, killed, true, null, false);
		}

		if (killed.isPlayer())
			extras.setKiller(killed, attacker);

		Boolean attackerIsPlayer = null;

		switch (attacker.getAttackerKind()) {
		case ANIMATE_ELEMENT:
			attackerIsPlayer = ((IAnimate) attacker).isPlayer();
			break;
		case BARREL:
			getAchievementsCenter().recordAchievement(Achievement.ITS_A_TRAP);
			//$FALL-THROUGH$
		case BOMB:
			/* Because only the player can plant bombs for now */
			attackerIsPlayer = true;
			break;
		case POISON:
			Global.errLog(Tags.GAME, "Unexpected state: seeing a " + attacker.getAttackerKind() + " "
					+ IAttacker.class.getSimpleName());
			attackerIsPlayer = false;
			break;
		}

		assert attackerIsPlayer != null;

		if (attackerIsPlayer) {
			/* Contribute to kill list */
			/* Giving 'false': what if you just died ? */
			final IAnimate player = getPlayers(false).get(0);
			KillList kl = killLists.get(player);
			if (kl == null) {
				kl = new KillList();
				killLists.put(player, kl);
				/* The first kill */
				getMessageService().write(global.messages.firstKill(), Colors.MESSAGES_REDISH);
			}
			final MKind killedKind = killed.getMonsterKind();

			kl.add(killedKind);

			/* Killing a monster contributes a point */
			extras.incrementScore(1);

			final Achievement achievement = Achievement.ofKill(killedKind);
			if (achievement != null)
				getAchievementsCenter().recordAchievement(achievement);
		}
	}

	public void solveSpatter(Level<?> level, Spatter spatter) {
		if (level == null)
			/* Cannot do */
			return;

		final int q = spatter.quantity;
		if (q == 0)
			return;
		Direction d = spatter.d;
		if (d == null)
			d = global.detailRNG.getRandomElement(Direction.values());
		final Coord base = spatter.where;
		for (int j = 0; j < q; j++) {
			Direction fly = null;
			switch (global.detailRNG.nextInt(3)) {
			case 0:
				fly = d;
				break;
			case 1:
				fly = d.clockwise();
				break;
			case 2:
				fly = d.counterClockwise();
				break;
			}
			if (fly == null) {
				/* Should not happen */
				assert false;
				continue;
			}
			final Coord c = base.translate(fly);
			level.grid.increaseBloodSpatter(level.depth, c.x, c.y);
		}
	}

	/**
	 * @param path
	 * @param color
	 *            The color with which to highlight or {@code null} to generate
	 *            a random transparent color.
	 */
	@Override
	public void highlight(final Coord[] path, T color) {
		final T cl = color == null
				? colorCenter.get(stable.nextInt(256), stable.nextInt(256), stable.nextInt(256), 150) : color;
		if (path.length == 0)
			return;

		for (Coord c : path)
			Game.this.map.fow.put(c.x, c.y, cl);
	}

	@Override
	public void putMaps(boolean fow, DrawOptions opts) {
		@SuppressWarnings("unchecked")
		final Level<T> current = (Level<T>) opts.level;
		if (current == null)
			/* Sorry */
			return;

		final Level.Layers<T> layers = current.getLayersToDrawFor(this, opts, getPerlinCounter());

		// if (Global.DEBUG) {
		// System.out.println("Displaying:");
		// System.out.println(Grids.printc(layers.symbols));
		// }

		assert hasVisibleMapSize(current, layers.bgColors);
		assert hasVisibleMapSize(current, layers.fow);
		assert hasVisibleMapSize(current, layers.symColors);

		final int w = layers.getNumberOfHorizontalVisibleCells();
		final int h = layers.getNumberOfVerticalVisibleCells();

		if (map.fg.gridWidth() != w || map.fg.gridHeight() != h) {
			Global.infoLog(SquidTags.LAYOUT, "Map panels need reallocating, because size of level changed.");
			buildPanels(w, h, false);
			buildGDXActors(false);
		}

		/* Foreground map */
		map.fg.put(layers.symbols, layers.symColors);

		/* background */
		map.bg.put(null, layers.bgColors);

		map.lights.put(null, layers.lights);
		if (fow)
			map.fow.put(null, layers.fow);

		if (throwMode != null) {
			final T redc = colorCenter.getMessagesRedish();
			final T orangec = colorCenter.getThrowEndColor();
			final T pinkc = colorCenter.getThrowEffectAreaColor();
			if (throwMode.orangePath != null && throwMode.showPath()) {
				final ArrayList<Coord> buf = global.pool.obtainALC();
				try {
					/* Highlight affected area */
					throwMode.pourCoveredArea(current, buf);
					final int bound = buf.size();
					for (int i = 0; i < bound; i++) {
						final Coord c = buf.get(i);
						extras.setMeanColorInLayer(layers.lightsUnderFow, c, pinkc);
					}
					for (Coord orangeCoord : throwMode.orangePath) {
						if (!buf.contains(orangeCoord) && !orangeCoord.equals(throwMode.impactPoint)) {
							extras.setMeanColorInLayer(layers.lightsUnderFow, orangeCoord, orangec);
						}
					}
					// Yes complicated. No way around that my friend.
					if (throwMode.impactPoint != null && !buf.contains(throwMode.impactPoint)
							&& !throwMode.impactPoint.equals(throwMode.userCursor))
						extras.setMeanColorInLayer(layers.lightsUnderFow, throwMode.impactPoint, orangec);
				} finally {
					global.pool.freeALC(buf);
				}
			}
			if (throwMode.userCursor != null) {
				extras.setMeanColorInLayer(layers.lightsUnderFow, throwMode.userCursor, redc);
				extras.setColorInLayer(layers.fow, throwMode.userCursor, colorCenter.getTransparent());
			}
		}

		map.lightsUnderFow.put(null, layers.lightsUnderFow);
	}

	/**
	 * Reputs all graphics components, but does not redraw them.
	 * 
	 * @param margins
	 *            Whether to reput margins too.
	 */
	public void putAll(boolean margins) {
		if (margins)
			putMargins();
		putMapsForPlayers(true);
		putStatusPanelOfAllPlayers(true, true);
	}

	public abstract void fadeChangeLevel(MustRunnable changeLevel);

	public abstract void fade(T c, MustRunnable changeLevel, boolean fadeOut);

	public abstract void notifyOfMapViewPortChange(int deltax, int deltay);

	/**
	 * Callback done when the game has ended.
	 */
	public abstract void handleWinOrLose(IWinOrLose winOrLoose);

	public abstract void flyToInventory(Level<?> current, Coord src, Item item);

	/**
	 * @param element
	 *            The picker
	 * @param item
	 *            The item being picked
	 * @param writePickup
	 *            Whether to write something if there's some pickup. If there's
	 *            no pickup, something is written anyway.
	 * @return Whether the item was picked
	 */
	public boolean pickup(IAnimate element, Item item, boolean writePickup) {
		final boolean player = element.isPlayer();
		if (!player)
			return false;
		/* Try to pick up */
		final Inventory inventory = element.getInventory();
		final Item.ItemKind ik = item.getItemKind();
		if (inventory.acceptAdditional(ik)) {
			/* Effectively pick up */
			final InventoryAddResult iar = inventory.add(item);
			if (writePickup)
				getMessageService().write(iar.equipped() ? global.messages.youEquip(item, iar.rightHand())
						: global.messages.youPickup(item));
			return true;
		} else {
			final boolean atMax = inventory.atMax(ik);
			if (player)
				getMessageService().write(global.messages.cannotPickup(ik, atMax ? 2 : 0));
			return false;
		}
	}

	@Override
	public final HColorCenter<T> getColorCenter() {
		return colorCenter;
	}

	@Override
	public final ItemPresenter<T> getItemPresenter() {
		return itemPresenter;
	}

	/**
	 * @param liveOnly
	 *            Whether to filter away dead players.
	 * @return The current players.
	 */
	@Override
	public List<IAnimate> getPlayers(boolean liveOnly) {
		if (liveOnly) {
			final int bound = players.size();
			int nbDead = 0;
			for (int i = 0; i < bound; i++) {
				if (players.get(i).isDead()) {
					nbDead++;
					break;
				}
			}

			if (nbDead == 0)
				/* No allocation, yay */
				return players;
			else {
				final List<IAnimate> result = new ArrayList<IAnimate>(bound - nbDead);
				for (IAnimate player : players) {
					if (!player.isDead())
						result.add(player);
				}
				return result;
			}
		} else {
			/*
			 * Do not allocate anything, this method is called at each call to
			 * render().
			 */
			return players;
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public final/* @Nullable */Level<T> getCurrentLevel() {
		return (Level<T>) getPlayers(false).get(0).getLevel();
	}

	@Override
	public RNG getStableRNG() {
		return stable;
	}

	@Override
	public SizeManager getSizeManager() {
		return sizeManager;
	}

	@Override
	public final Global getGlobal() {
		return global;
	}

	/**
	 * @return A non-{@code null} reference if
	 *         {@link GameExtras#isInPathChoosingMode()} holds.
	 */
	@Override
	public final PathChoosingMode getThrowMode() {
		return throwMode;
	}

	@Override
	public GameExtras<T> getExtras() {
		return extras;
	}

	/** @return null if there's no binding */
	public abstract /*@Nullable*/ String getSpellCastingShortcut(Spell spell);

	@Override
	public boolean isBeingScheduled(Level<?> level) {
		return toSchedule.contains(level);
	}

	@Override
	public Save<T> toSave() {
		return new Save<T>(Global.VERSION, lg, stable, scheduler, players, killLists, depthToLevel,
				extras.getScore(), extras.getKillers(), moveResolutioner.getToAddToNewDepth());
	}

	void todoAfterLevelCreation(Level<T> level) {
		depthToLevel.put(level.depth, level);
		final boolean added = toSchedule.add(level);

		if (added)
			scheduleMonsters(level.getMonsters());
	}

	void scheduleMonsters(Iterable<? extends IAnimate> monsters) {
		for (IAnimate monster : monsters) {
			if (!monster.isPlayer() && !monster.isDead())
				scheduler.schedule(new MonsterTurnEvent<T>(this, monster));
		}
	}

			/* @Nullable */ Level<?> getLevelAtDepth(int depth) {
		return depthToLevel.get(depth);
	}

	protected List<InRightPartElement> getToPutInStatusPanelRightPart(IAnimate player) {
		@SuppressWarnings("unchecked")
		final Level<T> current = (Level<T>) player.getLevel();
		if (current == null)
			return Collections.emptyList();

		final List<InRightPartElement> list = extras.getStatusRightBuffer();

		/*
		 * Now collect non-monsters stuff in the player's vicinity.
		 * getPlayers(false) <- to be safe.
		 */
		final Iterator<Coord> it = new SquidIterators.CenteredSquare(current.getWidth(), current.getHeight(),
				player.toCoord(), (int) Math.floor(player.getSightDistance()));
		boolean bs = false;
		while (it.hasNext()) {
			final Coord c = it.next();
			if (current.visibleByPlayersFOV(c) != Boolean.TRUE)
				/* Not in the FOV, or fov unavailable */
				continue;
			assert current.grid.isInGrid(c);
			if (!current.grid.isInGrid(c))
				continue;
			final IMapCell sge = current.getMapCellAt(c.x, c.y);
			switch (sge.getMapCellKind()) {
			case WALL:
				final IMapCell.Wall w = (IMapCell.Wall) sge;
				switch (w.getWallKind()) {
				case ALTAR:
				case CHEST:
				case FORGE:
				case ITEM_ON_RACK:
				case STAIR:
					list.add(w);
					continue;
				case BOOKSHELF:
					if (!bs) {
						/* Put only one as they are numerous and boring */
						list.add(w);
						bs = true;
					}
					continue;
				case VANILLA:
				case TORCH:
					continue;
				}
				throw Utils.newUnmatchedISE(w.getWallKind());
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) sge;
				final IAnimate walker = cof.getWalker();
				if (walker != null && walker != player && !IAnimate.Util.isHidden(walker)) {
					list.add(walker);
					if (walker.getMonsterKind() == MKind.WHITE_GHOST && !current.extras.seenWhiteGhost) {
						getMessageService().write(global.messages.theGhostWandersSilently());
						current.extras.seenWhiteGhost |= true;
					}
					continue;
				}
				if (sge.getMapCellKind() == MapCellKind.CHASM)
					/* Stop here */
					continue;
				final IMapCell.Floor stack = (IMapCell.Floor) sge;
				if (stack.hasAttribute(FloorAttribute.DOOR)) {
					list.add(new InRightPartElement.DoorRPE(stack.getDoor(),
							colorCenter.toIColor(current.getBackgroundColor(c.x, c.y))));
					continue;
				}
				if (stack.getBarrelKind() != null) {
					list.add(new InRightPartElement.BarrelRPE(stack.getBarrelKind(), c));
					continue;
				}
				final ItemOrTrap onFloor = stack.getOnFloor();
				if (onFloor != null && onFloor.isItem()) {
					list.add((Item) onFloor);
					continue;
				}
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
		return list;
	}

	/**
	 * @param depth
	 *            For which depth the data is
	 */
	/* If this method is changed, change buildLevelInput too */
	protected ReinitLevelInput<T> buildReinitLevelInput(int depth, int width, int height) {
		return new Level.ReinitLevelInput<T>(global, colorCenter, buildFreshLayers(width, height),
				buildFreshColorArray(width, height));
	}

	/**
	 * @param depth
	 *            For which depth the data is
	 * @throws UnbuildableLevel
	 */
	/* If this method is changed, change buildReinitLevelInput too */
	protected LevelInput<T> buildLevelInput(int depth) throws UnbuildableLevel {
		final ILevelBuildingInstructions instructions = lg.getRawMap(global.pool, stable, depth);
		final char[][] rawMap = instructions.getRawMap().rawMap;
		final int width = rawMap.length;
		final int height = width == 0 ? 0 : rawMap[0].length;
		return new Level.LevelInput<T>(global, colorCenter, buildFreshLayers(width, height),
				buildFreshColorArray(width, height), instructions);
	}

	/**
	 * Rewrites outside margins to screen
	 */
	protected abstract void putMargins();

	protected abstract double getPerlinCounter();

	protected abstract void increasePerlinCounter(float delta);

	public abstract void flyFromInventory(Level<?> current, Item item, Coord dst);

	public void putStatusPanelOfAllPlayers(boolean playerPart, boolean monstersPart) {
		final int nbp = players.size();
		for (int i = 0; i < nbp; i++) {
			final IAnimate animate = players.get(i);
			putStatusPanel(animate, playerPart, monstersPart);
		}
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

	protected abstract void buildGDXActors(boolean nonMapPanels);

	/**
	 * This method is called during construction
	 */
	protected abstract ISquidPanel<T> buildMapPanel(MapPanels.Kind kind, int width, int height);

	/**
	 * This method is called during construction
	 */
	protected abstract void buildInfoPanel();

	protected abstract void buildPermanentInventoryPanel();

	protected abstract void buildStatusPanel(int width, int height);

	protected abstract IEvent buildPlayerTurnEvent(IAnimate player);

	protected abstract T[][] buildFreshColorArray(int width, int height);

	protected void buildPanels(int levelWidth, int levelHeight, boolean nonMapPanels) {
		this.map = new Game.MapPanels<T>(buildMapPanel(levelWidth, levelHeight, MapPanels.Kind.BG),
				buildMapPanel(levelWidth, levelHeight, MapPanels.Kind.FG),
				buildMapPanel(levelWidth, levelHeight, MapPanels.Kind.LIGHTS_UNDER_FOW),
				buildMapPanel(levelWidth, levelHeight, MapPanels.Kind.FOW),
				buildMapPanel(levelWidth, levelHeight, MapPanels.Kind.LIGHTS));
		if (nonMapPanels) {
			buildInfoPanel();
			buildStatusPanel(sizeManager.statusPanelHorizontalCells, sizeManager.statusPanelVerticalCells);
			buildPermanentInventoryPanel();
		}
	}

	protected Layers<T> buildFreshLayers(int levelWidth, int levelHeight) {
		final int maxWidth = sizeManager.getVisibleHorizontalCellsOfMap(levelWidth);
		final int maxHeight = sizeManager.getVisibleVerticalCellsOfMap(levelHeight);
		final int width = Math.min(levelWidth, maxWidth);
		final int height = Math.min(levelHeight, maxHeight);
		return new Layers<T>(width, height, buildFreshColorArray(width, height),
				buildFreshColorArray(width, height), buildFreshColorArray(width, height),
				buildFreshColorArray(width, height), buildFreshColorArray(width, height));
	}

	private ISquidPanel<T> buildMapPanel(int levelWidth, int levelHeight, MapPanels.Kind k) {
		return buildMapPanel(k, sizeManager.getVisibleHorizontalCellsOfMap(levelWidth),
				sizeManager.getVisibleVerticalCellsOfMap(levelHeight));
	}

	private <U> boolean hasVisibleMapSize(Level<?> current, U[][] objs) {
		final int width = sizeManager.getVisibleHorizontalCellsOfMap(current.getWidth());
		final int height = sizeManager.getVisibleVerticalCellsOfMap(current.getHeight());

		if (objs.length != width)
			return false;
		return objs[0].length == height;
	}

	/**
	 * A dumb container
	 * 
	 * @author smelC
	 * @param <T>
	 */
	public static class GameInput<T> {

		public final RNG stable;
		public final Global global;
		/** The total size of the screen, in pixels */
		public final Coord screenSize;
		/** The size of cells */
		public final int desiredMapCellSize;
		public final HColorCenter<T> icf;
		public final LevelGenerator lg;
		public final ITextMapInAssetsLoader textMaploader;

		public final AchievementsAndHighScoresCenter ac;
		/** Null when loading a saved game */
		public /* @Nullable */ final com.hgames.core.dm.player.Class clazz;

		public GameInput(RNG stable, Global global, Coord screenSize, int desiredMapCellSize,
				HColorCenter<T> icf, LevelGenerator lg, ITextMapInAssetsLoader textMaploader,
				AchievementsAndHighScoresCenter ac, /* @Nullable */ com.hgames.core.dm.player.Class clazz) {
			this.stable = stable;
			this.global = global;
			this.screenSize = screenSize;
			this.desiredMapCellSize = desiredMapCellSize;
			this.icf = icf;
			this.lg = lg;
			this.textMaploader = textMaploader;
			this.ac = ac;
			this.clazz = clazz;
		}

	}

	/**
	 * @author smelC
	 */
	public static class MapPanels<T> {

		/** The panel for the background (colors) */
		protected final ISquidPanel<T> bg;

		/** The panel for the foreground (symbols and their colors) */
		protected final ISquidPanel<T> fg;

		/** Lighting panel under the fog of war */
		protected final ISquidPanel<T> lightsUnderFow;

		/** Fog of war panel */
		protected final ISquidPanel<T> fow;

		/** Lighting panel */
		protected final ISquidPanel<T> lights;

		public MapPanels(ISquidPanel<T> bg, ISquidPanel<T> fg, ISquidPanel<T> lightsUnderFow,
				ISquidPanel<T> fow, ISquidPanel<T> lights) {
			this.bg = bg;
			this.fg = fg;
			this.lightsUnderFow = lightsUnderFow;
			this.fow = fow;
			this.lights = lights;
		}

		/**
		 * @author smelC
		 */
		public static enum Kind {
			/** The background, it is opaque */
			BG,
			/** The foreground */
			FG,
			/** The lighting, under the fog of war */
			LIGHTS_UNDER_FOW,
			/** The fog of war */
			FOW,
			/**
			 * The global lighting, typically affects the whole map (such as
			 * fury)
			 */
			LIGHTS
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
}
