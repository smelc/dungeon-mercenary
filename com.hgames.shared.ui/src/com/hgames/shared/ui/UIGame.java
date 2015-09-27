package com.hgames.shared.ui;

import java.awt.BorderLayout;
import java.awt.Container;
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

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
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
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.ui.color.AWTColor;
import com.hgames.shared.ui.color.AWTColorCenter;
import com.hgames.shared.ui.mouse.HGamesMouseInputListener;
import com.hgames.shared.ui.scheduling.PlayerTurnEvent;

/**
 * The top-level class, managing the GUI and levels.
 * 
 * @author Clément Hurlin
 * 
 * @see Level
 * @see Scheduler
 */
public class UIGame extends Game<AWTColor> {

	protected final JFrame frame;

	/** The panel for the background (colors) */
	protected final SquidPanel mapBGPanel;

	/** The panel for the foreground (symbols and their colors) */
	protected final SquidPanel mapFGPanel;

	/** Lighting (dynamic) panel */
	protected final SquidPanel lightsPanel;

	/** Fog of war panel */
	protected final SquidPanel fowPanel;

	protected final InfoPanel<AWTColor> infoPanel;

	protected final HGamesKeyListener keyListener;
	protected HGamesMouseInputListener mouseListener;

	public UIGame(String title, Global global, Coord widthAndHeight, LevelGenerator lg,
			List<IPlayerInput> players) {
		super(title, global, widthAndHeight, new AWTColorCenter(), lg, players);

		this.frame = new JFrame(title);
		this.frame.createBufferStrategy(1);

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		Container panel = frame.getContentPane();
		panel.setBackground(SColor.BLACK);
		// panel.setLayout(new BorderLayout());

		final int infoPanelHeight = getInfoPanelHeight();

		/* Info panel */
		{
			final SquidPanel infoBacker = new SquidPanel(width, infoPanelHeight);
			infoBacker.setSize(width, infoPanelHeight);
			infoBacker.setOpaque(true);
			this.infoPanel = new InfoPanel<AWTColor>(colorCenter, new ForwardingAWTPanel(infoBacker,
					colorCenter));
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
		throw Utils.newUnmatchedISE(l);
	}

	/**
	 * @return The panel for lighting.
	 */
	public SquidPanel getLightsPanel() {
		return lightsPanel;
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
		final Level.Layers<AWTColor> layers = current.getLayersToDrawFor(global, this.players);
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
	@Override
	public void highlight(final Coord[] path, AWTColor color) {
		final AWTColor cl = color == null ? colorCenter.get(rng.nextInt(256), rng.nextInt(256),
				rng.nextInt(256), 150) : color;
		if (path.length == 0)
			return;

		runInEDT(new Runnable() {
			@Override
			public void run() {
				for (Coord c : path)
					UIGame.this.fowPanel.put(c.x, c.y, cl);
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
	public void writeInInfoPanel(final String s, final @Nullable AWTColor color) {
		if (s == null || s.isEmpty())
			return;

		runInEDT(new Runnable() {
			@Override
			public void run() {
				infoPanel.write(s, color);
			}
		});
	}

	@Override
	protected AWTColor[][] buildFreshColorArray(int w, int h) {
		return new AWTColor[w][h];
	}

	@Override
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
	@Override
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

	protected MouseInputListener buildMouseInputListener() {
		mouseListener = new HGamesMouseInputListener(this);
		mouseListener.setListening(true);
		return mouseListener;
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
