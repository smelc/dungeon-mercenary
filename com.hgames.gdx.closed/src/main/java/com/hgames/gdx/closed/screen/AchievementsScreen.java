package com.hgames.gdx.closed.screen;

import java.util.EnumSet;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.actor.ActorLiner;
import com.hgames.gdx.actor.FixedWidthTextActor;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.IColorCenter;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public class AchievementsScreen<I extends ILevelIdentifier> extends ScrollPaneScreen<I, Color, VerticalGroup> {

	protected final EnumSet<Achievement> achieveds;
	protected final IMarkup<Color> markup = new GDXMarkup();
	// FIXME CH Do not use me anymore
	private /* @Nullable */ ShapeRenderer renderer;

	public AchievementsScreen(AbstractScreen.ScreenInput<I, Color> si, EnumSet<Achievement> achieveds) {
		super(si);
		this.achieveds = achieveds;
	}

	@Override
	protected VerticalGroup getMaster() {
		return new VerticalGroup();
	}

	@Override
	protected void init(VerticalGroup all) {
		final BitmapFont titleFont = HighScoresScreen.getTitleFont(this);
		final BitmapFont subtitleFont = getSubTitleFont(this);
		final BitmapFont textFont = HighScoresScreen.getTextFont(this);

		final Color black = colorCenter.getBlack();
		final Color grey = colorCenter.get(50, 50, 50);
		final Color white = colorCenter.getWhite();

		renderer = new ShapeRenderer();

		final float padSize = HighScoresScreen.getPadSize(this);
		all.padTop(padSize);
		all.space((padSize * 2) + 4);
		all.padBottom(padSize);

		final float w = all.getWidth();
		final float textDescent = textFont.getDescent();

		final EnumSet<AchievementDifficulty> seens = EnumSet.noneOf(AchievementDifficulty.class);

		final HTitle<I> title = getTitle();

		for (final Achievement a : Achievement.byDifficulty(title)) {
			final AchievementDifficulty difficulty = a.getDifficulty();
			final boolean added = seens.add(difficulty);
			final Color titleColor = toColor(colorCenter, difficulty);
			if (added) {
				final EnumSet<Achievement> ofThisDifficulty = Achievement.ofDifficulty(title, difficulty);
				final int total = ofThisDifficulty.size();
				ofThisDifficulty.retainAll(achieveds);
				final int obtained = ofThisDifficulty.size();
				/* The first achievement with this difficulty, put header */
				final Label diffTitle = new Label(msgs.achievements(difficulty) + " (" + obtained + "/" + total + ")",
						new Label.LabelStyle(titleFont, titleColor));
				all.addActor(diffTitle);

			}
			final VerticalGroup singleAchievement = new VerticalGroup();
			final boolean achieved = achieveds.contains(a);
			final Label label = new Label(msgs.achievementBrief(a),
					new Label.LabelStyle(subtitleFont, achieved ? titleColor : grey));
			label.setWidth(w);
			singleAchievement.addActor(label);
			final boolean disclosed = achieved || !a.secret();
			final ColoredStringList<Color> text = ColoredStringList.create(1);
			text.addColoredText(disclosed ? msgs.achievementDescription(a) : msgs.lockedAchievement(),
					achieved ? white : grey);
			final Actor descActor = new FixedWidthTextActor<>(textFont, text, markup);
			descActor.setWidth(w);
			singleAchievement.addActor(descActor);

			singleAchievement.left();
			singleAchievement.setWidth(w);

			final Container<?> padder = new Container<Actor>(singleAchievement);
			padder.padTop(textDescent);
			padder.padBottom(-textDescent + padSize);

			final ActorLiner<Actor> liner = new ActorLiner<Actor>(renderer, padder, Align.top | Align.bottom, 1, black);
			all.addActor(liner);
		}

		all.left();
	}

	@Override
	protected InputListener getInputListener() {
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

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new AchievementsScreen<I>(toScreenInput(), achieveds);
	}

	@Override
	public void dispose() {
		super.dispose();

		Disposables.safeDisposeRenderer(renderer);
		renderer = null;
	}

	static Color toColor(IColorCenter<Color> colorCenter, AchievementDifficulty diff) {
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

	static BitmapFont getSubTitleFont(AbstractScreen<?, ?> caller) {
		final HAssetManager ham = caller.getAssetManager();
		final ScreenSizeManager szm = caller.getScreenSizeManager();
		return ham.getSerifFont((szm.cellWidth * 4) / 3, false);
	}

}
