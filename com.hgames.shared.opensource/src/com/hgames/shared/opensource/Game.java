package com.hgames.shared.opensource;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Point;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;

import squidpony.SColor;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.RNG;

import com.google.common.collect.Lists;
import com.hgames.shared.opensource.grid.Constants;
import com.hgames.shared.opensource.gridelement.GridElements;
import com.hgames.shared.opensource.gridelement.IGridElement;
import com.hgames.shared.opensource.level.Level;
import com.hgames.shared.opensource.level.LevelGenerator;
import com.hgames.shared.opensource.move.BumpInanimateMoveResolution;
import com.hgames.shared.opensource.move.IMoveResolution;

/**
 * @author Clément Hurlin
 */
public class Game {

	protected final String title;

	protected final JFrame frame;

	protected final SquidPanel mapBackPanel;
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

	protected final List<IGridElement> players;

	/** The player whose turn it is. -1 if its the turn of enemies. */
	protected int whoseTurnIsIt;

	/** The member of {@link #levels} currently being displayed */
	protected Level current;

	protected final ResourceBundle messages;

	public Game(String title, LevelGenerator lg, List<String> players) {
		if (players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.title = title;

		this.messages = null;
//		{
//			ResourceBundle rb = null;
//			try {
//				rb = ResourceBundle.getBundle("hgames_messages.properties", Locale.getDefault());
//			} catch (MissingResourceException mrr) {
//				rb = ResourceBundle.getBundle("hgames_messages.properties");
//			}
//
//			messages = rb;
//		}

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
		this.detail = new RNG();
		this.lg = lg;

		this.keyListener = buildListener();

		this.players = Lists.newArrayList();

		this.current = generateDeeperLevel();
		{
			final Point arch = this.current.getStartingArch();

			for (String playerName : players) {
				final Point p = this.current.placePlayer(arch.x, arch.y - 1);
				final IGridElement player = GridElements.createPlayer(playerName, Constants.AT, p.x, p.y, 30,
						SColor.WHITE);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}

		this.whoseTurnIsIt = 0;

		setBackgroundColors();

		this.mapPanel.put(current.getDrawnMap());

		refresh();

		this.frame.pack();
	}

	public void go() {
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);

		/* Now {@code this} will only react to events */
		keyListener.turnON();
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
			current.move(player, d);
			return;
		}
		throw new IllegalStateException("Unmatched kind: " + imv.getKind());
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
		final Level novel = new Level(rng, detail, depth, width, height, lg.getGridConfig(depth),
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

	protected com.hgames.shared.opensource.keylistener.KeyListener buildListener() {
		return new com.hgames.shared.opensource.keylistener.KeyListener() {
			@Override
			protected void direction(Direction d) {
				Game.this.direction(d);
			}
		};
	}
}
