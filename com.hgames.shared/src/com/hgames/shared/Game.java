package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.Level.Layers;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.move.BumpAnimateMoveResolution;
import com.hgames.shared.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.shared.move.BumpInanimateMoveResolution;
import com.hgames.shared.move.IMoveResolution;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.panel.PanelAtOffset;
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

	/**
	 * The width of the whole frame (i.e. both the map and the monsters panel
	 * and the info panel)
	 */
	protected int width = 60;

	/**
	 * The height of the whole frame (i.e. both the map and the monsters panel
	 * and the info panel)
	 */
	protected int height = 30;

	/** The height of the map */
	protected int mapHeight;

	protected final MapPanels<T> map;

	protected final LinkedList<ISquidPanel<T>> extraPanelStack;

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

	protected Game(String title, Global global, Coord widthAndHeight, IColorCenter<T> icf, LevelGenerator lg,
			List<IPlayerInput> players) {
		this.title = title;
		if (global == null || widthAndHeight == null || icf == null || lg == null)
			throw new NullPointerException();
		this.width = widthAndHeight.x;
		this.height = widthAndHeight.y;
		this.global = global;
		this.colorCenter = icf;
		this.lg = lg;

		this.extraPanelStack = new LinkedList<ISquidPanel<T>>();

		final int infoPanelHeight = getInfoPanelHeight();
		this.mapHeight = height - infoPanelHeight;

		this.map = new Game.MapPanels<T>(buildMapPanel(MapPanels.Kind.BG, width, mapHeight), buildMapPanel(
				MapPanels.Kind.FG, width, mapHeight), buildMapPanel(MapPanels.Kind.LIGHTS, width, mapHeight),
				buildMapPanel(MapPanels.Kind.FOW, width, mapHeight));

		this.infoPanel = buildInfoPanel(width, infoPanelHeight);

		if (players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.levels = new ArrayList<>();
		this.rng = new RNG();
		this.detail = new RNG();

		this.players = new ArrayList<>();
		this.thisTeam = new ITeam.Impl("player's team", false);

		this.current = generateDeeperLevel();
		{
			final Coord arch = this.current.getStartingArch();

			for (IPlayerInput playerInput : players) {
				final Coord p = this.current.placePlayer(arch.x, arch.y - 1);
				final IAnimateElement player = Players.createPlayer(playerInput, Constants.AT, p.x, p.y, 30,
						thisTeam);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}
	}

	/**
	 * Launches the game.
	 */
	public void go() {
		for (IAnimateElement player : players)
			scheduler.schedule(buildPlayerTurnEvent(player));

		for (IAnimateElement monster : current.getMonsters())
			scheduler.schedule(new MonsterTurnEvent(this, monster));

		/* Roulez jeunesse! */
		scheduler.run();

		// new CellsPerpetualDecorator(this).start();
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
				/* FIXME CH Implement ME */
				return true;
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
					/* FIXME CH Implement me */
					return true;
				}
			}
		case BUMP_INANIMATE:
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imr;
			final String msg = bimr.getMessage();
			if (msg != null && player) {
				infoPanel.write(msg, null);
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
						infoPanel.write(
								global.messages.pickUpOnRack(players.size() == 1, element.getName(), item),
								null);
						refreshInfoPanel();
					}
				}
			}
			return true;
		case CAN_GO:
			current.move(element, d, map.fg);
			updateMaps(player);
			return true;
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	@Override
	public void openInventory(IAnimateElement player) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			/* Nothing to do */
			return;

		clearExtraPanels();

		/* This is the offset for the extra panel */
		final int xoffset = 1;
		final int yoffset = 1;

		/* Adding 1, for the margin inside the extra panel */
		final Coord size = Coord.get(width - (xoffset + 1), mapHeight - (yoffset + 1));

		int textHeight = 0;

		final List<List<InventoryItemDisplay>> columns = inventory.present(global.messages, size);
		final int nbColumns = columns.size();
		if (nbColumns == 0)
			/* Nothing to do */
			return;
		final int[] widths = new int[nbColumns];
		{
			int i = 0;
			for (List<InventoryItemDisplay> column : columns) {
				final int nbItems = column.size();
				if (textHeight < nbItems)
					textHeight = nbItems;
				int w = -1;
				for (InventoryItemDisplay itemDisplay : column) {
					final int len = itemDisplay.display.length();
					if (w < len)
						w = len;
				}
				widths[i] = w < 0 ? 0 : w;
				i++;
			}
		}

		int textWidth = 0;

		for (int i = 0; i < widths.length; i++) {
			/*
			 * For every column that has a column afterwards, extends its width.
			 * That's the margin between columns.
			 */
			if (i < widths.length - 1)
				widths[i]++;

			textWidth += widths[i];
		}

		/* A margin of one on all sides */
		final int panelWidth = textWidth + 2;
		final int panelHeight = textHeight + 2;

		final ISquidPanel<T> backer = buildExtraPanel(width, mapHeight, false);
		/* FIXME CH Do a panel for the background, one for the foreground */
		final PanelAtOffset<T> extra = new PanelAtOffset<T>(1, 1, backer, panelWidth, panelHeight);
		extraPanelStack.addLast(backer);

		final T marginBG = colorCenter.get(5, 5, 5, 225);
		final T insideBG = colorCenter.get(50, 50, 50, 225);

		extra.fillBG(marginBG, insideBG);

		/* Now do the display */
		final T color = colorCenter.getWhite();
		/* To account for margin around 'extra' */
		int xmargin = 1;
		for (int j = 0; j < nbColumns; j++) {
			/* To account for margin around 'extra' */
			int y = 1;
			for (InventoryItemDisplay iid : columns.get(j)) {
				extra.put(xmargin, y, iid.display, color);
				y++;
			}
			/* margin between columns */
			xmargin++;
		}

		refresh(true);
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
		/*
		 * XXX Could be optimized, by putting only the diff with the previous
		 * turn.
		 */
		/* Foreground map */
		map.fg.put(layers.symbols, layers.symColors);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < mapHeight; y++) {

				/* fog of war */
				if (fow)
					map.fow.put(x, y, layers.fow[x][y]);
				/* background */
				map.bg.put(x, y, layers.bgColors[x][y]);
			}
		}

		refresh(fow);
	}

	@Override
	public IColorCenter<T> getColorCenter() {
		return colorCenter;
	}

	/* We don't care if it's a view or a copy. Documentation doesn't specify it. */
	@Override
	public List<IAnimateElement> getPlayers(boolean liveOnly) {
		if (liveOnly) {
			final List<IAnimateElement> result = new ArrayList<>();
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

		final Level.LevelInput<T> levelInput = new Level.LevelInput<T>(colorCenter, buildFreshLayers(width,
				height), buildFreshColorArray(width, height));

		final int depth = maxDepth + 1;

		preChangeLevel(maxDepth, depth);

		final Level<T> novel = new Level<T>(levelInput, lg, rng, detail, depth, width, mapHeight);
		levels.add(novel);

		return novel;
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

				for (ISquidPanel<T> extra : extraPanelStack)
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

	/**
	 * Clears from {@code topLeft} to {@code bottomRight} (included).
	 * 
	 * @param topLeft
	 * @param bottomRight
	 */
	protected void clearAll(Coord topLeft, Coord bottomRight) {
		if (bottomRight.x < topLeft.x)
			throw new IllegalStateException();
		if (bottomRight.y < topLeft.y)
			throw new IllegalStateException();
		for (int y = topLeft.y; y <= bottomRight.y; y++)
			for (int x = topLeft.x; x <= bottomRight.x; x++)
				clearAll(x, y);
	}

	protected void clearAll(int x, int y) {
		map.bg.clear(x, y);
		map.fg.clear(x, y);
		map.fow.clear(x, y);
		map.lights.clear(x, y);
		for (ISquidPanel<T> extra : extraPanelStack)
			extra.clear(x, y);
	}

	protected void clearExtraPanels() {
		final int size = extraPanelStack.size();
		for (int i = size - 1; 0 <= i; i--) {
			final ISquidPanel<T> next = extraPanelStack.get(i);
			clearLastExtraPanel(next);
			extraPanelStack.removeLast();
		}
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
	 * Removes the extra panel that was built last.
	 * 
	 * @param panel
	 */
	protected abstract void clearLastExtraPanel(ISquidPanel<T> panel);

	/**
	 * @param panelWidth
	 *            The desired panel width.
	 * @param panelHeight
	 *            The desired panel height.
	 * @param opaque
	 *            Whether the returned panel must be opaque.
	 * @return A panel that is on the map, but that simulates being at a certain
	 *         offset; so that clients can send coordinates relative to this
	 *         offset.
	 */
	protected abstract ISquidPanel<T> buildExtraPanel(int panelWidth, int panelHeight, boolean opaque);

	protected abstract IEvent buildPlayerTurnEvent(IAnimateElement player);

	protected abstract T[][] buildFreshColorArray(int width, int height);

	/**
	 * A {@link Runnable} to run immediately, possibly delegating to the
	 * appropriate thread.
	 * 
	 * @param r
	 */
	protected abstract void UIRun(Runnable r);

	protected int getInfoPanelHeight() {
		return 3;
	}

	private Layers<T> buildFreshLayers(int width, int height) {
		return new Layers<T>(width, height, buildFreshColorArray(width, height), buildFreshColorArray(width,
				height), buildFreshColorArray(width, height));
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
