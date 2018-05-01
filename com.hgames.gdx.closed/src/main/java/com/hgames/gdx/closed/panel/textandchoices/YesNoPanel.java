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
 * A panel with two buttons: yes and no.
 * 
 * @author smelC
 * 
 * @see AffirmationPanel
 */
public abstract class YesNoPanel<I extends ILevelIdentifier> extends ConcreteTextAndChoicesPanel {

	protected final GDXGame<I> game;

	public YesNoPanel(GDXGame<I> game, BitmapFont font) {
		super(game, new GDXMarkup(), font);
		this.game = game;
	}

	public void init(boolean stretchVertically, List<? extends IColoredString<Color>> textToPut) {
		final ColoredStringList<Color> yesAndNo = ColoredStringList.create();

		final IMessages messages = game.getGlobal().messages;
		yesAndNo.addText(messages.yes());
		yesAndNo.addTextOnNewLine(messages.no());

		super.init(game.getSizeManager(), stretchVertically, textToPut, yesAndNo);
	}

	@Override
	protected void selectedButton(int buttonIndex) {
		switch (buttonIndex) {
		case 0:
			yes();
			return;
		case 1:
			no();
			return;
		default:
			Global.errLog(Tags.MENUS,
					"Unrecognized button index in instance of " + getClass().getSimpleName() + ": " + buttonIndex);
			return;
		}
	}

	/**
	 * What to do when the Yes button is selected. May also be called at
	 * {@link #cancel()}.
	 */
	protected abstract void yes();

	/**
	 * What to do when the No button is selected. May also be called at
	 * {@link #cancel()}. You may close this panel for example.
	 */
	protected abstract void no();

	@Override
	protected void cancel() {
		if (noIsDefault())
			no();
		else
			yes();
	}

	@Override
	protected int getDefaultFocusIndex() {
		return noIsDefault() ? 1 : 0;
	}

	protected boolean noIsDefault() {
		return true;
	}
}
