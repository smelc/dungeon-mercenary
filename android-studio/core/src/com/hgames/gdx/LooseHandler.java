package com.hgames.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.shared.SizeManager;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Class that fadeouts the current game and make the application move to the
 * kill screen.
 * 
 * @author Clément Hurlin
 */
public class LooseHandler {

	protected final GDXGame game;
	protected final Level<?> level;

	/** In SquidLib's coordinates */
	protected final Coord botLeft;

	/** Whether the handler is done */
	boolean done;

	protected final List<Coord> toFade;

	protected final int hcells;
	protected final int vcells;

	public LooseHandler(GDXGame game) {
		this.game = game;
		this.level = game.getCurrentLevel();
		this.done = false;

		final SizeManager szm = game.getSizeManager();
		this.hcells = szm.getVisibleHorizontalCellsOfMap();
		this.vcells = szm.getVisibleVerticallCellsOfMap();

		this.botLeft = level.getLastBotCellMapDrawn();
		this.toFade = new ArrayList<Coord>((hcells * vcells) / 2);

		final List<IAnimateElement> players = game.getPlayers(false);

		final int xbound = Math.max(0, botLeft.x + hcells);
		final int ybound = Math.max(0, botLeft.y - vcells);
		for (int x = botLeft.x; x < xbound; x++) {
			for (int y = botLeft.y; ybound < y; y--) {
				/*
				 * Try to reduce the number of cells to fade out. This gives a
				 * better effect if only visible cells are fadeouted (no time
				 * period where no cell changes).
				 */
				/* Here we ask the question full-Level wise */
				if (level.knownByPlayers(players, Coord.get(x, y)))
					/* But then we want to record the position viewport-wise */
					toFade.add(Coord.get(x - botLeft.x, botLeft.y - y));
			}
		}
	}

	public void render(float delta) {
		if (done || toFade.isEmpty()) {
			done = true;
			Gdx.app.log(Tags.GAME, "Unexpected but harmless state in LooseHandler.render(float)");
			return;
		}

		final RNG rng = game.getDetailRNG();
		final int randomIdx = rng.between(0, toFade.size());
		final Coord c = toFade.get(randomIdx);
		final int x = c.x;
		final int y = c.y;
		toFade.remove(randomIdx);

		final SquidPanel fowPanel = game.mapFowPanel;
		if (fowPanel != null) {
			/* Here's the fadeout */
			fowPanel.put(x, y, game.getColorCenter().getBlack());
			System.out.println("Blackified " + x + "," + y);

			/* Does nothing */
			// game.rNeeds.global = true;

			final Stage stage = game.getStage();
			// // does nothing
			// // stage.draw();
			final Batch batch = stage.getBatch();
			batch.begin();
			fowPanel.draw(batch, 0);
			batch.end();
		}

		if (toFade.isEmpty())
			done = true;
	}
}
