package com.hgames.gdx.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 */
public class ClassChoosingScreen extends AbstractScreen<Color> {

	protected /* @Nullable */ ScrollPane scrollPane;

	protected com.hgames.shared.player.Class chosen = com.hgames.shared.player.Class.DEFAULT;

	protected final IMarkup<Color> markup = new GDXMarkup();

	public ClassChoosingScreen(AbstractScreen.ScreenInput<Color> si) {
		super(si);
	}

	@Override
	public void render(float delta) {
		if (scrollPane != null) {
			scrollPane.act(delta);
			stage.draw();
			return;
		}

		final VerticalGroup all = new VerticalGroup();

		final BitmapFont titleFont = HighScoresScreen.getTitleFont(this);
		final BitmapFont subtitleFont = AchievementsScreen.getSubTitleFont(this);
		final BitmapFont textFont = HighScoresScreen.getTextFont(this);

		final Color black = colorCenter.getBlack();
		final Color grey = colorCenter.get(50, 50, 50);
		final Color white = colorCenter.getWhite();

		final VerticalGroup classg = new VerticalGroup();
		addClasses(classg);
		all.addActor(classg);
	}

	private void addClasses(VerticalGroup group) {
		for (com.hgames.shared.player.Class clazz : com.hgames.shared.player.Class.values()) {
			final VerticalGroup singleClazz = new VerticalGroup() {

				@Override
				public void draw(Batch batch, float parentAlpha) {
					super.draw(batch, parentAlpha);

//					final float x = getX();
//					final float y = getY();
//					final float topy = y + getHeight() - borderSize;
//
//					batch.end();
//					final Matrix4 m = batch.getTransformMatrix();
//					sr.setTransformMatrix(m);
//					sr.begin(ShapeType.Filled);
//					sr.setColor(black);
//					sr.rect(x, y - borderSize + textDescent, internalWidth, 1);
//					sr.rect(x, topy, internalWidth, 1);
//					sr.end();
//					batch.begin();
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
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		return new GameScreen(toScreenInput(), null, chosen);
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new ClassChoosingScreen(toScreenInput());
	}

}
