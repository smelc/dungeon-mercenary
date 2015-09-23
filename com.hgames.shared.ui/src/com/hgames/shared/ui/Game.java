package com.hgames.shared.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.SwingUtilities;
import javax.swing.event.MouseInputListener;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.SColor;
import squidpony.squidgrid.gui.SquidMouse;
import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

import com.hgames.shared.Global;
import com.hgames.shared.HGamesKeyListener;
import com.hgames.shared.IGame;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridColors.Layer;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.move.BumpAnimateMoveResolution;
import com.hgames.shared.move.BumpInanimateFilledRackMoveResolution;
import com.hgames.shared.move.BumpInanimateMoveResolution;
import com.hgames.shared.move.IMoveResolution;
import com.hgames.shared.panels.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.player.Players;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.PlayerTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.ITeam;
import com.hgames.shared.ui.mouse.HGamesMouseInputListener;

/**
 * The top-level class, managing the GUI and levels.
 * 
 * @author Clément Hurlin
 * 
 * @see Level
 * @see Scheduler
 */
public class Game implements IGame {

	protected final String title;

	protected final JFrame frame;

	/** The panel for the background (colors) */
	protected final SquidPanel mapBGPanel;

	/** The panel for the foreground (symbols and their colors) */
	protected final SquidPanel mapFGPanel;

	/** Lighting (dynamic) panel */
	protected final SquidPanel lightsPanel;

	/** Fog of war panel */
	protected final SquidPanel fowPanel;

	protected final InfoPanel infoPanel;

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

	protected final HGamesKeyListener keyListener;
	protected HGamesMouseInputListener mouseListener;

	protected final List<Level> levels;

	/**
	 * The players. For the moment, they all belong to {@link #thisTeam}, but
	 * this may change in the future (players VS players). Members of this list
	 * are mutable. Members of this list can be {@link IAnimateElement#isDead()
	 * dead}.
	 */
	protected final List<IAnimateElement> players;

	/** The member of {@link #levels} currently being displayed */
	protected Level current;

	/**
	 * The team of the players of this instance. In players VS players, there
	 * can be multiple teams of players.
	 */
	protected final ITeam thisTeam;

	private final Global global;

	public Game(String title, Global global, LevelGenerator lg, List<IPlayerInput> players) {
		if (players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.title = title;
		this.global = global;

		this.frame = new JFrame(title);
		this.frame.createBufferStrategy(1);

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		Container panel = frame.getContentPane();
		panel.setBackground(SColor.BLACK);
		// panel.setLayout(new BorderLayout());

		final int infoPanelHeight = getInfoPanelHeight();
		this.mapHeight = height - infoPanelHeight;

		/* Info panel */
		{
			final SquidPanel infoBacker = new SquidPanel(width, infoPanelHeight);
			infoBacker.setSize(width, infoPanelHeight);
			infoBacker.setOpaque(true);
			this.infoPanel = new InfoPanel(infoBacker);

			panel.add(infoBacker, BorderLayout.NORTH);
		}

		/* Map panel */
		{
			JLayeredPane layers = new JLayeredPane();
			this.mapFGPanel = new SquidPanel(width, mapHeight);
			mapFGPanel.put(width / 2 - 4, mapHeight / 2, "Loading");
			layers.setLayer(mapFGPanel, JLayeredPane.PALETTE_LAYER);
			layers.add(mapFGPanel);

			this.lightsPanel = new SquidPanel(width, mapHeight);
			layers.setLayer(lightsPanel, 75);
			layers.add(lightsPanel);

			this.fowPanel = new SquidPanel(width, mapHeight);
			layers.setLayer(fowPanel, 50);
			layers.add(fowPanel);

			this.mapBGPanel = new SquidPanel(width, mapHeight);
			mapBGPanel.setOpaque(true);
			layers.setLayer(mapBGPanel, JLayeredPane.DEFAULT_LAYER);
			layers.add(mapBGPanel);

			layers.setSize(mapFGPanel.getPreferredSize());
			layers.setPreferredSize(mapFGPanel.getPreferredSize());

			panel.add(layers, BorderLayout.SOUTH);
		}

		this.levels = new ArrayList<>();
		this.rng = new RNG();
		this.detail = new RNG();
		this.lg = lg;

		{
			/* Key listener */
			this.keyListener = new HGamesKeyListener(false);
			frame.addKeyListener(keyListener);

			/* Mouse listener */
			final MouseInputListener mil = buildMouseInputListener_();
			/* listens for clicks and releases */
			this.mapFGPanel.addMouseListener(mil);
			/* listens for movement based events */
			this.mapFGPanel.addMouseMotionListener(mil);
		}

		this.players = new ArrayList<>();
		this.thisTeam = new ITeam.Impl("player's team", false);

		this.current = generateDeeperLevel();
		{
			final Coord arch = this.current.getStartingArch();

			for (IPlayerInput playerInput : players) {
				final Coord p = this.current.placePlayer(arch.x, arch.y - 1);
				final IAnimateElement player = Players.createPlayer(playerInput, Constants.AT, p.x, p.y, 30,
						SColor.WHITE, thisTeam);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}

		updateMaps(true);

		this.frame.pack();

	}

	/**
	 * Launches the game.
	 */
	public void go() {
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);

		for (IAnimateElement player : players)
			scheduler.schedule(new PlayerTurnEvent(this, keyListener, player));

		for (IAnimateElement monster : current.getMonsters())
			scheduler.schedule(new MonsterTurnEvent(this, monster));

		/* Roulez jeunesse! */
		scheduler.run();

		// new CellsPerpetualDecorator(this).start();
	}

	/**
	 * @return The generator to generate levels.
	 */
	public LevelGenerator getLevelGenerator() {
		return lg;
	}

	@Override
	public @Nullable Level getCurrentLevel() {
		return current;
	}

	/**
	 * @param l
	 * @return The panel corresponding to {@code l}.
	 */
	public SquidPanel getPanel(Layer l) {
		switch (l) {
		case BG:
			return mapBGPanel;
		case FG:
			return mapFGPanel;
		}
		throw new IllegalStateException("Unmatched value: " + l);
	}

	/**
	 * @return The panel for lighting.
	 */
	public SquidPanel getLightsPanel() {
		return lightsPanel;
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

	@Override
	public RNG getDetailRNG() {
		return detail;
	}

	@Override
	public boolean tryMove(IAnimateElement element, Direction d) {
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
				if (inventory.acceptAdditional(item.getKind())) {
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
			current.move(element, d, mapFGPanel);
			updateMaps(player);
			return true;
		}
		throw Utils.newUnmatchedISE(imr.getKind());
	}

	@Override
	public void openInventory(IAnimateElement player) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			throw new NullPointerException("Requested to open a null inventory");
		final Coord size = getInventoryDisplaySize();
	}

	@Override
	public Global getGlobal() {
		return global;
	}

	@Override
	public void updateMaps(boolean fow) {
		final Level.Layers layers = current.getLayersToDrawFor(global, this.players);
		/*
		 * XXX Could be optimized, by putting only the diff with the previous
		 * turn.
		 */
		/* Foreground map */
		mapFGPanel.put(layers.symbols, layers.symColors);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < mapHeight; y++) {

				/* fog of war */
				if (fow)
					fowPanel.put(x, y, layers.fow[x][y]);
				/* background */
				mapBGPanel.put(x, y, layers.bgColors[x][y]);
			}
		}

