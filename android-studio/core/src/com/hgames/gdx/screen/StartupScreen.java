package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author Clément Hurlin
 */
public class StartupScreen extends AbstractMenuScreen {

	public StartupScreen(ScreenInput<Color> si) {
		super(si);
	}

	@Override
	public AbstractScreen<Color> getNext() {
		return new GameScreen(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final Color color = colorCenter.getDefaultTextColor();
		result.add(new IColoredString.Impl<Color>(msgs.newGame(), color));
		result.add(new IColoredString.Impl<Color>(msgs.credits(), color));
		result.add(new IColoredString.Impl<Color>(msgs.quit(), color));
		return result;
	}

	@Override
	protected void postPanelBuildHook() {
		final Color color = colorCenter.getDefaultTextColor();
		final IColoredString<Color> legend = new IColoredString.Impl<Color>();
		legend.append("Coded with ", color);
		legend.append("♥", colorCenter.get(255, 0, 0));
		legend.append(" by smelC", color);
		if (legend.length() <= buttonsPanel.getGridWidth())
			buttonsPanel.putBottomRight(legend);
		/* else, sad panda :-( */
		super.postPanelBuildHook();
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
