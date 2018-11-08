package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.persistent.Save;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.actor.TextureActor;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author smelC
 * 
 * @see ClassChoosingScreen
 */
public class StartupScreen<I extends ILevelIdentifier> extends AbstractMenuScreen<I> {

	protected /*@Nullable*/ Actor banner;

	protected boolean loadSave;
	protected final boolean showOptions;
	protected final boolean showAchievements;
	protected final boolean showHighScores;
	protected/* @Nullable */Save<I, Color> save = null;

	/** Whether there was an error when loading the save */
	protected boolean error = false;

	/** Whether the options screen should be displayed next */
	protected boolean options = false;

	/** Whether the achievements screen should be displayed next */
	protected boolean achievements = false;

	/** Whether the high scores screen should be displayed next */
	protected boolean highScores = false;

	/** Whether the credits screen should be displayed next */
	protected boolean credits = false;

	public StartupScreen(ScreenInput<I, Color> si) {
		super(si);
		this.loadSave = si.ipd.hasSave();

		final AchievementsAndHighScoresCenter ahsCenter = si.ipd.getAchievementsAndHighScoresCenter();

		this.showOptions = true;
		this.showAchievements = ahsCenter.supportsGetAchievedAchievements();
		this.showHighScores = ahsCenter.supportGetsHighScores();
	}

	@Override
	public AbstractScreen<I, Color> getNext0() {
		final ScreenInput<I, Color> si = toScreenInput();
		if (error)
			return new StartupScreen<I>(si);
		else if (options)
			return new OptionsScreen<I>(si, null, null);
		else if (achievements)
			return new AchievementsLoadingScreen<I>(si);
		else if (highScores)
			return new HighScoresLoadingScreen<I>(si);
		else if (credits)
			return new CreditsScreen<I>(si);
		else {
			final HTitle<I> title = getTitle();
			final boolean useWorldMap = title.useWorldMap();
			if (save == null) {
				if (title.useClasses())
					return new ClassChoosingScreen<I>(si);
				else if (useWorldMap) {
					@SuppressWarnings("unchecked")
					final AbstractScreen<RVELevelIdentifier, Color> next = new WorldMapScreen<RVELevelIdentifier>(
							(ScreenInput<RVELevelIdentifier, Color>) si, null, null);
					@SuppressWarnings("unchecked")
					final AbstractScreen<I, Color> inext = (AbstractScreen<I, Color>) next;
					return inext;
				} else
					throw new IllegalStateException("Game should either use classes or world map");
			} else {
				if (useWorldMap && save.nbPlayersWithALevelSet() == 0) {
					/* Go to world map */
					@SuppressWarnings("unchecked")
					final Save<RVELevelIdentifier, Color> isave = (Save<RVELevelIdentifier, Color>) save;
					@SuppressWarnings("unchecked")
					final AbstractScreen<RVELevelIdentifier, Color> next = new WorldMapScreen<RVELevelIdentifier>(
							(ScreenInput<RVELevelIdentifier, Color>) si, isave, save.wsave);
					@SuppressWarnings("unchecked")
					final AbstractScreen<I, Color> inext = (AbstractScreen<I, Color>) next;
					return inext;
				} else {
					/* Go to dungeon */
					final WorldSave wsave = save.wsave;
					/*
					 * If title uses world map; world save must have been created already. Not
					 * creating it here.
					 */
					assert wsave == null != useWorldMap;
					return new GameScreen<I>(si, /* because should be useless */ null, save, wsave, null);
				}
			}
		}
	}

	@Override
	protected void afterStageCreation() {
		assert banner == null;
		final ScreenSizeManager szm = getScreenSizeManager();
		final Texture texture = getAssetManager().getTexture(TextureKind.MAIN_BANNER);
		final float menuHeight = menu.getHeight();
		banner = new TextureActor(szm.screenWidth / 2, szm.screenHeight - menuHeight, texture);
		banner.setPosition(szm.screenWidth / 2, szm.screenHeight, Align.top);
		stage.addActor(banner);
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText() {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final HColorCenter<Color> hcc = getColorCenter();
		final Color color = hcc.getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(loadSave ? msgs.Continue_() : msgs.newGame(), color));
		if (showOptions)
			result.add(new IColoredString.Impl<Color>(msgs.Options(), color));
		if (showAchievements)
			result.add(new IColoredString.Impl<Color>(msgs.achievements(), color));
		if (showHighScores)
			result.add(new IColoredString.Impl<Color>(msgs.highScores(), color));
		result.add(new IColoredString.Impl<Color>(msgs.credits(), color));
		result.add(new IColoredString.Impl<Color>(msgs.quit(), color));
		return result;
	}

	@Override
	protected boolean showCancelInTip() {
		return false;
	}

	@Override
	protected void interceptShortcutsHelper(List<IColoredString<Color>> buttons, MenuShortcutsHelper helper) {
		helper.setFocusedIndex(buttons.size(), 0);
	}

	@Override
	protected float menuHeight() { return (sizeManager.screenHeight / 4) * 3; }

	@Override
	protected void selectedButton(int i) {
		final int showOptionsOffset = showOptions ? 1 : 0;
		final int showAchievementsOffset = showAchievements ? 1 : 0;
		final int showHighScoresOffset = showHighScores ? 1 : 0;
		if (i == 0) {
			if (loadSave)
				loadGame();
			/*
			 * This'll trigger the creation of a GameScreen if a Save is available,
			 * otherwise ClassChoosingScreen.
			 */
			dispose();
		} else if (i == 1 && showOptions) {
			options = true;
			/* This'll trigger the creation of the OptionScreen */
			dispose();
		} else if (i == 1 + showOptionsOffset && showAchievements) {
			achievements = true;
			/* This'll trigger the creation of the AchievementsScreen */
			dispose();
		} else if (i == 1 + showOptionsOffset + showAchievementsOffset && showHighScores) {
			highScores = true;
			/* This'll trigger the creation of the HighScoresScreen */
			dispose();
		} else if (i == 1 + showOptionsOffset + showAchievementsOffset + showHighScoresOffset) {
			credits = true;
			/* This'll trigger the creation of the CreditsScreen */
			dispose();
		} else if (i == 2 + showOptionsOffset + showAchievementsOffset + showHighScoresOffset) {
			quit();
		} else
			Global.log(Tags.SCREEN, "Unknown button index: " + i + " in %s" + getClass().getSimpleName(), true);
	}

	@Override
	protected void cancel() {
		/* Do nothing */
	}

	protected void loadGame() {
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		if (ipd.canSave())
			save = ipd.load();
		assert loadSave;
		if (save == null) {
			// buttonsPanel.putBottomRight(
			// IColoredString.Impl.<Color> create("Ooops I could not load the
			// save file", null));
			/*
			 * Not very nice, but hey you need to be able to create a new game again
			 */
			ipd.destroyCurrentSave();
			error = true;
		}
	}

	protected void quit() {
		getIPlatformDependent().quit();
	}
}
