package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.hgames.core.Global;
import com.hgames.core.HPropertiesValues;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.closed.widget.BracketsChoices;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * @author smelC
 */
public final class OptionsScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	protected boolean recreate = false;

	public OptionsScreen(ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	protected Actor buildMaster() {
		final Table master = new Table();
		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		master.setWidth(width);

		final HColorCenter<Color> hcc = getColorCenter();
		final HPanelBuilder hpb = getPanelBuilder();

		final Color colorEnabled = hcc.getWhite();
		final Color colorDisabled = hcc.getDisabledButtonColor();
		final Color colorFocused = hcc.getFocusColor();

		final int cellSize = getCellSize();
		final BitmapFont titleFont = getTitleFont();
		final BitmapFont font = hpb.getFontSafely(false, cellSize);

		{
			/* Title */
			final LabelStyle sty = new LabelStyle(titleFont,
					AchievementsScreen.toColor(hcc, AchievementDifficulty.GOLD));
			final Label title = new Label(msgs.Options(), sty);
			master.add(title).colspan(2).padBottom(titleFont.getLineHeight());
			master.row();
		}

		final IPlatformHandler platformHandler = getIPlatformDependent();
		final HProperties props = platformHandler.getProperties();

		final float titleRightPad = titleFont.getLineHeight();

		if (hpb.supportsPixelyFont()) {
			/* Add font choice */
			/* Add title */
			final Label fontTitle = new Label(msgs.Font(), new LabelStyle(font, null));
			master.add(fontTitle).padRight(titleRightPad);

			/* Add chooser */
			final List<String> choices = Lists.newArrayListWithExpectedSize(2);
			final int pixelIdx = 0;
			final int classyIdx = 1;
			choices.add(msgs.pixely());
			choices.add(msgs.classy());
			final int defaultChoice = PlatformDependent.getPreferredFont(props) ? pixelIdx : classyIdx;
			final BracketsChoices brackets = new BracketsChoices(getAssetManager(), font, choices, defaultChoice,
					colorFocused) {
				@Override
				protected void handleSelection(int idx) {
					final String key = HPropertiesKeys.PREFFERED_FONT;
					final String value;
					if (idx == pixelIdx)
						value = HPropertiesValues.FONT_PIXELY;
					else if (idx == classyIdx)
						value = HPropertiesValues.FONT_CLASSY;
					else
						value = null;
					if (value == null) {
						Global.errLog(Tags.MENUS, "Unrecognized preferred font index: " + idx);
						return;
					}
					props.setProperty(key, value);
					platformHandler.writePreferences(props);
					/* So that change is visible */
					recreate = true;
					dispose();
				}
			};
			master.add(brackets);
			master.row();
		}

		return master;
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return recreate ? getNextAfterResize() : new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new OptionsScreen<I>(toScreenInput());
	}

}
