package com.hgames.gdx.dm.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.dm.input.ScrollPaneInputListener;
import com.hgames.gdx.dm.panel.ConcreteTextPanel;

/**
 * @author smelC
 */
public abstract class ScrollPaneScreen<T extends Color, U extends Actor> extends AbstractScreen<T> {

	private ScrollPane scrollPane;

	protected ScrollPaneScreen(com.hgames.gdx.dm.screen.AbstractScreen.ScreenInput<T> si) {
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

		init(scrollPaneSlave);

		final float borderSize = HighScoresScreen.getBorderSize(this);
		final float externalWidth = HighScoresScreen.getExternalWidth(this, borderSize);
		scrollPane.setSize(externalWidth, sizeManager.screenHeight);
		scrollPane.setForceScroll(false, true);
		scrollPane.setFadeScrollBars(false);
		scrollPane.addListener(new ScrollPaneInputListener(scrollPane));
		final EventListener el = getInputListener();
		if (el != null)
			scrollPane.addListener(el);

		scrollPaneSlave.setWidth(externalWidth);

		stage = buildStage();
		stage.addActor(scrollPane);

		stage.setScrollFocus(scrollPane);
		stage.setKeyboardFocus(scrollPane);

		Gdx.input.setInputProcessor(stage);
		Gdx.graphics.requestRendering();
	}

	protected abstract U getMaster();

	protected abstract void init(U master);

	protected abstract /* @Nullable */ EventListener getInputListener();

}
