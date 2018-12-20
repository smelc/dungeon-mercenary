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
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.screen.GameScreen.AfterGameScreenKind;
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
				game.getSizeManager().screenPixelsHeight, false, game.getColorCenter().getOverColor()), buttons, shelper);
		this.game = game;
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.FULLSCREEN;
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
		final boolean supportsHelp = game.getTitle().supportsHelp();
		final boolean supportsSave = ipd.canSave();
		final int helpOffset = supportsHelp ? 1 : 0;
		final int saveOffset = supportsSave ? 1 : 0;
		if (idx == 0) {
			/* Resume */
			/* Delete this panel */
			game.getMenusManager().closeResumeSaveQuitMenu();
			game.requestRendering();
		} else if (idx == 1) {
			/* Options */
			game.gameScreen.next = AfterGameScreenKind.OPTIONS;
			game.gameScreen.dispose();
			dispose();
		} else if (idx == 2 && supportsHelp) {
			/* Help */
			/* Delete this panel */
			game.getMenusManager().closeResumeSaveQuitMenu();
			/* Open help panel */
			game.getMenusManager().openHelpTextPanel();
		} else if ((idx == 2 + helpOffset) && supportsSave) {
			/* Save, then quit */
			final Save<?, Color> save = game.toSave();
			assert save.wsave == null != game.getTitle().useWorldMap();
			ipd.save(save);
			game.gameScreen.goBackToStartupMenu();
			dispose();
		} else if (idx == (2 + helpOffset + saveOffset)) {
			/* Quit without saving */
			final AchievementsAndHighScoresCenter center = game.getAchievementsCenter();
			if (center.supportGetsHighScores()) {
				final HighScore hs = game.getHighScore(new IWinOrLose.Lost(null, game.getExtras().getScore()),
						game.getMessages().fledTheDungeon() + ".");
				center.recordHighScore(null, hs);
			}

			/* Destroy current save, if any */
			ipd.destroyCurrentSave();
			game.gameScreen.goBackToStartupMenu();
			dispose();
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
		final Color bg = game.getColorCenter().getBlack().cpy();
		bg.a = 0.9f;
		result.backgroundColor = bg;
		return result;
	}

	private static List<IColoredString<Color>> buildButtonsText(IPlatformDependent<?> ipd, IGame<?, Color> game) {
		final IMessages msgs = game.getMessages();
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final Color c = game.getColorCenter().getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.Resume(), c));
		result.add(new IColoredString.Impl<Color>(msgs.Options(), c));
		if (game.getTitle().supportsHelp())
			result.add(new IColoredString.Impl<Color>(msgs.Help(), c));
		if (ipd.canSave()) {
			result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
			result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		} else
			result.add(new IColoredString.Impl<Color>(msgs.quit(), c));
		return result;
	}
}
