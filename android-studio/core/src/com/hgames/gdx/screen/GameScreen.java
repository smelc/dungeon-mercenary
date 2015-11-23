package com.hgames.gdx.screen;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Game.GameInput;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.persistent.Save;

import squidpony.squidmath.RNG;

/**
 * The screen encompassing an instance of {@link GDXGame}.
 * 
 * @author Clément Hurlin
 */
public class GameScreen extends AbstractScreen<Color> {

	protected final GDXGame game;

	/**
	 * @param si
	 * @param save
	 *            The save to use if any.
	 */
	public GameScreen(ScreenInput<Color> si, @Nullable Save save) {
		super(si);

		final RNG rng = save == null ? new RNG() : save.stable;
		final GameInput<Color> gi = new GameInput<Color>(rng, global, si.screenSize, sizeManager.cellSize,
				colorCenter, new AMALevelGenerator(rng, global));
		this.game = new GDXGame(this, gi, save);

		Gdx.input.setInputProcessor(game.getInputProcessor());

		game.go();
	}

	@Override
	public void render(float delta) {
		game.render(delta);
	}

	@Override
	public void pause() {
		game.pause();
	}

	@Override
	public void resume() {
		game.resume();
	}

	@Override
	public AbstractScreen<Color> getNext() {
		return new StartupScreen(toScreenInput());
	}

}
