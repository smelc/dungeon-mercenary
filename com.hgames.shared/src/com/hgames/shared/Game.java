package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ICombinedPanel;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

import com.hgames.shared.attack.ContactAttackSolver;
import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimateElement;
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
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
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
public abstract class Game<T extends IColor> implements IGame<T> {

	protected final String title;

	protected final IColorCenter<T> colorCenter;

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final RNG rng;

	/** The RNG that doesn't matter for stability. */
	protected final RNG detail;

	protected final Scheduler scheduler = new Scheduler();

	protected final LevelGenerator lg;

	/** In pixels */
	protected int screenWidth;

	/** In pixels */
	protected int screenHeight;

	protected int cellWidth;
	protected int cellHeight;

	/**
	 * The width of the map. It may not be entirely visible (see
	 * {@link #getNumberOfHorizontalVisibleCells()}).
	 */
	public static final int MAP_WIDTH = 60;

	/**
	 * The height of the map. It may not be entirely visible (see
	 * {@link #getNumberOfVerticalVisibleCells()}).
	 */
	public static final int MAP_HEIGHT = 30;

	protected final MapPanels<T> map;

	protected final LinkedList<ICombinedPanel<T>> extraPanelStack;

	protected final LinkedList<IMouseListener> mouseListenersStack;

	protected final Map<IMouseListener, Object> mouseListenerToConcrete;

	protected final InfoPanel<T> infoPanel;

	protected final List<Level<T>> levels;

	/**
	 * The players. For the moment, they all belong to {@link #thisTeam}, but
	 * this may change in the future (players VS players). Members of this list
	 * are mutable. Members of this list can be {@link IAnimateElement#isDead()
	 * dead}.
	 */
	protected final List<IAnimateElement> players;

	/** The member of {@link #levels} currently being displayed */
	protected Level<T> current;

	/**
	 * The team of the players of this instance. In players VS players, there
	 * can be multiple teams of players.
	 */
	protected final ITeam thisTeam;

	protected final Global global;

