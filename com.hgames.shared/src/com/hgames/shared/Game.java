package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

import com.hgames.shared.attack.ContactAttackSolver;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IGridElement;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.Level.Layers;
import com.hgames.shared.level.Level.LevelInput;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.mouse.IMouseListener;
import com.hgames.shared.move.BumpAnimateMoveResolution;
import com.hgames.shared.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.shared.move.BumpInanimateMoveResolution;
import com.hgames.shared.move.IMoveResolution;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.player.KillList;
import com.hgames.shared.player.Players;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.ITeam;

/**
 * The part of the game that doesn't depend on the UI.
 * 
 * @author Clément Hurlin
 */
public abstract class Game<T> implements IGame<T> {

	protected final String title;

	protected SizeManager sizeManager;

	protected final HColorCenter<T> colorCenter;

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final RNG rng;

	/** The RNG that doesn't matter for stability. */
	protected final RNG detail;

	protected final Scheduler scheduler = new Scheduler();

	protected final LevelGenerator lg;

	protected MapPanels<T> map;

	protected final LinkedList<IMouseListener> mouseListenersStack;

	protected final Map<IMouseListener, Object> mouseListenerToConcrete;

	protected InfoPanel<T> infoPanel;

	protected IStatusPanel statusPanel;

	protected final List<Level<T>> levels = new ArrayList<Level<T>>();

	/**
	 * The players. For the moment, they all belong to {@link #thisTeam}, but
	 * this may change in the future (players VS players). Members of this list
	 * are mutable. Members of this list can be {@link IAnimateElement#isDead()
	 * dead}.
	 */
	protected final List<IAnimateElement> players = new ArrayList<IAnimateElement>();

	/** The member of {@link #levels} currently being displayed */
	protected Level<T> current;

	/**
	 * The team of the players of this instance. In players VS players, there
	 * can be multiple teams of players.
	 */
	protected final ITeam thisTeam;

	protected final Global global;

	/**
	 * For every player, its kill list.
	 */
	protected final Map<IAnimateElement, KillList> killLists = new HashMap<IAnimateElement, KillList>();

