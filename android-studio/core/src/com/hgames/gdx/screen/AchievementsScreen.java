package com.hgames.gdx.screen;

import java.util.EnumSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.hgames.gdx.HAssetManager;
import com.hgames.gdx.input.ScrollPaneInputListener;
import com.hgames.gdx.panel.ConcreteTextPanel;
import com.hgames.shared.Utils;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.achievements.Achievement.AchievementDifficulty;

import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public class AchievementsScreen extends AbstractScreen<Color> {

	protected final EnumSet<Achievement> achieveds;

	protected /* @Nullable */ ScrollPane scrollPane;

	public AchievementsScreen(AbstractScreen.ScreenInput<Color> si, EnumSet<Achievement> achieveds) {
		super(si);
		this.achieveds = achieveds;
	}

	@Override
	public void render(float delta) {
		if (scrollPane != null) {
			scrollPane.act(delta);
			stage.draw();
			return;
		}

		final VerticalGroup all = new VerticalGroup();

		final BitmapFont titleFont = getTitleFont();
		final BitmapFont subtitleFont = getSubTitleFont();
		final BitmapFont textFont = getTextFont();

		final Color black = colorCenter.getBlack();
		final Color grey = colorCenter.get(50, 50, 50);
		final Color white = colorCenter.getWhite();

		final ShapeRenderer sr = new ShapeRenderer();

		scrollPane = new ScrollPane(all);
		ConcreteTextPanel.installScrollPaneStyle(getAssetManager(), scrollPane, sizeManager.cellWidth,
				sizeManager.cellHeight);
		// final float scrollbarWidth =
		// ConcreteTextPanel.getScrollbarSize(scrollPane, false, true);

		final float borderSize = sizeManager.cellHeight / 3;
		all.padTop(borderSize);
		all.space((borderSize * 2) + 4);
		all.padBottom(borderSize);

		// Code copied in HighScoresScreen
		final float externalWidth = Math.max(0, sizeManager.screenWidth - (borderSize * 2));
		final float internalWidth = externalWidth;
		final float textDescent = textFont.getDescent();

		final EnumSet<AchievementDifficulty> seens = EnumSet.noneOf(AchievementDifficulty.class);

		for (final Achievement a : Achievement.byDifficulty()) {
			final AchievementDifficulty difficulty = a.getDifficulty();
			final boolean added = seens.add(difficulty);
			final Color titleColor = toColor(difficulty);
			if (added) {
				final EnumSet<Achievement> ofThisDifficulty = Achievement.ofDifficulty(difficulty);
				final int total = ofThisDifficulty.size();
				ofThisDifficulty.retainAll(achieveds);
				final int obtained = ofThisDifficulty.size();
				/* The first achievement with this difficulty, put header */
				final Label diffTitle = new Label(
						global.messages.achievements(difficulty) + " (" + obtained + "/" + total + ")",
						new Label.LabelStyle(titleFont, titleColor));
				all.addActor(diffTitle);

			}
			final VerticalGroup singleAchievement = new VerticalGroup() {

				@Override
				public void draw(Batch batch, float parentAlpha) {
					super.draw(batch, parentAlpha);

					final float x = getX();
					final float y = getY();
					final float topy = y + getHeight() - borderSize;

					batch.end();
					final Matrix4 m = batch.getTransformMatrix();
					sr.setTransformMatrix(m);
					sr.begin(ShapeType.Filled);
					sr.setColor(black);
					sr.rect(x, y - borderSize + textDescent, internalWidth, 1);
					sr.rect(x, topy, internalWidth, 1);
					sr.end();
					batch.begin();
				}
			};
			final boolean achieved = achieveds.contains(a);
			final Label title = new Label(global.messages.achievementBrief(a),
					new Label.LabelStyle(subtitleFont, achieved ? titleColor : grey));
			title.setWidth(internalWidth - (borderSize * 2));
			singleAchievement.addActor(title);
			final boolean disclosed = achieved || !a.secret();
			final Actor descActor = new Label(
					disclosed ? global.messages.achievementDescription(a)
							: global.messages.lockedAchievement(),
					new Label.LabelStyle(textFont, achieved ? white : grey));
			descActor.setWidth(internalWidth - (borderSize * 2));
			singleAchievement.addActor(descActor);

			singleAchievement.left();
			singleAchievement.setWidth(internalWidth);
			all.addActor(singleAchievement);
		}

		all.left();
		all.setWidth(internalWidth);

		/* 'max' is a defense */
		scrollPane.setSize(externalWidth, sizeManager.screenHeight);
		// all.setX(borderSize);
		// scrollPane.setX(borderSize);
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

	@Override
	protected AbstractScreen<Color> getNext0() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new AchievementsScreen(toScreenInput(), achieveds);
	}

	/* Copied in HighScoresScreen */
	private BitmapFont getTitleFont() {
		final HAssetManager ham = getAssetManager();
		return ham.getSerifFont((sizeManager.cellWidth * 3) / 2, false);
	}

	private BitmapFont getSubTitleFont() {
		final HAssetManager ham = getAssetManager();
		return ham.getSerifFont((sizeManager.cellWidth * 4) / 3, false);
	}

	/* Copied in HighScoresScreen */
	private BitmapFont getTextFont() {
		final HAssetManager ham = getAssetManager();
		return ham.getSerifFont(sizeManager.cellWidth, true);
	}

	private Color toColor(AchievementDifficulty diff) {
		switch (diff) {
		case BRONZE:
			return colorCenter.get(177, 108, 65);
		case SILVER:
			return colorCenter.get(179, 179, 179);
		case GOLD:
			return colorCenter.get(255, 191, 0);
		case PLATINUM:
			return colorCenter.get(215, 215, 215);
		}
		throw Utils.newUnmatchedISE(diff);
	}

}
