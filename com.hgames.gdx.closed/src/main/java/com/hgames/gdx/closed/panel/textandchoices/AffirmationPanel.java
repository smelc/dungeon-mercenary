package com.hgames.gdx.closed.panel.textandchoices;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.panel.ConcreteTextAndChoicesPanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * A panel with only one button: OK.
 * 
 * @author smelC
 * 
 * @see YesNoPanel
 */
public abstract class AffirmationPanel<I extends ILevelIdentifier> extends ConcreteTextAndChoicesPanel {

	protected final GDXGame<I> game;

	public AffirmationPanel(GDXGame<I> game, BitmapFont font) {
		super(game, new GDXMarkup(), font);
		this.game = game;
	}

	public void init(boolean stretchVertically, List<? extends IColoredString<Color>> textToPut) {
		final ColoredStringList<Color> ok = ColoredStringList.create();

		final IMessages messages = game.getGlobal().messages;
		ok.addText(messages.ok());

		super.init(game.getSizeManager(), stretchVertically, textToPut, ok);
	}

	@Override
	protected void selectedButton(int buttonIndex) {
		switch (buttonIndex) {
		case 0:
			ok();
			return;
		default:
			Global.errLog(Tags.MENUS, "Unrecognized button index in instance of " + getClass().getSimpleName()
					+ ": " + buttonIndex);
			return;
		}
	}

	@Override
	protected int getDefaultFocusIndex() {
		return 0;
	}

	protected abstract void ok();

}
