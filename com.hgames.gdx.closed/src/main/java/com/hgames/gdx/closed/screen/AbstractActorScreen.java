package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Array;
import com.hgames.core.Global;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.input.ScrollPaneInputListener;
import com.hgames.gdx.closed.widget.FadeOutLabel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * A screen showing some widget and a back button.
 * 
 * @author smelC
 */
public abstract class AbstractActorScreen<I extends ILevelIdentifier, T extends Color> extends AbstractScreen<I, T> {

	private /* @Nullable */ Actor master;
	protected /* @Nullable */ TextButton back;

	/** Set to true when the bottom (back by default) button has been pressed */
	protected boolean backPressed = false;

	/**
	 * Whether to give the keyboard input to the scroller (if any). Use that if your
	 * screen doesn't handle any input.
	 */
	protected boolean giveKeyboardFocusToScroller = false;

	protected AbstractActorScreen(ScreenInput<I, T> si) {
		super(si);
	}

	@Override
	public final void render0(float delta) {
		if (master != null) {
			if (stage == null) {
				assert false;
				stage = buildStage();
			}
			stage.act(delta);
			stage.draw();
			return;
		}

		/* Build stage */
		stage = buildStage();
		beforeStageFilling();

		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		final int cellSize = getCellSize();
		final HAssetManager ham = getAssetManager();
		final boolean debug = false;
		final float backHeight = getBackButtonHeight();

		/* Build master */
		master = buildMaster();
		final float masterAvailableWidth = ssm.screenWidth;
		float masterAvailableHeight = ssm.screenHeight;
		/* Remove height of back button that will get added later */
		masterAvailableHeight -= backHeight;
		/* Remove height of actors added by beforeStageFilling */
		{
			Array<Actor> actors = stage.getActors();
			for (int i = 0; i < actors.size; i++)
				masterAvailableHeight -= actors.get(i).getHeight();
		}

		final float masterPrefWidth;
		final float masterPrefHeight;
		if (master instanceof Table) {
			/* Defaults for Table */
			final Table table = (Table) master;
			masterPrefWidth = table.getPrefWidth();
			masterPrefHeight = table.getPrefHeight();
			table.setBackground(UI.getDrawable(ham, cellSize, cellSize, TextureKind.PANELBG));
		} else if (master instanceof Label) {
			/* Defaults for Label */
			final Label label = (Label) master;
			masterPrefWidth = label.getPrefWidth();
			masterPrefHeight = label.getPrefHeight();
		} else {
			masterPrefWidth = master.getWidth();
			masterPrefHeight = master.getHeight();
		}
		final ScrollPane scroller;
		final boolean hScrollNeed = masterAvailableWidth < masterPrefWidth;
		final boolean vScrollNeed = masterAvailableHeight < masterPrefHeight;
		if (hScrollNeed || vScrollNeed) {
			if (hScrollNeed)
				Global.infoLog(Tags.LAYOUT, "Horizontal scroller needed: " + masterAvailableWidth + "<" + masterPrefWidth);
			if (vScrollNeed)
				Global.infoLog(Tags.LAYOUT, "Vertical scroller needed: " + masterAvailableHeight + "<" + masterPrefHeight);
			/* ScrollPane needed */
			scroller = new ScrollPane(master);
			UI.installScrollPaneStyle(ham, scroller, cellSize, cellSize);
			scroller.setSize(masterAvailableWidth, masterAvailableHeight);
			scroller.setDebug(debug);
		} else {
			// Fill vertical space
			master.setHeight(masterAvailableHeight);
			scroller = null;
		}
		master.setDebug(debug);

		/* Build back button */
		final Container<Actor> backContainer;
		{
			final int fontHeight = MathUtils.floor(backHeight / 2);
			final BitmapFont backFont = getPanelBuilder().getFontSafely(false, fontHeight);
			final TextButtonStyle backSty = new TextButtonStyle();
			backSty.font = backFont;
			backSty.fontColor = getColorCenter().getWhite();
			backSty.disabledFontColor = getDisabledColorForGreyBG();
			back = new TextButton(getBottomButtonText(), backSty);
			back.addListener(buildBackClickListener());
			back.setDebug(debug);
			final Actor backBorderer = UI.createBorderer(ham, back, NinePatchFlavor.TRANS_CENTER);
			backBorderer.setSize(back.getWidth() + cellSize, back.getHeight() + cellSize);
			backBorderer.setDebug(debug);
			backContainer = new Container<Actor>(backBorderer);
			backContainer.setSize(width, backHeight);
			backContainer.setBackground(getBackground());
			backContainer.setDebug(debug);
		}

		/* Add actors to stage */
		stage.addActor(scroller == null ? master : scroller);
		stage.addActor(backContainer);

		/* Set stage input focus */
		stage.setKeyboardFocus(giveKeyboardFocusToScroller && scroller != null ? scroller : master);
		if (scroller != null)
			stage.setScrollFocus(scroller);

		/* Set positions */
		if (scroller == null)
			master.setPosition(0, backHeight); // ssm.screenHeight - masterPrefHeight);
		else
			scroller.setPosition(0, backHeight);
		backContainer.setPosition(0, 0);

		/* Add "Scroll Me" label. Needs to be done after setting positions. */
		if (scroller != null) {
			final BitmapFont scrollMeFont = getPanelBuilder().getFontSafely(false, getCellSize());
			stage.addActor(FadeOutLabel.createScrollMeLabel(scroller, scrollMeFont, getColorCenter(), msgs));
		}

		/* Gdx globals */
		final List<InputProcessor> inputs = new ArrayList<InputProcessor>(4);
		inputs.add(new AnywhereInputProcessor(this));
		inputs.add(buildInputProcessor());
		addInputProcessors(inputs);
		final InputMultiplexer multiplexer = new InputMultiplexer(inputs.toArray(new InputProcessor[inputs.size()]));
		Gdx.input.setInputProcessor(multiplexer);
		if (scroller != null)
			scroller.addListener(new ScrollPaneInputListener(scroller, true));
		Gdx.graphics.requestRendering();

		afterStageCreation();
	}

