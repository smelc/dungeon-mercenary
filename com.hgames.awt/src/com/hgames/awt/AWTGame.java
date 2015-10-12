package com.hgames.awt;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.SwingUtilities;
import javax.swing.event.MouseInputListener;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ICombinedPanel;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.SColor;
import squidpony.squidgrid.gui.SquidMouse;
import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.Coord;

import com.hgames.awt.color.AWTColor;
import com.hgames.awt.color.AWTColorCenter;
import com.hgames.awt.mouse.HGamesMouseInputListener;
import com.hgames.awt.mouse.MouseInputListenerToIMouseListener;
import com.hgames.awt.scheduling.AWTPlayerTurnEvent;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.grid.IGridColors.Layer;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.mouse.IMouseListener;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.scheduling.Scheduler;

/**
 * The top-level class, managing the GUI and levels.
 * 
 * @author Clément Hurlin
 * 
 * @see Level
 * @see Scheduler
 */
public class AWTGame extends Game<AWTColor> {

	protected final JFrame frame;

	protected final JLayeredPane layers;

	protected int nextLayerIndex;

	/**
	 * The panel for the background (colors). Set by
	 * {@link #buildInfoPanel(int, int)}, which is called in {@link Game} 's
	 * constructor.
	 */
	protected @Nullable SquidPanel mapBGPanel;

	/**
	 * The panel for the foreground (symbols and their colors). Set by
	 * {@link #buildInfoPanel(int, int)}, which is called in {@link Game} 's
	 * constructor.
	 */
	protected @Nullable SquidPanel mapFGPanel;

	/**
	 * Lighting panel. Set by {@link #buildInfoPanel(int, int)}, which is called
	 * in {@link Game} 's constructor.
	 */
	protected @Nullable SquidPanel mapLightsPanel;

	/**
	 * Fog of war panel. Set by {@link #buildInfoPanel(int, int)}, which is
	 * called in {@link Game} 's constructor.
	 */
	protected @Nullable SquidPanel mapFowPanel;

	/**
	 * Set by {@link #buildInfoPanel(int, int)}, which is called in {@link Game}
	 * 's constructor.
	 */
	protected @Nullable SquidPanel infoPanel;

	protected final HGamesKeyListener keyListener;
	protected HGamesMouseInputListener mouseListener;

	public AWTGame(String title, Global global, Coord widthAndHeight, Coord cellWidthAndHeight,
			LevelGenerator lg, List<IPlayerInput> players) {
		super(new GameInput<AWTColor>(title, global, widthAndHeight, cellWidthAndHeight,
				new AWTColorCenter(), lg, players));

		this.frame = new JFrame(title);
		this.frame.createBufferStrategy(1);

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		Container panel = frame.getContentPane();
		panel.setBackground(SColor.BLACK);
		// panel.setLayout(new BorderLayout());

		/* Info panel */
		panel.add(infoPanel, BorderLayout.NORTH);

		/* Map panel */
		{
			this.layers = new JLayeredPane();

			layers.setLayer(mapLightsPanel, 70);
			layers.add(mapLightsPanel);

			layers.setLayer(mapFowPanel, 60);
			layers.add(mapFowPanel);

			layers.setLayer(mapFGPanel, 50);
			layers.add(mapFGPanel);

			nextLayerIndex = 70 + 1;

			mapBGPanel.setOpaque(true);
			layers.setLayer(mapBGPanel, JLayeredPane.DEFAULT_LAYER);
			layers.add(mapBGPanel);

			layers.setSize(mapFGPanel.getPreferredSize());
			layers.setPreferredSize(mapFGPanel.getPreferredSize());

			panel.add(layers, BorderLayout.CENTER);
		}

		{
			/* Key listener */
			this.keyListener = new HGamesKeyListener(false);
			frame.addKeyListener(keyListener);

			/* Mouse listener */
			mouseListener = new HGamesMouseInputListener(this);
			mouseListener.setListening(true);
			final MouseInputListener mil = buildSquidMouseListenerForMap(mouseListener);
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

		initScheduler();

		/* Roulez jeunesse! */
		scheduler.runUntilDry();
		/* Control reaches here when the game stops */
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
		return mapLightsPanel;
	}

	@Override
	protected void refresh(boolean fow) {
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

	@Override
	protected abstract void refreshInfoPanel() {
		UIRun(new Runnable() {
			@Override
			public void run() {
				infoPanel.refresh();
			}
		});
	}

	@Override
	public void writeInInfoPanel(final String s, final @Nullable AWTColor color) {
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
	protected InfoPanel<AWTColor> buildInfoPanel(int width, int height) {
		infoPanel = new SquidPanel(width, height);
		// infoPanel.setSize(width, height);
		infoPanel.setOpaque(true);
		return new InfoPanel<AWTColor>(colorCenter, new ForwardingAWTPanel(infoPanel, colorCenter));
	}

	@Override
	protected ISquidPanel<AWTColor> buildMapPanel(Game.MapPanels.Kind kind, int width, int height) {
		final SquidPanel backer = new SquidPanel(width, height);
		switch (kind) {
		case BG:
			mapBGPanel = backer;
			break;
		case FG:
			mapFGPanel = backer;
			break;
		case FOW:
			mapFowPanel = backer;
			break;
		case LIGHTS:
			mapLightsPanel = backer;
			break;
		}
		return new ForwardingAWTPanel(backer, colorCenter);
	}

	@Override
	protected MouseInputListener pushMouseListener0(IMouseListener iml) {
		final MouseInputListener concrete = new MouseInputListenerToIMouseListener(mapFGPanel, iml);
		mapFGPanel.addMouseListener(concrete);
		mapFGPanel.addMouseMotionListener(concrete);
		return concrete;
	}

	@Override
	protected void popMouseListener0(Object concrete) {
		/* Valid cast, by implementation of pushMouseListener */
		mapFGPanel.removeMouseListener((MouseListener) concrete);
		/* Valid cast, by implementation of pushMouseListener */
		mapFGPanel.removeMouseMotionListener((MouseMotionListener) concrete);

		if (mapFGPanel.getMouseListeners().length == 1)
			mouseListener.setListening(true);
	}

	@Override
	protected ISquidPanel<AWTColor> pushPanel(int panelWidth, int panelHeight, boolean opaque) {
		final int index = nextLayerIndex;
		nextLayerIndex++;
		final SquidPanel result = new SquidPanel(panelWidth, panelHeight);
		layers.setLayer(result, index);
		layers.add(result);
		result.setOpaque(opaque);
		return new ForwardingAWTPanel(result, colorCenter);
	}

	@Override
	protected void popPanel(ICombinedPanel<AWTColor> panel) {
		for (ISquidPanel<?> backer : panel.getBackers()) {
			final Component c = (Component) backer;
			layers.getIndexOf(c);
			layers.remove(c);
			nextLayerIndex--;
		}
	}

	@Override
	protected IEvent buildPlayerTurnEvent(IAnimateElement player) {
		return new AWTPlayerTurnEvent(this, keyListener, player);
	}

	@Override
	protected AWTColor[][] buildFreshColorArray(int w, int h) {
		return new AWTColor[w][h];
	}

	@Override
	protected void UIRun(Runnable r) {
		runInEDT(r);
	}

	private SquidMouse buildSquidMouseListenerForMap(MouseInputListener delegate) {
		return new SquidMouse(mapFGPanel.cellWidth(), mapFGPanel.cellHeight(), delegate);
	}

	private void runInEDT(Runnable r) {
		if (SwingUtilities.isEventDispatchThread())
			r.run();
		else
			SwingUtilities.invokeLater(r);
	}
}
