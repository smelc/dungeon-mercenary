package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.GDXGame.GDXGameInput;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.player.IPlayerInput;

import squidpony.squidmath.Coord;

/**
 * The screen encompassing an instance of {@link GDXGame}.
 * 
 * @author Clément Hurlin
 */
public class GameScreen extends AbstractScreen<Color> {

	protected final GDXGame game;

	public GameScreen(Coord screenSize, int desiredMapCellSize, HColorCenter<Color> colorCenter) {
		super(screenSize, desiredMapCellSize, colorCenter);

		final List<IPlayerInput> players = new ArrayList<IPlayerInput>(1);
		players.add(new IPlayerInput.Impl(IRace.DWARF, "tchoubitchou"));

		final GDXGameInput gi = new GDXGameInput(Global.AMA_TITLE, global, screenSize, sizeManager.cellSize,
				players, colorCenter);

		this.game = new GDXGame(this, gi);

		Gdx.input.setInputProcessor(game.getInputProcessor());

		game.go();
	}

	@Override
	public void render(float delta) {
		game.render(delta);
	}

	@Override
	public AbstractScreen<Color> getNext() {
		return new StartupScreen(sizeManager.toScreenSize(), sizeManager.cellSize, colorCenter);
	}

}
