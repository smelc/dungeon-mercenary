package com.hgames.gdx.screen;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * A screen opened from {@link GDXGame}.
 * 
 * @author Clément Hurlin
 */
public abstract class ResumeSaveQuitScreen extends AbstractMenuScreen {

	protected final GDXGame game;

	public ResumeSaveQuitScreen(ScreenInput<Color> si, Stage stage, GDXGame game, Direction d) {
		super(si);
		this.game = game;
		this.stage = stage;

		this.acting = d != null && d != Direction.NONE;
	}

	@Override
	protected Stage buildStage() {
		return stage;
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = Utils.newArrayListWithCapacity(3);
		final Color c = colorCenter.getDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.resume(), c));
		if (ipd.canSave())
			result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
		result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		return result;
	}

	@Override
	public void dispose() {
		if (disposed)
			return;

		disposed = true;

		if (buttonsPanel != null) {
			stage.getActors().removeValue(buttonsPanel, true);
			Gdx.input.setInputProcessor(game.getInputProcessor());
		}
	}

	@Override
	protected @Nullable AbstractScreen<Color> getNext0() {
		Gdx.app.log(Tags.SCREEN,
				String.format("%s.getNext() should not be called", getClass().getSimpleName()));
		return null;
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		Gdx.app.log(Tags.SCREEN,
				String.format("%s.getNextAfterResize() should not be called", getClass().getSimpleName()));
		return null;
	}

}
