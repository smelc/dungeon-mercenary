package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.Coord;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.GDXGame.GDXGameInput;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.player.IPlayerInput;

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

		final GDXGameInput gi = new GDXGameInput(Global.AMA_TITLE, screenSize, Coord.get(60, 30),
				sizeManager.cellSize, players, colorCenter);

		this.game = new GDXGame(gi);

		Gdx.input.setInputProcessor(game.getInputProcessor());

		game.go();
	}

	@Override
	public void render(float delta) {
		game.render();
	}

	@Override
	public @Nullable AbstractScreen<Color> getNext() {
		/* For the moment */
		return null;
	}

}
