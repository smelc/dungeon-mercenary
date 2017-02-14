package com.hgames.gdx.dm.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.persistent.Save;
import com.hgames.gdx.dm.IPlatformDependent;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author smelC
 * 
 * @see ClassChoosingScreen
 */
public class StartupScreen extends AbstractMenuScreen {

	protected boolean loadSave;
	protected boolean showAchievements;
	protected boolean showHighScores;
	protected/* @Nullable */Save<Color> save = null;

	/** Whether there was an error when loading the save */
	protected boolean error = false;

	/** Whether the options screen should be displayed next */
	protected boolean options = false;

	/** Whether the achievements screen should be displayed next */
	protected boolean achievements = false;

	/** Whether the high scores screen should be displayed next */
	protected boolean highScores = false;

	/** Whether the credits screen should be displayed next */
	protected boolean credits = false;

	public StartupScreen(ScreenInput<Color> si) {
		super(si);
		this.loadSave = si.ipd.hasSave();

		final AchievementsAndHighScoresCenter ahsCenter = si.ipd.getAchievementsAndHighScoresCenter();

		this.showAchievements = ahsCenter.supportsGetAchievedAchievements();

		Boolean showHS = null;

		switch (ahsCenter.getHighScoresSupport()) {
		case LOCAL:
		case LOCAL_AND_GLOBAL:
			showHS = true;
			break;
		case NONE:
			showHS = false;
			break;
		}

		assert showHS != null;

		this.showHighScores = showHS;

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
		else if (achievements)
			return new AchievementsLoadingScreen(si);
		else if (highScores)
			return new HighScoresLoadingScreen(si);
		else if (credits)
			return new CreditsScreen(si);
		else {
			if (save == null)
				return new ClassChoosingScreen(si);
			else
				return new GameScreen(si, save, null);
		}
	}

	@Override
	protected AbstractMenuScreen getNextAfterResize() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final HColorCenter<Color> hcc = getColorCenter();
		final Color color = hcc.getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(loadSave ? msgs.continue_() : msgs.newGame(), color));
		result.add(new IColoredString.Impl<Color>(msgs.language(), color));
		if (showAchievements)
			result.add(new IColoredString.Impl<Color>(msgs.achievements(), color));
		if (showHighScores)
			result.add(new IColoredString.Impl<Color>(msgs.highScores(), color));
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
	}

	@Override
	protected void selectedButton(int i) {
		final int showAchievementsOffset = showAchievements ? 1 : 0;
		final int showHighScoresOffset = showHighScores ? 1 : 0;
		if (i == 0) {
			if (loadSave)
				loadGame();
			/*
			 * This'll trigger the creation of a GameScreen if a Save is
			 * available, otherwise ClassChoosingScreen.
			 */
			dispose();
		} else if (i == 1) {
			options = true;
			/* This'll trigger the creation of the OptionScreen */
			dispose();
		} else if (i == 2 && showAchievements) {
			achievements = true;
			/* This'll trigger the creation of the AchievementsScreen */
			dispose();
		} else if (i == 2 + showAchievementsOffset && showHighScores) {
			highScores = true;
			/* This'll trigger the creation of the HighScoresScreen */
			dispose();
		} else if (i == 2 + showAchievementsOffset + showHighScoresOffset) {
			credits = true;
			/* This'll trigger the creation of the CreditsScreen */
			dispose();
		} else if (i == 3 + showAchievementsOffset + showHighScoresOffset) {
			quit();
		} else
			Global.log(SquidTags.SCREEN, "Unknown button index: " + i + " in %s" + getClass().getSimpleName(),
					true);
	}

	@Override
	protected void cancel() {
		/* Do nothing */
	}

	protected void loadGame() {
		final IPlatformDependent ipd = getIPlatformDependent();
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

	protected void quit() {
		getIPlatformDependent().quit();
	}
}
