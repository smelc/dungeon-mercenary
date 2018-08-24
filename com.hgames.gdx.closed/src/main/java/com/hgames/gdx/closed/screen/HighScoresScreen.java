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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.highscores.HighScores;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public class HighScoresScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	/**
	 * {@code null} should not happen, because we only show this screen if a
	 * Future can indeed be given a List, but being safe below.
	 */
	private final /* @Nullable */ HighScores scores;

	public HighScoresScreen(AbstractScreen.ScreenInput<I, Color> si, /* @Nullable */ HighScores scores) {
		super(si);
		this.scores = scores;
	}

	@Override
	protected Actor buildMaster() {
		final Table table = new Table();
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
		final Label diffTitle = new Label(msgs.highScores(),
				new Label.LabelStyle(titleFont, highlight));
		table.add(diffTitle).align(Align.center);
		table.row();

		final float w = table.getWidth();

		/* High scores */
		final IMarkup<Color> markup = new GDXMarkup();
		final List<HighScore> highScores = scores == null ? Collections.<HighScore> emptyList()
				: scores.getHighScores();
		if (highScores == null || highScores.isEmpty()) {
			final Label noHS = new Label(msgs.youDontHaveAnyHighScoreYet(),
					new Label.LabelStyle(textFont, white));
			table.add(noHS).align(Align.left);
		} else {
			for (HighScore highScore : highScores) {
				final Actor a = toActor(markup, textFont, highScore, white, highlight);
				a.setWidth(w);
				table.add(a).align(Align.left);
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

	private Actor toActor(IMarkup<Color> markup, BitmapFont font, HighScore highScore, Color normal,
			Color highlight) {
		final IColoredString<Color> text = IColoredString.Impl.create();
		final int localRank = highScore.getLocalRank();
		if (0 <= localRank) {
			text.append("#", normal);
			text.append(String.valueOf(highScore.getLocalRank()), normal);
		}
		/* else should not happen but being safe */
		text.append(String.valueOf(highScore.getScore()), normal);
		final int globalRank = highScore.getGlobalRank();
		if (0 < globalRank)
			text.append("(# " + String.valueOf(globalRank) + " worldwide)", highlight);
		final String date = highScore.getDate();
		if (date != null) {
			final List<String> pieces = new ArrayList<String>(3);
			Utils.split(date, "-", pieces);
			if (pieces.size() == 3) {
				/* Looks like a date I generated */
				try {
					text.append(msgs.achievedOn() + " 20" + String.valueOf(pieces.get(0))
							+ "-" + pieces.get(1)
							+ "-" + pieces.get(2), normal);
				} catch (NumberFormatException exc) {
					Global.log(Tags.HIGHSCORES, "Badly formed date in highscores: " + date, false);
					/* Default */
					text.append(date, normal);
				}
			} else
				text.append(date, normal);
		}
		final String desc = highScore.getDescription();
		if (desc != null)
			text.append(desc, normal);
		return new TextPanel(markup, font, Collections.singletonList(text), PanelKind.FULLSCREEN, true);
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
