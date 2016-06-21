package com.hgames.gdx.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.IPlatformDependent;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.persistent.Save;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public final class ResumeSaveQuitScreen extends AbstractMenuScreen {

	private final Save<Color> save;
	private AbstractScreen<Color> next;

	public ResumeSaveQuitScreen(ScreenInput<Color> si, Save<Color> save, Direction dir) {
		super(si, dir);
		this.save = save;
		this.acting = dir != null && dir != Direction.NONE;
	}

	@Override
	protected void postPanelBuildHook() {
		super.postPanelBuildHook();

		/* Focus on 'resume' */
		menu.focusIndex = 0;
	}

	@Override
	protected void selectedButton(int i) {
		final IPlatformDependent ipd = getIPlatformDependent();
		if (i == 0) {
			/* Resume */
			/* Delete this panel */
			next = new GameScreen(toScreenInput(), save);
			dispose();
		} else if (i == 1 && ipd.canSave()) {
			/* Save, then quit */
			ipd.save(save);
			next = new StartupScreen(toScreenInput());
			dispose();
		} else if (i == 1 || i == 2) {
			/*
			 * If 'i == 1', then 'ipd.canSave()' does not hold, and panels had
			 * only two buttons.
			 */

			/* Quit without saving */
			/* Destroy current save, if any */
			ipd.destroyCurrentSave();
			/* Then quit game (but not application) */
			next = new StartupScreen(toScreenInput());
			dispose();
		} else
			Gdx.app.log(SquidTags.SCREEN, "Unexpected button index in Resume/Save/Quit screen: " + i);
	}

	@Override
	protected void cancel() {
		/* 'resume' */
		selectedButton(0);
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		if (next == null) {
			Global.errLog(Tags.MENUS,
					"Unexpected state in " + getClass().getSimpleName() + "::getNext0. Recovering.");
			next = new GameScreen(toScreenInput(), save);
		}
		return next;
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new ResumeSaveQuitScreen(toScreenInput(), save,
				/* no sliding after resize */ null);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = Utils.newArrayListWithCapacity(3);
		final Color c = getColorCenter().getInGameMenusDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.resume(), c));
		if (getIPlatformDependent().canSave()) {
			result.add(new IColoredString.Impl<Color>(msgs.saveAndQuit(), c));
			result.add(new IColoredString.Impl<Color>(msgs.quitWithoutSaving(), c));
		} else
			result.add(new IColoredString.Impl<Color>(msgs.quit(), c));
		return result;
	}

	@Override
	protected boolean showCancelInTip() {
		return true;
	}
}