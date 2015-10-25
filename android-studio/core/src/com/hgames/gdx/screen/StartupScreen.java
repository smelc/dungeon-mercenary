package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author Clément Hurlin
 */
public class StartupScreen extends AbstractScreen<Color> {

	protected @Nullable ButtonsPanel<Color> buttonsPanel;

	protected final Color shortcutColor;
	protected final Color textColor;

	public StartupScreen(Coord screenSize, int mapCellSize, HColorCenter<Color> colorCenter) {
		super(screenSize, mapCellSize, colorCenter);
		this.shortcutColor = colorCenter.get(245, 151, 8);
		this.textColor = colorCenter.getWhite();
	}

	@Override
	public void render(float __) {
		if (buttonsPanel != null) {
			/* No need to render */
			return;
		}

		final int screenHeight = sizeManager.screenHeight;
		int nbVCells = screenHeight / 16;
		if (!Utils.isEven(nbVCells))
			/* Weird */
			nbVCells++;

		final SquidPanel bg = buildScreenWideSquidPanel(nbVCells);
		final SquidPanel fg = buildScreenWideSquidPanel(nbVCells);
		final List<IColoredString<Color>> buttonsText = buildButtonsText();
		buttonsPanel = new ButtonsPanel<Color>(bg, fg, buttonsText, colorCenter.get(30, 30, 30, 255),
				colorCenter.get(200, 30, 30)) {
			@Override
			protected void selectedButton(int i) {
				if (i == 0) {
					/* 'New game' */

					/* This will load an instance of GameScreen */
					StartupScreen.this.dispose();
				} else if (i == 1) {
					/* 'Credits' TODO CH Implement me */
				} else if (i == 2) {
					/* 'Quit' */
					System.exit(0);
				}
			}
		};
		buttonsPanel.setInterButtonMargin(1);
		buttonsPanel.setXPadding(2);
		// buttonsPanel.setYPadding(1);
		buttonsPanel.setMargin(10);
		buttonsPanel.setShortcutCharacterColor(shortcutColor);
		stage.addActor(buttonsPanel);
		final InputProcessor pi = buttonsPanel.putAll();
		Gdx.input.setInputProcessor(pi);
		{
			final IColoredString<Color> legend = new IColoredString.Impl<Color>();
			legend.append("Coded with ", textColor);
			legend.append("♥", colorCenter.get(255, 0, 0));
			legend.append(" by smelC", textColor);
			buttonsPanel.putBottomRight(legend);
		}
		stage.draw();
	}

	@Override
	public @Nullable AbstractScreen<Color> getNext() {
		return new GameScreen(sizeManager.toScreenSize(), sizeManager.cellSize, colorCenter);
	}

	protected List<IColoredString<Color>> buildButtonsText() {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		result.add(new IColoredString.Impl<Color>("New Game ", null));
		result.add(new IColoredString.Impl<Color>("Credits", null));
		result.add(new IColoredString.Impl<Color>("Quit", null));
		return result;
	}
}
