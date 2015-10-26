package com.hgames.gdx.screen;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * A screen opened from {@link GDXGame}.
 * 
 * @author Clément Hurlin
 */
public abstract class ResumeSaveQuitScreen extends AbstractMenuScreen {

	protected final GDXGame game;

	protected boolean acting = true;

	public ResumeSaveQuitScreen(Coord screenSize, int mapCellSize, HColorCenter<Color> colorCenter,
			Stage stage, GDXGame game) {
		super(screenSize, mapCellSize, colorCenter);
		this.game = game;
		this.stage = stage;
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
		result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
		result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		return result;
	}

	@Override
	protected void postPanelBuildHook(ButtonsPanel<Color> bPanel) {
		bPanel.setPosition(0, sizeManager.screenHeight);
		acting = true;
		bPanel.addAction(Actions.sequence(Actions.moveTo(0, 0, 0.5f), Actions.run(new Runnable() {
			@Override
			public void run() {
				ResumeSaveQuitScreen.this.acting = false;
			}
		})));
	}

	@Override
	public boolean needActing() {
		return acting;
	}

	@Override
	protected void preAct() {
		/* We need to redraw the game, to avoid glitches */
		game.putAll(true);
	}

	@Override
	public @Nullable AbstractScreen<Color> getNext() {
		Gdx.app.log("screen", String.format("%s.getNext() should not be called", getClass().getSimpleName()));
		return null;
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

}
