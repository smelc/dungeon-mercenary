package com.hgames.shared.opensource;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Point;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;

import squidpony.SColor;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.RNG;

import com.google.common.collect.Lists;
import com.hgames.shared.opensource.grid.Constants;
import com.hgames.shared.opensource.gridelement.GridElements;
import com.hgames.shared.opensource.gridelement.IAnimateElement;
import com.hgames.shared.opensource.gridelement.IGridElement;
import com.hgames.shared.opensource.level.Level;
import com.hgames.shared.opensource.level.Level.ThreeLayers;
import com.hgames.shared.opensource.level.LevelGenerator;
import com.hgames.shared.opensource.messages.EnglishMessages;
import com.hgames.shared.opensource.messages.IMessages;
import com.hgames.shared.opensource.move.BumpInanimateMoveResolution;
import com.hgames.shared.opensource.move.IMoveResolution;
import com.hgames.shared.opensource.team.ITeam;

/**
 * @author Clément Hurlin
 */
public class Game {

	protected final String title;

	protected final JFrame frame;

	protected final SquidPanel mapBackPanel;
	/** Fog of war panel */
	protected final SquidPanel fowPanel;
	protected final SquidPanel mapPanel;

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

	protected final com.hgames.shared.opensource.keylistener.KeyListener keyListener;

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

	public Game(String title, LevelGenerator lg, List<String> players) {
		if (players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.title = title;

		this.messages = new EnglishMessages();

		this.frame = new JFrame(title);

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		{
			Container panel = frame.getContentPane();
			panel.setBackground(SColor.BLACK);
			panel.setLayout(new BorderLayout());

			JLayeredPane layers = new JLayeredPane();
			this.mapPanel = new SquidPanel(width, height);
			mapPanel.put(width / 2 - 4, height / 2, "Loading");
			layers.setLayer(mapPanel, JLayeredPane.PALETTE_LAYER);
			layers.add(mapPanel);

			this.fowPanel = new SquidPanel(width, height);
			layers.setLayer(fowPanel, 50);
			layers.add(fowPanel);

			this.mapBackPanel = new SquidPanel(width, height);
			mapBackPanel.setOpaque(true);
			layers.setLayer(mapBackPanel, JLayeredPane.DEFAULT_LAYER);
			layers.add(mapBackPanel);

			layers.setSize(mapPanel.getPreferredSize());
			layers.setPreferredSize(mapPanel.getPreferredSize());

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

			for (String playerName : players) {
				final Point p = this.current.placePlayer(arch.x, arch.y - 1);
				final IAnimateElement player = GridElements.createPlayer(playerName, Constants.AT, p.x, p.y,
						30, SColor.WHITE, thisTeam);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}

		this.whoseTurnIsIt = 0;

		updateMaps();

		this.frame.pack();
	}

	public void go() {
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);

		/* Now {@code this} will react to events */
		keyListener.turnON();
	}

	protected void updateMaps() {
		final ThreeLayers threeLayers = current.getMapsToDrawFor(this.players);
		/*
		 * XXX Could be optimized, by putting only the diff with the previous
		 * turn.
		 */
		/* Foreground map */
		mapPanel.put(threeLayers.fgMap);

		for (int i = 0; i < width; i++) {
			for (int j = 0; j < height; j++) {
				/* fog of war */
				fowPanel.put(i, j, threeLayers.fowMap[i][j]);
				/* background */
				mapBackPanel.put(i, j, threeLayers.bgMap[i][j]);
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
			current.move(player, d, mapPanel);
			updateMaps();
			return;
		}
		throw new IllegalStateException("Unmatched kind: " + imv.getKind());
	}

	protected void refreshAll() {
		mapBackPanel.refresh();
		fowPanel.refresh();
		mapPanel.refresh();
	}

	protected Level generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final int depth = maxDepth + 1;
		final Level novel = new Level(rng, detail, depth, width, height, lg.getGridConfig(depth),
				lg.getGridColors(depth));
		levels.add(novel);
		return novel;
	}

	protected com.hgames.shared.opensource.keylistener.KeyListener buildListener() {
		return new com.hgames.shared.opensource.keylistener.KeyListener() {
			@Override
			protected void direction(Direction d) {
				Game.this.direction(d);
			}
		};
	}
}
