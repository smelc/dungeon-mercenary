package com.hgames.gdx.closed;

import com.badlogic.gdx.graphics.Color;
import com.hgames.lib.collection.array.ArrayBuilder;

/**
 * @author smelC
 */
public class ColorArrayBuilder implements ArrayBuilder<Color> {

	public static final ArrayBuilder<Color> INSTANCE = new ColorArrayBuilder();

	@Override
	public Color[] build(int length) {
		return new Color[length];
	}

	@Override
	public Color[][] build(int width, int height, boolean shallow) {
		return shallow ? new Color[width][] : new Color[width][height];
	}

}
