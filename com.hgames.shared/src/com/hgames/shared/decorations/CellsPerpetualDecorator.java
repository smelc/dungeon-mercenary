package com.hgames.shared.decorations;

import java.awt.Color;
import java.awt.Point;
import java.util.Collection;
import java.util.Set;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.gui.SquidPanel;
import squidpony.squidmath.RNG;

import com.hgames.shared.Game;
import com.hgames.shared.color.Colors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

/**
 * A decorator that decorates cells lit by torches, be it walls or walkable
 * cells.
 * 
 * @author Clément Hurlin
 */
public class CellsPerpetualDecorator extends DecoratingThread {

	/** The transparent colors to simulate the lights, by increasing strength */
	protected static final Color[] lights0;
	/** Another variant, more orange */
	protected static final Color[] lights1;
	/** Another variant, more red */
	protected static final Color[] lights2;

	static {
		lights0 = computeLights(new Color(255, 247, 0));
		lights1 = computeLights(new Color(255, 217, 0));
		lights2 = computeLights(new Color(255, 133, 0));
	}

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
			final Color[] colors = chooseColors(detail);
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

	protected static Color[] chooseColors(RNG detail) {
		switch (detail.nextInt(3)) {
		case 0:
			return lights0;
		case 1:
			return lights1;
		case 2:
			return lights2;
		default:
			throw new IllegalStateException("Bug in RNG::nextInt(int)");
		}
	}

	private static final int start = 20;
	private static final int decrease = 5;

	private static Color[] computeLights(Color stem) {
		final Color[] result = new Color[10];
		result[0] = Colors.setAlpha(stem, start);
		for (int i = 1; i < 10; i++)
			result[i] = Colors.addAlpha(result[i - 1], decrease);

		return result;
	}
}
