package com.hgames.gdx.closed.menus;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.core.world.WorldMapUIService;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.screen.AbstractScreen;
import com.hgames.gdx.closed.widget.FadeOutLabel;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * @author smelC
 * 
 * @see GameMenusManager
 * @see WorldMapUIService
 */
public abstract class MenusManager {

	/** The ratio used to size a menu */
	public static final float MENU_WIDTH_RATIO = 2f / 3f;

	/** The enclosing screen */
	protected final AbstractScreen<?, ?> screen;

	/** The menu being displayed now, if any. */
	protected PanelWrapper<?> panel = null;

	protected final boolean unsetFocusWhenClearing;

	/** The panel showing a hint (such as the scroll me label) */
	private /* @Nullable */ Actor hint;

	protected MenusManager(AbstractScreen<?, ?> screen, boolean unsetFocusWhenClearing) {
		this.screen = screen;
		this.unsetFocusWhenClearing = unsetFocusWhenClearing;
	}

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

		if (unsetFocusWhenClearing) {
			Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null",
					false);
			final Stage stage = getStage();
			if (stage != null) {
				stage.setKeyboardFocus(null);
				stage.setScrollFocus(null);
			}
		}

		final Runnable runnable = delegate.getAtClosing();
		if (runnable != null)
			/*
			 * Some clients use that to set another focus so it should be done after
			 * clearing.
			 */
			runnable.run();

		return true;
	}

	/**
	 * @param actor
	 * @param panelKind
	 *            {@code actor}'s identifier
	 * @return A table bordering {@code actor}
	 */
	public Table createBorderer(Actor actor, PanelKind panelKind) {
		final Table borderer = UI.createBorderer(screen.getAssetManager(), actor, panelKind.getNinePatchFlavor());
		borderer.setWidth(actor.getWidth() + getBordererPadding());
		borderer.setHeight(actor.getHeight());
		return borderer;
	}

	/**
	 * @return Whether a menu could be acting now.
	 */
	public boolean isActing() {
		return hint != null || (panel != null && panel.getScroller() != null);
	}

	public boolean isDisplayingPanel() {
		return panel != null;
	}

	/** @return The panel being shown, if any */
	public /* @Nullable */ PanelWrapper<?> getDisplayedPanel() {
		return panel;
	}

	protected abstract float getBordererPadding();

	protected abstract HColorCenter<? extends Color> getColorCenter();

	protected abstract IMessages getMessages();

	/**
	 * @param widthOrHeight
	 * @return The maximum size of a widget (border included). Above that a scroller
	 *         will be introduced.
	 */
	protected abstract float getPanelMaxSize(boolean widthOrHeight);

	/** @return The font to use for "scroll me" fading actors */
	protected abstract BitmapFont getScrollMeFont();

	protected abstract Stage getStage();

	protected <T extends Actor & HPanel> /* @Nullable */ PanelWrapper<T> openPanelAtMapWhat0(T bp, boolean takeFocus,
			Direction layout_) {
		final Stage stage = getStage();
		if (stage == null)
			/* Cannot do */
			return null;

		final ScreenSizeManager szm = screen.getScreenSizeManager();

		assert layout_ != null;
		final Direction layout = layout_ == null ? Direction.NONE : layout_;

		/* Install border. */
		boolean needsBorder = bp.needsBorder();
		if (needsBorder && bp instanceof Table) {
			final Table table = (Table) bp;
			if (table.getBackground() != null)
				/* Border was set before. Ideally it should always be the case */
				needsBorder = false;
			else
				Global.errLog(Tags.LAYOUT, bp.getClass().getSimpleName() + " needs a late border, this is bad; set the border beforehand");
		}
		final Table borderer = needsBorder ? createBorderer(bp, bp.getPanelKind()) : null;

		/* Install scrollpane. It is the parent of the borderer (if any) */
		final ScrollPane scroller;
		{
			final Actor son = borderer == null ? bp : borderer;
			final float maxWidth = Math.max(0, getPanelMaxSize(true));
			final float maxHeight = Math.max(0, getPanelMaxSize(false));
			// System.out.println("maximums: " + maxWidth + "," + maxHeight);
			final float sonw = son.getWidth();
			final float sonh = son.getHeight();
			// System.out.println("final size: " + sonw + "," + sonh);
			final boolean tooWide = maxWidth < sonw;
			final boolean tooHigh = maxHeight < sonh;
			if (tooWide || tooHigh) {
				/* Need to install a ScrollPane */
				scroller = new ScrollPane(son);
				scroller.setSize(tooWide ? maxWidth : sonw, tooHigh ? maxHeight : sonh);
				UI.installScrollPaneStyle(screen.getAssetManager(), scroller, szm.cellWidth, szm.cellHeight);
				// (MENU-LOSS) Install vim handlers
			} else
				scroller = null;
		}

		final Actor stageActor = scroller == null ? (borderer == null ? bp : borderer) : scroller;
		final MenusManager.PanelWrapper.Impl<T> pw = new MenusManager.PanelWrapper.Impl<T>(bp, stageActor, borderer,
				scroller);

		/* Register stuff to the Stage */

		panel = pw;
		stage.addActor(stageActor);
		if (takeFocus) {
			stage.setKeyboardFocus(bp.getKeyboardFocus());
			if (scroller != null)
				stage.setScrollFocus(scroller);
		}

		setPosition(stageActor, layout);

		if (scroller != null) {
			/* Show a hint that the panel is scrollable */
			final FadeOutLabel scrollMe = FadeOutLabel.createScrollMeLabel(stageActor, getScrollMeFont(),
					getColorCenter(), getMessages());
			hint = scrollMe;
			stage.addActor(hint);
			scrollMe.addEndAction(Actions.run(new Runnable() {
				@Override
				public void run() {
					Actor hinter = MenusManager.this.hint;
					if (hinter == scrollMe)
						/* Remove myself */
						MenusManager.this.hint = null;
					/* else I've been chainted */
					if (stage != null)
						stage.getActors().removeValue(scrollMe, true);
				}
			}));
		}

		if (Gdx.graphics != null)
			Gdx.graphics.requestRendering();

		return pw;
	}

	protected abstract void setPosition(Actor a, Direction layout);

	private void clearPanelWrapper(PanelWrapper<?> hpanel) {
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
