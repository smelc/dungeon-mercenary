package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.SerifFontUser;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.panel.descriptions.HPanelTable;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public class DescriptionPanel extends TextPanel {

	public DescriptionPanel(final GDXGame<?> game, List<IColoredString<Color>> desc) {
		super(game.getSerifFont(SerifFontUser.TEXT_PANEL), desc, PanelKind.INGAME, true);
		// (MENU-LOSS) ScrollPane handling
	}

	public DescriptionPanel(List<? extends IColoredString<? extends IColor>> desc, GDXGame<?> game) {
		this(game, game.getColorCenter().translate(desc));
	}

	public static void open(GDXGame<?> game, HPanelTable panel) {
		final GameMenusManager<?> menus = game.getMenusManager();
		float prefWidth = panel.getPrefWidth();
		final float maxWidth = menus.getInGamePanelWidth();
		{
			/* If panel is too large, try minimizing width */
			int strength = 0;
			while (maxWidth < prefWidth) {
				if (!panel.minimizeWidth(strength++)) {
					/* Cannot be minimized anymore */
					final HPanelTable minVariant = panel.minimizedVariant();
					if (minVariant != null) {
						/* Recurse */
						open(game, minVariant);
						return;
					}
					break;
				}
				prefWidth = panel.getPrefWidth();
			}
		}
		final float width = Math.min(maxWidth, prefWidth);
		// System.out.println("Setting width: " + width);
		panel.setWidth(width);
		final float prefHeight = panel.getPrefHeight();
		panel.setHeight(prefHeight);
		// System.out.println("Setting height (preferred one): " + prefHeight);
		panel.validate(); // So that real size is known
		// before checking the need for a scroller. Required for ItemDescriptionPanel
		// for example (try a lot of runics: Label wrapping is the cause)
		panel.setHeight(panel.getPrefHeight()); // Yep required
		// System.out.println("size: " + panel.getWidth() + "," + panel.getHeight());
		menus.openPanelAtMapWhat(panel, true, Direction.NONE);
	}

	public static void open(GDXGame<?> game, TextPanel dp) {
		final GameMenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openTextPanel(dp, true);
	}

	public static void openWarning(GDXGame<?> game, TextPanel dp) {
		// (MENU-LOSS)
		// dp.borderColor = game.getColorCenter().getPanelWarningBorderColor();
		final GameMenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openTextPanel(dp, true);
	}

}
