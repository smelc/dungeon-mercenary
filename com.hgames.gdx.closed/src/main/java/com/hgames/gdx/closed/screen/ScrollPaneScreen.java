package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.closed.input.ScrollPaneInputListener;
import com.hgames.gdx.closed.panel.ConcreteTextPanel;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public abstract class ScrollPaneScreen<I extends ILevelIdentifier, T extends Color, U extends Actor>
		extends AbstractScreen<I, T> {

	private ScrollPane scrollPane;

	protected ScrollPaneScreen(ScreenInput<I, T> si) {
		super(si);
	}

	@Override
	public final void render(float delta) {
		if (scrollPane != null) {
			scrollPane.act(delta);
			stage.draw();
			return;
		}

		final U scrollPaneSlave = getMaster();
		scrollPane = new ScrollPane(scrollPaneSlave);

		ConcreteTextPanel.installScrollPaneStyle(getAssetManager(), scrollPane, sizeManager.cellWidth,
				sizeManager.cellHeight);

		scrollPane.setSize(sizeManager.screenWidth, sizeManager.screenHeight);
		scrollPane.setForceScroll(false, true);
		scrollPane.setFadeScrollBars(false);

		// A bit of space is lost if there's no scrollbar. It's okay.
		scrollPaneSlave.setWidth(Math.max(0,
				sizeManager.screenWidth - ConcreteTextPanel.getScrollbarSize(scrollPane, false, true)));

		init(scrollPaneSlave);

		scrollPane.addListener(new ScrollPaneInputListener(scrollPane));
		final EventListener el = getInputListener();
		if (el != null)
			scrollPane.addListener(el);

		stage = buildStage();
		stage.addActor(scrollPane);

		stage.setScrollFocus(scrollPane);
		stage.setKeyboardFocus(scrollPane);

		Gdx.input.setInputProcessor(stage);
		Gdx.graphics.requestRendering();
	}

	protected abstract U getMaster();

	/**
	 * @param master
	 *            The actor returned by {@link #getMaster()}. Its width has been
	 *            set.
	 */
	protected abstract void init(U master);

	protected abstract /* @Nullable */ EventListener getInputListener();

}
