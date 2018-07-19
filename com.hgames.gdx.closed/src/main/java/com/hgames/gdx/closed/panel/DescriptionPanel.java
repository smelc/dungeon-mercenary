package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * @author smelC
 */
public abstract class DescriptionPanel extends ConcreteTextPanel {

	public DescriptionPanel(final GDXGame<?> game, List<IColoredString<Color>> desc) {
		super(game, false, PanelKind.OTHER);

		init(game, desc, false);

		scrollPane.addListener(new InputListener() {

			private boolean first = true;

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* We want to receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (first) {
					/*
					 * I don't get why, but this is received right after opening
					 * the panel. We need to skip it to avoid closing it right
					 * away.
					 */
					first = false;
					return true;
				}

				if (UIUtil.YMoveKind.of(keycode, vimShortcuts) == null) {
					/* Not a scroll request */
					final int kc = event.getKeyCode();
					if (Keys.SHIFT_LEFT == kc || Keys.SHIFT_RIGHT == kc)
						/*
						 * Don't close the panel, this happens when opening it
						 * with a capital letter.
						 */
						return false;

					close();
					return false;
				} else
					return true;
			}

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* We want to receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				close();
			}

			protected void close() {
				/* Close this DescriptionPanel */
				game.getMenusManager().closeAnyMenu();
				atClosing();
			}
		});
	}

	public DescriptionPanel(List<? extends IColoredString<? extends IColor>> desc, GDXGame<?> game) {
		this(game, game.getColorCenter().translate(desc));
	}

	protected abstract void atClosing();

	/**
	 * A panel that does nothing at {@link #atClosing()}.
	 * 
	 * @author smelC
	 */
	public static class CloseAllMenusAtDisposalDescriptionPanel extends DescriptionPanel {

		public CloseAllMenusAtDisposalDescriptionPanel(GDXGame<?> game, List<IColoredString<Color>> desc) {
			super(game, desc);
		}

		public CloseAllMenusAtDisposalDescriptionPanel(List<? extends IColoredString<? extends IColor>> desc,
				GDXGame<?> game) {
			super(desc, game);
		}

		@Override
		protected void atClosing() {
			/* Do nothing */
		}

	}

	public static void open(GDXGame<?> game, ConcreteTextPanel dp) {
		final MenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openTextPanel(dp, true);
	}

	public static void openWarning(GDXGame<?> game, ConcreteTextPanel dp) {
		dp.borderColor = game.getColorCenter().getPanelWarningBorderColor();

		final MenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openTextPanel(dp, true);
	}

}
