package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.messages.IMessages;
import com.hgames.core.player.IWinOrLose;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ResumeSaveQuitPanel extends ConcreteHTextMenu {

	private final GDXGame<?> game;

	public ResumeSaveQuitPanel(GDXGame<?> game) {
		super(game, game.getSizeManager().screenPixelsWidth, game.getSizeManager().screenPixelsHeight);
		this.game = game;

		setButtons(buildButtonsText(game.getGlobal().messages));

		this.bgColor = game.getColorCenter().getBlack();
		this.focusIndex = 0;
	}

	@Override
	public ScrollPane getScrollPane() {
		return scrollPane;
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.OTHER_NO_INNER_MARGIN;
	}

	@Override
	public Actor getActor() {
		return scrollPane;
	}

	@Override
	public float getBorderSize() {
		return 0;
	}

	@Override
	public boolean isActing() {
		return false;
	}

	@Override
	public void drawBorder(Batch batch) {
		drawHelpTip(batch, game.getGlobal().messages, true);
	}

	@Override
	public boolean isInputCapturing() {
		return true;
	}

	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final Color c = game.getColorCenter().getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.resume(), c));
		result.add(new IColoredString.Impl<Color>(msgs.help(), c));
		if (getIPlatformDependent().canSave()) {
			result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
			result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		} else
			result.add(new IColoredString.Impl<Color>(msgs.quit(), c));
		return result;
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
			 * If 'i == 2', then 'ipd.canSave()' does not hold, and panels had
			 * only two buttons.
			 */

			final AchievementsAndHighScoresCenter center = game.getAchievementsCenter();
			if (center.supportGetsHighScores()) {
				final HighScore hs = game.getHighScore(new IWinOrLose.Lost(null, game.getExtras().getScore()),
						game.getGlobal().messages.fledTheDungeon() + ".");
				center.recordHighScore(null, hs);
			}

			/* Quit without saving */
			/* Destroy current save, if any */
			ipd.destroyCurrentSave();
			game.gameScreen.goBackToStartupMenu();
		} else
			Gdx.app.log(Tags.SCREEN, "Unexpected button index in Resume/Save/Quit screen: " + idx);
	}

	@Override
	protected void cancel() {
		/* 'resume' */
		selectedButton(0);
	}

	private IPlatformDependent<?> getIPlatformDependent() {
		return game.gameScreen.getIPlatformDependent();
	}
}
