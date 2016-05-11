package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
import com.hgames.gdx.input.UniformInputListener;
import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * @author smelC
 */
public abstract class DescriptionPanel extends ConcreteTextPanel {

	public DescriptionPanel(final GDXGame game, List<IColoredString<Color>> desc) {
		super(game, false);

		init(game, desc);

		scrollPane.addListener(new UniformInputListener() {

			boolean first = true;

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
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

				return UIUtil.YMoveKind.of(keycode, vimShortcuts) == null ? super.keyUp(event, keycode)
						: false;
			}

			@Override
			public boolean keyTyped(InputEvent event, char character) {
				/*
				 * If we should have called #doIt(), we would have done it keyUp
				 */
				return false;
			}

			@Override
			public boolean mouseMoved(InputEvent event, float x, float y) {
				/* Don't do anything */
				return false;
			}

			@Override
			public boolean scrolled(InputEvent event, float x, float y, int amount) {
				/* Don't do anything */
				return false;
			}

			@Override
			protected void doIt() {
				/* Close this */
				game.getMenusManager().closeAnyMenu();
				atClosing();
			}
		});
	}

	public DescriptionPanel(List<? extends IColoredString<? extends IColor>> desc, GDXGame game) {
		this(game, game.getColorCenter().translate(desc));
	}

	protected abstract void atClosing();

	/**
	 * A panel that does nothing at {@link #atClosing()}.
	 * 
	 * @author smelC
	 */
	public static class CloseAllMenusAtDisposalDescriptionPanel extends DescriptionPanel {

		public CloseAllMenusAtDisposalDescriptionPanel(GDXGame game, List<IColoredString<Color>> desc) {
			super(game, desc);
		}

		public CloseAllMenusAtDisposalDescriptionPanel(List<? extends IColoredString<? extends IColor>> desc,
				GDXGame game) {
			super(desc, game);
		}

		@Override
		protected void atClosing() {
			/* Do nothing */
		}

	}

	public static void openDescriptionPanel(GDXGame game, ConcreteTextPanel dp) {
		final MenusManager mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openTextPanel(dp, true);
	}

	public static void openWarningDescriptionPanel(GDXGame game, ConcreteTextPanel dp) {
		dp.borderColor = game.getColorCenter().getPanelWarningBorderColor();

		final MenusManager mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openTextPanel(dp, true);
	}

}
