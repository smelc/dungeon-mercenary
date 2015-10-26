package com.hgames.gdx.screen;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * A screen that displays a menu.
 * 
 * @author Clément Hurlin
 */
public abstract class AbstractMenuScreen extends AbstractScreen<Color> {

	protected @Nullable ButtonsPanel<Color> buttonsPanel;

	public AbstractMenuScreen(Coord screenSize, int mapCellSize, HColorCenter<Color> colorCenter) {
		super(screenSize, mapCellSize, colorCenter);
	}

	@Override
	public void render(float delta) {
		if (buttonsPanel != null && stage != null) {
			if (needActing()) {
				preAct();
				stage.act();
				stage.draw();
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
		postPanelBuildHook(buttonsPanel);
		stage = buildStage();
		stage.addActor(buttonsPanel);
		final InputProcessor pi = buttonsPanel.putAll();
		Gdx.input.setInputProcessor(pi);
		stage.draw();
	}

	protected abstract List<IColoredString<Color>> buildButtonsText(IMessages msgs);

	/**
	 * Method called after the buttons panel has been built, but before
	 * displaying it.
	 */
	protected void postPanelBuildHook(ButtonsPanel<Color> bPanel) {
		/* Nothing done by default */
	}

	protected boolean needActing() {
		return false;
	}

	/**
	 * Stuff to do before making the stage act.
	 */
	protected void preAct() {
		/* Nothing done */
	}

	/**
	 * Callback done when the {@code i}-th button is pressed.
	 * 
	 * @param i
	 */
	protected abstract void selectedButton(int i);

}
