package com.hgames.gdx;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.Coord;

import com.badlogic.gdx.ApplicationAdapter;
import com.hgames.gdx.screen.StartupScreen;

public class GdxApplicationAdapter extends ApplicationAdapter {

	protected final GDXColorCenter colorCenter = new GDXColorCenter();

	protected @Nullable GDXGame game;
	protected @Nullable StartupScreen startup;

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

		startup = new StartupScreen(screenSize, desiredCellSize, colorCenter);
	}

	@Override
	public void render() {
		if (startup == null)
			game.render();
		else
			startup.render(0);
	}

	@Override
	public void resize(int width, int height) {
		// game.resize(width, height);
	}

}
