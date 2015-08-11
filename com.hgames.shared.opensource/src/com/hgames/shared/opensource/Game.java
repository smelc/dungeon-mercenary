package com.hgames.shared.opensource;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Point;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;

import squidpony.SColor;
import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.RNG;

import com.google.common.collect.Lists;
import com.hgames.shared.opensource.gridelement.GridElements;
import com.hgames.shared.opensource.gridelement.IGridElement;
import com.hgames.shared.opensource.level.Level;
import com.hgames.shared.opensource.level.LevelGenerator;

/**
 * @author Clément Hurlin
 */
public class Game {

	protected final String title;

	protected final JFrame frame;

	protected final SquidPanel mapBackPanel;
	protected final SquidPanel mapPanel;

	protected final RNG rng;

	protected final LevelGenerator lg;

	protected int width = 60;
	protected int height = 30;

	protected final List<Level> levels;

	protected final List<IGridElement> players;

	/** The member of {@link #levels} currently being displayed */
	protected Level current;

	public Game(String title, LevelGenerator lg, List<String> players) {
		this.title = title;
		this.frame = new JFrame(title);

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		//
		// Font font = new Font("Lucidia", Font.PLAIN, fontSize);
		//
		// keyListener = new SquidKey(true, SquidKey.CaptureType.DOWN);
		// frame.addKeyListener(keyListener);

		{
			Container panel = frame.getContentPane();
			panel.setBackground(SColor.BLACK);
			panel.setLayout(new BorderLayout());

			JLayeredPane layers = new JLayeredPane();
			// TextCellFactory textFactory = new TextCellFactory().font(font)
			// .width(cellWidth).height(cellHeight).fit(CHARS_USED);
			this.mapPanel = new SquidPanel(width, height); // , textFactory, //
															// // null);
			this.mapPanel.put(width / 2 - 4, height / 2, "Loading");
			layers.setLayer(mapPanel, JLayeredPane.PALETTE_LAYER);
			layers.add(mapPanel);

			this.mapBackPanel = new SquidPanel(width, height);
			layers.setLayer(mapBackPanel, JLayeredPane.DEFAULT_LAYER);
			layers.add(mapBackPanel);

			layers.setSize(mapPanel.getPreferredSize());
			layers.setPreferredSize(mapPanel.getPreferredSize());

			panel.add(layers, BorderLayout.WEST);
		}

		this.levels = Lists.newArrayList();
		this.rng = new RNG();
		this.lg = lg;

		this.players = Lists.newArrayList();

		this.current = generateDeeperLevel();
		{
			final Point start = this.current.getStartingArch();

			for (String playerName : players) {
				final Point p = this.current.placePlayer(start.x, start.y);
				final IGridElement player = GridElements.createNewPlayer(playerName, p.x, p.y, 30);
				this.current.setElement(p, player);
			}
		}

		setBackgroundColors();

		this.mapPanel.put(current.getDrawnMap());

		refresh();

		this.frame.pack();
	}

	public void go() {
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);

		// player = new Monster(Monster.PLAYER);
		//
		// createMap();
		// updateMap();
		// updateStats();
		// printOut("Welcome to Final Lab");
		//
		// runTurn();
	}

	protected void refresh() {
		this.mapBackPanel.refresh();
		this.mapPanel.refresh();
	}

	protected Level generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final int depth = maxDepth + 1;
		final Level novel = new Level(rng, depth, width, height, lg.getGridConfig(depth),
				lg.getGridColors(depth));
		levels.add(novel);
		return novel;
	}

	protected void setBackgroundColors() {
		final SColor[][] colors = current.getBackgroundColor();

		for (int i = 0; i < width; i++) {
			for (int j = 0; j < height; j++)
				mapBackPanel.put(i, j, colors[i][j]);
		}

		mapBackPanel.refresh();
	}
}
