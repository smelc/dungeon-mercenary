package com.hgames.shared.decorations;

import java.awt.Color;
import java.awt.Point;
import java.util.Collection;
import java.util.Set;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Game;
import com.hgames.shared.grid.IGridColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.gui.SquidPanel;

/**
 * A decorator that decorates cells lit by torches, be it walls or walkable
 * cells.
 * 
 * @author Clément Hurlin
 */
public class CellsPerpetualDecorator extends DecoratingThread {

	/**
	 * This set is kept in-between calls to {@link #update(Level)}, as the
	 * previous' call state is used to clear the panel the next time.
	 */
	private @Nullable Set<Point> visibles;

	/**
	 * A fresh instance.
	 * 
	 * @param game
	 */
	public CellsPerpetualDecorator(Game game) {
		super(game);
	}

	@Override
	protected void update(Level l) {
		final Collection<IAnimateElement> players = game.getPlayers();
		if (players.isEmpty())
			return;

		final SquidPanel lightsPanel = game.getLightsPanel();
		if (lightsPanel == null)
			return;
		/* At this point, #visibles contains the previous state */
		clearLightsPanel(lightsPanel);

		visibles = l.getSeensBy(players);
		if (visibles == null || visibles.isEmpty())
			return;

		final IGridColors gridColors = l.getGridColors();

		final int[][] staticLighting = l.getStaticLighting();
		boolean refresh = false;
		for (Point visible : visibles) {
			final int x = visible.x;
			final int y = visible.y;
			final int i = staticLighting[x][y];
			if (i == 0)
				/* No static lighting */
				continue;
			refresh |= true;
			final int strength = Math.min(9, i);
			final Color[] colors = gridColors.getLighting(detail.nextInt(3));
			lightsPanel.put(x, y, colors[strength]);
		}

		if (!refresh)
			return;

		lightsPanel.refresh();
	}

	private void clearLightsPanel(SquidPanel lightsPanel) {
		if (visibles == null)
			return;
		for (Point p : visibles)
			lightsPanel.clear(p.x, p.y);
	}
}
