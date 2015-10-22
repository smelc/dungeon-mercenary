package com.hgames.gdx;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.Coord;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.color.ColorCenter;
import com.hgames.gdx.screen.AbstractScreen;
import com.hgames.gdx.screen.StartupScreen;
import com.hgames.shared.color.HColorCenter;

public class GdxApplicationAdapter extends ApplicationAdapter {

	protected final HColorCenter<Color> colorCenter = new ColorCenter();

	protected @Nullable GDXGame game;
	protected @Nullable AbstractScreen<?> screen;

	protected Coord screenSize;

	protected final int desiredCellSize;

	/**
	 * @param screenSize
	 *            The size of the screen.
	 * @param desiredCellSize
	 *            The desired size of (map) cells, or {@code -1} to let the game
	 *            choose.
	 */
	public GdxApplicationAdapter(Coord screenSize, int desiredCellSize) {
		this.screenSize = screenSize;
		this.desiredCellSize = desiredCellSize;
	}

	@Override
	public void create() {
		// final List<IPlayerInput> players = new ArrayList<IPlayerInput>(1);
		// players.add(new IPlayerInput.Impl(IRace.DWARF, "tchoubitchou"));
		//
		// final GDXGameInput gi = new GDXGameInput(Global.AMA_TITLE,
		// screenSize, Coord.get(60, 30),
		// desiredCellSize, players);
		//
		// this.game = new GDXGame(gi);
		//
		// Gdx.input.setInputProcessor(game.getInputProcessor());
		//
		// game.go();

		screen = new StartupScreen(screenSize, desiredCellSize, colorCenter);
	}

	@Override
	public void render() {
		if (screen.isDisposed()) {
			screen = screen.getNext();
			if (screen == null)
				/* FIXME CH Quit */
				System.exit(0);

			/* Render next screen */
			screen.render(0);
		} else
			screen.render(0);
	}

	@Override
	public void resize(int width, int height) {
		// game.resize(width, height);
	}

}
