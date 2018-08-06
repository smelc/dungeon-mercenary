package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.game.IGame;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.messages.IMessages;
import com.hgames.core.player.IWinOrLose;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.widget.TextMenu;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ResumeSaveQuitPanel extends TextMenu {

	private final GDXGame<?> game;

	private ResumeSaveQuitPanel(BitmapFont font, GDXGame<?> game, List<? extends IColoredString<Color>> buttons,
			MenuShortcutsHelper shelper) {
		super(game.gameScreen.getAssetManager(), new TextMenuStyle(font, game.getSizeManager().screenPixelsWidth,
				game.getSizeManager().screenPixelsHeight, false), buttons, shelper);
		this.game = game;
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.OTHER_NO_INNER_MARGIN;
	}

	@Override
	public boolean isInputCapturing() {
		return true;
	}

	@Override
	protected void back() {
		/* 'resume' */
		selectedButton(0);
	}

	@SuppressWarnings("unchecked")
	@Override
	protected void selectedButton(int idx) {
		@SuppressWarnings("rawtypes")
		final IPlatformDependent ipd = getIPlatformDependent();
		if (idx == 0) {
			/* Resume */
			/* Delete this panel */
			game.getMenusManager().closeResumeSaveQuitMenu();
			game.requestRendering();
		} else if (idx == 1) {
			/* Help */
			/* Delete this panel */
			game.getMenusManager().closeResumeSaveQuitMenu();
			/* Open help panel */
			game.getMenusManager().openHelpTextPanel();
		} else if (idx == 2 && ipd.canSave()) {
			/* Save, then quit */
			ipd.save(game.toSave());
			game.gameScreen.goBackToStartupMenu();
			dispose();
		} else if (idx == 2 || idx == 3) {
			/*
			 * If 'i == 2', then 'ipd.canSave()' does not hold, and panels had only two
			 * buttons.
			 */

			final AchievementsAndHighScoresCenter center = game.getAchievementsCenter();
			if (center.supportGetsHighScores()) {
				final HighScore hs = game.getHighScore(new IWinOrLose.Lost(null, game.getExtras().getScore()),
						game.getMessages().fledTheDungeon() + ".");
				center.recordHighScore(null, hs);
			}

			/* Quit without saving */
			/* Destroy current save, if any */
			ipd.destroyCurrentSave();
			game.gameScreen.goBackToStartupMenu();
		} else
			Gdx.app.log(Tags.SCREEN, "Unexpected button index in Resume/Save/Quit screen: " + idx);
	}

	private IPlatformDependent<?> getIPlatformDependent() {
		return game.gameScreen.getIPlatformDependent();
	}

	public static ResumeSaveQuitPanel create(BitmapFont font, GDXGame<?> game) {
		final List<IColoredString<Color>> buttons = buildButtonsText(game.gameScreen.getIPlatformDependent(), game);
		final int nbb = buttons.size();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(game.getColorCenter());
		shelper.setFocusedIndex(nbb, 0);
		final ResumeSaveQuitPanel result = new ResumeSaveQuitPanel(font, game, buttons, shelper);
		result.backgroundColor = game.getColorCenter().getBlack();
		return result;
	}

	private static List<IColoredString<Color>> buildButtonsText(IPlatformDependent<?> ipd, IGame<?, Color> game) {
		final IMessages msgs = game.getMessages();
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final Color c = game.getColorCenter().getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.resume(), c));
		result.add(new IColoredString.Impl<Color>(msgs.help(), c));
		if (ipd.canSave()) {
			result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
			result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		} else
			result.add(new IColoredString.Impl<Color>(msgs.quit(), c));
		return result;
	}
}
