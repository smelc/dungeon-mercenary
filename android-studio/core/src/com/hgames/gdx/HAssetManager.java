package com.hgames.gdx;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.hgames.shared.TextureNameProvider;
import com.hgames.shared.TextureNameProvider.ScrollBarKind;
import com.hgames.shared.Utils;

/**
 * @author smelC
 */
public class HAssetManager extends AssetManager {

	protected final TextureNameProvider tnp = new TextureNameProvider();

	public HAssetManager() {
		super();
	}

	/**
	 * @author smelC
	 */
	public static enum TextureKind {
		HSCROLL, HSCROLLKNOB, PANELBG, VSCROLL, VSCROLLKNOB,
	}

	public Texture getTexture(TextureKind tk) {
		final String name = textureKindToAssetName(tk);
		super.load(name, Texture.class);
		super.finishLoading();
		return super.get(name, Texture.class);
	}

	public Drawable getDrawable(TextureKind tk) {
		return new SpriteDrawable(new Sprite(getTexture(tk)));
	}

	/**
	 * @param cellHeight
	 *            A valid font size.
	 * @return The serif font for {@code cellHeight}
	 */
	public BitmapFont getSerifFont(int cellHeight) {
		final String fontname = "libertinage-" + cellHeight + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname,
				BitmapFont.class);
		load(descriptor);
		finishLoading();
		return get(descriptor);
	}

	/**
	 * @param cellHeight
	 *            A possibly invalid font size.
	 * @return The serif font that closely matches {@code cellHeight}
	 */
	public BitmapFont getSerifFontSafely(int cellHeight) {
		if (cellHeight < HPanelBuilder.SMALLEST_FONT_SZ)
			return getSerifFont(HPanelBuilder.SMALLEST_FONT_SZ);
		else if (HPanelBuilder.LARGEST_FONT_SZ < cellHeight)
			return getSerifFont(HPanelBuilder.LARGEST_FONT_SZ);
		return getSerifFont(cellHeight + (cellHeight % 2 == 0 ? 0 : 1));
	}

	protected String textureKindToAssetName(TextureKind tk) {
		switch (tk) {
		case HSCROLL:
			return tnp.getScroll(ScrollBarKind.HORIZONTAL);
		case HSCROLLKNOB:
			return tnp.getScrollKnob(ScrollBarKind.HORIZONTAL);
		case PANELBG:
			return tnp.getPanelBG();
		case VSCROLL:
			return tnp.getScroll(ScrollBarKind.VERTICAL);
		case VSCROLLKNOB:
			return tnp.getScrollKnob(ScrollBarKind.VERTICAL);
		}
		throw Utils.newUnmatchedISE(tk);
	}

}
