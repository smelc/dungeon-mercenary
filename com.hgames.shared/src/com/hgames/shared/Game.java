package com.hgames.shared;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.AchievementsAndHighScoresCenter;
import com.hgames.shared.attack.ContactAttackSolver;
import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.attack.SwordSpecialAttackSolver;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.DrawOptions;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.Forge;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.gridelement.IInanimateElement.InanimateKind;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.gridelement.IStackedGridElements.AllTerrainKind;
import com.hgames.shared.item.IWeapon.WeaponKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryAddResult;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.ItemWithCoord;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.Level.Layers;
import com.hgames.shared.level.Level.LevelInput;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.level.LevelUtils;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.move.BumpAnimateMoveResolution;
import com.hgames.shared.move.BumpBarrelMoveResolution;
import com.hgames.shared.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.shared.move.BumpInanimateMoveResolution;
import com.hgames.shared.move.CanGoMoveResolution;
import com.hgames.shared.move.IMoveResolution;
import com.hgames.shared.move.MoveOption;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.persistent.Save;
import com.hgames.shared.player.IWinOrLose;
import com.hgames.shared.player.KillList;
import com.hgames.shared.player.Players;
import com.hgames.shared.player.PrePlayerTurn;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.Team;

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

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final RNG stable;

	protected final LevelGenerator lg;

	protected final AchievementsAndHighScoresCenter ac;

	protected MapPanels<T> map;

	protected IStatusPanel statusPanel;

	/** Members of this list can be {@link IAnimateElement#isDead() dead}. */
	protected final List<IAnimateElement> players = new ArrayList<IAnimateElement>();

	protected final Map<Integer, Level<T>> depthToLevel = new HashMap<Integer, Level<T>>();

	/** The level of the players, and the levels before and after them */
	protected final Set<Level<T>> toSchedule = new HashSet<Level<T>>();

	public final transient GameExtras<T> extras;

	public final PrePlayerTurn<T> ppt;

	protected transient /* @Nullable */ ThrowMode throwMode;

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
				save == null || save.killers == null ? new HashMap<IAnimateElement, IAttacker>()
						: save.killers);

		if (gi.global == null || gi.icf == null || gi.lg == null)
			throw new NullPointerException();

		this.sizeManager = new SizeManager(gi.screenSize, gi.desiredMapCellSize);

		this.global = gi.global;
		this.colorCenter = gi.icf;
		this.stable = gi.stable;

		{
			if (save == null)
				this.players.add(Players.createPlayer(IRace.HUMAN, "tchoubitchou", 0, 0, Team.PLAYER));
			else
				this.players.addAll(save.players);

			if (this.players.isEmpty())
				throw new IllegalStateException("There must be at least one player");
		}

		if (save == null) {
			for (IAnimateElement player : players)
				scheduler.schedule(buildPlayerTurnEvent(player));
		} else
			scheduler.reinit(this);

		this.lg = gi.lg;

		if (save == null) {
			/* Creating a fresh game */
			/* Create the first level */
			colorCenter.setLevelColors(lg.getGridColors(Level.STARTING_DEPTH));
			final LevelInput<T> li = buildLevelInput();
			final Level<T> first = new Level<T>(li, lg, stable, global.detailRNG, Level.STARTING_DEPTH,
					SizeManager.MAP_WIDTH, SizeManager.MAP_HEIGHT);
			todoAfterLevelCreation(first);
			/*
			 * Place the players next to the arch (first level)/upward stair
			 * (next levels).
			 */
			for (IAnimateElement player : players) {
				/* This call updates 'player''s position */
				final boolean put = first.addAnimateElementAtOrFallback(player, first.start, stable,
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
			current.reinit(buildLevelInput(), players, stable, global.detailRNG);
			toSchedule.add(current);
			/*
			 * I prefer to reinitialize adjacent levels here, to have the
			 * invariant that levels to schedule are always initialized.
			 */
			if (Level.STARTING_DEPTH < current.depth) {
				/* Reinitialize previous level */
				final Level<T> prev = this.depthToLevel.get(current.depth - 1);
				if (prev != null) {
					prev.reinit(buildLevelInput(), players, stable, global.detailRNG);
					toSchedule.add(prev);
				}
			}
			if (current.depth < Level.MAX_DEPTH) {
				/* Reinitialize next level */
				final Level<T> next = this.depthToLevel.get(current.depth + 1);
				if (next != null) {
					next.reinit(buildLevelInput(), players, stable, global.detailRNG);
					toSchedule.add(next);
				}
			}
		}
	}

	/**
	 * This method should not be called directly for a player, call
	 * {@code GDXGame.tryMove(element, d)} instead
	 */
	@Override
	public TryMoveResult tryMove(IAnimateElement element, Direction d, MoveOption moption) {
		if (!toSchedule.contains(element.getLevel())) {
			/* FIXME CH. This should be an assertion. */
			Global.errLog(Tags.GAME,
					"The level (depth " + element
							.getLevel().depth + ") of the element being scheduled (" + element
					+ ") isn't marked as schedulable. This is a bug. Skipping this event and removing it asap.");
			return TryMoveResult.UNSCHEDULE_ME;
		}

		final boolean player = element.isPlayer();
		if (element.getAttributes().isParalyzed()) {
			assert player;
			return TryMoveResult.CONSUMED;
		}
		final IMoveResolution imr = element.getLevel().canGo(this, element, d, global.detailRNG, moption);

		switch (imr.getKind()) {
		case BUMP_ANIMATE:
			final BumpAnimateMoveResolution bamr = (BumpAnimateMoveResolution) imr;
			final IAnimateElement bumpedInto = bamr.getBumpedInto();
			if (element.getTeam().equals(bumpedInto.getTeam())) {
				if (player)
					writeInInfoPanel(global.messages.yourTeammateLikesThisCaress(), null);
				/*
				 * Because monsters should not bump into team members, tell
				 * caller it did nothing in case of monsters too.
				 */
				return TryMoveResult.NOT_CONSUMED;
			} else {
				/* Else 'element' is attacking 'bumpedInto' */
				/*
				 * This call may move 'bumpedInto' (if 'element' has a weapon of
				 * force for example).
				 */
				final IAttackSolver<T> ias = new ContactAttackSolver<T>(this, element, bumpedInto, moption);
				ias.solve();
				resolve(ias, false);
				return TryMoveResult.CONSUMED;
			}
		case BUMP_BARREL: {
			if (player) {
				final boolean keyboardAvail = isKeyboardAvailable();
				writeInInfoPanel(global.messages.youBumpIntoTheBarrel(
						((BumpBarrelMoveResolution) imr).barrelKind, keyboardAvail), null);
			}
			return TryMoveResult.NOT_CONSUMED;
		}
		case BUMP_CLOSED_DOOR: {
			if (player)
				writeInInfoPanel(global.messages.youBumpIntoTheClosedDoor(), null);
			return TryMoveResult.NOT_CONSUMED;
		}
		case BUMP_INANIMATE: {
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			final Coord src = element.toCoord();
			final boolean move = !src.equals(bimr.dest);
			if (bimr.w.ge.getInanimateKind() == InanimateKind.VANILLA) {
				if (player && bimr.message != null)
					writeInInfoPanel(bimr.message, null);
				if (move) {
					final Level<?> current = element.getLevel();
					if (current == null)
						Global.log(Tags.GAME, "Seeing a null Level during a move", true);
					else
						current.move(this, element, bimr.dest);
				}
				return TryMoveResult.NOT_CONSUMED;
			} else {
				assert !move;
				final InanimateKind ik = bimr.w.ge.getInanimateKind();
				switch (ik) {
				case ALTAR: {
					if (player) {
						final Altar altar = (Altar) bimr.w.ge.getACF();
						if (altar.isActive()) {
							final IGameMenusManager mm = getMenusManager();
							mm.openAltarMenu(element, altar);
						} else {
							writeInInfoPanel(global.messages.bumpIntoAltar(altar), null);
							return TryMoveResult.NOT_CONSUMED;
						}
					}
					/*
					 * else monster bumping into an altar, can happen as
					 * fallback of pathfinding
					 */
					return TryMoveResult.NOT_CONSUMED;
				}
				case ARCH:
					if (player)
						/* Haha you won't escape you fool */
						writeInInfoPanel(global.messages.bumpIntoArch(), null);
					return TryMoveResult.NOT_CONSUMED;
				case CHEST: {
					if (!element.isPlayer())
						/* Consume turn, yeah whatever; it is a monster */
						return TryMoveResult.CONSUMED;
					final ChestState chestState = (ChestState) bimr.w.ge.getACF();
					assert chestState != null;
					final/* @Nullable */Item item = chestState.getItem();
					final boolean wasOpened = chestState.openedByPlayer();

					final Level<?> current = element.getLevel();

					if (item != null) {
						final Coord chestc = bimr.w.ge.toCoord();
						final boolean pickedUp = pickup(element, item, chestc, false);
						if (pickedUp) {
							flyToInventory(current, chestc, item);
							bimr.w.ge.removeItemFromChest();
						}
						writeInInfoPanel(wasOpened ? global.messages.youPickup(item)
								: global.messages.slowlyOpenTheChestAndFind(item), null);
						if (!wasOpened)
							/* Opening a chest contributes to the score */
							extras.incrementScore(1);
					} else {
						writeInInfoPanel(wasOpened ? global.messages.theChestIsEmpty()
								: global.messages.slowlyOpenTheChestAndFind(item), null);
					}

					chestState.addOpenedBy(element.getTeam());
					/* Update cache */
					current.grid.set(bimr.w.getX(), bimr.w.getY(), bimr.w);
					/* Turn is consumed if the chest got opened */
					return wasOpened ? TryMoveResult.NOT_CONSUMED : TryMoveResult.CONSUMED;
				}
				case ESCAPE: {
					if (player) {
						/* We've got a winner */
						handleWinOrLose(new IWinOrLose.Win(extras.getScore()));
						return TryMoveResult.CONSUMED;
					} else
						/* Monster bumping into the arch. Weird. */
						return TryMoveResult.NOT_CONSUMED;
				}
				case FORGE: {
					if (player) {
						final Forge forge = (Forge) bimr.w.ge.getACF();
						final IGameMenusManager mm = getMenusManager();
						mm.openForgeMenu(element, forge);
					}
					/*
					 * else monster bumping into a forge, can happen as fallback
					 * of pathfinding
					 */
					return TryMoveResult.NOT_CONSUMED;
				}
				case STAIR_DOWN:
				case STAIR_UP:
					final boolean down = ik == InanimateKind.STAIR_DOWN;
					if (player) {
						final Level<?> novel = changeLevel(down, element);
						/* This call updates element's position */
						/* Should be coherent with changeLevel0 */
						final boolean put = novel.addAnimateElementAtOrFallback(element,
								down ? novel.start : novel.exit, global.detailRNG, Direction.CARDINALS,
								false);
						if (!put)
							/* Should not happen, coz checked in changeLevel0 */
							throw new IllegalStateException(
									"Cannot place player: " + element + " in new level.");
						return TryMoveResult.CONSUMED;
					} else {
						final Level<?> now = element.getLevel();
						final int destDepth = now.depth + (down ? 1 : -1);
						if (destDepth < Level.STARTING_DEPTH || Level.MAX_DEPTH < destDepth) {
							Global.errLog(Tags.GAME, "Unexpected state in " + getClass().getSimpleName()
									+ "::tryMove when about to change level");
							return TryMoveResult.NOT_CONSUMED;
						}
						final Level<T> dest = depthToLevel.get(destDepth);
						if (dest == null) {
							Global.errLog(Tags.GAME, "Unexpected state: monster " + element
									+ " is trying to get to an uncreated level!");
							return TryMoveResult.NOT_CONSUMED;
						}
						/* Location in current level */
						final Coord c = element.toCoord();
						final boolean put = dest.addAnimateElementAtOrFallback(element,
								down ? dest.start : dest.exit, global.detailRNG, Direction.OUTWARDS, false);
						if (put) {
							assert element.getLevel() == dest;
							/*
							 * Cannot use 'element's location, that has been
							 * changed by 'addAnimateElementAtOrFallback'.
							 */
							now.remove(element, false, c);
							if (Global.DEBUG)
								Global.infoLog(Tags.GAME, element + " took a stair " + (down ? "down" : "up")
										+ " (depth " + now.depth + "->" + dest.depth + ")");
							if (!isBeingScheduled(dest))
								return TryMoveResult.UNSCHEDULE_ME;
						}
						return put ? TryMoveResult.CONSUMED : TryMoveResult.NOT_CONSUMED;
					}
				case VANILLA:
					/* Should not happen, 'if' above should have been entered */
					return TryMoveResult.NOT_CONSUMED;
				}
				throw Utils.newUnmatchedISE(ik);
			}
		}
		case BUMP_INANIMATE_FILLED_RACK: {
			final BumpInanimateFilledRackMoveResolution bifrmr = (BumpInanimateFilledRackMoveResolution) imr;
			final Item item = bifrmr.wall.getItemOnRack();
			final Inventory inventory = element.getInventory();
			assert inventory != null;
			final ItemKind itemKind = item.getItemKind();
			if (item.shouldAutoPick()) {
				if (inventory.acceptAdditional(itemKind)) {
					final InventoryAddResult iar = inventory.add(item);
					bifrmr.wall.replaceItemOnRack(null);
					if (element.isPlayer()) {
						if (iar.equipped())
							writeInInfoPanel(global.messages.youEquip(item, iar.rightHand()), null);
						else
							writeInInfoPanel(global.messages.pickUpOnRack(players.size() == 1,
									element.getName(), item), null);
					}
					return TryMoveResult.CONSUMED;
				} else {
					writeInInfoPanel(global.messages.cannotPickup(itemKind, 2), null);
					return TryMoveResult.NOT_CONSUMED;
				}
			} else
				return TryMoveResult.NOT_CONSUMED;
		}
		case CAN_GO:
			final CanGoMoveResolution cgmr = (CanGoMoveResolution) imr;
			final Coord dest = cgmr.dest;
			final Level<?> current = element.getLevel();
			if (cgmr.iot != null) {
				if (cgmr.iot.isItem()) {
					final Item item = (Item) cgmr.iot;
					if (item.shouldAutoPick()) {
						final boolean done = pickup(element, item, dest, true);
						if (done) {
							final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) current.grid.map[dest.x][dest.y];
							assert stack.getOnFloor() == item;
							current.grid.set(dest.x, dest.y, stack.remove(false, false, false, true, false));
							flyToInventory(current, dest, item);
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
			if (pullOrPush)
				writeInInfoPanel(
						global.messages.youPullOrPushTheBarrels(pull ? true : false, cgmr.pullOrPush.size()),
						null);
			if (cgmr.iot == null && !cgmr.dash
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
		case CANNOT_MOVE_BARREL: {
			if (player)
				writeInInfoPanel(global.messages.youCannotPullOrPushTheBarrels(), null);
			return TryMoveResult.NOT_CONSUMED;
		}
		}
		throw Utils.newUnmatchedISE(imr.getKind());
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

		/*
		 * If it's a push, we start pushing the last barrel (the pusher will be
		 * moved afterwards).
		 * 
		 * If it's a pull, we start pulling the first barrel (the puller has
		 * been moved already)
		 */

		final int nbb = barrels.size();
		loop: for (int i = pullOrPush ? 0 : nbb - 1; pullOrPush ? i < nbb : 0 <= i;) {
			final Coord barrelc = barrels.get(i);
			if (!DungeonUtility.inLevel(current.grid.map, barrelc)) {
				Global.log(Tags.GAME, "Receiving an oob barrel coord: " + barrelc.x + "," + barrelc.y, true);
				break;
			}
			final IStackedGridElements sge = current.grid.map[barrelc.x][barrelc.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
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
					final IStackedGridElements destSGE = current.grid.map[barrelDest.x][barrelDest.y];
					if (!LevelUtils.acceptsBarrel(destSGE)) {
						Global.log(Tags.GAME,
								"Barrel destination is invalid (2): " + barrelDest.x + "," + barrelDest.y,
								true);
						break loop;
					}
					((IStackedGridElements.Stack) destSGE).setBarrelKind(stack.getBarrelKind());
					stack.setBarrelKind(null);
					i += pullOrPush ? 1 : -1;
					continue loop;
				}
			case WALL:
				Global.log(Tags.GAME, "Unexpectedly seeing a wall in a list of barrels", true);
				break loop;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
	}

	@Override
	public void resolve(IAttackSolver<T> ias, boolean putMaps) {
		final IAttacker attacker = ias.getAttacker();

		final Level<T> level = ias.getLevel();

		/* Pour 'ias' animations into {@code this} */
		pendingAnimations.addAll(ias.getAnimations());

		for (IColoredString<T> info : ias.getInfos())
			writeInInfoPanel(info);

		/* Stuff not done by solvers */
		for (IAnimateElement killed : ias.getKills()) {
			level.remove(killed, true, null);

			if (killed.isPlayer())
				extras.setKiller(killed, attacker);

			Boolean attackerIsPlayer = null;

			switch (attacker.getAttackerKind()) {
			case ANIMATE_ELEMENT:
				attackerIsPlayer = ((IAnimateElement) attacker).isPlayer();
				break;
			case BARREL:
				getAchievementsCenter().recordAchievement(Achievement.ITS_A_TRAP);
				//$FALL-THROUGH$
			case BOMB:
				/* Because only the player can plant bombs for now */
				attackerIsPlayer = true;
				break;
			case POISON:
				Global.log(Tags.GAME, "Unexpected state: seeing a POISON attacker when resolving an "
						+ ias.getClass().getSimpleName(), true);
				attackerIsPlayer = false;
				break;
			}

			assert attackerIsPlayer != null;

			if (attackerIsPlayer) {
				/* Contribute to kill list */
				/* Giving 'false': what if you just died ? */
				final IAnimateElement player = getPlayers(false).get(0);
				KillList kl = killLists.get(player);
				if (kl == null) {
					kl = new KillList();
					killLists.put(player, kl);
					/* The first kill */
					writeInInfoPanel(global.messages.firstKill(), colorCenter.getMessagesRedish());
				}
				final MKind killedKind = killed.getMonsterKind();

				kl.add(killedKind);

				/* Killing a monster contributes a point */
				extras.incrementScore(1);

				switch (killedKind) {
				case BLACK_SPIDER:
				case WHITE_SPIDER:
					getAchievementsCenter().recordAchievement(Achievement.FRODO);
					break;
				case URUK_HAI:
					getAchievementsCenter().recordAchievement(Achievement.GIMLI);
					break;
				case BLUE_BABY_DRAGON:
				case CHAOS_DOG:
				case GOBLIN:
				case GOBLIN_LEADER:
				case GOBLIN_NECROMANCER:
				case GOBLIN_NINJA:
				case GREEN_BABY_DRAGON:
				case KOBOLD:
				case MUD_GOLEM:
				case ORC:
				case ORC_SHAMAN:
				case ORC_WITCH:
				case PINK_SPIDER:
				case PLAYER:
				case RAT:
				case RAT_LEADER:
				case SKELETON:
					break;
				}
			}
		}

		for (IAttackSolver.Spatter spatter : ias.getSpatter()) {
			final int q = spatter.quantity;
			if (q == 0)
				continue;
			Direction d = spatter.d;
			if (d == null)
				d = global.detailRNG.getRandomElement(Direction.values());
			final Coord base = spatter.where;
			for (int i = 0; i < q; i++) {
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
				level.grid.increaseBloodSpatter(c.x, c.y);
			}
		}

		if (putMaps)
			putMapsForPlayers(true);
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

		assert hasVisibleMapSize(layers.bgColors);
		assert hasVisibleMapSize(layers.fow);
		assert hasVisibleMapSize(layers.symColors);

		/* Foreground map */
		map.fg.put(layers.symbols, layers.symColors);

		/* background */
		map.bg.put(null, layers.bgColors);

		map.lights.put(null, layers.lights);
		if (fow)
			map.fow.put(null, layers.fow);

		if (throwMode != null) {
			if (throwMode.redPath != null) {
				final T redc = colorCenter.getMessagesRedish();
				for (Coord red : throwMode.redPath)
					extras.setMeanColorInLayer(layers.lightsUnderFow, red, redc);
			}
			if (throwMode.greyPathEnd != null) {
				extras.setMeanColorInLayer(layers.lightsUnderFow, throwMode.greyPathEnd,
						colorCenter.getThrowEndColor());
				extras.setColorInLayer(layers.fow, throwMode.greyPathEnd, colorCenter.getTransparent());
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
		for (IAnimateElement player : players)
			putStatusPanel(player, true, true);
	}

	public abstract void notifyOfMapViewPortChange(int deltax, int deltay);

	/**
	 * Callback done when the game has ended.
	 */
	public abstract void handleWinOrLose(IWinOrLose winOrLoose);

	/**
	 * @param element
	 *            The picker
	 * @param item
	 *            The item being picked
	 * @param where
	 *            Where {@code item} is
	 * @param writePickup
	 *            Whether to write something if there's some pickup. If there's
	 *            no pickup, something is written anyway.
	 * @return Whether the item was picked
	 */
	private boolean pickup(IAnimateElement element, Item item, Coord where, boolean writePickup) {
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
				writeInInfoPanel(iar.equipped() ? global.messages.youEquip(item, iar.rightHand())
						: global.messages.youPickup(item), null);
			return true;
		} else {
			final boolean atMax = inventory.atMax(ik);
			if (player)
				/*
				 * Imprecise w.r.t. 'atMax', but will work with our current
				 * Inventory player settings.
				 */
				writeInInfoPanel(global.messages.cannotPickup(ik, atMax ? 2 : 0), null);
			return false;
		}
	}

	@Override
	public HColorCenter<T> getColorCenter() {
		return colorCenter;
	}

	/**
	 * @param liveOnly
	 *            Whether to filter away dead players.
	 * @return The current players.
	 */
	@Override
	public List<IAnimateElement> getPlayers(boolean liveOnly) {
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
				final List<IAnimateElement> result = new ArrayList<IAnimateElement>(bound - nbDead);
				for (IAnimateElement player : players) {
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
	public Global getGlobal() {
		return global;
	}

	/**
	 * @return A non-{@code null} reference if
	 *         {@link GameExtras#isInThrowMode()} holds.
	 */
	public ThrowMode getThrowMode() {
		return throwMode;
	}

	@Override
	public boolean isBeingScheduled(Level<?> level) {
		return toSchedule.contains(level);
	}

	public Save<T> toSave() {
		return new Save<T>(Global.VERSION, stable, scheduler, players, killLists, depthToLevel,
				extras.getScore(), extras.getKillers());
	}

	protected void putRightPartInStatusPanel(IAnimateElement player) {
		@SuppressWarnings("unchecked")
		final Level<T> current = (Level<T>) player.getLevel();
		if (current == null)
			return;

		final List<InRightPartElement> list = extras.getStatusRightBuffer();
		final IStackedGridElements[][] map = current.grid.map;

		/*
		 * Now collect non-monsters stuff in the player's vicinity.
		 * getPlayers(false) <- to be safe.
		 */
		final Iterator<Coord> it = new SquidIterators.CenteredSquare(SizeManager.MAP_WIDTH,
				SizeManager.MAP_HEIGHT, player.toCoord(),
				(int) Math.floor(player.getRace().getSightDistance()));
		while (it.hasNext()) {
			final Coord c = it.next();
			if (current.visibleByPlayersFOV(c) != Boolean.TRUE)
				/* Not in the FOV, or fov unavailable */
				continue;
			assert current.grid.isInGrid(c);
			if (!current.grid.isInGrid(c))
				continue;
			final IStackedGridElements sge = map[c.x][c.y];
			switch (sge.getKind()) {
			case WALL:
				/* An item on a rack maybe ? */
				final IStackedGridElements.Wall w = (IStackedGridElements.Wall) sge;
				final Item itemOnRack = w.getItemOnRack();
				if (itemOnRack != null) {
					list.add(new ItemWithCoord(itemOnRack, c));
					continue;
				}
				switch (w.ge.getInanimateKind()) {
				case ALTAR:
				case CHEST:
				case FORGE:
					list.add(w.ge.getACF());
					continue;
				case ARCH:
					list.add(new StairOrSpecialWithCoord(StairOrSpecialWithCoord.Kind.ARCH, c));
					continue;
				case ESCAPE:
					list.add(new StairOrSpecialWithCoord(StairOrSpecialWithCoord.Kind.ESCAPE, c));
					continue;
				case STAIR_DOWN:
					list.add(new StairOrSpecialWithCoord(StairOrSpecialWithCoord.Kind.STAIR_DOWN, c));
					continue;
				case STAIR_UP:
					list.add(new StairOrSpecialWithCoord(StairOrSpecialWithCoord.Kind.STAIR_UP, c));
					continue;
				case VANILLA:
					continue;
				}
				throw Utils.newUnmatchedISE(w.ge.getInanimateKind());
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				final IAnimateElement walker = stack.getWalker();
				if (walker != null && walker != player) {
					list.add(walker);
					continue;
				}
				final IAnimateElement rider = stack.getRider();
				if (rider != null && rider != player) {
					list.add(walker);
					continue;
				}
				if (stack.getTerrainKind() == AllTerrainKind.DOOR) {
					list.add(new InRightPartElement.DoorRPE(stack,
							colorCenter.toIColor(current.getBackgroundColor(c.x, c.y))));
					continue;
				}
				if (stack.getBarrelKind() != null) {
					list.add(new InRightPartElement.BarrelRPE(stack.getBarrelKind(), c));
					continue;
				}
				final ItemOrTrap onFloor = stack.getOnFloor();
				if (onFloor != null && onFloor.isItem()) {
					list.add(new ItemWithCoord((Item) onFloor, c));
					continue;
				}
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
		statusPanel.putRightPart(list);
	}

	protected LevelInput<T> buildLevelInput() {
		return new Level.LevelInput<T>(global, colorCenter, buildFreshLayers(),
				buildFreshColorArray(SizeManager.MAP_WIDTH, SizeManager.MAP_HEIGHT));
	}

	/**
	 * Rewrites outside margins to screen
	 */
	protected abstract void putMargins();

	protected abstract double getPerlinCounter();

	protected abstract void increasePerlinCounter(float delta);

	protected abstract void flyToInventory(Level<?> current, Coord src, Item item);

	public abstract void flyFromInventory(Level<?> current, Item item, Coord dst);

	/**
	 * Rewrites the requested parts of the status panel.
	 * 
	 * @param player
	 *            The player whose panel is being drawn
	 * @param playerPart
	 * @param monstersPart
	 */
	public abstract void putStatusPanel(IAnimateElement player, boolean playerPart, boolean monstersPart);

	/**
	 * This method is called during construction
	 */
	protected abstract ISquidPanel<T> buildMapPanel(MapPanels.Kind kind, int width, int height);

	/**
	 * This method is called during construction
	 */
	protected abstract void buildInfoPanel();

	protected abstract void buildPermanentInventoryPanel();

	protected abstract IStatusPanel buildStatusPanel(int width, int height);

	protected abstract IEvent buildPlayerTurnEvent(IAnimateElement player);

	protected abstract T[][] buildFreshColorArray(int width, int height);

	protected final void handleSizeManagerChange() {
		for (Level<T> scheduled : toSchedule)
			scheduled.setLayers(buildFreshLayers());

		buildAllPanels();

		/* 'true': Needed when the screen resizes itself */
		putAll(true);

		Global.infoLog("Cell size: " + sizeManager.cellHeight, null);
	}

	protected void buildAllPanels() {
		this.map = new Game.MapPanels<T>(buildMapPanel(MapPanels.Kind.BG), buildMapPanel(MapPanels.Kind.FG),
				buildMapPanel(MapPanels.Kind.LIGHTS_UNDER_FOW), buildMapPanel(MapPanels.Kind.FOW),
				buildMapPanel(MapPanels.Kind.LIGHTS));
		buildInfoPanel();
		this.statusPanel = buildStatusPanel(sizeManager.getStatusPanelHorizontalCells(),
				sizeManager.getStatusPanelVerticalCells());
		statusPanel.putPlayerPart();
		buildPermanentInventoryPanel();
	}

	/**
	 * @param player
	 * @return The new level
	 */
	private Level<?> changeLevel(boolean down, IAnimateElement player) {
		int frustration = 0;
		final int bound = 32;
		while (frustration < bound) {
			try {
				return changeLevel0(down, player);
			} catch (UnbuildableLevel e) {
				Global.infoLog(SquidTags.GENERATION, "Skipping an invalid level: " + e.getLocalizedMessage());
				frustration++;
			}
		}
		throw Utils.newLevelBuildingFailure(bound);
	}

	/**
	 * The {@link #colorCenter} {@link HColorCenter#getLevelColors()} method
	 * must be working already.
	 * 
	 * <b>The caller is in charge of calling
	 * {@link Level#addAnimateElementAtOrFallback(IAnimateElement, Coord, RNG, Direction[], boolean)}
	 * .</b>
	 * 
	 * @param down
	 * @param trigger
	 *            The player triggering the level change.
	 * @return The new level
	 * @throws UnbuildableLevel
	 */
	private Level<T> changeLevel0(boolean down, IAnimateElement trigger) throws UnbuildableLevel {
		assert trigger.isPlayer();

		@SuppressWarnings("unchecked")
		final Level<T> current = (Level<T>) trigger.getLevel();
		final int depthNow = current.depth;

		final int nextDepth = depthNow + (down ? 1 : -1);
		assert Level.STARTING_DEPTH <= nextDepth && nextDepth <= Level.MAX_DEPTH;

		colorCenter.setLevelColors(lg.getGridColors(nextDepth));

		final Level<T> next;

		final Level<T> toReschedule;
		final Level<T> existing = depthToLevel.get(nextDepth);
		if (existing == null) {
			/* Need to create a new level */
			assert down;
			final LevelInput<T> levelInput = buildLevelInput();

			next = new Level<T>(levelInput, lg, stable, global.detailRNG, nextDepth, SizeManager.MAP_WIDTH,
					SizeManager.MAP_HEIGHT);
			/* dry call */
			if (!next.addAnimateElementAtOrFallback(trigger, down ? next.start : next.exit, global.detailRNG,
					Direction.CARDINALS, true))
				throw new UnbuildableLevel("Player cannot be placed");
			toReschedule = null;
		} else {
			/* Level was existing already. Nothing to do. */
			next = existing;
			/* Holds, because the level was adjacent to 'current' */
			assert toSchedule.contains(next);

			if (down && nextDepth + 1 <= Level.MAX_DEPTH && depthToLevel.containsKey(nextDepth + 1))
				toReschedule = depthToLevel.get(nextDepth + 1);
			else if (!down && Level.STARTING_DEPTH <= depthNow - 2 && depthToLevel.containsKey(depthNow - 2))
				toReschedule = depthToLevel.get(depthNow - 2);
			else
				toReschedule = null;
		}

		if (next.needReinit())
			next.reinit(buildLevelInput(), players, stable, global.detailRNG);
		if (toReschedule != null && toReschedule.needReinit())
			toReschedule.reinit(buildLevelInput(), players, stable, global.detailRNG);

		/*
		 * So that, if the players change the zoom level, then goes back to this
		 * level; the layers get rebuilt.
		 */
		current.tini();

		final Level<T> toUnschedule;
		if (down) {
			/* Remove previous level from 'toSchedule', if any */
			if (Level.STARTING_DEPTH < depthNow) {
				toUnschedule = depthToLevel.get(depthNow - 1);
				if (toUnschedule == null)
					Global.errLog(Tags.GAME, "Unexpected state: at depth " + depthNow
							+ ", but there's no level at depth " + (depthNow - 1));
			} else
				toUnschedule = null;
		} else {
			/* Remove next level from 'toSchedule', if any */
			if (depthNow < Level.MAX_DEPTH) {
				toUnschedule = depthToLevel.get(depthNow + 1);
			} else
				toUnschedule = null;
		}

		current.remove(trigger, false,
				/* valid coz 'trigger's position hasn't been changed yet */ null);

		if (toUnschedule != null) {
			toSchedule.remove(toUnschedule);
			/*
			 * One level away from the current level, so two levels away from
			 * the next level.
			 */
			scheduler.strip(toUnschedule.getMonsters(), nextDepth);
			/* Free some memory */
			toUnschedule.tini();
		}

		writeInInfoPanel(global.messages.depth(nextDepth, extras.getScore()), null);
		final Achievement a = com.hgames.shared.achievements.Achievement.getDepthReach(nextDepth);
		if (a != null)
			ac.recordAchievement(a);

		todoAfterLevelCreation(next);
		if (toReschedule != null) {
			toSchedule.add(toReschedule);
			scheduleMonsters(toReschedule.getMonsters());
		}

		return next;
	}

	private void todoAfterLevelCreation(Level<T> level) {
		this.depthToLevel.put(level.depth, level);
		final boolean added = toSchedule.add(level);

		if (added)
			scheduleMonsters(level.getMonsters());
	}

	private void scheduleMonsters(Iterable<? extends IAnimateElement> monsters) {
		for (IAnimateElement monster : monsters) {
			if (!monster.isPlayer() && !monster.isDead())
				scheduler.schedule(new MonsterTurnEvent<T>(this, monster));
		}
	}

	private ISquidPanel<T> buildMapPanel(MapPanels.Kind k) {
		return buildMapPanel(k, sizeManager.getVisibleHorizontalCellsOfMap(),
				sizeManager.getVisibleVerticalCellsOfMap());
	}

	private Layers<T> buildFreshLayers() {
		final int width = sizeManager.getVisibleHorizontalCellsOfMap();
		final int height = sizeManager.getVisibleVerticalCellsOfMap();
		return new Layers<T>(width, height, buildFreshColorArray(width, height),
				buildFreshColorArray(width, height), buildFreshColorArray(width, height),
				buildFreshColorArray(width, height), buildFreshColorArray(width, height));
	}

	private <U> boolean hasVisibleMapSize(U[][] objs) {
		final int width = sizeManager.getVisibleHorizontalCellsOfMap();
		final int height = sizeManager.getVisibleVerticalCellsOfMap();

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

		public final AchievementsAndHighScoresCenter ac;

		public GameInput(RNG stable, Global global, Coord screenSize, int desiredMapCellSize,
				HColorCenter<T> icf, LevelGenerator lg, AchievementsAndHighScoresCenter ac) {
			this.stable = stable;
			this.global = global;
			this.screenSize = screenSize;
			this.desiredMapCellSize = desiredMapCellSize;
			this.icf = icf;
			this.lg = lg;
			this.ac = ac;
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
}