		refresh(fow);
	}

	/**
	 * @param path
	 * @param color
	 *            The color with which to highlight or {@code null} to generate
	 *            a random transparent color.
	 */
	public void highlight(final Coord[] path, Color color) {
		final Color cl = color == null ? new Color(rng.nextInt(256), rng.nextInt(256), rng.nextInt(256), 150)
				: color;
		if (path.length == 0)
			return;

		runInEDT(new Runnable() {
			@Override
			public void run() {
				for (Coord c : path)
					Game.this.fowPanel.put(c.x, c.y, cl);
				refresh(true);
			}
		});
	}

	/**
	 * @param s
	 * @param color
	 *            The color to use, or {@code null} to use the default.
	 */
	public void writeInInfoPanel(final String s, final @Nullable Color color) {
		if (s == null || s.isEmpty())
			return;

		runInEDT(new Runnable() {
			@Override
			public void run() {
				infoPanel.write(s, color);
			}
		});
	}

	protected void refreshInfoPanel() {
		runInEDT(new Runnable() {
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
		runInEDT(new Runnable() {
			@Override
			public void run() {
				infoPanel.refresh();

				mapBGPanel.refresh();
				lightsPanel.refresh();
				if (fow)
					fowPanel.refresh();
				mapFGPanel.refresh();
			}
		});
	}

	protected Level generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final int depth = maxDepth + 1;
		final Level novel = new Level(lg, rng, detail, depth, width, mapHeight);
		levels.add(novel);
		return novel;
	}

	protected MouseInputListener buildMouseInputListener() {
		mouseListener = new HGamesMouseInputListener(this);
		mouseListener.setListening(true);
		return mouseListener;
	}

	protected int getInfoPanelHeight() {
		return 3;
	}

	private Coord getInventoryDisplaySize() {
		/* A cell of margin on every corner */
		return Coord.get(width - 2, mapHeight - 2);
	}

	private MouseInputListener buildMouseInputListener_() {
		return new SquidMouse(mapFGPanel.cellWidth(), mapFGPanel.cellHeight(), buildMouseInputListener());
	}

	private void runInEDT(Runnable r) {
		if (SwingUtilities.isEventDispatchThread())
			r.run();
		else
			SwingUtilities.invokeLater(r);
	}
}
