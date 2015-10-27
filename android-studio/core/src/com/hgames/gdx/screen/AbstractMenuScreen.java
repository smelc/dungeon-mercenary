package com.hgames.gdx.screen;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;

/**
 * A screen that displays a menu.
 * 
 * @author Clément Hurlin
 */
public abstract class AbstractMenuScreen extends AbstractScreen<Color> {

	protected @Nullable ButtonsPanel<Color> buttonsPanel;

	/* Set to true if this panel slides */
	protected boolean acting = false;

	public AbstractMenuScreen(ScreenInput<Color> si) {
		super(si);
	}

	@Override
	public void render(float delta) {
		if (buttonsPanel != null && stage != null) {
			if (isActing()) {
				stage.act();
				stage.draw();
				/* Must be done after drawing */
				buttonsPanel.putMargins();
			}
			return;
		}

		final List<IColoredString<Color>> buttonsText = buildButtonsText(global.messages);

		final int screenHeight = sizeManager.screenHeight;
		int nbVCells = screenHeight / ((buttonsText.size() + 1) * 4);
		if (!Utils.isEven(nbVCells))
			/* Weird */
			nbVCells++;

		final SquidPanel bg = buildScreenWideSquidPanel(nbVCells);
		final SquidPanel fg = buildScreenWideSquidPanel(nbVCells);
		buttonsPanel = new ButtonsPanel<Color>(bg, fg, buttonsText, colorCenter.getButtonsInside(),
				colorCenter.getButtonsMargin()) {
			@Override
			protected void selectedButton(int i) {
				AbstractMenuScreen.this.selectedButton(i);
			}
		};
		buttonsPanel.setInterButtonMargin(1);
		buttonsPanel.setXPadding(2);
		buttonsPanel.setMargin(10);
		buttonsPanel.setShortcutCharacterColor(colorCenter.getShortcutColor());
		buttonsPanel.setBackgroundColor(colorCenter.getDefaultBackgroundColor());
		postPanelBuildHook();
		stage = buildStage();
		stage.addActor(buttonsPanel);
		final InputProcessor pi = buttonsPanel.putAll();
		Gdx.input.setInputProcessor(pi);
		stage.draw();
	}

	@Override
	public void resume() {
		if (buttonsPanel != null)
			buttonsPanel.putAll();
	}

	/**
	 * @return Whether this menu is acting now.
	 */
	public boolean isActing() {
		return acting;
	}

	protected abstract List<IColoredString<Color>> buildButtonsText(IMessages msgs);

	/**
	 * @return A cardinal direction, or {@link Direction#NONE} if no sliding.
	 */
	protected abstract Direction getSlidingDirection();

	/**
	 * Method called after the buttons panel has been built, but before
	 * displaying it.
	 */
	protected void postPanelBuildHook() {
		final Direction d = getSlidingDirection();
		if (d != null && d != Direction.NONE) {
			switch (d) {
			case RIGHT:
				buttonsPanel.setPosition(-sizeManager.screenWidth, 0);
				break;
			case UP:
				buttonsPanel.setPosition(sizeManager.leftMargin, -sizeManager.screenHeight);
				break;
			case LEFT:
				buttonsPanel.setPosition(sizeManager.screenWidth, 0);
				break;
			case DOWN:
				buttonsPanel.setPosition(sizeManager.leftMargin, sizeManager.screenHeight);
				break;
			case DOWN_LEFT:
			case DOWN_RIGHT:
			case NONE:
			case UP_LEFT:
			case UP_RIGHT:
				throw Utils.newUnmatchedISE(d);
			}
			buttonsPanel.addAction(
					Actions.sequence(Actions.moveTo(sizeManager.leftMargin, sizeManager.botMargin, 0.5f),
							Actions.run(new Runnable() {
								@Override
								public void run() {
									AbstractMenuScreen.this.acting = false;
								}
							})));
		}
	}

	/**
	 * Callback done when the {@code i}-th button is pressed.
	 * 
	 * @param i
	 */
	protected abstract void selectedButton(int i);

}
