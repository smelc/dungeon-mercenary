package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.persistent.Save;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author smelC
 */
public class StartupScreen extends AbstractMenuScreen {

	protected boolean loadSave;
	protected/* @Nullable */Save<Color> save = null;

	/** Whether there was an error when loading the save */
	protected boolean error = false;

	/** Whether the options screen should be displayed next */
	protected boolean options = false;

	public StartupScreen(ScreenInput<Color> si) {
		super(si);
		this.loadSave = ipd.hasSave();

		// To have log in HTML
		// Gdx.app.setLogLevel(com.badlogic.gdx.Application.LOG_INFO);
	}

	@Override
	public AbstractScreen<Color> getNext0() {
		final ScreenInput<Color> si = toScreenInput();
		if (error)
			return new StartupScreen(si);
		else if (options)
			return new OptionScreen(si);
		else
			return new GameScreen(si, save);
	}

	@Override
	protected AbstractMenuScreen getNextAfterResize() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final Color color = hcc.getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(loadSave ? msgs.continue_() : msgs.newGame(), color));
		result.add(new IColoredString.Impl<Color>(msgs.language(), color));
		result.add(new IColoredString.Impl<Color>(msgs.credits(), color));
		result.add(new IColoredString.Impl<Color>(msgs.quit(), color));
		return result;
	}

	@Override
	protected boolean showCancelInTip() {
		return false;
	}

	@Override
	protected void postPanelBuildHook() {
		super.postPanelBuildHook();

		menu.focusIndex = 0;

		// final Color color = hcc.getDefaultTextColor();
		// final int w = buttonsPanel.getGridWidth();
		// final int vlen = Global.VERSION.length() + 1;
		// if (vlen <= w) {
		// buttonsPanel.putBottomLeft(IColoredString.Impl.<Color> create("V" +
		// Global.VERSION, null));
		//
		// final IColoredString<Color> legend = new
		// IColoredString.Impl<Color>();
		// legend.append("Coded with ", color);
		// legend.append("♥", colorCenter.get(255, 0, 0));
		// legend.append(" by smelC", color);
		//
		// if (vlen + 1 + legend.length() <= w)
		// buttonsPanel.putBottomRight(legend);
		// }
		// super.postPanelBuildHook();
	}

	@Override
	protected Direction getSlidingDirection() {
		return Direction.NONE;
	}

	@Override
	protected void selectedButton(int i) {
		if (i == 0) {
			if (loadSave)
				loadGame();
			/* This'll trigger the creation of a GameScreen */
			dispose();
		} else if (i == 1) {
			options();
			/* This'll trigger the creation of the OptionScreen */
			dispose();
		} else if (i == 2)
			credits();
		else if (i == 3)
			quit();
		else
			Gdx.app.log(SquidTags.SCREEN,
					"Unknown button index: " + i + " in %s" + getClass().getSimpleName());
	}

	@Override
	protected void cancel() {
		/* Do nothing */
	}

	protected void loadGame() {
		if (ipd.canSave())
			save = ipd.load();
		assert loadSave;
		if (save == null) {
			// buttonsPanel.putBottomRight(
			// IColoredString.Impl.<Color> create("Ooops I could not load the
			// save file", null));
			/*
			 * Not very nice, but hey you need to be able to create a new game
			 * again
			 */
			ipd.destroyCurrentSave();
			error = true;
		}
	}

	protected void options() {
		options = true;
	}

	protected void credits() {
		/* 'Credits' CH Implement me */
	}

	protected void quit() {
		ipd.quit();
	}
}
