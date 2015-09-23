package com.hgames.shared.ui.mouse;

import java.awt.Color;
import java.awt.event.MouseEvent;

import javax.swing.event.MouseInputListener;

import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

import com.hgames.shared.Global;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.ui.Game;

/**
 * @author Clément Hurlin
 */
public class HGamesMouseInputListener implements MouseInputListener {

	protected boolean on;

	protected final Game game;

	/**
	 * A fresh listener, that does not listen yet.
	 * 
	 * @param game
	 */
	public HGamesMouseInputListener(Game game) {
		this.on = false;
		this.game = game;
	}

	/**
	 * Changes whether this listener listens to events.
	 * 
	 * @param b
	 */
	public void setListening(boolean b) {
		this.on = b;
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		if (!on)
			return;

		if (Global.DEBUG) {
			/* If clicked on a monster, show its wandering/attacking path */
			final Level current = game.getCurrentLevel();
			if (current == null)
				return;
			final Grid grid = current.getGrid();
			if (grid == null)
				return;
			final IStackedGridElements[][] map = grid.getMap();
			if (map == null)
				return;
			final int x = e.getX();
			final int width = map.length;
			if (x < 0 || width <= x)
				/* Weird */
				return;
			final int height = width == 0 ? 0 : map[0].length;
			final int y = e.getY();
			if (y < 0 || height <= y)
				/* Weird */
				return;
			final IStackedGridElements sge = map[x][y];
			if (sge == null)
				/* Weird */
				return;
			if (sge.getKind() != IStackedGridElements.Kind.STACKABLE)
				/* Nothing to do */
				return;
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			final IAnimateElement walker = stack.getWalker();
			if (walker == null)
				/* Nothing to do */
				return;
			game.writeInInfoPanel(walker.toString(), null);
			final MonsterAIState mas = walker.getAIState();
			if (mas == null)
				/* Nothing to do */
				return;
			final Coord[] path = mas.getPathCopy();
			if (path == null)
				/* Nothing to do */
				return;
			final RNG rng = game.getDetailRNG();
			game.highlight(path, new Color(rng.nextInt(256), rng.nextInt(256), rng.nextInt(256), 150));
		}
	}

	@Override
	public void mousePressed(MouseEvent e) {
		if (!on)
			return;
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (!on)
			return;
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		if (!on)
			return;
	}

	@Override
	public void mouseExited(MouseEvent e) {
		if (!on)
			return;
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		if (!on)
			return;
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		if (!on)
			return;
	}

}
