package com.hgames.gdx.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * A screen opened from {@link GDXGame}.
 * 
 * @author smelC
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
		final Color c = hcc.getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.resume(), c));
		if (ipd.canSave()) {
			result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
			result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		} else
			result.add(new IColoredString.Impl<Color>(msgs.quit(), c));
		return result;
	}

	@Override
	protected boolean showCancelInTip() {
		return true;
	}

	@Override
	protected void postPanelBuildHook() {
		super.postPanelBuildHook();

		/* Focus on 'resume' */
		menu.focusIndex = 0;
	}

	@Override
	public void dispose() {
		if (disposed)
			return;

		disposed = true;

		if (menu != null) {
			final boolean rmed = stage.getActors().removeValue(menu.getMasterGroup(), true);
			assert rmed;
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Setting the game as the input processor");
			Gdx.input.setInputProcessor(game.getInputProcessor());
			if (stage != null) {
				Global.logIfDebug(Tags.INPUT,
						"[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null");
				stage.setKeyboardFocus(null);
			}
		}
	}

}
