package com.hgames.gdx.closed.assets;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.I18NBundle;
import com.badlogic.gdx.utils.Json;
import com.hgames.core.Global;
import com.hgames.core.TextureNameProvider;
import com.hgames.core.TextureNameProvider.ScrollBarKind;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.messages.brief.BriefMessages;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
// XXX CH Compose instead of extending to be able to write a CLI version that
// doesn't depend on libgdx
public final class HAssetManager extends AssetManager implements ITextMapsInAssetsLoader {

	protected final boolean asciiOrPixels;
	protected final TextureNameProvider tnp = new TextureNameProvider();
	private ISerifFontNameProvider serifFontNameProvider;

	private /* @Nullable */ EnumMap<NinePatchFlavor, NinePatchDrawable> ninePatchs;

	// Not converting {v,h}scroll{knob,}.png yet, coz they
	// may hold real texture in the future (not only a single color
	// rectangle).
	private /* @Nullable */ Texture panelbg;

	private /* @Nullable */ TileToTextureRegion<Tile> tile2TextureRegion;
	private /* @Nullable */ TilesMapping tilesMapping;

	public static final int NPD_HEIGHT = 32; // 16; // 64
	public static final int NPD_WIDTH = 128; // 64; // 256
	public static final int NPD_OFFSET = 12; // 2; // 12;
	public static final int NPD_BORDER_SIZE = 4; // 2; // 7;

	public HAssetManager(boolean asciiOrPixels) {
		this.asciiOrPixels = asciiOrPixels;
	}

	public void setSerifFontNameProvider(ISerifFontNameProvider sfnp) {
		if (serifFontNameProvider != null) {
			assert false;
			Global.errLog(Tags.LIFE_CYCLE, "Serif font name provider should be set once");
		}
		this.serifFontNameProvider = sfnp;
	}

	@Override
	public synchronized void dispose() {
		super.dispose();
		Disposables.safeDispose(panelbg);
		if (tile2TextureRegion != null)
			tile2TextureRegion.dispose();
	}

	public IMessages getBriefMessages(Language language) {
		String suffix = null;
		switch (language) {
		case ENGLISH:
			suffix = "";
			break;
		}
		if (suffix == null) {
			Global.errLog(Tags.MESSAGES,
					"Unknown language when loading briefs: " + language + ". Using ENGLISH instead.");
			return getBriefMessages(Language.ENGLISH);
		} else {
			String filename = "messages";
			if (!suffix.isEmpty())
				filename += "-" + suffix;
			final String filepath = "i18n/" + filename;
			Global.infoLog(Tags.MESSAGES, "About to load " + filepath);
			load(filepath, I18NBundle.class);
			finishLoading();
			return new BriefMessages(get(filepath, I18NBundle.class));
		}
	}

	public static enum NinePatchFlavor {
		FOCUSED, INVENTORY, SUGGESTION, TRANS_CENTER, VANILLA;

