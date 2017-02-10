package com.hgames.gdx.dm;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.TextureNameProvider;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.TextureNameProvider.ScrollBarKind;

import squidpony.SquidTags;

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

	public /* @Nullable */ String getTextMapFromAssets(String filename) {
		try {
			super.load(filename, String.class);
			super.finishLoading();
			return super.get(filename, String.class);
		} catch (Throwable e) {
			Global.log(Tags.CUSTOM_MAP, "Cannot load custom map: " + filename, e);
			return null;
		}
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
	 *            A possibly invalid font size.
	 * @param shouldBeExact
	 *            {@code true} if {@code cellHeight} shouldn't need any
	 *            correction.
	 * @return The serif font that closely matches {@code cellHeight}
	 */
	public BitmapFont getSerifFont(int cellHeight, boolean shouldBeExact) {
		final BitmapFont result;
		final boolean correction;
		if (cellHeight < HPanelBuilder.SMALLEST_FONT_SZ) {
			correction = true;
			result = getSerifFontUnsafely(HPanelBuilder.SMALLEST_FONT_SZ);
		} else if (HPanelBuilder.LARGEST_FONT_SZ < cellHeight) {
			correction = true;
			result = getSerifFontUnsafely(HPanelBuilder.LARGEST_FONT_SZ);
		} else {
			correction = cellHeight % 2 != 0;
			result = getSerifFontUnsafely(cellHeight + (correction ? 1 : 0));
		}
		if (correction && shouldBeExact) {
			Global.log(SquidTags.LAYOUT, "Font size shouldn't need any correction: " + cellHeight
					+ ", but a correction was needed. This should be harmless.", true);
		}
		return result;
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

	/**
	 * @param cellHeight
	 *            A valid font size.
	 * @return The serif font for {@code cellHeight}
	 */
	private BitmapFont getSerifFontUnsafely(int cellHeight) {
		final String fontname = "libertinage-" + cellHeight + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname,
				BitmapFont.class);
		load(descriptor);
		finishLoading();
		return get(descriptor);
	}

}
