package com.hgames.gdx.closed.menus;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public abstract class MenusManager {

	/** The menu being displayed now, if any. */
	protected MenusManager.PanelWrapper<?> panel = null;

	public void act() {
		/* Nothing done at the moment */
	}

	/** @return Whether something was done */
	public boolean clearPanel(boolean force) {
		if (panel == null)
			/* Nothing to do */
			return false;
		if (!force && !panel.isInputCapturing()) {
			/*
			 * The only way for these panels to disappears is that they dispose themselves,
			 * or are replaced. Hence:
			 */
			return false;
		}

		Global.infoLog(Tags.MENUS, "Closing " + panel);
		clearPanelWrapper(panel);

		final HPanel delegate = panel.getDelegate();
		panel = null;

		final Runnable runnable = delegate.getAtClosing();
		if (runnable != null)
			runnable.run();

		return true;
	}

	public boolean isDisplayingPanel() {
		return panel != null;
	}

	/** @return The panel being shown, if any */
	public /* @Nullable */ PanelWrapper<?> getDisplayedPanel() {
		return panel;
	}

	protected abstract Stage getStage();

	private void clearPanelWrapper(MenusManager.PanelWrapper<?> hpanel) {
		final Actor a = hpanel.getStageActor();
		final Stage stage = getStage();
		if (stage == null)
			return;
		final Array<Actor> actors = stage.getActors();
		actors.removeValue(a, true);
		hpanel.dispose();
	}

	/**
	 * @author smelC
	 */
	public static interface PanelWrapper<T extends Actor & HPanel> {

		public void act(HColorCenter<Color> hcc);

		public void dispose();

		public /* @Nullable */ Table getBorderer();

		public T getDelegate();

		public PanelKind getPanelKind();

		public /* @Nullable */ ScrollPane getScroller();

		/** @return The actor added to the stage */
		public Actor getStageActor();

		public boolean isInputCapturing();

		/**
		 * @author smelC
		 */
		static class Impl<T extends Actor & HPanel> implements PanelWrapper<T> {

			protected final Table borderer;
			protected final T delegate;
			protected final ScrollPane scroller;
			protected final Actor stageActor;

			public Impl(T delegate, Actor stageActor, Table borderer, ScrollPane scroller) {
				assert delegate != null && stageActor != null;
				this.delegate = delegate;
				this.stageActor = stageActor;
				this.borderer = borderer;
				this.scroller = scroller;
			}

			@Override
			public void act(HColorCenter<Color> hcc) {
				// Do something here if an instance of HPanel needs it
			}

			@Override
			public void dispose() {
				delegate.dispose();
			}

			@Override
			public Table getBorderer() {
				return borderer;
			}

			@Override
			public T getDelegate() {
				return delegate;
			}

			@Override
			public PanelKind getPanelKind() {
				return delegate.getPanelKind();
			}

			@Override
			public ScrollPane getScroller() {
				return scroller;
			}

			@Override
			public Actor getStageActor() {
				return stageActor;
			}

			@Override
			public boolean isInputCapturing() {
				return delegate.isInputCapturing();
			}

			public void addActorToStage(Stage stage, boolean takeFocus) {
				// Global.infoLog(Tags.LAYOUT, "Adding actor: " + stageActor);
				stage.addActor(stageActor);

				if (takeFocus) {
					// Global.logIfDebug(Tags.INPUT, "Giving stage keyboard/scroll focus to " +
					// stageActor, false);
					stage.setKeyboardFocus(stageActor);
					stage.setScrollFocus(stageActor);
				}
			}

		}

	}

}