	protected Game(GameInput<T> gi) {
		this.title = gi.title;
		if (gi.global == null || gi.icf == null || gi.lg == null)
			throw new NullPointerException();

		this.screenWidth = gi.screenSize.x;
		if (this.screenWidth < 0)
			throw new IllegalStateException("Screen width should not be negative");
		this.screenHeight = gi.screenSize.y;
		if (this.screenHeight < 0)
			throw new IllegalStateException("Screen height should not be negative");

		this.cellWidth = gi.cellWidthAndHeight.x;
		if (this.cellWidth < 0)
			throw new IllegalStateException("Cannot create a Game with a negative cell width");
		this.cellHeight = gi.cellWidthAndHeight.y;
		if (this.cellHeight < 0)
			throw new IllegalStateException("Cannot create a Game with a negative cell height");

		this.global = gi.global;
		this.colorCenter = gi.icf;
		this.lg = gi.lg;

		this.extraPanelStack = new LinkedList<ICombinedPanel<T>>();
		this.mouseListenersStack = new LinkedList<IMouseListener>();
		this.mouseListenerToConcrete = new IdentityHashMap<IMouseListener, Object>();

		final int infoPanelHeight = getInfoPanelHeight();

		final int visibleWidthOfMap = getVisibleWidthOfMap();
		final int visibleHeightOfMap = getVisibleHeightOfMap();

		this.map = new Game.MapPanels<T>(buildMapPanel(MapPanels.Kind.BG, visibleWidthOfMap,
				visibleHeightOfMap), buildMapPanel(MapPanels.Kind.FG, visibleWidthOfMap, visibleHeightOfMap),
				buildMapPanel(MapPanels.Kind.LIGHTS, visibleWidthOfMap, visibleHeightOfMap), buildMapPanel(
						MapPanels.Kind.FOW, visibleWidthOfMap, visibleHeightOfMap));

		this.infoPanel = buildInfoPanel(visibleWidthOfMap, infoPanelHeight);

		if (gi.players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.levels = new ArrayList<Level<T>>();
		this.rng = new RNG();
		this.detail = new RNG();

		this.players = new ArrayList<IAnimateElement>();
		this.thisTeam = new ITeam.Impl("player's team", false);

		this.current = generateDeeperLevel();
		{
			final Coord arch = this.current.getStartingArch();

			for (IPlayerInput playerInput : gi.players) {
				final Coord p = this.current.placePlayer(arch.x, arch.y - 1);
				final IAnimateElement player = Players.createPlayer(playerInput, Constants.AT, p.x, p.y, 30,
						thisTeam);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}
	}

	@Override
	public boolean tryMove(IAnimateElement element, Direction d) {
		// TODO CH remove me, do that when closing the inventory
		clearExtraPanels();

		final IMoveResolution imr = current.canGo(global.messages, element, d, detail);
		final boolean player = element.isPlayer();
		switch (imr.getKind()) {
		case BUMP_ANIMATE:
			if (element.isPlayer()) {
				final BumpAnimateMoveResolution bamr = (BumpAnimateMoveResolution) imr;
				final IAnimateElement bumpedInto = bamr.getBumpedInto();
				if (element.getTeam().equals(bumpedInto.getTeam())) {
					infoPanel.write(global.messages.yourTeammateLikesThisCaress());
					return false;
				} else {
					/* Else 'element' is attacking 'bumpedInto' */
					buildContactAttackSolver(element, bumpedInto).solve();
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
					buildContactAttackSolver(element, other).solve();
					return true;
				}
			}
		case BUMP_INANIMATE:
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			final String msg = bimr.getMessage();
			if (msg != null && player) {
				infoPanel.write(msg);
				refreshInfoPanel();
			}
			return false;
		case BUMP_INANIMATE_FILLED_RACK:
			final BumpInanimateFilledRackMoveResolution bifrmr = (BumpInanimateFilledRackMoveResolution) imr;
			final Item item = bifrmr.wall.getItemOnRack();
			final Inventory inventory = element.getInventory();
			if (inventory != null) {
				if (inventory.acceptAdditional(item.getItemKind())) {
					inventory.add(item);
					bifrmr.wall.replaceItemOnRack(null);
					final Coord rack = element.toCoord().translate(d);
					current.getGrid().updateCharMap(rack.x, rack.y);
					if (element.isPlayer()) {
						infoPanel.write(global.messages.pickUpOnRack(players.size() == 1, element.getName(),
								item));
						refreshInfoPanel();
					}
					return true;
				} else {
					infoPanel.write(global.messages.inventoryIsFull(), null);
					return false;
				}
			} else
				return false;
		case CAN_GO:
			current.move(element, d, map.fg);
			updateMaps(player);
			return true;
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	@Override
	public void openInventory(IAnimateElement player) {
		// final Inventory inventory = player.getInventory();
		// if (inventory == null)
		// /* Nothing to do */
		// return;
		//
		// clearExtraPanels();
		// clearMouseListenersStack();
		//
		// /* The offset from the map's top left corner */
		// final int xoffset = 1;
		// final int yoffset = 1;
		//
		// /* Adding 1, for the margin inside the extra panel */
		// final Coord size = Coord.get(width - (xoffset + 1), mapHeight -
		// (yoffset + 1));
		//
		// int textHeight = 0;
		//
		// final List<List<InventoryItemDisplay<T>>> columns =
		// inventory.present(colorCenter, global.messages,
		// size);
		// final int nbColumns = columns.size();
		// if (nbColumns == 0)
		// /* Nothing to do */
		// return;
		// final int[] widths = new int[nbColumns];
		// {
		// int i = 0;
		// for (List<InventoryItemDisplay<T>> column : columns) {
		// final int nbItems = column.size();
		// if (textHeight < nbItems)
		// textHeight = nbItems;
		// int w = -1;
		// for (InventoryItemDisplay<T> itemDisplay : column) {
		// final int len = itemDisplay.display.length();
		// if (w < len)
		// w = len;
		// }
		// widths[i] = w < 0 ? 0 : w;
		// i++;
		// }
		// }
		//
		// int textWidth = 0;
		//
		// for (int i = 0; i < widths.length; i++) {
		// /*
		// * For every column that has a column afterwards, extends its width.
		// * That's the margin between columns.
		// */
		// if (i < widths.length - 1)
		// widths[i]++;
		//
		// textWidth += widths[i];
		// }
		//
		// /* A margin on both sides */
		// final int panelWidth = textWidth + 2;
		// final int panelHeight = textHeight + 2;
		//
		// /* Push the new panels */
		// final ICombinedPanel<T> inventoryPanel;
		// {
		// final ICombinedPanel<T> backer = pushCombinedPanel(width, mapHeight);
		// inventoryPanel = new CombinedPanelAtOffset<T>(1, 1, backer,
		// panelWidth, panelHeight);
		// extraPanelStack.addLast(backer);
		// }
		//
		// /* Push the mouse listener */
		// {
		// final IMouseListener core = new IMouseListener.Impl(textWidth,
		// textHeight) {
		//
		// protected int xrestore;
		// protected int yrestore;
		// protected InventoryItemDisplay<T> restore;
		//
		// @Override
		// public void hovered(int x, int y) {
		// if (!listening)
		// return;
		// int column = 0;
		// int xoff = 0;
		// for (int w : widths) {
		// final int nextoff = xoff + w;
		// if (x < nextoff)
		// /* In this column */
		// break;
		// /* +1 to account for the margin between columns */
		// xoff = nextoff + 1;
		// }
		// assert column < nbColumns;
		// final List<InventoryItemDisplay<T>> theColumn = columns.get(column);
		// final int nbelems = theColumn.size();
		// if (nbelems <= y)
		// /* Too low */
		// return;
		//
		// if (restore != null && xoff == xrestore && y == yrestore)
		// /* The same item as previously */
		// return;
		//
		// {
		// /* Reset previous item if any */
		// if (restore != null)
		// inventoryPanel.putFG(xrestore, yrestore, restore.display);
		// }
		//
		// final InventoryItemDisplay<T> item = theColumn.get(y);
		// final IColoredString<T> highlighted = new IColoredString.Impl<T>();
		// highlighted.append(item.display.present(), colorCenter.get(255, 0,
		// 0));
		// /* Margin within the inventory */
		// xoff++;
		// /* Margin within the inventory */
		// y++;
		// inventoryPanel.putFG(xoff, y, highlighted);
		// inventoryPanel.refresh();
		//
		// xrestore = xoff;
		// yrestore = y;
		// restore = item;
		// }
		//
		// @Override
		// public void clicked(int x, int y) {
		// /* Nothing done for now */
		// }
		// };
		// /* +1: the margin within the inventory */
		// final FilteringMouseListener filter = new
		// FilteringMouseListener(xoffset + 1, yoffset + 1, width,
		// mapHeight, core);
		// pushMouseListener(filter);
		// }
		//
		// final T marginBG = colorCenter.get(25, 25, 25, 175);
		// final T insideBG = colorCenter.get(50, 50, 50, 175);
		//
		// /* Color the background */
		// inventoryPanel.fillBG(marginBG, insideBG);
		//
		// /* Now write text */
		// /* To account for margin within 'extra' */
		// int xmargin = 1;
		// for (int j = 0; j < nbColumns; j++) {
		// /* To account for margin within 'extra' */
		// int y = 1;
		// for (InventoryItemDisplay<T> iid : columns.get(j)) {
		// inventoryPanel.putFG(xmargin, y, iid.display);
		// y++;
		// }
		// /* margin between columns */
		// xmargin++;
		// }
		//
		// refresh(true);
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

		UIRun(new Runnable() {
			@Override
			public void run() {
				for (Coord c : path)
					Game.this.map.fow.put(c.x, c.y, cl);
				refresh(true);
			}
		});
	}

	/**
	 * @param s
	 * @param color
	 *            The color to use, or {@code null} to use the default.
	 */
	@Override
	public void writeInInfoPanel(final String s, final @Nullable T color) {
		if (s == null || s.isEmpty())
			return;

		UIRun(new Runnable() {
			@Override
			public void run() {
				infoPanel.write(s, color);
			}
		});
	}

	@Override
	public void updateMaps(boolean fow) {
		final Level.Layers<T> layers = current.getLayersToDrawFor(global, this.players);

		final int width = getVisibleWidthOfMap();
		final int height = getVisibleHeightOfMap();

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

		refresh(fow);
	}

	private <U> boolean hasMapSize(U[][] objs) {
		final int width = getVisibleWidthOfMap();
		final int height = getVisibleHeightOfMap();

		if (objs.length != width)
			return false;
		return objs[0].length == height;
	}

	@Override
	public IColorCenter<T> getColorCenter() {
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
	public Global getGlobal() {
		return global;
	}

	protected Level<T> generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level<T> l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final Level.LevelInput<T> levelInput = buildLevelInput();

		final int depth = maxDepth + 1;

		preChangeLevel(maxDepth, depth);

		final Level<T> novel = new Level<T>(levelInput, lg, rng, detail, depth, MAP_WIDTH, MAP_HEIGHT);
		levels.add(novel);

		return novel;
	}

	private LevelInput<T> buildLevelInput() {
		final int width = getVisibleWidthOfMap();
		final int height = getVisibleHeightOfMap();
		return new Level.LevelInput<T>(colorCenter, buildFreshLayers(width, height), buildFreshColorArray(
				MAP_WIDTH, MAP_HEIGHT));
	}

	protected void initScheduler() {
		for (IAnimateElement player : players)
			scheduler.schedule(buildPlayerTurnEvent(player));

		for (IAnimateElement monster : current.getMonsters())
			scheduler.schedule(new MonsterTurnEvent(this, monster));
	}

	protected void refreshInfoPanel() {
		UIRun(new Runnable() {
			@Override
			public void run() {
				infoPanel.refresh();
			}
		});
	}

	/**
	 * @param fow
	 *            Whether to refresh the fog of war panel.
	 */
	protected void refresh(final boolean fow) {
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				infoPanel.refresh();

				map.bg.refresh();
				map.lights.refresh();
				if (fow)
					map.fow.refresh();
				map.fg.refresh();

				for (ICombinedPanel<T> extra : extraPanelStack)
					extra.refresh();
			}
		};

		UIRun(r);
	}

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

	protected void clearExtraPanels() {
		/* Doing them in reverse order, important */
		final int size = extraPanelStack.size();
		for (int i = size - 1; 0 <= i; i--) {
			final ICombinedPanel<T> next = extraPanelStack.get(i);
			popPanel(next);
			extraPanelStack.removeLast();
		}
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

	/**
	 * @param panelWidth
	 *            The desired panel width, in number of cells.
	 * @param panelHeight
	 *            The desired panel height, in number of cells.
	 */
	protected ICombinedPanel<T> pushCombinedPanel(int panelWidth, int panelHeight) {
		final ISquidPanel<T> bg = pushPanel(panelWidth, panelHeight, false);
		final ISquidPanel<T> fg = pushPanel(panelWidth, panelHeight, false);
		return new ICombinedPanel.Impl<T>(bg, fg, panelWidth, panelHeight);
	}

	/**
	 * This method is called during construction
	 */
	protected abstract ISquidPanel<T> buildMapPanel(MapPanels.Kind kind, int width, int height);

	/**
	 * This method is called during construction
	 */
	protected abstract InfoPanel<T> buildInfoPanel(int width, int height);

	/**
	 * Implementors of this method stack the layers, the latest layer being
	 * built being on top. So beware of the order of calls to this method.
	 * 
	 * @param panelWidth
	 *            The desired panel width.
	 * @param panelHeight
	 *            The desired panel height.
	 * @param opaque
	 *            Whether the returned panel must be opaque.
	 * @return A panel that is on the map.
	 */
	protected abstract ISquidPanel<T> pushPanel(int panelWidth, int panelHeight, boolean opaque);

	/**
	 * Removes the extra panel that was built last.
	 * 
	 * @param panel
	 */
	protected abstract void popPanel(ICombinedPanel<T> panel);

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

	protected abstract T[][] buildFreshColorArray(int width, int height);

	/**
	 * A {@link Runnable} to run immediately, possibly delegating to the
	 * appropriate thread.
	 * 
	 * @param r
	 */
	protected abstract void UIRun(Runnable r);

	protected IAttackSolver buildContactAttackSolver(IAnimateElement attacker, IAnimateElement attacked) {
		return new ContactAttackSolver(this, attacker, attacked);
	}

	/**
	 * @return The number of cells of the maps that are visible vertically, now.
	 */
	/* If this method is changed, then so should be #getInfoPanelHeight() */
	protected int getVisibleHeightOfMap() {
		final double d = screenHeight / cellHeight;
		final int nbCells = (int) Math.floor(d);

		if (nbCells <= 12)
			return nbCells - 1;
		else if (nbCells <= 24)
			return nbCells - 2;
		else
			return nbCells - 3;
	}

	/**
	 * @return The number of cells of the maps that are visible horizontally,
	 *         now.
	 */
	protected int getVisibleWidthOfMap() {
		final double d = screenWidth / cellWidth;
		return (int) Math.floor(d);
	}

	/**
	 * @return The number of cells (vertically) of the info panel.
	 */
	protected int getInfoPanelHeight() {
		final int visibleMapHeight = getVisibleHeightOfMap();
		if (visibleMapHeight <= 11)
			return 1;
		else if (visibleMapHeight <= 23)
			return 2;
		else
			return 3;
	}

	/**
	 * @return The bottom left location, in pixels, of the info panel. (0,0) is
	 *         the bottom left.
	 */
	protected Coord getInfoPanelBottomLeftCorner() {
		return Coord.get(0, getVisibleWidthOfMap() * cellHeight);
	}

	protected int getNumberOfHorizontalVisibleCells() {
		final double ratio = screenWidth / cellWidth;
		return (int) Math.floor(ratio);
	}

	protected int getNumberOfVerticalVisibleCells() {
		final double ratio = screenHeight / cellHeight;
		return (int) Math.floor(ratio);
	}

	private Layers<T> buildFreshLayers(int width, int height) {
		return new Layers<T>(width, height, buildFreshColorArray(width, height), buildFreshColorArray(width,
				height), buildFreshColorArray(width, height));
	}

	/**
	 * A dumb container
	 * 
	 * @author Clément Hurlin
	 * @param <T>
	 */
	public static class GameInput<T extends IColor> {

		public final String title;
		public final Global global;
		/** The total size of the screen, in pixels */
		public final Coord screenSize;
		/** The size of cells */
		public final Coord cellWidthAndHeight;
		public final IColorCenter<T> icf;
		public final LevelGenerator lg;
		public final List<IPlayerInput> players;

		public GameInput(String title, Global global, Coord screenSize, Coord cellWidthAndHeight,
				IColorCenter<T> icf, LevelGenerator lg, List<IPlayerInput> players) {
			this.title = title;
			this.global = global;
			this.screenSize = screenSize;
			this.cellWidthAndHeight = cellWidthAndHeight;
			this.icf = icf;
			this.lg = lg;
			this.players = players;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class MapPanels<T extends IColor> {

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
