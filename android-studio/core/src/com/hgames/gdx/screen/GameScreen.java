package com.hgames.gdx.screen;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Game.GameInput;
import com.hgames.shared.andmyaxe.AMALevelGenerator;
import com.hgames.shared.level.DepthsSeenRecorder;
import com.hgames.shared.level.LevelGenerator;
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
		final DepthsSeenRecorder depthsSeen = save == null ? new DepthsSeenRecorder() : save.depthsSeen;
		final LevelGenerator lg = new AMALevelGenerator(rng, global, depthsSeen);
		final GameInput<Color> gi = new GameInput<Color>(rng, global, si.screenSize, sizeManager.cellSize,
				colorCenter, lg, depthsSeen);
		this.game = new GDXGame(this, gi, save);

		Gdx.input.setInputProcessor(game.getInputProcessor());

		game.go();
	}

	@Override
	public void render(float delta) {
		game.render(delta);
	}

	@Override
	public void resize(int width, int height) {
		/*
		 * Do not call super.resize. We don't dispose this screen when a resize
		 * occurs
		 */
		resize0(width, height);

		game.handleResize(width, height);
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
	protected AbstractScreen<Color> getNext0() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return this;
	}

}
