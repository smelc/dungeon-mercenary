package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.shared.attack.ContactAttackSolver;
import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.DrawOptions;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IInanimateElement;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.gridelement.IInanimateElement.InanimateKind;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.gridelement.IStackedGridElements.TerrainKind;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryAddResult;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.ItemWithCoord;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.DepthsSeenRecorder;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.Level.Layers;
import com.hgames.shared.level.Level.LevelInput;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.move.BumpAnimateMoveResolution;
import com.hgames.shared.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.shared.move.BumpInanimateMoveResolution;
import com.hgames.shared.move.CanGoMoveResolution;
import com.hgames.shared.move.IMoveResolution;
import com.hgames.shared.panel.AbstractInfoPanel;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.persistent.Save;
import com.hgames.shared.player.KillList;
import com.hgames.shared.player.Players;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.scheduling.MonsterArrivalEvent;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.ITeam;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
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

	protected MapPanels<T> map;

	protected AbstractInfoPanel<T> infoPanel;

	protected IStatusPanel statusPanel;

	/**
	 * Members of this list can be {@link IAnimateElement#isDead() dead}.
	 */
	protected final List<IAnimateElement> players = new ArrayList<IAnimateElement>();

	protected Level<T> current;

	/**
	 * For every player, its kill list.
	 */
	protected final Map<IAnimateElement, KillList> killLists = new HashMap<IAnimateElement, KillList>();

	protected final DepthsSeenRecorder depthsSeen;

	/**
	 * @param gi
	 * @param save
	 *            Non-{@code null} if the game is loading a save.
	 * @throws UnbuildableLevel
	 */
	protected Game(GameInput<T> gi, /* @Nullable */Save save) throws UnbuildableLevel {
		super(save == null ? new Scheduler() : save.scheduler);

		if (gi.global == null || gi.icf == null || gi.lg == null)
			throw new NullPointerException();

		this.sizeManager = new SizeManager(gi.screenSize, gi.desiredMapCellSize);

		this.global = gi.global;
		this.colorCenter = gi.icf;
		this.stable = gi.stable;
		this.depthsSeen = gi.depthsSeen;

		{
			if (save == null)
				this.players.add(Players.createPlayer(IRace.DWARF, "tchoubitchou", 0, 0,
						new ITeam.Impl("player's team", false)));
			else
				this.players.addAll(save.players);

			if (this.players.isEmpty())
				throw new IllegalStateException("There must be at least one player");
		}

		if (save == null) {
			for (IAnimateElement player : players)
				scheduler.schedule(buildPlayerTurnEvent(player));
		} else {
			scheduler.reinit(this);
		}

		this.lg = gi.lg;

		if (save != null)
			killLists.putAll(save.killLists);

		/* Initialize this level */
		changeLevel(true, null, save);

		if (save == null) {
			/* Creating a fresh game */
			/*
			 * Place the players next to the arch (first level)/upward stair
			 * (next levels).
			 */
			for (IAnimateElement player : players) {
				/* This call updates 'player''s position */
				final boolean put = current.addAnimateElementAtOrFallback(player, current.start, stable);
				if (!put)
					throw new UnbuildableLevel("Cannot place player: " + player);
			}
		} else
			current.reinit(buildLevelInput(), players, save.stable);
	}

	/**
	 * This method should not be called directly for a player, call
	 * {@code GDXGame.tryMove(element, d)} instead
	 */
	@Override
	public boolean tryMove(IAnimateElement element, Direction d) {
		final IMoveResolution imr = current.canGo(global.messages, element, d, global.detailRNG);
		final boolean player = element.isPlayer();

		if (imr.getKind().isBump())
			/* To avoid doing it in many cases below */
			IAnimateElement.Util.stopCharge(element);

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
				return false;
			} else {
				/* Else 'element' is attacking 'bumpedInto' */
				/*
				 * This call may move 'bumpedInto' (if 'element' has a weapon of
				 * force for example).
				 */
				resolve(new ContactAttackSolver<T>(this, element, bumpedInto), true, false);
				putMapsForPlayers(false);
				putStatusPanel(true, true);
				return true;
			}
		case BUMP_CLOSED_DOOR: {
			if (player)
				writeInInfoPanel(global.messages.youBumpIntoTheClosedDoor(), null);
			return false;
		}
		case BUMP_INANIMATE: {
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			if (bimr.w == null || bimr.w.ge.getInanimateKind() == InanimateKind.VANILLA) {
				if (player && bimr.message != null)
					writeInInfoPanel(bimr.message, null);
				return false;
			} else {
				switch (bimr.w.ge.getInanimateKind()) {
				case ARCH:
					/* Haha you won't escape you fool */
					writeInInfoPanel(global.messages.bumpIntoArch(), null);
					return false;
				case CHEST: {
					if (!element.isPlayer())
						/* Consume turn, yeah whatever; it is a monster */
						return true;
					final ChestState chestState = bimr.w.ge.getChestState();
					assert chestState != null;
					final/* @Nullable */Item item = chestState.getItem();
					final boolean wasOpened = chestState.openedByPlayer();

					if (item != null) {
						final boolean pickedUp = pickup(element, item, bimr.w.ge.toCoord(), false);
						if (pickedUp)
							bimr.w.ge.removeItemFromChest();
						writeInInfoPanel(wasOpened ? global.messages.youPickup(item)
								: global.messages.slowlyOpenTheChestAndFind(item), null);
					} else {
						writeInInfoPanel(wasOpened ? global.messages.theChestIsEmpty()
								: global.messages.slowlyOpenTheChestAndFind(item), null);
					}

					chestState.addOpenedBy(element.getTeam());
					/* Update cache */
					current.grid.set(bimr.w.getX(), bimr.w.getY(), bimr.w);
					putMapsForPlayers(false);
					/* Turn is consumed if the chest got opened */
					return !wasOpened;
				}
				case ESCAPE: {
					/* We've got a winner */
					handleWinning();
					return true;
				}
				case STAIR_DOWN:
				case STAIR_UP:
					if (player) {
						final boolean down = bimr.w.ge.getInanimateKind() == InanimateKind.STAIR_DOWN;
						changeLevel(down, element, null);
						/* This call updates element's position */
						final boolean put = current.addAnimateElementAtOrFallback(element,
								down ? current.start : current.exit, global.detailRNG);
						if (!put)
							throw new IllegalStateException("Cannot place player: " + element);
						putMapsForPlayers(true);
						return true;
					} else
						return false;
				case VANILLA:
					/* Should not happen, 'if' above should have been entered */
					return false;
				}
				throw Utils.newUnmatchedISE(bimr.w.ge.getInanimateKind());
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
					putMapsForPlayers(false);
					return true;
				} else {
					writeInInfoPanel(global.messages.cannotPickup(itemKind, 2), null);
					return false;
				}
			} else
				return false;
		}
		case CAN_GO:
			final CanGoMoveResolution cgmr = (CanGoMoveResolution) imr;
			final Coord dest = element.toCoord().translate(d);
			if (cgmr.iot != null) {
				if (cgmr.iot.isItem()) {
					final Item item = (Item) cgmr.iot;
					if (item.shouldAutoPick()) {
						final boolean done = pickup(element, item, dest, true);
						if (done) {
							final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) current.grid
									.getMap()[dest.x][dest.y];
							assert stack.getOnFloor() == item;
							current.grid.set(dest.x, dest.y, stack.remove(false, false, false, true, false));
						}
					}
				} else {
					assert cgmr.iot.isTrap();
					throw Utils.newImplementMeISE();
				}
			}
			current.move(this, element, dest);
			/* Do not try to be smart, it'll bite you back */
			/* This call updates the FOV of players */
			putMapsForPlayers(true);
			putStatusPanel(true, true);
			return true;
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	@Override
	public void resolve(IAttackSolver<T> ias, boolean solve, boolean putMaps) {
		final IAttacker attacker = ias.getAttacker();

		if (solve)
			ias.solve();

		/* Pour 'ias' animations into {@code this} */
		pendingAnimations.addAll(ias.getAnimations());

		for (IColoredString<T> info : ias.getInfos())
			writeInInfoPanel(info);

		/* Stuff not done by solvers */
		for (IAnimateElement killed : ias.getKills()) {
			current.killedJustNow(killed);

			@SuppressWarnings("unused")
			boolean firstKill = false;

			Boolean contribute2KL = null;

			switch (attacker.getAttackerKind()) {
			case ANIMATE_ELEMENT:
				contribute2KL = ((IAnimateElement) attacker).isPlayer();
				break;
			case BOMB:
				/* Because only the player can plant bombs for now */
				contribute2KL = true;
				break;
			}

			assert contribute2KL != null;

			if (contribute2KL) {
				/* Contribute to kill list */
				/* Giving 'false': what if you just died ? */
				final IAnimateElement player = getPlayers(false).get(0);
				KillList kl = killLists.get(player);
				if (kl == null) {
					kl = new KillList();
					killLists.put(player, kl);
					/* The first kill */
					writeInInfoPanel(global.messages.firstKill(), colorCenter.getMessagesRedish());
					firstKill = true;
				}
				kl.add(killed.getMonsterKind());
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
				current.grid.increaseBloodSpatter(c.x, c.y);
			}
		}

		if (solve && putMaps)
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
		final Level.Layers<T> layers = current.getLayersToDrawFor(global, opts);

		// if (Global.DEBUG) {
		// System.out.println("Displaying:");
		// System.out.println(Grids.printc(layers.symbols));
		// }

		final int width = sizeManager.getVisibleHorizontalCellsOfMap();
		final int height = sizeManager.getVisibleVerticalCellsOfMap();

		assert hasVisibleMapSize(layers.bgColors);
		assert hasVisibleMapSize(layers.fow);
		assert hasVisibleMapSize(layers.symColors);

		/* Foreground map */
		map.fg.put(layers.symbols, layers.symColors);

		final T transparent = colorCenter.getTransparent();

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {

				final T lt = layers.lights[x][y];
				map.lights.put(x, y, lt == null ? transparent : lt);

				/* fog of war */
				if (fow)
					map.fow.put(x, y, layers.fow[x][y]);

				final T ltuf = layers.lightsUnderFow[x][y];
				map.lightsUnderFow.put(x, y, ltuf == null ? transparent : ltuf);

				/* background */
				map.bg.put(x, y, layers.bgColors[x][y]);
			}
		}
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
		infoPanel.put();
		putStatusPanel(true, true);
	}

	/**
	 * Callback done when players lost.
	 */
	public abstract void handleLoosing();

	/**
	 * Callback done when players win.
	 */
	public abstract void handleWinning();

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
		} else if (item.getItemKind() == Item.ItemKind.RUNIC) {
			if (player && !element.getInventory().getEligibleToRunicsItems().isEmpty()) {
				/* Open a menu to propose to apply the runic */
				getMenusManager().openFirstRunicsMenu(element, (IRunic) item, where);
			}
			/* Pickup will be done later */
			return false;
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
			final List<IAnimateElement> result = new ArrayList<IAnimateElement>();
			for (IAnimateElement player : players) {
				if (!player.isDead())
					result.add(player);
			}
			return result;
		} else {
			return Collections.unmodifiableList(players);
		}
	}

	/**
	 * @param c
	 * @return The coordinate corresponding to {@code c}, according to the
	 *         portion of the map being shown now. The returned coordinate is
	 *         valid w.r.t {@link #map}.
	 * 
	 *         <p>
	 *         Or {@code null} if unavailable.
	 *         <p>
	 */
	public/* @Nullable */Coord absoluteToSquidMapViewPort(Coord c) {
		return current == null ? null : current.absoluteToSquidMapViewPort(c);
	}

	/**
	 * @return The generator to generate levels.
	 */
	public final LevelGenerator getLevelGenerator() {
		return lg;
	}

	@Override
	public final/* @Nullable */Level<?> getCurrentLevel() {
		return current;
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

	public/* @Nullable */KillList getKillList() {
		return killLists.isEmpty() ? null : killLists.values().iterator().next();
	}

	public boolean isLost() {
		for (IAnimateElement player : players) {
			if (!player.isDead())
				return false;
		}
		return true;
	}

	public Save toSave() {
		return new Save(Global.VERSION, stable, scheduler, players, current, killLists, depthsSeen);
	}

	/**
	 * Things to do before the turn of player {@code ae}
	 * 
	 * @param ae
	 */
	protected void prePlayerTurn(IAnimateElement ae) {
		/*
		 * We need to update's the status panel of 'ae' to display the health of
		 * monsters that entered its FOV.
		 */

		if (current == null)
			return;

		putStatusPanel(true, true);
		apply(new RenderingNeeds(false, false, true, false));

		final boolean monochromatic = ae.getAttributes().hasEffect(TemporaryEffectKind.MONOCHROMATISM);

		/*
		 * We tick the player's turn before its turn, like monsters (see
		 * MonsterTurnEvent)
		 */
		final boolean change = IAnimateElement.Util.tickTurn(ae);
		if (change) {
			if (ae.isDead()) {
				writeInInfoPanel(global.messages.theFooDiesOfPoisoning(ae), colorCenter.getMessagesRedish());
				if (current != null)
					current.killedJustNow(ae);
			}
			if (monochromatic && !ae.getAttributes().hasEffect(TemporaryEffectKind.MONOCHROMATISM)) {
				/* Monochromatism went OFF */
				setColorFilter(null);
			}
			apply(new RenderingNeeds(false, false, /* in doubt */true, true));
		}

		if (ae.getAttributes().isParalyzed()) {
			scheduler.popAndReschedulePlayerTurn();
			try {
				/* So that the player can see the monsters' turns */
				Thread.sleep(250);
			} catch (InterruptedException e) {
				/* Ignore */
			}
		}
	}

	protected void putRightPartInStatusPanel() {
		statusPanel.clearRightPart();

		final int depth = current.getDepth();

		final Set<IAnimateElement> monsters = current.getMonstersSeensByPlayers();
		final List<InRightPartElement> list;
		{
			list = new ArrayList<InRightPartElement>(monsters.size());
			for (IAnimateElement monster : monsters) {
				if (monster.getAttributes().discovered)
					list.add(monster);
				/* else do not add undiscovered monsters! */
			}
		}
		final IStackedGridElements[][] map = current.grid.getMap();

		/*
		 * Now collect non-monsters stuff in the player's vicinity.
		 * getPlayers(false) <- to be safe.
		 */
		final Iterator<Coord> it = new SquidIterators.Square(SizeManager.MAP_WIDTH, SizeManager.MAP_HEIGHT,
				getPlayers(false).get(0).toCoord(), 2);
		while (it.hasNext()) {
			final Coord c = it.next();
			if (current.visibleByPlayers(c) != Boolean.TRUE)
				/* Not in the FOV, or fov unavailable */
				continue;
			assert current.grid.isInGrid(c);
			if (!current.grid.isInGrid(c))
				continue;
			final IStackedGridElements sge = map[c.x][c.y];
			if (sge.isWall()) {
				/* An item on a rack maybe ? */
				final IStackedGridElements.Wall w = (IStackedGridElements.Wall) sge;
				final Item itemOnRack = w.getItemOnRack();
				if (itemOnRack != null) {
					list.add(new ItemWithCoord(itemOnRack, c));
					continue;
				}
				switch (w.ge.getInanimateKind()) {
				case ARCH:
					list.add(new StairOrSpecialWithCoord(StairOrSpecialWithCoord.Kind.ARCH, c));
					continue;
				case CHEST:
					list.add(new IInanimateElement.Impl.ChestStateWithCoord(w.ge.getChestState(), c));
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
			} else {
				final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
				if (stack.getWalker() != null || stack.getRider() != null)
					/*
					 * If there's any item, there's a monster sitting on it, so
					 * not showing it
					 */
					continue;
				final ItemOrTrap onFloor = stack.getOnFloor();
				if (onFloor != null && onFloor.isItem()) {
					list.add(new ItemWithCoord((Item) onFloor, c));
					continue;
				}
				/*
				 * Switching on the depth, because it is kinda annoying to
				 * display doors. So it's really only to explain to newcomers,
				 * hence restricted to depth 1.
				 */
				if (stack.getTerrainKind() == TerrainKind.DOOR && depth == 1) {
					list.add(new InRightPartElement.DoorRPE(stack,
							colorCenter.toIColor(current.getBackgroundColor(c.x, c.y))));
					continue;
				}
			}
		}
		statusPanel.putRightPart(list);
	}

	protected LevelInput<T> buildLevelInput() {
		return new Level.LevelInput<T>(colorCenter, buildFreshLayers(),
				buildFreshColorArray(SizeManager.MAP_WIDTH, SizeManager.MAP_HEIGHT));
	}

	/**
	 * Rewrites outside margins to screen
	 */
	protected abstract void putMargins();

	/**
	 * Rewrites the requested parts of the status panel.
	 * 
	 * @param playerPart
	 * @param monstersPart
	 */
	public abstract void putStatusPanel(boolean playerPart, boolean monstersPart);

	protected final ISquidPanel<T> buildMapPanel(MapPanels.Kind k) {
		return buildMapPanel(k, sizeManager.getVisibleHorizontalCellsOfMap(),
				sizeManager.getVisibleVerticalCellsOfMap());
	}

	/**
	 * This method is called during construction
	 */
	protected abstract ISquidPanel<T> buildMapPanel(MapPanels.Kind kind, int width, int height);

	/**
	 * This method is called during construction
	 * 
	 * @param width
	 *            The number of horizontal cells that the panel must have.
	 * @param height
	 *            The number of vertical cells that the panel must have.
	 */
	protected abstract AbstractInfoPanel<T> buildInfoPanel(int width, int height, int cellWidth,
			int cellHeight);

	protected abstract IStatusPanel buildStatusPanel(int width, int height);

	protected abstract IEvent buildPlayerTurnEvent(IAnimateElement player);

	protected abstract T[][] buildFreshColorArray(int width, int height);

	protected final void handleSizeManagerChange() {
		current.setLayers(buildFreshLayers());

		buildAllPanels();

		/* 'true': Needed when the screen resizes itself */
		putAll(true);

		writeInInfoPanel(global.messages.cellSize(sizeManager.cellHeight), null);
	}

	protected void buildAllPanels() {
		this.map = new Game.MapPanels<T>(buildMapPanel(MapPanels.Kind.BG), buildMapPanel(MapPanels.Kind.FG),
				buildMapPanel(MapPanels.Kind.LIGHTS_UNDER_FOW), buildMapPanel(MapPanels.Kind.FOW),
				buildMapPanel(MapPanels.Kind.LIGHTS));

		final AbstractInfoPanel<T> existing = this.infoPanel;

		this.infoPanel = buildInfoPanel(sizeManager.getInfoPanelHorizontalCells(false),
				sizeManager.getInfoPanelVerticallCells(false), sizeManager.getInfoPanelCellWidth(),
				sizeManager.getInfoPanelCellHeight());
		if (existing != null) {
			/* Do not lose previous content */
			this.infoPanel.copyFrom(existing);
		}

		this.statusPanel = buildStatusPanel(sizeManager.getStatusPanelHorizontalCells(),
				sizeManager.getStatusPanelVerticalCells());
		statusPanel.putPlayerPart();
		putRightPartInStatusPanel();
	}

	private void changeLevel(boolean down, /* @Nullable */IAnimateElement trigger, /* @Nullable */Save save) {
		int frustration = 0;
		final int bound = 32;
		while (frustration < bound) {
			try {
				changeLevel0(down, trigger, save);
				return;
			} catch (UnbuildableLevel e) {
				Global.log(SquidTags.GENERATION, "Skipping an invalid level: " + e.getLocalizedMessage());
				frustration++;
			}
		}
		throw Utils.newLevelBuildingFailure(bound);
	}

	/**
	 * The {@link #colorCenter} {@link HColorCenter#getLevelColors()} method
	 * must be working already.
	 * 
	 * @param down
	 * @param trigger
	 *            The player triggering the level change, or {@code null} if
	 *            none.
	 * @param save
	 *            Non-{@code null} if the game is loading a save.
	 * @throws UnbuildableLevel
	 */
	@SuppressWarnings("unchecked")
	private void changeLevel0(boolean down, /* @Nullable */IAnimateElement trigger, /* @Nullable */Save save)
			throws UnbuildableLevel {
		final int depth;
		if (current == null)
			depth = save == null ? Level.STARTING_DEPTH : save.current.getDepth();
		else
			depth = current.getDepth() + (down ? 1 : -1);
		assert Level.STARTING_DEPTH <= depth && depth <= Level.MAX_DEPTH;

		/* Must be computed before 'scheduler.changeLevel()' below */
		final List<IEvent> monstersArrivals;
		if (trigger == null || save != null)
			monstersArrivals = Collections.emptyList();
		else {
			monstersArrivals = Utils.newArrayListWithCapacity(8);
			for (Scheduler.Bucket b : scheduler) {
				for (IEvent e : b.events) {
					if (e.isMonsterTurn()) {
						final MonsterTurnEvent<T> mte = (MonsterTurnEvent<T>) e;
						final MonsterAIState mas = (MonsterAIState) mte.monster.getAIState();
						/* Where is the player going ? */
						final Coord toReach = down ? current.exit : current.start;
						if (mas != null && mas.getHunted() != null && trigger.equals(mas.getHunted())
								&& toReach != null) {
							final int delay = mte.monster.getRace().getDelay()
									* (int) Math.ceil(mte.monster.toCoord().distance(toReach));
							/* Make the monster follow */
							monstersArrivals.add(new MonsterArrivalEvent<T>(this, delay, mte.monster, down));
						}
					}
				}
			}
		}

		colorCenter.setLevelColors(lg.getGridColors(depth));

		final boolean novel = depthsSeen.wouldBeNovel(depth);

		/*
		 * If 'save' is there, we should not write to the info panel, that
		 * wasn't created yet
		 */

		if (depth != Level.STARTING_DEPTH && !novel && save == null)
			writeInInfoPanel(global.messages.youLooseYourWayAlongTheStairs(), null);

		if (depth != Level.STARTING_DEPTH && save == null)
			writeInInfoPanel(global.messages.depth(depth), null);

		final LevelInput<T> levelInput = buildLevelInput();

		this.current = save == null ? new Level<T>(levelInput, lg, stable, global.detailRNG, depth,
				SizeManager.MAP_WIDTH, SizeManager.MAP_HEIGHT) : (Level<T>) save.current;

		/*
		 * Do it after constructing the Level so that 'depthsSeen' is in a
		 * correct state from Level's constructor.
		 */
		depthsSeen.add(depth);

		if (save == null) {
			/* Strip the scheduler */
			scheduler.changeLevel();

			/* Fill it with the new monsters */
			for (IAnimateElement monster : current.getMonsters()) {
				assert !monster.isDead();
				scheduler.schedule(new MonsterTurnEvent<T>(this, monster));
			}

			/* And don't forget the ones chasing the player */
			scheduler.scheduleAll(monstersArrivals);
		}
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
		public final DepthsSeenRecorder depthsSeen;

		public GameInput(RNG stable, Global global, Coord screenSize, int desiredMapCellSize,
				HColorCenter<T> icf, LevelGenerator lg, DepthsSeenRecorder depthsSeen) {
			this.stable = stable;
			this.global = global;
			this.screenSize = screenSize;
			this.desiredMapCellSize = desiredMapCellSize;
			this.icf = icf;
			this.lg = lg;
			this.depthsSeen = depthsSeen;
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
