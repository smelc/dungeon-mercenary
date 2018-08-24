package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.widget.FadeOutLabel;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * A screen showing some widget and a back button.
 * 
 * @author smelC
 */
public abstract class AbstractActorScreen<I extends ILevelIdentifier, T extends Color> extends AbstractScreen<I, T> {

	private /* @Nullable */ Actor master;

	protected AbstractActorScreen(ScreenInput<I, T> si) {
		super(si);
	}

	@Override
	public final void render(float delta) {
		if (master != null) {
			if (stage == null) {
				assert false;
				stage = buildStage();
			}
			stage.act(delta);
			stage.draw();
			return;
		}

		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		final int cellSize = getCellSize();
		final HAssetManager ham = getAssetManager();
		final boolean debug = false;

		/* Build master */
		master = buildMaster();
		final float masterAvailableHeight = (ssm.screenHeight / 8) * 7;
		final float masterPrefHeight;
		if (master instanceof Table) {
			/* Defaults for Table */
			final Table table = (Table) master;
			masterPrefHeight = table.getPrefHeight();
			table.setBackground(MenusManager.getDrawable(ham, cellSize, cellSize, TextureKind.PANELBG));
		} else
			masterPrefHeight = master.getHeight();
		final ScrollPane scroller;
		if (masterAvailableHeight < masterPrefHeight) {
			/* ScrollPane needed */
			scroller = new ScrollPane(master);
			MenusManager.installScrollPaneStyle(ham, scroller, cellSize, cellSize);
			scroller.setSize(width, masterAvailableHeight);
			scroller.setDebug(debug);
		} else {
			// Fill vertical space
			master.setHeight(masterAvailableHeight);
			scroller = null;
		}
		master.setWidth(width);
		master.setDebug(debug);

		/* Build back button */
		final float backHeight = ssm.screenHeight - masterAvailableHeight;
		assert 0 <= backHeight;
		final int fontHeight = MathUtils.floor(backHeight / 2);
		final BitmapFont backFont = getPanelBuilder().getFontSafely(false, fontHeight);
		final LabelStyle backSty = new LabelStyle(backFont, null);
		final Label back = new Label(msgs.back(true), backSty);
		back.setAlignment(Align.center);
		backSty.background = MenusManager.getDrawable(ham, cellSize, cellSize, TextureKind.PANELBG);
		back.setSize(width, backHeight);

		/* Build stage */
		stage = buildStage();
		/* Add actors to stage */
		stage.addActor(scroller == null ? master : scroller);
		stage.addActor(back);

		/* Set stage input focus */
		stage.setKeyboardFocus(master);
		if (scroller != null)
			stage.setScrollFocus(scroller);

		/* Set positions */
		if (scroller == null)
			master.setPosition(0, backHeight); // ssm.screenHeight - masterPrefHeight);
		else
			scroller.setPosition(0, backHeight);
		back.setPosition(0, 0);

		/* Add "Scroll Me" label. Needs to be done after setting positions. */
		if (scroller != null) {
			final BitmapFont scrollMeFont = getPanelBuilder().getFontSafely(false, getCellSize());
			stage.addActor(FadeOutLabel.createScrollMeLabel(scroller, scrollMeFont, getColorCenter(), msgs));
		}

		/* Gdx globals */
		Gdx.input.setInputProcessor(new InputMultiplexer(new AnywhereInputProcessor(this), buildInputProcessor()));
		Gdx.graphics.requestRendering();
	}

	protected abstract Actor buildMaster();

	@SuppressWarnings("unused")
	private EventListener buildBackClickListener() {
		return new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				handleBack();
			}
		};
	}

	@SuppressWarnings("unused")
	private EventListener buildBackKeysListener() {
		return new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				return isBackKeycode(keycode);
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (isBackKeycode(keycode)) {
					handleBack();
					return true;
				} else
					return false;
			}
		};
	}

	private InputProcessor buildInputProcessor() {

		/*
		 * We only need to handle keys that should be handled by the back button,
		 * because this button doesn't have stage keyboard focus. Otherwise we simply
		 * delegate to the stage.
		 */

		return new InputProcessor() {
			@Override
			public boolean keyDown(int keycode) {
				return isBackKeycode(keycode);
			}

			@Override
			public boolean keyTyped(char character) {
				return stage != null && stage.keyTyped(character);
			}

			@Override
			public boolean keyUp(int keycode) {
				if (isBackKeycode(keycode)) {
					handleBack();
					return true;
				} else
					return false;
			}

			@Override
			public boolean mouseMoved(int screenX, int screenY) {
				return stage != null && stage.mouseMoved(screenX, screenY);
			}

			@Override
			public boolean scrolled(int amount) {
				return stage != null && stage.scrolled(amount);
			}

			@Override
			public boolean touchDown(int screenX, int screenY, int pointer, int button) {
				return stage != null && stage.touchDown(screenX, screenY, pointer, button);
			}

			@Override
			public boolean touchDragged(int screenX, int screenY, int pointer) {
				return stage != null && stage.touchDragged(screenX, screenY, pointer);
			}

			@Override
			public boolean touchUp(int screenX, int screenY, int pointer, int button) {
				return stage != null && stage.touchUp(screenX, screenY, pointer, button);
			}
		};
	}

	private void handleBack() {
		dispose();
	}

}
