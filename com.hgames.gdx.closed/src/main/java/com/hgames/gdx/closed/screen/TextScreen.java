package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.hgames.core.Global;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.panel.ConcreteTextPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.panel.HTextPanel;
import com.hgames.gdx.closed.widget.ScrollMeLabel;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * A screen that is backed up by a full screen {@link HTextPanel}. Use this
 * class if you want to display some text and use the screen's entirety. This
 * class supports text wrapping and scrolling.
 * 
 * @author smelC
 */
public abstract class TextScreen<I extends ILevelIdentifier> extends AbstractScreen<I, Color> {

	protected/* @Nullable */Widget panel;
	protected/* @Nullable */ScrollPane scroller;

	protected boolean setProcessor = true;

	/**
	 * @param si
	 * @param text
	 */
	public TextScreen(AbstractScreen.ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	public void render(float delta) {
		if (panel != null) {
			clearScreen();
			stage.act();
			stage.draw();
			return;
		}

		if (stage == null)
			stage = buildStage();

		final List<IColoredString<Color>> text = getText();

		final HAssetManager assetManager = getAssetManager();
		final int cellSize = getCellSize();
		final BitmapFont font = assetManager.getSerifFont(cellSize, false);
		panel = new TextPanel(font, text, PanelKind.OTHER_NO_INNER_MARGIN, true);
		/* Width must be set, because wrapping is ON */
		panel.setWidth(sizeManager.screenWidth);

		final float ph = panel.getPrefHeight();
		final int maxHeight = sizeManager.screenHeight;
		final boolean tooHigh = maxHeight < ph;
		final ScrollMeLabel scrollMe;
		if (tooHigh) {
			/* Need to install a ScrollPane */
			Global.infoLog(Tags.UI, "Screen needs a scroller");
			scroller = new ScrollPane(panel);
			scroller.setSize(panel.getWidth(), tooHigh ? maxHeight : ph);
			ConcreteTextPanel.installScrollPaneStyle(assetManager, scroller, cellSize, cellSize);
			// (MENU-LOSS) Install vim handlers
			scrollMe = new ScrollMeLabel(scroller, font, getColorCenter(), msgs);
			scrollMe.addEndAction(Actions.removeActor(scrollMe));
		} else {
			scroller = null;
			scrollMe = null;
		}

		stage.addActor(scroller == null ? panel : scroller);
		if (scrollMe != null)
			stage.addActor(scrollMe);

		if (setProcessor)
			Gdx.input.setInputProcessor(new InputMultiplexer(new AnywhereInputProcessor(this), stage));
		stage.setKeyboardFocus(panel);
		if (scroller != null)
			stage.setScrollFocus(scroller);

		preDrawHook();
		Gdx.graphics.requestRendering();
	}

	protected abstract List<IColoredString<Color>> getText();

	protected void preDrawHook() {
		/* Subclassers may override */
	}

}
