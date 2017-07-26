package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * @param <T>
 */
public abstract class AbstractTextScreen<T extends Color> extends AbstractScreen<T> {

	/** Can contain null members (denoting empty lines) */
	protected List<IColoredString<T>> text;

	/** Alignments, as defined by {@link Align}. */
	protected/* @Nullable */int[] alignment;

	public AbstractTextScreen(AbstractScreen.ScreenInput<T> si, List<IColoredString<T>> text,
			/* @Nullable */ int[] alignment) {
		super(si);
		this.text = new ArrayList<IColoredString<T>>(text);
		this.alignment = alignment;
	}

}