		public String getSuffix() {
			switch (this) {
			case FOCUSED:
				return "focused";
			case INVENTORY:
				return "inventory";
			case SUGGESTION:
				return "suggestion";
			case TRANS_CENTER:
				return "trans_center";
			case VANILLA:
				return "";
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	public NinePatchDrawable getButtonNinePatch(NinePatchFlavor flavor) {
		if (ninePatchs != null && ninePatchs.containsKey(flavor))
			/* Hit */
			return ninePatchs.get(flavor);

		if (ninePatchs == null)
			ninePatchs = new EnumMap<NinePatchFlavor, NinePatchDrawable>(NinePatchFlavor.class);

		String filename = "default_button_" + String.valueOf(NPD_WIDTH) + "x" + String.valueOf(NPD_HEIGHT);
		final String suffix = flavor.getSuffix();
		if (0 < suffix.length()) {
			filename += "_";
			filename += suffix;
		}
		filename += ".9.png";
		super.load(filename, Texture.class);
		super.finishLoading();
		final Texture t = super.get(filename, Texture.class);
		final NinePatch ninePatch = new NinePatch(t, NPD_OFFSET, NPD_OFFSET, NPD_OFFSET, NPD_OFFSET);
		final NinePatchDrawable drawable = new NinePatchDrawable(ninePatch);
		ninePatchs.put(flavor, drawable);
		return drawable;
	}

	public Drawable getDrawable(TextureKind tk) {
		return new SpriteDrawable(new Sprite(getTexture(tk)));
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
		final int largestCellSz = HPanelBuilder.getLargestCellSize(asciiOrPixels);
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

	@Override
	public /* @Nullable */ String getTextMapFromAssets(String filename) {
		final FileHandle handler = Gdx.files.internal(filename);
		return handler.exists() ? handler.readString("utf-8") : null;
	}

	public Texture getTexture(TextureKind tk) {
		// switch should be consistent with textureKindToAssetName
		switch (tk) {
		case PANELBG:
			if (panelbg == null)
				panelbg = GDXUtils.createTexture(GDXUtils.newGreyColor(40));
			return panelbg;
		case BRACKET_LEFT:
		case BRACKET_LEFT_DISABLED:
		case BRACKET_RIGHT:
		case BRACKET_RIGHT_DISABLED:
		case HSCROLL:
		case HSCROLLKNOB:
		case PIXMAP:
		case VSCROLL:
		case VSCROLLKNOB:
			final String name = textureKindToAssetName(tk);
			super.load(name, Texture.class);
			super.finishLoading();
			return super.get(name, Texture.class);
		}
		throw Utils.newUnmatchedISE(tk);
	}

	public TileToTextureRegion<Tile> getTileToTextureRegion(HTitle<?> title) {
		if (tile2TextureRegion == null) {
			final String filename = title.getOryxTheme().getTilesMappingFile();
			final TilesMapping mapping = getTilesMapping(filename, true);
			if (mapping == null) {
				Global.errLog(Tags.ASSETS, title.getOryxTheme().getTilesMappingFile()
						+ " cannot be obtained. Cannot get textures for tiles.");
				return null;
			}
			tile2TextureRegion = new TileToTextureRegion<Tile>(this, mapping, Tile.class);
		}
		return tile2TextureRegion;
	}

	/**
	 * @param filename
	 * @param cacheMapping
	 * @return Whether to cache the mappings in {@code this}. Valid for a single
	 *         {@code filename}.
	 */
	public /* @Nullable */ TilesMapping getTilesMapping(String filename, boolean cacheMapping) {
		if (tilesMapping == null || !cacheMapping) {
			Global.infoLog(Tags.ASSETS, "About to load " + filename);
			final FileHandle handler = Gdx.files.internal(filename);
			final Json json = new Json();
			json.setElementType(TilesMapping.class, "tiles", TilesMapping.Bucket.class);
			final TilesMapping result = json.fromJson(TilesMapping.class, handler);
			if (result == null)
				Global.errLog(Tags.ASSETS, "Could not load " + filename);
			else {
				/* Do this one asap */
				result.setFilename(filename);
				Global.infoLog(Tags.ASSETS, "Loaded " + result.size() + " mappings from " + filename);
				assert validFilenames(result);
			}
			if (cacheMapping)
				tilesMapping = result;
			else
				return result;
		}
		return tilesMapping;
	}

	/**
	 * @param cellHeight
	 *            A valid font size.
	 * @return The serif font for {@code cellHeight}
	 */
	private BitmapFont getSerifFontUnsafely(int cellHeight) {
		final String fontname = serifFontNameProvider.getSerifFontName() + "-" + String.valueOf(cellHeight) + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname, BitmapFont.class);
		load(descriptor);
		finishLoading();
		return get(descriptor);
	}

	private String textureKindToAssetName(TextureKind tk) {
		// switch should be consistent with getTexture
		switch (tk) {
		case BRACKET_LEFT:
		case BRACKET_RIGHT:
			return tnp.getBracket(tk == TextureKind.BRACKET_LEFT);
		case BRACKET_LEFT_DISABLED:
		case BRACKET_RIGHT_DISABLED:
			return tnp.getBracketDisabled(tk == TextureKind.BRACKET_LEFT_DISABLED);
		case HSCROLL:
			return tnp.getScroll(ScrollBarKind.HORIZONTAL);
		case HSCROLLKNOB:
			return tnp.getScrollKnob(ScrollBarKind.HORIZONTAL);
		case VSCROLL:
			return tnp.getScroll(ScrollBarKind.VERTICAL);
		case VSCROLLKNOB:
			return tnp.getScrollKnob(ScrollBarKind.VERTICAL);
		case PANELBG:
			throw new IllegalStateException(
					"Texture " + tk + " is generated dynamically, you shouldn't query its filename");
		case PIXMAP:
			return tnp.getPixmap();
		}
		throw Utils.newUnmatchedISE(tk);
	}

	private static boolean validFilenames(TilesMapping tilesMapping) {
		final String tilesMappingFile = tilesMapping.getFilename();
		final Set<String> filenames = new HashSet<String>();
		tilesMapping.addFilenames(filenames);
		Global.infoLog(Tags.ASSETS,
				tilesMappingFile + " mentions " + filenames.size() + " files: " + filenames.toString());
		boolean result = true;
		for (String filename : filenames) {
			if (!Gdx.files.internal(filename).exists()) {
				result &= false;
				throw new IllegalStateException(
						"File mentioned in " + tilesMappingFile + " doesn't exist: " + filename + ".");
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
		BRACKET_LEFT, BRACKET_LEFT_DISABLED, BRACKET_RIGHT, BRACKET_RIGHT_DISABLED, HSCROLL, HSCROLLKNOB, @Deprecated /*
																														 * Use
																														 * Pixmap
																														 * instead
																														 * and
																														 * color
																														 * on
																														 * the
																														 * fly
																														 */
		PANELBG, PIXMAP, VSCROLL, VSCROLLKNOB
	}

}
