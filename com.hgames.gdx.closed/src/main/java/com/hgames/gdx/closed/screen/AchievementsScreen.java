package com.hgames.gdx.closed.screen;

import java.util.EnumSet;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.IColorCenter;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * @author smelC
 */
public class AchievementsScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	protected final EnumSet<Achievement> achieveds;
	protected final IMarkup<Color> markup = new GDXMarkup();

	public AchievementsScreen(AbstractScreen.ScreenInput<I, Color> si, EnumSet<Achievement> achieveds) {
		super(si);
		this.achieveds = achieveds;
	}

	@Override
	protected Actor buildMaster() {
		final BitmapFont titleFont = HighScoresScreen.getTitleFont(this);
		final BitmapFont subtitleFont = getSubTitleFont(this);
		final BitmapFont textFont = HighScoresScreen.getTextFont(this);

		final Color black = colorCenter.getBlack();
		final Color grey = colorCenter.get(50, 50, 50);
		final Color white = colorCenter.getWhite();

		final float padSize = HighScoresScreen.getPadSize(this);
		final Table all = new Table();

		final ScreenSizeManager ssm = getScreenSizeManager();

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
				diffTitle.setWidth(ssm.screenWidth);
				all.add(diffTitle);
				all.row();
			}
			final Table singleAchievementTable = new Table();
			singleAchievementTable.setWidth(ssm.screenWidth);
			// singleAchievementTable.left();
			final boolean achieved = achieveds.contains(a);
			{
				final Label achievementTitleLabel = new Label(msgs.achievementBrief(a),
						new Label.LabelStyle(subtitleFont, achieved ? titleColor : grey));
				achievementTitleLabel.setWidth(ssm.screenWidth);
				singleAchievementTable.add(achievementTitleLabel).align(Align.center);
				singleAchievementTable.row();
			}
			{
				final boolean disclosed = achieved || !a.secret();
				final IColoredString<Color> text = IColoredString.Impl.<Color>create();
				text.append(disclosed ? msgs.achievementDescription(a) : msgs.lockedAchievement(),
						achieved ? white : grey);
				final Actor achievementTextLabel = new Label(text.presentWithMarkup(markup), new LabelStyle(textFont, null));
				achievementTextLabel.setWidth(ssm.screenWidth);
				singleAchievementTable.add(achievementTextLabel).align(Align.left);
			}
			all.add(singleAchievementTable);
			all.row();
		}

		return all;
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new AchievementsScreen<I>(toScreenInput(), achieveds);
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