	/**
	 * @param processors
	 *            The list to modify
	 */
	protected void addInputProcessors(List<InputProcessor> processors) {
		/* Nothing done */
	}

	protected void afterStageCreation() { /* Nothing done */ }
	/** The height of actors added to the stage in this method is decremented from the master's height */
	protected void beforeStageFilling() { /* Nothing done */ }

	protected abstract Actor buildMaster();

	protected Drawable getBackground() {
		return UI.getDrawable(getAssetManager(), -1, -1, TextureKind.PANELBG);
	}

	/**
	 * If you override this method, you may want to override
	 * {@link #isBackButtonKeycode(int)} too.
	 * 
	 * @return The text for the bottom button, by default {@code Back}
	 */
	protected String getBottomButtonText() {
		return msgs.back(true);
	}

	protected float getBackButtonHeight() {
		final ScreenSizeManager ssm = getScreenSizeManager();
		return ssm.screenHeight / 8;
	}

	protected Color getDisabledColorForGreyBG() {
		return getColorCenter().get(115, 115, 115);
	}

	/**
	 * If you override this method, you may want to override
	 * {@link #getBottomButtonText()} too.
	 * 
	 * @param keycode
	 * @return Whether this keycode triggers the {@code back} button
	 */
	protected boolean isBackButtonKeycode(int keycode) {
		if (AbstractScreen.isBackKeycode(keycode))
			return true;
		if (giveKeyboardFocusToScroller && (keycode == Keys.ENTER || keycode == Keys.SPACE))
			return true;
		return false;
	}

	private EventListener buildBackClickListener() {
		return new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				handleBack();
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
				return isBackButtonKeycode(keycode);
			}

			@Override
			public boolean keyTyped(char character) {
				return stage != null && stage.keyTyped(character);
			}

			@Override
			public boolean keyUp(int keycode) {
				if (isBackButtonKeycode(keycode)) {
					handleBack();
					return true;
				} else
					return stage != null && stage.keyUp(keycode);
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
		if (back.isDisabled()) return;
		backPressed = true;
		dispose();
	}

}
