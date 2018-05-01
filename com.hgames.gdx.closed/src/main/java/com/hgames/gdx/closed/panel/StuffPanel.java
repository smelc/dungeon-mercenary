package com.hgames.gdx.closed.panel;

import java.util.List;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.closed.GDXGame;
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

	protected StuffPanel(GDXGame<I> game, /* @Nullable */ List<IColoredString<Color>> buttonTexts) {
		this(game, buttonTexts, null);
	}

	protected StuffPanel(GDXGame<I> game, /* @Nullable */ List<IColoredString<Color>> buttonTexts,
			/* @Nullable */ Set<Character> unbindable) {
		super(game);

		addDoNotBind(0);
		this.buttonBorder = 0;

		if (unbindable != null) {
			for (Character c : unbindable) {
				if (c == null)
					assert false;
				else
					addUnbindable(c.charValue());
			}
		}

		if (buttonTexts != null)
			setButtons(buttonTexts);
	}

	protected StuffPanel(/* @Nullable */ List<? extends IColoredString<? extends IColor>> buttonTexts,
			GDXGame<I> game) {
		this(buttonTexts, game, null);
	}

	protected StuffPanel(/* @Nullable */ List<? extends IColoredString<? extends IColor>> buttonTexts, GDXGame<I> game,
			/* @Nullable */ Set<Character> unbindable) {
		this(game, buttonTexts == null ? null : game.getColorCenter().translate(buttonTexts), unbindable);
	}

}
