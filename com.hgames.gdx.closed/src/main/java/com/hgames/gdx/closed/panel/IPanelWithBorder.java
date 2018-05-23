package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.GDXUtils;

import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * @author smelC
 */
public interface IPanelWithBorder<T extends Color> {

	public float getBorderSize();

	public T getBorderColor();

	public CornerStyle getBorderStyle();

	public Texture getTexture();

	public /* @Nullable */ ScrollPane getScrollPane();

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton<T extends Color> implements IPanelWithBorder<T> {

		/**
		 * The color to use to paint the background (outside buttons) using
		 * {@link ShapeRenderer}. Or {@code null} to disable background
		 * coloring.
		 */
		public /* @Nullable */ T backgroundColor;

		/**
		 * The color of the border around this panel, if any. If set, it'll be
		 * rendered using {@link ShapeRenderer} and {@link #borderStyle}.
		 */
		public /* @Nullable */ T borderColor;

		/** The size of the border, if any */
		public float borderSize;

		public CornerStyle borderStyle = CornerStyle.ROUNDED;

		private /* @Nullable */ Texture texture;

		@Override
		public float getBorderSize() {
			return borderSize;
		}

		@Override
		public T getBorderColor() {
			return borderColor;
		}

		@Override
		public CornerStyle getBorderStyle() {
			return borderStyle;
		}

		@Override
		public final Texture getTexture() {
			if (texture == null)
				texture = GDXUtils.createTexture(null);
			return texture;
		}

		public void dispose() {
			if (texture != null)
				texture.dispose();
		}
	}
}
