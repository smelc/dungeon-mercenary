package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.rhogue.text.IColoredStrings;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 */
public class TextPanel extends Label implements HPanel {

	private final PanelKind panelKind;

	public TextPanel(BitmapFont font, List<IColoredString<Color>> text, PanelKind panelKind, boolean wrap) {
		// "\n" is platform independent here, it's just for libgdx's wrappring
		super(IColoredStrings.applyMarkup(text, new GDXMarkup(), "\n"), new LabelStyle(font, null));
		this.panelKind = panelKind;
		setWrap(wrap);
	}

	@Override
	public PanelKind getPanelKind() {
		return panelKind;
	}

	@Override
	public ScrollPane getScrollPane() {
		return null;
	}

	@Override
	public boolean isActing() {
		return false;
	}

	@Override
	public boolean isInputCapturing() {
		return false;
	}

	@Override
	public void dispose() {
		/* Nothing to do */
	}

}
