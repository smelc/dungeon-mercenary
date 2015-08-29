package com.hgames.shared;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Point;
import java.util.Collection;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.SColor;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.RNG;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.hgames.shared.decorations.CellsPerpetualDecorator;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridColors.Layer;
import com.hgames.shared.gridelement.GridElements;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IGridElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.messages.EnglishMessages;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.move.BumpInanimateMoveResolution;
import com.hgames.shared.move.IMoveResolution;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.team.ITeam;

/**
 * @author Clément Hurlin
 */
public class Game {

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

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final RNG rng;

	/** The RNG that doesn't matter for stability. */
	protected final RNG detail;

	protected final LevelGenerator lg;

	protected int width = 60;
	protected int height = 30;

	protected final com.hgames.shared.KeyListener keyListener;

	protected final List<Level> levels;

	/**
	 * The players. For the moment, they all belong to {@link #thisTeam}, but
	 * this may change in the future (players VS players).
	 */
	protected final List<IAnimateElement> players;

	/**
	 * The player whose turn it is (an index in {@link #players}). -1 if its the
	 * turn of enemies.
	 */
	protected int whoseTurnIsIt;

	/** The member of {@link #levels} currently being displayed */
	protected Level current;

	protected final IMessages messages;

	/**
	 * The team of the players of this instance. In players VS players, there
	 * can be multiple teams of players.
	 */
	protected final ITeam thisTeam;

	protected static final ITeam MONSTERS_TEAM = new ITeam.Impl("monsters' team");

	public Game(String title, LevelGenerator lg, List<IPlayerInput> players) {
		if (players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.title = title;

		this.messages = new EnglishMessages();

		this.frame = new JFrame(title);
		this.frame.createBufferStrategy(1);

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		{
			Container panel = frame.getContentPane();
			panel.setBackground(SColor.BLACK);
			panel.setLayout(new BorderLayout());

			JLayeredPane layers = new JLayeredPane();
			this.mapFGPanel = new SquidPanel(width, height);
			mapFGPanel.put(width / 2 - 4, height / 2, "Loading");
			layers.setLayer(mapFGPanel, JLayeredPane.PALETTE_LAYER);
			layers.add(mapFGPanel);

			this.lightsPanel = new SquidPanel(width, height);
			layers.setLayer(lightsPanel, 75);
			layers.add(lightsPanel);

			this.fowPanel = new SquidPanel(width, height);
			layers.setLayer(fowPanel, 50);
			layers.add(fowPanel);

			this.mapBGPanel = new SquidPanel(width, height);
			mapBGPanel.setOpaque(true);
			layers.setLayer(mapBGPanel, JLayeredPane.DEFAULT_LAYER);
			layers.add(mapBGPanel);

			layers.setSize(mapFGPanel.getPreferredSize());
			layers.setPreferredSize(mapFGPanel.getPreferredSize());

			panel.add(layers, BorderLayout.WEST);
		}

		this.levels = Lists.newArrayList();
		this.rng = new RNG();
		this.detail = new RNG();
		this.lg = lg;

		this.keyListener = buildListener();
		frame.addKeyListener(keyListener);

		this.players = Lists.newArrayList();
		this.thisTeam = new ITeam.Impl("player's team");

		this.current = generateDeeperLevel();
		{
			final Point arch = this.current.getStartingArch();

			for (IPlayerInput playerInput : players) {
				final Point p = this.current.placePlayer(arch.x, arch.y - 1);
				final IAnimateElement player = GridElements.createPlayer(playerInput, Constants.AT, p.x, p.y,
						30, SColor.WHITE, thisTeam);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}

		this.whoseTurnIsIt = 0;

		updateMaps();

		this.frame.pack();
	}

	/**
	 * Launches the game.
	 */
	public void go() {
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);

		/* Now {@code this} will react to events */
		keyListener.turnON();

		new CellsPerpetualDecorator(this).start();
	}

	/**
	 * @return The generator to generate levels.
	 */
	public LevelGenerator getLevelGenerator() {
		return lg;
	}

	/**
	 * @return The current level, or {@code null} if none.
	 */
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

	/**
	 * @return A copy of the current players.
	 */
	public Collection<IAnimateElement> getPlayers() {
		return ImmutableList.copyOf(players);
	}

	/**
	 * @return The RNG for things whose stability doesn't matter.
	 */
	public RNG getDetailRNG() {
		return detail;
	}

	protected void updateMaps() {
		final Level.Layers layers = current.getLayersToDrawFor(this.players);
		/*
		 * XXX Could be optimized, by putting only the diff with the previous
		 * turn.
		 */
		/* Foreground map */
		mapFGPanel.put(layers.symbols, layers.symColors);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {

				/* fog of war */
				fowPanel.put(x, y, layers.fow[x][y]);
				/* background */
				mapBGPanel.put(x, y, layers.bgColors[x][y]);
			}
		}

		refreshAll();
	}

	/**
	 * Method called when a request to go {@code d} has been received.
	 * 
	 * @param d
	 */
	protected void direction(Direction d) {
		if (whoseTurnIsIt < 0)
			/* Not the turn of a player, ignore */
			return;

		final IGridElement player = players.get(whoseTurnIsIt);

		final IMoveResolution imv = current.canGo(messages, player, d);
		switch (imv.getKind()) {
		case BUMP_ANIMATE:
			// FIXME CH Implement me
			break;
		case BUMP_INANIMATE:
			final BumpInanimateMoveResolution bimr = (BumpInanimateMoveResolution) imv;
			return;
		case CAN_GO:
			current.move(player, d, mapFGPanel);
			updateMaps();
			return;
		}
		throw new IllegalStateException("Unmatched kind: " + imv.getKind());
	}

	protected void refreshAll() {
		final Runnable r = () -> {
			mapBGPanel.refresh();
			fowPanel.refresh();
			mapFGPanel.refresh();
		};
		if (SwingUtilities.isEventDispatchThread())
			r.run();
		else
			SwingUtilities.invokeLater(r);
	}

	protected Level generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final int depth = maxDepth + 1;
		final Level novel = new Level(lg, rng, detail, depth, width, height);
		levels.add(novel);
		return novel;
	}

	protected com.hgames.shared.KeyListener buildListener() {
		return new com.hgames.shared.KeyListener() {
			@Override
			protected void direction(Direction d) {
				new SwingWorker<Object, Object>() {
					@Override
					protected Object doInBackground() throws Exception {
						Game.this.direction(d);
						return null;
					}
				}.execute();
			}
		};
	}
}
