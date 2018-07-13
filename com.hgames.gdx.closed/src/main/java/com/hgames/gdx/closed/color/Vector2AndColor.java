package com.hgames.gdx.closed.color;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool.Poolable;

/**
 * @author smelC
 */
@SuppressWarnings("serial")
public class Vector2AndColor extends Vector2 implements Poolable {

	protected Color color;

	public Color getColor() {
		return color;
	}

	@Override
	public void reset() {
		this.x = 0f;
		this.y = 0f;
		this.color = null;
	}

	public void setColor(Color color) {
		this.color = color;
	}

}
