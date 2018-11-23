package com.hgames.gdx.closed.widget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.hgames.core.Global;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.text.IColoredStrings;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 */
public class TextPanel extends Label implements HPanel {

	public /* @Nullable */ Runnable atClosing;

	private final PanelKind panelKind;

	/**
	 * @param font
	 * @param text
	 * @param panelKind
	 *            Can be null if not in the context of {@link GameMenusManager}
	 * @param wrap
	 */
	public TextPanel(BitmapFont font, List<? extends IColoredString<Color>> text, PanelKind panelKind, boolean wrap) {
		this(new GDXMarkup(), font, text, panelKind, wrap);
	}

	/**
	 * @param markup
	 *            The markup to use
	 * @param font
	 * @param text
	 * @param panelKind
	 *            Can be null if not in the context of {@link GameMenusManager}
	 * @param wrap
	 */
	public TextPanel(IMarkup<Color> markup, BitmapFont font, List<? extends IColoredString<Color>> text,
			PanelKind panelKind, boolean wrap) {
		// "\n" is platform independent here, it's just for libgdx's wrapping
		super(text == null ? ""
				: IColoredStrings.applyMarkup(replaceEmpty(text, "\n"), markup == null ? new GDXMarkup() : markup,
						"\n"),
				new LabelStyle(font, null));
		this.panelKind = panelKind;
		setWrap(wrap);
	}

	/**
	 * You should not use this method, use a {@link Label} instead.
	 * 
	 * @param markup
	 * @param font
	 * @param text
	 * @return A text panel that is fine for being used outside {@link GameMenusManager}
	 *         and that wraps text
	 */
	@Deprecated
	public static TextPanel createNonGameWrappingPanel(IMarkup<Color> markup, BitmapFont font,
			IColoredString<Color> text) {
		return createNonGameWrappingPanel(markup, font, Collections.singletonList(text));
	}

	/**
	 * @param markup
	 * @param font
	 * @param text
	 * @return A text panel that is fine for being used outside {@link GameMenusManager}
	 *         and that wraps text
	 */
	public static TextPanel createNonGameWrappingPanel(IMarkup<Color> markup, BitmapFont font,
			List<? extends IColoredString<Color>> text) {
		return new TextPanel(markup, font, text, null, true);
	}

	@Override
	public void dispose() {
		/* Nothing to do */
	}

	@Override
	public Runnable getAtClosing() {
		return atClosing;
	}

	@Override
	public final Actor getKeyboardFocus() {
		return this;
	}

	@Override
	public PanelKind getPanelKind() {
		return panelKind;
	}

	@Override
	public boolean isInputCapturing() {
		return false;
	}

	@Override
	public boolean needsBorder() {
		return true;
	}

	/**
	 * Replace empty members of {@code text} by {@code replacer}.
	 */
	private static List<IColoredString<Color>> replaceEmpty(List<? extends IColoredString<Color>> text,
			String replacer) {
		final int sz = text.size();
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(sz);
		for (int i = 0; i < sz; i++) {
			final IColoredString<Color> existing = text.get(i);
			if (existing == null) {
				assert false; // (GWT-ASSERT-BUG) brackets needed
			} else if (existing.isEmpty()) {
				if (Global.DEBUG)
					Global.infoLog(Tags.MESSAGES, "Witnessing an old school new line");
				result.add(IColoredString.Impl.<Color>create(replacer));
			} else {
				result.add(existing);
			}
		}
		return result;
	}
}
