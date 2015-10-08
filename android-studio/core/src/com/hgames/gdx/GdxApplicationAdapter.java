package com.hgames.gdx;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.Coord;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.hgames.gdx.GDXGame.GDXGameInput;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.player.IPlayerInput;

public class GdxApplicationAdapter extends ApplicationAdapter {

	protected SpriteBatch batch;

	protected @Nullable GDXGame game;

	protected Coord screenSize;

	protected int cellWidth;
	protected int cellHeight;

	public GdxApplicationAdapter(Coord screenSize, int cellWidth, int cellHeight) {
		this.screenSize = screenSize;
		this.cellWidth = cellWidth;
		this.cellHeight = cellHeight;
	}

	@Override
	public void create() {
		batch = new SpriteBatch();

		final List<IPlayerInput> players = new ArrayList<IPlayerInput>(1);
		players.add(new IPlayerInput.Impl(IRace.DWARF, "tchoubitchou"));

		final GDXGameInput gi = new GDXGameInput(Global.AMA_TITLE, screenSize, Coord.get(60, 30), Coord.get(
				cellWidth, cellHeight), players, batch);

		this.game = new GDXGame(gi);

		Gdx.input.setInputProcessor(game.getInputProcessor());

		game.go();
	}

	@Override
	public void render() {
		game.render();
	}
}
