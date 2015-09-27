package com.hgames.shared.ui.decorations;

import java.awt.Color;
import java.util.List;
import java.util.Set;

import javax.swing.SwingUtilities;

import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.Coord;

import com.hgames.shared.grid.IGridColors.Layer;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.ui.UIGame;

/**
 * A thread that decorates walls lit by torches. It relies on
 * {@code IGridColors#getLitWallsFG} to choose colors.
 * 
 * @author Clément Hurlin
 */
@Deprecated
public class WallsPerpetualDecorator extends DecoratingThread {

	public WallsPerpetualDecorator(UIGame g) {
		super(g);
	}

	@Override
	protected void update(Level<?> l) {
		final Set<Coord> wallsVisibleByTorches = l.getWallsVisibleByTorches();
		if (wallsVisibleByTorches == null)
			return;

		final List<IAnimateElement> players = game.getPlayers(true);
		final Level.Layers<?> layers = l.getLayersToDrawFor(game.getGlobal(), players);

		final List<Color> litWallsColors = null; // @Deprecated
													// l.getGrid().getColors().getLitWallsFG();

		for (Coord wallVisibleByTorch : wallsVisibleByTorches) {
			final int x = wallVisibleByTorch.x;
			final int y = wallVisibleByTorch.y;
			final char sym = layers.symbols[x][y];
			if (sym != ' ' /*
							 * @Deprecated && layers.fow[x][y] !=
							 * Level.knownUnseenFow
							 */) {
				/* Element is visible */
				if (detail.between(0, 10) < 3)
					continue;
				final Color color = null; // @Deprecated layers.symColors[x][y];
				final Color alt = detail.getRandomElement(litWallsColors);
				// final Color alt = getCloserTo(color, Color.red, 64);
				if (color != alt) {
					/* A change */
					layers.symColors[x][y] = null; // @Deprecated alt;
					// @Deprecated l.setWallFGColor(x, y, alt);
				}
			}
		}

		final SquidPanel mapPanel = game.getPanel(Layer.FG);

		// @Deprecated mapPanel.put(layers.symbols, layers.symColors);

		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				mapPanel.refresh();
			}
		});
	}
}
