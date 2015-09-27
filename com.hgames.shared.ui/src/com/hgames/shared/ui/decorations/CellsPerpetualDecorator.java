package com.hgames.shared.ui.decorations;

import java.awt.Color;
import java.util.List;
import java.util.Set;

import javax.swing.SwingUtilities;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.Coord;

import com.hgames.shared.grid.Grid;
import com.hgames.shared.grid.IGridColors;
import com.hgames.shared.grid.IGridColors.Layer;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;
import com.hgames.shared.ui.UIGame;

/**
 * A decorator that decorates cells lit by torches, be it walls or walkable
 * cells.
 * 
 * @author Clément Hurlin
 */
@Deprecated
public class CellsPerpetualDecorator extends DecoratingThread {

	/**
	 * This set is kept in-between calls to {@link #update(Level)}, as the
	 * previous' call state is used to clear the panel the next time.
	 */
	private @Nullable Set<Coord> visibles;

	/**
	 * A fresh instance.
	 * 
	 * @param game
	 */
	public CellsPerpetualDecorator(UIGame game) {
		super(game);
	}

	@SuppressWarnings("unused")
	@Override
	protected void update(Level<?> l) {
		final List<IAnimateElement> players = game.getPlayers(true);
		if (players.isEmpty())
			return;

		final SquidPanel lightsPanel = game.getLightsPanel();
		final SquidPanel fgPanel = game.getPanel(Layer.FG);

		if (lightsPanel == null)
			return;
		/* At this point, #visibles contains the previous state */
		clearLightsPanel(lightsPanel);

		visibles = l.getSeensBy(players);
		if (visibles == null || visibles.isEmpty())
			return;

		final Grid grid = l.getGrid();

		final IGridColors<?> gridColors = null; // @Deprecated grid.getColors();
		final List<Color> litWallsFG = null; // @Deprecated
												// gridColors.getLitWallsFG();

		final IStackedGridElements[][] map = grid.getMap();
		final char[][] charMap = grid.getCharMap();
		final int[][] staticLighting = grid.getStaticLighting();

		boolean lightsRefresh = false;
		boolean fgRefresh = false;

		for (Coord visible : visibles) {
			final int x = visible.x;
			final int y = visible.y;
			final int i = staticLighting[x][y];
			if (i == 0)
				/* No static lighting */
				continue;
			final int strength = Math.min(9, i);
			if (map[x][y].isWall() && doWalls()) {
				final IStackedGridElements.Wall w = ((IStackedGridElements.Wall) map[x][y]);
				if (w.hasLitTorch())
					continue;
				fgRefresh |= true;
				final Color c = detail.getRandomElement(litWallsFG);
				/* Record color change */
				// w.setFGColor(c); @Deprecated
				fgPanel.put(x, y, charMap[x][y], c);
			} else {
				lightsRefresh |= true;
				final Color c = null; // @Deprecated
										// gridColors.getLighting(detail.nextInt(3))[strength];
				lightsPanel.put(x, y, c);
			}
		}

		if (!lightsRefresh && !fgRefresh)
			return;

		final boolean lr = lightsRefresh;
		final boolean fgr = fgRefresh;

		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				if (lr)
					lightsPanel.refresh();
				if (fgr)
					fgPanel.refresh();
			};
		});
	}

	protected boolean doWalls() {
		return true;
	}

	private void clearLightsPanel(SquidPanel lightsPanel) {
		if (visibles == null)
			return;
		for (Coord p : visibles)
			lightsPanel.clear(p.x, p.y);
	}
}
