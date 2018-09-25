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
import com.hgames.core.persistent.WorldSave;
import com.hgames.gdx.closed.GDXGame;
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

	/**
	 * The running game, if opened from a game (as opposed to from the startup menu)
	 */
	protected final /* @Nullable */ GDXGame<I> game;
	/** non-null if supported by a game and opened from a running game */
	protected final /* @Nullable */ WorldSave wsave;

	protected boolean recreate = false;

	/**
	 * @param si
	 * @param game
	 *            Non-null when opened from a game. Null when opened from the
	 *            startup screen.
	 * @param wsave
	 */
	public OptionsScreen(ScreenInput<I, Color> si, /* @Nullable */ GDXGame<I> game, /* @Nullable */ WorldSave wsave) {
		super(si);
		this.game = game;
		this.wsave = wsave;
		assert game == null || (!getTitle().useWorldMap() || wsave != null) : WorldSave.class.getSimpleName()
				+ " should be provided";
	}

	@Override
	protected Actor buildMaster() {
		final Table master = new Table();
		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		master.setWidth(width);

		final HColorCenter<Color> hcc = getColorCenter();
		final HPanelBuilder hpb = getPanelBuilder();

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

		final IPlatformHandler platform = getIPlatformDependent();
		final HProperties props = platform.getProperties();

		final float titleRightPad = titleFont.getLineHeight();

		if (hpb.supportsPixelyFont())
			addFontChoice(platform, props, font, master, colorFocused, titleRightPad);

		addStatusPanelPositionChoice(platform, props, font, master, colorFocused, titleRightPad);

		switch (getIPlatformDependent().getPlatform()) {
		case ANDROID:
		case APPLE_PHONE:
		case HTML:
			// Fullscreen doesn't make sense
			break;
		case DESKTOP:
			addFullscreenChoice(props, font, master, colorFocused, titleRightPad);
			break;
		}

		return master;
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		if (recreate)
			/* Do not change the Game yet, if any */
			return getNextAfterResize();
		else if (game == null)
			/* Go back to startup screen */
			return new StartupScreen<I>(toScreenInput());
		else
			/* Apply modifications to Game */
			return new GameScreen<I>(toScreenInput(), game, wsave);
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new OptionsScreen<I>(toScreenInput(), game, wsave);
	}

	private void addFontChoice(final IPlatformHandler platform, final HProperties props, final BitmapFont font,
			final Table master, final Color colorFocused, final float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, font, msgs.Font(), titleRightPad);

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
				else {
					Global.errLog(Tags.MENUS, "Unrecognized preferred font index: " + idx);
					return;
				}
				/* Don't suppose HProperties is persistent */
				final HProperties cur = platform.getProperties();
				cur.setProperty(key, value);
				platform.writePreferences(cur);
				/* So that change is visible */
				recreate = true;
				dispose();
			}
		};
		master.add(brackets);
		master.row();
	}

	private void addStatusPanelPositionChoice(final IPlatformHandler platform, HProperties props, BitmapFont font,
			Table master, Color colorFocused, float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, font, msgs.StatusPanelPosition(), titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final int leftIdx = 0;
		final int rightIdx = 1;
		choices.add(msgs.Direction(true));
		choices.add(msgs.Direction(false));
		final int defaultChoice = PlatformDependent.getPreferStatusPanelRight(props) ? rightIdx : leftIdx;
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), font, choices, defaultChoice,
				colorFocused) {
			@Override
			protected void handleSelection(int idx) {
				final String key = HPropertiesKeys.PREFER_STATUS_PANEL_RIGHT;
				final boolean value;
				if (idx == leftIdx)
					value = HPropertiesValues.STATUS_PANEL_LEFT_VALUE;
				else if (idx == rightIdx)
					value = HPropertiesValues.STATUS_PANEL_RIGHT_VALUE;
				else {
					Global.errLog(Tags.MENUS, "Unrecognized preferred font index: " + idx);
					return;
				}
				/* Don't suppose HProperties is persistent */
				final HProperties cur = platform.getProperties();
				cur.setBooleanProperty(key, value);
				platform.writePreferences(cur);
			}
		};
		master.add(brackets);
		master.row();
	}

	private void addFullscreenChoice(HProperties props, BitmapFont font, Table master, Color colorFocused,
			float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, font, msgs.Fullscreen() + " (" + keys.getFullScreenString() + ")", titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final int leftIdx = 0; // ON
		final int rightIdx = 1; // OFF
		choices.add(msgs.ONOrOFF(true));
		choices.add(msgs.ONOrOFF(false));
		final int defaultChoice = PlatformDependent.getPreferFullscreen(props) ? leftIdx : rightIdx;
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), font, choices, defaultChoice,
				colorFocused) {
			@Override
			protected void handleSelection(int idx) {
				final boolean value;
				if (idx == leftIdx)
					value = true;
				else if (idx == rightIdx)
					value = false;
				else {
					Global.errLog(Tags.MENUS, "Unrecognized preferred font index: " + idx);
					return;
				}
				/* These calls write the property */
				if (value)
					OptionsScreen.this.switchToFullScreen();
				else
					OptionsScreen.this.switchToWindowedMode();
			}
		};
		master.add(brackets);
		master.row();
	}

	private void addOptionTitleLabel(Table master, BitmapFont font, String msg, float titleRightPad) {
		final Label fontTitle = new Label(msg, new LabelStyle(font, null));
		master.add(fontTitle).padRight(titleRightPad);
	}
}
