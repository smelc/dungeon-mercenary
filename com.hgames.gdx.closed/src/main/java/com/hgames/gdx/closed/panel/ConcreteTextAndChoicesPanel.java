package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.SizeManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.panel.textandchoices.HTextAndChoicesPanel;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;

/**
 * The subtype of {@link HTextAndChoicesPanel} that I should always use.
 * 
 * @author smelC
 */
public abstract class ConcreteTextAndChoicesPanel extends HTextAndChoicesPanel<Color> {

	protected ConcreteTextAndChoicesPanel(GDXGame<?> game, IMarkup<Color> markup, BitmapFont font) {
		super(markup, font);

		final HColorCenter<Color> hcc = game.getColorCenter();
		final SizeManager szm = game.getSizeManager();

		this.borderColor = hcc.getActionPanelBorderColor();
		this.borderSize = szm.cellPixelsWidth / 4;

		this.buttonsHelper.shortcutCharacterColor = hcc.getShortcutColor();
		this.buttonsHelper.focusColor = hcc.getFocusColor();
		this.buttonsHelper.focusIndex = getDefaultFocusIndex();

		MenusManager.installScrollPaneStyle(game.gameScreen.getAssetManager(), scrollPane,
				szm.cellPixelsWidth, szm.cellPixelsHeight);
	}

	public void init(SizeManager szm, boolean stretchVertically,
			List<? extends IColoredString<Color>> textToPut, List<? extends IColoredString<Color>> buttons) {
		super.init(ConcreteTextPanel.desiredWidth(szm), ConcreteTextPanel.desiredMaxHeight(szm),
				stretchVertically, textToPut, buttons);
	}

	@Override
	/*
	 * To forbid redefinition. You shouldn't call it, call the method above
	 * instead.
	 */
	public final void init(float width, float maxHeight, boolean stretchVertically,
			List<? extends IColoredString<Color>> textToPut, List<? extends IColoredString<Color>> buttons) {
		super.init(width, maxHeight, stretchVertically, textToPut, buttons);
	}

	@Override
	public boolean needsBorder() {
		return true;
	}

	protected abstract int getDefaultFocusIndex();

	/**
	 * What to do when this panel is cancelled.
	 */
	protected abstract void cancel();
}
