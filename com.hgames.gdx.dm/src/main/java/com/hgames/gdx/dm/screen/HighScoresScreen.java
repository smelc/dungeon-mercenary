package com.hgames.gdx.dm.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.highscores.HighScore;
import com.hgames.core.dm.highscores.HighScores;
import com.hgames.gdx.dm.HAssetManager;
import com.hgames.gdx.dm.input.ScrollPaneInputListener;
import com.hgames.gdx.dm.panel.ConcreteTextPanel;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
// FIXME Make a subtype of ScrollPaneScreen
public class HighScoresScreen extends AbstractScreen<Color> {

	/**
	 * {@code null} should not happen, because we only show this screen if a
	 * Future can indeed be given a List, but being safe below.
	 */
	private final /* @Nullable */ HighScores scores;

	protected /* @Nullable */ ScrollPane scrollPane;

	protected final IMarkup<Color> markup = new GDXMarkup();

	public HighScoresScreen(AbstractScreen.ScreenInput<Color> si, /* @Nullable */ HighScores scores) {
		super(si);
		this.scores = scores;
	}

	@Override
	public void render(float delta) {
		if (scrollPane != null) {
			scrollPane.act(delta);
			stage.draw();
			return;
		}

		/* Contains the title and 'allHS' */
		final VerticalGroup topLevel = new VerticalGroup();
		final VerticalGroup allHS = new VerticalGroup();

		final BitmapFont titleFont = getTitleFont(this);
		final BitmapFont textFont = getTextFont(this);
		textFont.getData().markupEnabled |= true;

		scrollPane = new ScrollPane(topLevel);
		ConcreteTextPanel.installScrollPaneStyle(getAssetManager(), scrollPane, sizeManager.cellWidth,
				sizeManager.cellHeight);

		final float borderSize = getBorderSize(this);
		topLevel.padBottom(borderSize);

		final float externalWidth = getExternalWidth(this, borderSize);

		// final float textDescent = textFont.getDescent();

		final HColorCenter<Color> hcc = getColorCenter();
		final Color white = hcc.getWhite();
		final Color highlight = hcc.getShortcutColor();

		/* The title */
		final Label diffTitle = new Label(global.messages.highScores(),
				new Label.LabelStyle(titleFont, highlight));
		topLevel.addActor(diffTitle);
		topLevel.addActor(allHS);

		/* High scores */
		final List<HighScore> highScores = scores == null ? Collections.<HighScore> emptyList()
				: scores.getHighScores();
		if (highScores == null || highScores.isEmpty()) {
			final Label noHS = new Label(global.messages.youDontHaveAnyHighScoreYet(),
					new Label.LabelStyle(textFont, white));
			allHS.addActor(noHS);
		} else {
			for (HighScore highScore : highScores) {
				final Actor a = toActor(textFont, highScore, white, highlight);
				allHS.addActor(a);
			}
		}

		topLevel.left();
		topLevel.space(borderSize * 2);
		allHS.left();

		/* 'max' is a defense */
		scrollPane.setSize(externalWidth, sizeManager.screenHeight);
		scrollPane.setForceScroll(false, true);
		scrollPane.setFadeScrollBars(false);
		scrollPane.addListener(new ScrollPaneInputListener(scrollPane));
		scrollPane.addListener(new InputListener() {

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
		});

		stage = buildStage();
		stage.addActor(scrollPane);

		stage.setScrollFocus(scrollPane);
		stage.setKeyboardFocus(scrollPane);

		Gdx.input.setInputProcessor(stage);
		Gdx.graphics.requestRendering();
	}

	private Actor toActor(BitmapFont font, HighScore highScore, Color normal, Color highlight) {
		final IColoredString<Color> text = IColoredString.Impl.create();
		final String spacing = "   ";
		text.append("#", normal);
		text.append(String.valueOf(highScore.getLocalRank()), normal);
		text.append(spacing, null);
		text.append(String.valueOf(highScore.getScore()), normal);
		final int global = highScore.getGlobalRank();
		if (0 < global)
			text.append(spacing + "(# " + String.valueOf(global) + " worldwide)", highlight);
		final String date = highScore.getDate();
		if (date != null) {
			final List<String> pieces = new ArrayList<String>(3);
			Utils.split(date, "-", pieces);
			if (pieces.size() == 3) {
				/* Looks like a date I generated */
				try {
					text.append(spacing + this.global.messages.achievedOn() + " "
							+ String.valueOf(Integer.valueOf(pieces.get(0)) + 2000) + "-" + pieces.get(1)
							+ "-" + pieces.get(2), normal);
				} catch (NumberFormatException exc) {
					Global.log(Tags.HIGHSCORES, "Badly formed date in highscores: " + date, false);
					/* Default */
					text.append(spacing + date, normal);
				}
			} else
				text.append(spacing + date, normal);
		}
		final String desc = highScore.getDescription();
		if (desc != null)
			text.append(spacing + desc, normal);
		return new Label(text.presentWithMarkup(markup), new Label.LabelStyle(font, normal));
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new HighScoresScreen(toScreenInput(), scores);
	}

	static BitmapFont getTitleFont(AbstractScreen<?> caller) {
		final HAssetManager ham = caller.getAssetManager();
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return ham.getSerifFont((szm.cellWidth * 3) / 2, false);
	}

	static BitmapFont getTextFont(AbstractScreen<?> caller) {
		final HAssetManager ham = caller.getAssetManager();
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return ham.getSerifFont(szm.cellWidth, true);
	}

	static float getBorderSize(AbstractScreen<?> caller) {
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return szm.cellHeight / 3;
	}

	static float getExternalWidth(AbstractScreen<?> caller, float borderSize) {
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return Math.max(0, szm.screenWidth - (borderSize * 2));
	}
}
