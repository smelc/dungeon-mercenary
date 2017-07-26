package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.HAssetManager;
import com.hgames.gdx.closed.panel.ConcreteTextPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.TextPanel;

/**
 * A screen that is backed up by a full screen {@link TextPanel}. Use this class
 * if you want to display some text and use the screen's entirety. This class
 * supports text wrapping and scrolling.
 * 
 * @author smelC
 */
public abstract class TextScreen extends AbstractTextScreen<Color> {

	protected/* @Nullable */ConcreteTextPanel ctp;

	protected boolean setProcessor = true;

	/**
	 * @param si
	 * @param text
	 */
	public TextScreen(AbstractScreen.ScreenInput<Color> si, List<IColoredString<Color>> text) {
		super(si, text, null);
	}

	@Override
	public void render(float delta) {
		if (ctp == null) {
			final HAssetManager assetManager = getAssetManager();
			ctp = new ConcreteTextPanel(assetManager, sizeManager.cellWidth, sizeManager.cellHeight,
					getColorCenter(), assetManager.getSerifFont(sizeManager.cellHeight, true), true,
					PanelKind.OTHER_NO_INNER_MARGIN);

			if (text == null) {
				Gdx.app.log(SquidTags.SCREEN,
						"Cannot display null list of text in " + getClass().getSimpleName());
				return;
			}

			if (stage == null)
				/* Looks like we need to build it */
				stage = buildStage();

			final ScrollPane sp = ctp.getScrollPane();
			final float vscrollbarWidth = ConcreteTextPanel.getScrollbarSize(sp, false, true);
			final float hscrollbarHeight = 0; // ctp.getScrollbarSize(true,
												// false);

			ctp.init(Math.max(0, sizeManager.screenWidth - vscrollbarWidth),
					Math.max(0, sizeManager.screenHeight - hscrollbarHeight), ctp.stretchVertically, text);
			sp.setPosition(0, sizeManager.screenHeight - sp.getHeight());
			stage.addActor(sp);

			if (setProcessor)
				Gdx.input.setInputProcessor(new InputMultiplexer(new AnywhereInputProcessor(this), stage));
			stage.setKeyboardFocus(sp);
			stage.setScrollFocus(sp);
			preDrawHook();
			Gdx.graphics.requestRendering();
			clearScreen();
			stage.draw();
		}

		clearScreen();
		stage.act();
		stage.draw();
	}

	@Override
	protected Color getClearingColor() {
		if (ctp == null)
			return super.getClearingColor();
		else
			return getColorCenter().get(35, 35, 35);
	}

	protected void preDrawHook() {
		/* Subclassers may override */
	}

}
