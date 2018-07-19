package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * A panel to perform some action on some stuff. This panel always has its first
 * button unbound.
 * 
 * <p>
 * If you had a subclasser think about calling
 * {@link #addPredefinedShortcut(Integer, Character)}.
 * </p>
 * 
 * @author smelC
 */
public abstract class StuffPanel<I extends ILevelIdentifier> extends InGameMenu<I> {

	protected StuffPanel(GDXGame<I> game, /* @Nullable */ List<IColoredString<Color>> buttonTexts,
			MenuShortcutsHelper shelper) {
		super(game, buttonTexts, intercept(shelper));
	}

	private static MenuShortcutsHelper intercept(MenuShortcutsHelper shelper) {
		shelper.addDoNotBind(0);
		return shelper;
	}

	protected StuffPanel(/* @Nullable */ List<? extends IColoredString<? extends IColor>> buttonTexts, GDXGame<I> game,
			MenuShortcutsHelper shelper) {
		this(game, buttonTexts == null ? null : game.getColorCenter().translate(buttonTexts), shelper);
	}

}
