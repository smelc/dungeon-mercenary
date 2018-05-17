package com.hgames.gdx.closed.assets;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Json;
import com.hgames.core.Global;
import com.hgames.core.TextureNameProvider;
import com.hgames.core.TextureNameProvider.ScrollBarKind;
import com.hgames.core.Utils;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.backend.pixels.TileToTextureRegion;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public final class HAssetManager extends AssetManager {

	protected final boolean asciiOrPixels;
	protected final TextureNameProvider tnp = new TextureNameProvider();

	// Textures that are independent from the cell size

	private int lastCellHeight = -1;

	// Now comes the cell size dependent textures. Negative
	// if not yet known.
	private int lastCellWidth = -1;
	// Not converting {v,h}scroll{knob,}.png yet, coz they
	// may hold real texture in the future (not only a single color
	// rectangle).
	private /* @Nullable */ Texture panelbg;

	private /* @Nullable */ TilesMapping tilesMapping;

	private /* @Nullable */ TileToTextureRegion tile2TextureRegion;

	/*
	 * Textures that follow are null as long as {@link #lastCellWidth} and {@link
	 * #lastCellHeight} are negative.
	 */

	private /* @Nullable */ Texture warbanner;
	// If a Texture is added here, update "updateSize"

	public HAssetManager(boolean asciiOrPixels) {
		this.asciiOrPixels = asciiOrPixels;

		// FIXME CH Use something else than type String to identify text maps ->
		// read text directly with FileHandle

		/*
		 * the default, see https://github.com/libgdx/libgdx/wiki
		 * /Managing-your-assets#loading-assets
		 */
		setLoader(String.class, new TextFileAssetLoader(new InternalFileHandleResolver()));
	}

	@Override
	public synchronized void dispose() {
		super.dispose();
		Disposables.safeDispose(panelbg);
	}

	public Drawable getDrawable(TextureKind tk, int cellWidth, int cellHeight) {
		return new SpriteDrawable(new Sprite(getTexture(tk, cellWidth, cellHeight)));
	}

	/**
	 * @param cellHeight
	 *            A possibly invalid font size.
	 * @param shouldBeExact
	 *            {@code true} if {@code cellHeight} shouldn't need any correction.
	 * @return The serif font that closely matches {@code cellHeight}
	 */
	public BitmapFont getSerifFont(int cellHeight, boolean shouldBeExact) {
		final BitmapFont result;
		final boolean correction;
		final int smallestCellSz = HPanelBuilder.getSmallestCellSize(asciiOrPixels);
		final int largestCellSz = HPanelBuilder.getSmallestCellSize(asciiOrPixels);
		if (cellHeight < smallestCellSz) {
			correction = true;
			result = getSerifFontUnsafely(smallestCellSz);
		} else if (largestCellSz < cellHeight) {
			correction = true;
			result = getSerifFontUnsafely(largestCellSz);
		} else {
			correction = cellHeight % 2 != 0;
			result = getSerifFontUnsafely(cellHeight + (correction ? 1 : 0));
		}
		if (correction && shouldBeExact) {
			Global.infoLog(Tags.LAYOUT, "Font size shouldn't need any correction: " + cellHeight
					+ ", but a correction was needed. This should be harmless.");
		}
		return result;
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

	public Texture getTexture(TextureKind tk, int cellWidth, int cellHeight) {
		// switch should be consistent with textureKindToAssetName
		switch (tk) {
		case PANELBG:
			if (panelbg == null)
				panelbg = GDXUtils.createTexture(GDXUtils.newGreyColor(40));
			return panelbg;
		case WARBANNER:
			updateSize(cellWidth, cellHeight);
			if (warbanner == null)
				throw Utils.newImplementMeISE();
			return warbanner;
		case HSCROLL:
		case HSCROLLKNOB:
		case VSCROLL:
		case VSCROLLKNOB:
			final String name = textureKindToAssetName(tk);
			super.load(name, Texture.class);
			super.finishLoading();
			return super.get(name, Texture.class);
		}
		throw Utils.newUnmatchedISE(tk);
	}

	public /* @Nullable */ TileToTextureRegion getTileToTextureRegion() {
		if (tile2TextureRegion == null) {
			final TilesMapping mapping = getTilesMapping();
			if (mapping == null) {
				Global.errLog(Tags.ASSETS,
						TilesMapping.FILENAME + " cannot be obtained. Cannot get textures for tiles.");
				return null;
			}
			tile2TextureRegion = new TileToTextureRegion(this, mapping);
		}
		return tile2TextureRegion;
	}

	/* Not done at initialization time because libgdx isn't ready yet */
	protected /* @Nullable */ TilesMapping getTilesMapping() {
		if (!Global.PIXELS) {
			Global.errLog(Tags.ASSETS, "Tiles mapping should not be requested in ASCII backend");
			return null;
		}
		if (tilesMapping == null) {
			final String filename = TilesMapping.FILENAME;
			Global.infoLog(Tags.ASSETS, "About to load " + filename);
			final FileHandle handler = Gdx.files.internal(filename);
			final Json json = new Json();
			json.setElementType(TilesMapping.class, "tiles", TilesMapping.Bucket.class);
			tilesMapping = json.fromJson(TilesMapping.class, handler);
			if (tilesMapping == null)
				Global.errLog(Tags.ASSETS, "Could not load " + filename);
			else {
				Global.infoLog(Tags.ASSETS, "Loaded " + tilesMapping.size() + " mappings from " + filename);
				assert validFilenames(tilesMapping);
			}
		}
		return tilesMapping;
	}

	/**
	 * @param cellHeight
	 *            A valid font size.
	 * @return The serif font for {@code cellHeight}
	 */
	private BitmapFont getSerifFontUnsafely(int cellHeight) {
		final String fontname = "libertinage-" + cellHeight + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname, BitmapFont.class);
		load(descriptor);
		finishLoading();
		return get(descriptor);
	}

	private String textureKindToAssetName(TextureKind tk) {
		// switch should be consistent with getTexture
		switch (tk) {
		case HSCROLL:
			return tnp.getScroll(ScrollBarKind.HORIZONTAL);
		case HSCROLLKNOB:
			return tnp.getScrollKnob(ScrollBarKind.HORIZONTAL);
		case VSCROLL:
			return tnp.getScroll(ScrollBarKind.VERTICAL);
		case VSCROLLKNOB:
			return tnp.getScrollKnob(ScrollBarKind.VERTICAL);
		case PANELBG:
		case WARBANNER:
			throw new IllegalStateException(
					"Texture " + tk + " is generated dynamically, you shouldn't query its filename");
		}
		throw Utils.newUnmatchedISE(tk);
	}

	private void updateSize(int cellWidth, int cellHeight) {
		boolean needDisposal = false;
		needDisposal |= 0 <= lastCellWidth && lastCellWidth != cellWidth;
		needDisposal |= 0 <= lastCellHeight && lastCellHeight != cellHeight;
		if (needDisposal) {
			lastCellWidth = cellWidth;
			lastCellHeight = cellHeight;
			Disposables.safeDispose(warbanner);
			warbanner = null;
		}
	}

	private static boolean validFilenames(TilesMapping tilesMapping) {
		final Set<String> filenames = new HashSet<String>();
		tilesMapping.addFilenames(filenames);
		Global.infoLog(Tags.ASSETS,
				TilesMapping.FILENAME + " mentions " + filenames.size() + " files: " + filenames.toString());
		boolean result = true;
		for (String filename : filenames) {
			if (!Gdx.files.internal(filename).exists()) {
				result &= false;
				throw new IllegalStateException(
						"File mentioned in " + TilesMapping.FILENAME + " doesn't exist: " + filename + ".");
			}
		}
		if (result)
			Global.infoLog(Tags.ASSETS, "All files exist");
		return result;
	}

	/**
	 * @author smelC
	 */
	public static enum TextureKind {
		HSCROLL, HSCROLLKNOB, PANELBG, VSCROLL, VSCROLLKNOB, @Deprecated
		WARBANNER,
	}

}
