package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.hgames.core.Global;
import com.hgames.core.HPropertiesValues;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.persistent.BloodSpatterLevel;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.persistent.WorldSave;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.closed.input.ArrowsInputListener;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.widget.BracketsChoices;
import com.hgames.gdx.closed.widget.BracketsChoices.BracketsChoicesStyle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidgrid.gui.gdx.UIUtil.YMoveKind;

/**
 * @author smelC
 */
public final class OptionsScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	/**
	 * The actors which may be focused. If a new type of {@link Actor} is added,
	 * {@link #isChecked} and {@link #setChecked} should be extended.
	 */
	protected final List<Actor> checkables;
	/**
	 * The running game, if opened from a game (as opposed to from the startup menu)
	 */
	protected final /* @Nullable */ GDXGame<I> game;

	protected boolean recreate = false;

	/** non-null if supported by a game and opened from a running game */
	protected final /* @Nullable */ WorldSave wsave;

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
		this.checkables = Lists.newArrayList();
	}

	@Override
	protected void afterStageCreation() {
		final InputListener vertical = new ArrowsInputListener(false) {
			@Override
			protected boolean handleDirection(YMoveKind move) {
				if (checkables.isEmpty())
					return false;
				switch (move) {
				case PAGE_DOWN: {
					final int checked = getCheckedButtonIndex();
					if (checked < 0 || checked == checkables.size() - 1)
						return false;
					/* Uncheck existing */
					setChecked(checkables.get(checked), false);
					/* Check novel */
					setChecked(checkables.get(checkables.size() - 1), true);
					return true;
				}
				case PAGE_UP: {
					final int checked = getCheckedButtonIndex();
					if (checked <= 0)
						return false;
					/* Uncheck existing */
					setChecked(checkables.get(checked), false);
					/* Check novel */
					setChecked(checkables.get(0), true);
					return true;
				}
				case DOWN: {
					final int checked = getCheckedButtonIndex();
					/* Uncheck existing */
					setChecked(checkables.get(checked), false);
					final int set = (checked == checkables.size() - 1) ? 0 : checked + 1;
					/* Check novel (possibly cycling) */
					setChecked(checkables.get(set), true);
					return true;
				}
				case UP: {
					final int checked = getCheckedButtonIndex();
					/* Uncheck existing */
					setChecked(checkables.get(checked), false);
					/* Check novel (possibly cycling) */
					final int set = checked == 0 ? checkables.size() - 1 : checked - 1;
					setChecked(checkables.get(set), true);
					return true;
				}
				}
				throw Exceptions.newUnmatchedISE(move);
			}
		};
		stage.addListener(vertical);
		final InputListener horizontal = new InputListener() {
			@Override
			public boolean keyTyped(InputEvent event, char character) {
				if (!MenuShortcutsHelper.VIM_SHORTCUTS)
					return false;
				if (character == 'h')
					return handleHorizontalInput(true, true);
				else if (character == 'l')
					return handleHorizontalInput(false, true);
				else
					return false;
			}

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				return isHorizontal(GameInputProcessor.getArrowDirection(keycode));
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				final Direction dir = GameInputProcessor.getArrowDirection(keycode);
				if (!isHorizontal(dir))
					return false;
				return handleHorizontalInput(dir == Direction.LEFT, true);
			}

			private boolean isHorizontal(Direction dir) {
				return dir == Direction.LEFT || dir == Direction.RIGHT;
			}
		};
		stage.addListener(horizontal);
	}

	@Override
	protected Actor buildMaster() {
		final Table master = new Table();
		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		master.setWidth(width);

		final HColorCenter<Color> hcc = getColorCenter();
		final HPanelBuilder hpb = getPanelBuilder();

		final BitmapFont titleFont = getTitleFont();

		final BracketsChoicesStyle bsty = getBracketsStyle();

		{
			/* Title */
			final LabelStyle sty = new LabelStyle(titleFont,
					AchievementsScreen.toColor(hcc, AchievementDifficulty.GOLD));
			final Label title = new Label(msgs.Options(), sty);
			master.add(title).colspan(2).padBottom(titleFont.getLineHeight());
			master.row();
		}

		final IPlatformDependent<?> platform = getIPlatformDependent();
		final HProperties props = platform.getProperties();

		final float titleRightPad = titleFont.getLineHeight();

		if (hpb.supportsPixelyFont())
			addFontChoice(platform, props, master, bsty, titleRightPad);

		addStatusPanelPositionChoice(platform, props, master, bsty, titleRightPad);
		addSoundVolumeChoice(platform, props, master, bsty, titleRightPad);

		if (!platform.isBackendAsciiOrPixels())
			addBloodChoice(platform, props, master, bsty, titleRightPad);

		switch (getIPlatformDependent().getPlatform()) {
		case ANDROID:
		case APPLE_PHONE:
		case HTML:
			// Fullscreen doesn't make sense
			break;
		case DESKTOP:
			addFullscreenChoice(props, master, bsty, titleRightPad);
			break;
		}

		if (!checkables.isEmpty())
			setChecked(checkables.get(0), true);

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

	private void addBloodChoice(final IPlatformHandler platform, final HProperties props, final Table master,
			BracketsChoicesStyle bsty, final float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, bsty.font, msgs.bundle_get("Blood"), titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final int noneIdx = 0;
		final int aBitIdx = 1;
		final int fullIdx = 2;
		choices.add(msgs.bundle_get("blood_none"));
		choices.add(msgs.bundle_get("blood_a_bit"));
		choices.add(msgs.bundle_get("blood_full"));
		final BloodSpatterLevel choice = PlatformDependent.getPreferredBloodSpatterLevel(props);
		int defaultChoice = fullIdx;
		switch (choice) {
		case A_BIT: defaultChoice = aBitIdx; break;
		case FULL: defaultChoice = fullIdx; break;
		case NONE: defaultChoice = noneIdx; break;
		}
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), bsty, choices, defaultChoice) {
			@Override
			protected void handleSelection(int idx) {
				final String key = HPropertiesKeys.BLOOD_SPATTER_LEVEL;
				final BloodSpatterLevel value;
				if (idx == noneIdx)
					value = BloodSpatterLevel.NONE;
				else if (idx == aBitIdx)
					value = BloodSpatterLevel.A_BIT;
				else if (idx == fullIdx)
					value = BloodSpatterLevel.FULL;
				else {
					Global.errLog(Tags.MENUS, "Unrecognized preferred blood spatter index: " + idx);
					return;
				}
				/* Don't suppose HProperties is persistent */
				final HProperties cur = platform.getProperties();
				cur.setProperty(key, value.getPreferenceValue());
				platform.writePreferences(cur);
				if (game != null) {
					/* So that change is visible */
					recreate = true;
					dispose();
				}
			}
		};
		checkables.add(brackets);
		master.add(brackets);
		master.row();
	}


	private void addFontChoice(final IPlatformHandler platform, final HProperties props, final Table master,
			BracketsChoicesStyle bsty, final float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, bsty.font, msgs.Font(), titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final int pixelIdx = 0;
		final int classyIdx = 1;
		choices.add(msgs.bundle_get("font_style_pixely"));
		choices.add(msgs.bundle_get("font_style_classy"));
		final int defaultChoice = PlatformDependent.getPreferredFont(props) ? pixelIdx : classyIdx;
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), bsty, choices, defaultChoice) {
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
		checkables.add(brackets);
		master.add(brackets);
		master.row();
	}

	private void addFullscreenChoice(HProperties props, Table master, BracketsChoicesStyle sty, float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, sty.font, msgs.Fullscreen() + " (" + keys.getFullScreenString() + ")",
				titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final int leftIdx = 0; // ON
		final int rightIdx = 1; // OFF
		choices.add(msgs.ONOrOFF(true));
		choices.add(msgs.ONOrOFF(false));
		final int defaultChoice = PlatformDependent.getPreferFullscreen(props) ? leftIdx : rightIdx;
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), sty, choices, defaultChoice) {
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
		checkables.add(brackets);
		master.add(brackets);
		master.row();
	}

	private void addOptionTitleLabel(Table master, BitmapFont font, String msg, float titleRightPad) {
		final TextButtonStyle sty = new TextButtonStyle();
		sty.font = font;
		final HColorCenter<Color> hcc = getColorCenter();
		sty.fontColor = hcc.getWhite();
		final TextButton fontTitle = new TextButton(msg, sty);
		master.add(fontTitle).padRight(titleRightPad);
	}

	private void addStatusPanelPositionChoice(final IPlatformHandler platform, HProperties props, Table master,
			BracketsChoicesStyle sty, float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, sty.font, msgs.StatusPanelPosition(), titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final int leftIdx = 0;
		final int rightIdx = 1;
		choices.add(msgs.bundle_get("direction_" + Direction.LEFT.name()));
		choices.add(msgs.bundle_get("direction_" + Direction.RIGHT.name()));
		final int defaultChoice = PlatformDependent.getPreferStatusPanelRight(props) ? rightIdx : leftIdx;
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), sty, choices, defaultChoice) {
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
		checkables.add(brackets);
		master.add(brackets);
		master.row();
	}

	private void addSoundVolumeChoice(final IPlatformHandler platform, HProperties props, Table master,
			BracketsChoicesStyle sty, float titleRightPad) {
		/* Add title */
		addOptionTitleLabel(master, sty.font, msgs.bundle_get("sound_volume"), titleRightPad);

		/* Add chooser */
		final List<String> choices = Lists.newArrayListWithExpectedSize(2);
		final float pref = PlatformDependent.getPreferredSoundVolume(props);
		int defaultChoice = -1;
		for (int i = 0; i <= 10; i++) {
			if ((pref * 10) == i) defaultChoice = i;
			choices.add(i == 0 ? msgs.bundle_get("OFF") : String.valueOf(i * 10) + "%");
		}
		if (defaultChoice == -1) { assert false; defaultChoice = choices.size() - 1; }
		final BracketsChoices brackets = new BracketsChoices(getAssetManager(), sty, choices, defaultChoice) {
			@Override
			protected void handleSelection(int idx) {
				final String key = HPropertiesKeys.SOUND_VOLUME;
				assert 0 <= idx && idx <= 10;
				final String value = String.valueOf(idx);
				/* Don't suppose HProperties is persistent */
				final HProperties cur = platform.getProperties();
				cur.setProperty(key, value);
				Global.infoLog(Tags.STORAGE, "Storing volume: " + (idx == 0 ? "OFF" : String.valueOf(idx * 10) + "%") + " (\"" + value + "\")");
				/* Update stored value */
				platform.writePreferences(cur);
				/* Update runtime value */
				OptionsScreen.this.soundVolume = (idx / 10f);
			}
		};
		checkables.add(brackets);
		master.add(brackets);
		master.row();
	}


	private BracketsChoicesStyle getBracketsStyle() {
		final HPanelBuilder hpb = getPanelBuilder();
		final BitmapFont font = hpb.getFontSafely(false, getCellSize());
		return new BracketsChoicesStyle(font, getColorCenter());
	}

	private int getCheckedButtonIndex() {
		final int nbc = checkables.size();
		for (int i = 0; i < nbc; i++) {
			final Actor actor = checkables.get(i);
			if (isChecked(actor))
				return i;
		}
		return -1;
	}

	/**
	 * @param leftOrRight
	 * @param async
	 *            To execute effect later on. Required to avoid disposing the Stage
	 *            while in an input handler (which fails because the stage empties a
	 *            collection while iterating on it)
	 */
	private boolean handleHorizontalInput(final boolean leftOrRight, boolean async) {
		final int idx = getCheckedButtonIndex();
		if (idx < 0)
			return false;
		final Actor actor = checkables.get(idx);
		if (actor instanceof BracketsChoices) {
			final BracketsChoices bchoices = (BracketsChoices) actor;
			final Runnable runnable = new Runnable() {
				@Override
				public void run() {
					bchoices.clicked(leftOrRight);
				}
			};
			if (async)
				Gdx.app.postRunnable(runnable);
			else
				runnable.run();
			return true;
		}
		Global.errLog(Tags.MENUS, "Unrecognized Actor in " + getClass().getSimpleName() + ": " + actor.getClass());
		return false;
	}

	private static boolean isChecked(Actor actor) {
		if (actor instanceof BracketsChoices) {
			final BracketsChoices brackets = (BracketsChoices) actor;
			return brackets.isChecked();
		}
		Global.errLog(Tags.MENUS, "Cannot find if unknown Actor is checked: " + actor.getClass());
		return false;
	}

	private static void setChecked(Actor actor, boolean val) {
		if (actor instanceof BracketsChoices) {
			final BracketsChoices brackets = (BracketsChoices) actor;
			brackets.setChecked(val);
			return;
		}
		Global.errLog(Tags.MENUS, "Cannot set unknown Actor " + (val ? "" : "un") + "checked: " + actor.getClass());
	}
}