	protected Game(GameInput<T> gi) {
		this.title = gi.title;
		if (gi.global == null || gi.icf == null || gi.lg == null)
			throw new NullPointerException();

		this.sizeManager = new SizeManager(gi.screenSize, gi.desiredMapCellSize);

		this.global = gi.global;
		this.colorCenter = gi.icf;
		this.lg = gi.lg;

		this.rng = new RNG();
		this.detail = new RNG();

		this.current = generateDeeperLevel();

		this.mouseListenersStack = new LinkedList<IMouseListener>();
		this.mouseListenerToConcrete = new IdentityHashMap<IMouseListener, Object>();

		this.thisTeam = new ITeam.Impl("player's team", false);

		for (IPlayerInput playerInput : gi.players) {
			final IAnimateElement player = Players
					.createPlayer(playerInput, Constants.AT, 0, 0, 30, thisTeam);
			this.players.add(player);
		}

		/* This call requires the players to be created */
		buildAllPanels();

		if (gi.players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		{
			final Coord arch = this.current.getStartingArch();

			for (IAnimateElement player : players) {
				final Coord p = this.current.placePlayer(arch.x, arch.y - 1);
				player.setXY(p.x, p.y);
				this.current.setWalking(player);
			}
		}
	}

	@Override
	public boolean tryMove(IAnimateElement element, Direction d) {
		final IMoveResolution imr = current.canGo(global.messages, element, d, detail);
		final boolean player = element.isPlayer();
		switch (imr.getKind()) {
		case BUMP_ANIMATE:
			if (element.isPlayer()) {
				final BumpAnimateMoveResolution bamr = (BumpAnimateMoveResolution) imr;
				final IAnimateElement bumpedInto = bamr.getBumpedInto();
				if (element.getTeam().equals(bumpedInto.getTeam())) {
					writeInInfoPanel(global.messages.yourTeammateLikesThisCaress(), null);
					return false;
				} else {
					/* Else 'element' is attacking 'bumpedInto' */
					solve(element, bumpedInto);
					return true;
				}
			} else {
				final BumpAnimateMoveResolution bamv = (BumpAnimateMoveResolution) imr;
				final IAnimateElement other = bamv.getBumpedInto();
				if (element.getTeam().equals(other.getTeam()))
					/*
					 * Because monsters should not bump into team members, tell
					 * caller it did nothing.
					 */
					return false;
				else {
					solve(element, other);
					putStatusPanel(true, false);
					return true;
				}
			}
		case BUMP_INANIMATE:
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			final String msg = bimr.getMessage();
			if (msg != null && player)
				writeInInfoPanel(msg, null);
			return false;
		case BUMP_INANIMATE_FILLED_RACK:
			final BumpInanimateFilledRackMoveResolution bifrmr = (BumpInanimateFilledRackMoveResolution) imr;
			final Item item = bifrmr.wall.getItemOnRack();
			final Inventory inventory = element.getInventory();
			if (inventory != null) {
				if (inventory.acceptAdditional(item.getItemKind())) {
					final boolean weapon = item.getItemKind() == Item.Kind.WEAPON;
					final boolean autoPickup = inventory.isFirstHandFree() || inventory.isSecondHandFree();
					final boolean rightHand = inventory.isFirstHandFree();
					inventory.add(item);
					bifrmr.wall.replaceItemOnRack(null);
					final Coord rack = element.toCoord().translate(d);
					current.getGrid().updateCharMap(rack.x, rack.y);
					if (element.isPlayer()) {
						writeInInfoPanel(
								global.messages.pickUpOnRack(players.size() == 1, element.getName(), item),
								null);
						if (weapon && autoPickup)
							writeInInfoPanel(global.messages.youWield((IWeapon) item, rightHand), null);
					}
					return true;
				} else {
					writeInInfoPanel(global.messages.inventoryIsFull(), null);
					return false;
				}
			} else
				return false;
		case CAN_GO:
			// final Coord before = element.toCoord();
			current.move(element, d, map.fg);
			/*
			 * The smart version is commented, because it is troublesome to
			 * debug.
			 */
			// if (player)
			putMaps(true);
			// else {
			// /* Reput maps iff, was or is, in FOV of a player */
			// Boolean visible = current.visibleByPlayers(element.toCoord());
			// if (visible == null || visible)
			// /* Is visible now. false: do not update fov. */
			// putMaps(false);
			// else {
			// visible = current.visibleByPlayers(before);
			// if (visible == null || visible)
			// /* Was visible before. false: do not update fov. */
			// putMaps(false);
			// }
			// }
			return true;
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	/**
	 * @param path
	 * @param color
	 *            The color with which to highlight or {@code null} to generate
	 *            a random transparent color.
	 */
	@Override
	public void highlight(final Coord[] path, T color) {
		final T cl = color == null ? colorCenter.get(rng.nextInt(256), rng.nextInt(256), rng.nextInt(256),
				150) : color;
		if (path.length == 0)
			return;

		for (Coord c : path)
			Game.this.map.fow.put(c.x, c.y, cl);
	}

	@Override
	public void putMaps(boolean fow) {
		final Level.Layers<T> layers = current.getLayersToDrawFor(global, this.players);

		// if (Global.DEBUG) {
		// System.out.println("Displaying:");
		// System.out.println(Grids.printc(layers.symbols));
		// }

		final int width = sizeManager.getVisibleHorizontalCellsOfMap();
		final int height = sizeManager.getVisibleVerticallCellsOfMap();

		assert hasMapSize(layers.bgColors);
		assert hasMapSize(layers.fow);
		assert hasMapSize(layers.symColors);

		/* Foreground map */
		map.fg.put(layers.symbols, layers.symColors);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {

				/* fog of war */
				if (fow)
					map.fow.put(x, y, layers.fow[x][y]);
				/* background */
				map.bg.put(x, y, layers.bgColors[x][y]);
			}
		}
	}

	/**
	 * Reputs all graphics components (except margins).
	 */
	public void putAll() {
		putMaps(true);
		putInfoPanel();
		putStatusPanel(true, true);
	}

	@Override
	public HColorCenter<T> getColorCenter() {
		return colorCenter;
	}

	/* We don't care if it's a view or a copy. Documentation doesn't specify it. */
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
	 * @return The generator to generate levels.
	 */
	public final LevelGenerator getLevelGenerator() {
		return lg;
	}

	@Override
	public final @Nullable Level<?> getCurrentLevel() {
		return current;
	}

	@Override
	public RNG getStableRNG() {
		return rng;
	}

	@Override
	public RNG getDetailRNG() {
		return detail;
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

		putMonstersPartInStatusPanel();
	}

	protected void putMonstersPartInStatusPanel() {
		final List<IGridElement> seens = current.getSeensByPlayers();
		final List<IAnimateElement> toShowInStatusPanel = new ArrayList<IAnimateElement>(16);
		final int bound = seens.size();
		for (int i = 0; i < bound; i++) {
			final IGridElement ge = seens.get(i);
			if (ge.isDead() || !(ge instanceof IAnimateElement))
				continue;
			toShowInStatusPanel.add((IAnimateElement) ge);
		}
		statusPanel.clearMonsters();
		statusPanel.putMonsters(toShowInStatusPanel);
	}

	protected Level<T> generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level<T> l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final Level.LevelInput<T> levelInput = buildLevelInput();

		final int depth = maxDepth + 1;

		preChangeLevel(maxDepth, depth);

		final Level<T> novel = new Level<T>(levelInput, lg, rng, detail, depth, SizeManager.MAP_WIDTH,
				SizeManager.MAP_HEIGHT);
		levels.add(novel);

		return novel;
	}

	protected LevelInput<T> buildLevelInput() {
		final int width = sizeManager.getVisibleHorizontalCellsOfMap();
		final int height = sizeManager.getVisibleVerticallCellsOfMap();
		return new Level.LevelInput<T>(colorCenter, buildFreshLayers(width, height), buildFreshColorArray(
				SizeManager.MAP_WIDTH, SizeManager.MAP_HEIGHT));
	}

	protected void initScheduler() {
		for (IAnimateElement player : players)
			scheduler.schedule(buildPlayerTurnEvent(player));

		for (IAnimateElement monster : current.getMonsters())
			scheduler.schedule(new MonsterTurnEvent(this, monster));
	}

	/**
	 * Rewrites the info panel to screen.
	 */
	protected abstract void putInfoPanel();

	/**
	 * Rewrites the requested parts of the status panel.
	 * 
	 * @param playerPart
	 * @param monstersPart
	 */
	protected abstract void putStatusPanel(boolean playerPart, boolean monstersPart);

	/**
	 * Callback done when the level changes from depth {@code previous} to
	 * {@code next}.
	 * 
	 * @param previous
	 * @param next
	 */
	protected void preChangeLevel(int previous, int next) {
		colorCenter.setGridColors(new GreyCastleGridColors());
	}

	protected void clearMouseListenersStack() {
		while (!mouseListenersStack.isEmpty())
			popMouseListener();
	}

	protected Object pushMouseListener(IMouseListener iml) {
		for (IMouseListener already : mouseListenersStack)
			already.setListening(false);
		final Object res = pushMouseListener0(iml);
		iml.setListening(true);
		mouseListenersStack.addLast(iml);
		/* Remember how to notify UI-dependent code */
		final Object prev = mouseListenerToConcrete.put(iml, res);
		assert prev == null;
		return res;
	}

	protected void popMouseListener() {
		if (mouseListenersStack.isEmpty()) {
			System.err.println("Popping a mouse listener, but there are none");
			return;
		}

		final IMouseListener last = mouseListenersStack.removeLast();
		/* Defense */
		last.setListening(false);
		final Object delegator = mouseListenerToConcrete.remove(last);
		if (!mouseListenersStack.isEmpty())
			/* Activate previous one */
			mouseListenersStack.getLast().setListening(true);

		if (delegator == null) {
			System.err.println("Popping a mouse listener, but it has no delegator");
			return;
		}

		/* Notify UI-dependent code */
		popMouseListener0(delegator);
	}

	protected final ISquidPanel<T> buildMapPanel(MapPanels.Kind k) {
		return buildMapPanel(k, sizeManager.getVisibleHorizontalCellsOfMap(),
				sizeManager.getVisibleVerticallCellsOfMap());
	}

	/**
	 * This method is called during construction
	 */
	protected abstract ISquidPanel<T> buildMapPanel(MapPanels.Kind kind, int width, int height);

	/**
	 * This method is called during construction
	 */
	protected abstract InfoPanel<T> buildInfoPanel(int width, int height);

	protected abstract IStatusPanel buildStatusPanel(int width, int height);

	/**
	 * This method should NOT be called directly. Use
	 * {@link #pushMouseListener(IMouseListener)} instead.
	 * 
	 * @param iml
	 * @return The concrete listeners that the UI-part builds to respond to
	 *         {@code iml}. Given to {@link #popMouseListener0(Object)} when
	 *         {@code iml} is popped.
	 */
	protected abstract Object pushMouseListener0(IMouseListener iml);

	/**
	 * This method should NOT be called directly. Use
	 * {@link #popMouseListener()} instead.
	 */
	protected abstract void popMouseListener0(Object concrete);

	protected abstract IEvent buildPlayerTurnEvent(IAnimateElement player);

	/**
	 * @param bottomLeft
	 *            The margin's bottom left location (in pixels).
	 * @param width
	 *            The margin's width (in pixels).
	 * @param height
	 *            The margin's height (in pixels).
	 */
	protected abstract void drawMargin(Coord bottomLeft, int width, int height);

	protected abstract T[][] buildFreshColorArray(int width, int height);

	protected void solve(IAnimateElement attacker, IAnimateElement attacked) {
		final ContactAttackSolver cas = new ContactAttackSolver(this, attacker, attacked);
		cas.solve();
		if (attacked.isDead()) {
			if (!attacked.isPlayer()) {
				current.monsterKilledJustNow(attacked);
				if (attacker.isPlayer())
					writeInInfoPanel(global.messages.youKill(attacked.getMonsterKind()), null);
			}
			if (attacker.isPlayer()) {
				/* Contribute to kill list */
				KillList kl = killLists.get(attacker);
				if (kl == null) {
					kl = new KillList();
					killLists.put(attacker, kl);
					/* The first kill */
					writeInInfoPanel(global.messages.firstKill(), colorCenter.get(207, 56, 56));
				}
				kl.add(attacked.getMonsterKind());
			}
		}
		final int bloodSpatter = cas.getBloodSpatter();
		if (bloodSpatter == 0)
			return;
		Direction direction = null;
		final Coord attackerCoord = attacker.toCoord();
		final Coord attackedCoord = attacked.toCoord();
		for (Direction d : Direction.values()) {
			if (attackedCoord.translate(d).equals(attackerCoord)) {
				direction = d.opposite();
				break;
			}
		}
		if (direction == null)
			/* Weird, but let's not crash */
			return;
		final Grid grid = current.getGrid();
		for (int i = 0; i < bloodSpatter; i++) {
			Direction d = null;
			switch (detail.nextInt(3)) {
			case 0:
				d = direction;
				break;
			case 1:
				d = direction.clockwise();
				break;
			case 2:
				d = direction.counterClockwise();
				break;
			}
			if (d == null) {
				/* Should not happen */
				assert false;
				continue;
			}
			final Coord c = attackedCoord.translate(d);
			grid.increaseBloodSpatter(c.x, c.y);
		}
	}

	protected final void handleSizeManagerChange() {
		current.setLayers(buildFreshLayers(sizeManager.getVisibleHorizontalCellsOfMap(),
				sizeManager.getVisibleVerticallCellsOfMap()));

		buildAllPanels();

		putAll();

		writeInInfoPanel(global.messages.cellSize(sizeManager.cellHeight), null);
	}

	private Layers<T> buildFreshLayers(int width, int height) {
		return new Layers<T>(width, height, buildFreshColorArray(width, height), buildFreshColorArray(width,
				height), buildFreshColorArray(width, height));
	}

	private <U> boolean hasMapSize(U[][] objs) {
		final int width = sizeManager.getVisibleHorizontalCellsOfMap();
		final int height = sizeManager.getVisibleVerticallCellsOfMap();

		if (objs.length != width)
			return false;
		return objs[0].length == height;
	}

	private void buildAllPanels() {
		final int infoPanelHeight = sizeManager.getInfoPanelCellsHeight();

		this.map = new Game.MapPanels<T>(buildMapPanel(MapPanels.Kind.BG), buildMapPanel(MapPanels.Kind.FG),
				buildMapPanel(MapPanels.Kind.LIGHTS), buildMapPanel(MapPanels.Kind.FOW));

		final InfoPanel<T> existing = this.infoPanel;

		this.infoPanel = buildInfoPanel(sizeManager.getVisibleHorizontalCellsOfMap(), infoPanelHeight);
		if (existing != null) {
			/* Do not lose previous content */
			this.infoPanel.copyFrom(existing);
		}

		this.statusPanel = buildStatusPanel(sizeManager.getStatusPanelCellsWidth(),
				sizeManager.getStatusPanelCellsHeight());
	}

	/**
	 * A dumb container
	 * 
	 * @author Clément Hurlin
	 * @param <T>
	 */
	public static class GameInput<T> {

		public final String title;
		public final Global global;
		/** The total size of the screen, in pixels */
		public final Coord screenSize;
		/** The size of cells */
		public final int desiredMapCellSize;
		public final HColorCenter<T> icf;
		public final LevelGenerator lg;
		public final List<IPlayerInput> players;

		public GameInput(String title, Global global, Coord screenSize, int desiredMapCellSize,
				HColorCenter<T> icf, LevelGenerator lg, List<IPlayerInput> players) {
			this.title = title;
			this.global = global;
			this.screenSize = screenSize;
			this.desiredMapCellSize = desiredMapCellSize;
			this.icf = icf;
			this.lg = lg;
			this.players = players;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class MapPanels<T> {

		/** The panel for the background (colors) */
		protected final ISquidPanel<T> bg;

		/** The panel for the foreground (symbols and their colors) */
		protected final ISquidPanel<T> fg;

		/** Lighting panel */
		protected final ISquidPanel<T> lights;

		/** Fog of war panel */
		protected final ISquidPanel<T> fow;

		public MapPanels(ISquidPanel<T> bg, ISquidPanel<T> fg, ISquidPanel<T> lights, ISquidPanel<T> fow) {
			this.bg = bg;
			this.fg = fg;
			this.lights = lights;
			this.fow = fow;
		}

		/**
		 * @author Clément Hurlin
		 */
		public static enum Kind {
			BG, FG, LIGHTS, FOW
		}
	}
}
