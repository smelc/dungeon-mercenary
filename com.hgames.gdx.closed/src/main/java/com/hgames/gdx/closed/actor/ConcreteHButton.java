package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.panel.ConcreteTextMenu;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * The subtype of {@link HButton} that I should always use.
 * 
 * @author smelC
 */
public abstract class ConcreteHButton extends HButton<Color> {

	public ConcreteHButton(HColorCenter<Color> hcc, IColoredString<Color> text, BitmapFont font,
			int cellSize) {
		super(text, font, new GDXMarkup());

		this.cornerStyle = CornerStyle.ROUNDED;
		this.insideColor = hcc.getButtonsInside();
		this.marginColor = hcc.getButtonsMargin();
		this.marginSize = ConcreteTextMenu.getButtonMargin(cellSize);
	}

}
