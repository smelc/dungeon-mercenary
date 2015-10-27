package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.panel.ButtonsPanel;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.messages.EnglishMessages;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author Clément Hurlin
 */
public class StartupScreen extends AbstractMenuScreen {

	public StartupScreen(Coord screenSize, int mapCellSize, HColorCenter<Color> colorCenter) {
		super(screenSize, mapCellSize, colorCenter);
	}

	@Override
	public @Nullable AbstractScreen<Color> getNext() {
		return new GameScreen(sizeManager.toScreenSize(), sizeManager.cellSize, colorCenter);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		String newGame = msgs.newGame();
		newGame += msgs instanceof EnglishMessages ? " " : "";
		final Color color = colorCenter.getDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(newGame, color));
		result.add(new IColoredString.Impl<Color>(msgs.credits(), color));
		result.add(new IColoredString.Impl<Color>(msgs.quit(), color));
		return result;
	}

	@Override
	protected void postPanelBuildHook(ButtonsPanel<Color> bPanel) {
		final Color color = colorCenter.getDefaultTextColor();
		final IColoredString<Color> legend = new IColoredString.Impl<Color>();
		legend.append("Coded with ", color);
		legend.append("♥", colorCenter.get(255, 0, 0));
		legend.append(" by smelC", color);
		bPanel.putBottomRight(legend);
	}

	@Override
	protected Direction getSlidingDirection() {
		return Direction.NONE;
	}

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
}
