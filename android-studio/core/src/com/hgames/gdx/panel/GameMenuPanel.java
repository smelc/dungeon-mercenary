package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;

/**
 * The menu accessible from within the game: save and quit, quit without saving.
 * 
 * @author Clément Hurlin
 */
public class GameMenuPanel extends ButtonsPanel<Color> {

	protected GameMenuPanel(GDXGame game, ISquidPanel<Color> bg, ISquidPanel<Color> fg, Color insideColor,
			Color marginColor) {
		super(bg, fg, buildButtonsText(game.getGlobal().messages, game.getColorCenter()), insideColor,
				marginColor);
	}

	private static <T> List<IColoredString<T>> buildButtonsText(IMessages msgs, HColorCenter<T> colorCenter) {
		final List<IColoredString<T>> result = new ArrayList<IColoredString<T>>(2);
		final T color = colorCenter.getDefaultTextColor();
		result.add(new IColoredString.Impl<T>(msgs.saveAndQuit(), color));
		result.add(new IColoredString.Impl<T>(msgs.quitWithoutSaving(), color));
		return result;
	}

	public static GameMenuPanel build(GDXGame game) {
		final SizeManager szm = game.getSizeManager();
		final ISquidPanel<Color> bg = game.buildSquidPanel(szm.getVisibleHorizontalCellsOfMap(),
				szm.getVisibleVerticallCellsOfMap());
		final ISquidPanel<Color> fg = game.buildSquidPanel(szm.getVisibleHorizontalCellsOfMap(),
				szm.getVisibleVerticallCellsOfMap());
		final HColorCenter<Color> cc = game.getColorCenter();
		return new GameMenuPanel(game, bg, fg, cc.getButtonsInside(), cc.getButtonsMargin());
	}

	@Override
	protected void selectedButton(int i) {
		// TODO Auto-generated method stub

	}

}
