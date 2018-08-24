package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public class HighScoresScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	/**
	 * {@code null} should not happen, because we only show this screen if a Future
	 * can indeed be given a List, but being safe below.
	 */
	private final /* @Nullable */ HighScores scores;

	public HighScoresScreen(AbstractScreen.ScreenInput<I, Color> si, /* @Nullable */ HighScores scores) {
		super(si);
		this.scores = scores;
	}

	@Override
	protected Actor buildMaster() {
		final Table table = new Table();
		table.defaults().align(Align.left);

		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		table.setWidth(width);

		final BitmapFont titleFont = getTitleFont(this);
		final BitmapFont textFont = getTextFont(this);
		textFont.getData().markupEnabled |= true;

		final HColorCenter<Color> hcc = getColorCenter();
		final Color white = hcc.getWhite();
		final Color highlight = hcc.getShortcutColor();

		/* The title */
		final Label diffTitle = new Label(msgs.highScores(), new Label.LabelStyle(titleFont, highlight));
		table.add(diffTitle).colspan(3);
		table.row();

		/* High scores */
		final List<HighScore> highScores = scores == null ? Collections.<HighScore>emptyList() : scores.getHighScores();
		if (highScores == null || highScores.isEmpty()) {
			final Label noHS = new Label(msgs.youDontHaveAnyHighScoreYet(), new Label.LabelStyle(textFont, white));
			table.add(noHS);
		} else {
			for (HighScore highScore : highScores) {
				addActors(table, textFont, highScore, white, highlight);
				table.row();
			}
		}

		return table;
	}

	@SuppressWarnings("unused")
	private EventListener getInputListener() {
		return new InputListener() {

			private boolean first = true;

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* Wanna receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				dispose();
			}

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* Wanna receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (first) {
					first = false;
					return false;
				}
				final YMoveKind d = UIUtil.YMoveKind.of(keycode, true);
				if (d != null)
					/* Handled by ScrollPaneInputListener */
					return false;
				else {
					dispose();
					return true;
				}
			}
		};
	}

	private void addActors(Table parent, BitmapFont font, HighScore highScore, Color normal, Color highlight) {
		final int rightPad = (font.getData().getGlyph(' ').width) * 2;
		{
			/* Local Rank */
			final int localRank = highScore.getLocalRank();
			if (0 <= localRank) {
				final Label label = new Label("#" + String.valueOf(highScore.getLocalRank()),
						new LabelStyle(font, normal));
				parent.add(label).padRight(rightPad);
			}
			/* else should not happen but being safe */
		}
		{
			/* Score */
			final Label label = new Label(String.valueOf(highScore.getScore()), new LabelStyle(font, normal));
			parent.add(label).padRight(rightPad);
		}
		{
			/* Global Rank */
			final int globalRank = highScore.getGlobalRank();
			if (0 < globalRank) {
				final Label label = new Label("(# " + String.valueOf(globalRank) + " worldwide)",
						new LabelStyle(font, highlight));
				parent.add(label).padRight(rightPad);
			}
		}
		final String date = highScore.getDate();
		final String desc = highScore.getDescription();
		if (date != null) {
			final List<String> pieces = new ArrayList<String>(3);
			Utils.split(date, "-", pieces);
			String text = null;
			if (pieces.size() == 3) {
				/* Looks like a date I generated */
				try {
					text = msgs.achievedOn() + " 20" + String.valueOf(pieces.get(0)) + "-" + pieces.get(1) + "-"
							+ pieces.get(2);
				} catch (NumberFormatException exc) {
					Global.log(Tags.HIGHSCORES, "Badly formed date in highscores: " + date, false);
					/* Default */
					text = date;
				}
			} else
				text = date;
			if (text != null) {
				final Label label = new Label(text, new LabelStyle(font, normal));
				final Cell<Label> cell = parent.add(label);
				if (desc != null)
					cell.padRight(rightPad);
			}
		}
		{
			/* Description */
			if (desc != null)
				parent.add(new Label(desc, new LabelStyle(font, normal)));
		}
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new HighScoresScreen<I>(toScreenInput(), scores);
	}

	static BitmapFont getTitleFont(AbstractScreen<?, ?> caller) {
		final HAssetManager ham = caller.getAssetManager();
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return ham.getSerifFont((szm.cellWidth * 3) / 2, false);
	}

	static BitmapFont getTextFont(AbstractScreen<?, ?> caller) {
		final HAssetManager ham = caller.getAssetManager();
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return ham.getSerifFont(szm.cellWidth, true);
	}

	static float getPadSize(AbstractScreen<?, ?> caller) {
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return szm.cellHeight / 3;
	}
}
