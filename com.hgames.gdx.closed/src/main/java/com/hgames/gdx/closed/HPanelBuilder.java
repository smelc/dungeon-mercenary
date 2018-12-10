package com.hgames.gdx.closed;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.gdx.closed.assets.ISerifFontNameProvider;
import com.hgames.gdx.closed.screen.AbstractPanelBuilder;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class HPanelBuilder extends AbstractPanelBuilder implements ISerifFontNameProvider {

	public static final int SMALLEST_FONT_SZ_ASCII_BACKEND = 6;
	public static final int LARGEST_FONT_SZ_ASCII_BACKEND = 50;
	public static final int SMALLEST_FONT_SZ_PIXELS_BACKEND = 12;
	public static final int LARGEST_FONT_SZ_PIXELS_BACKEND = SMALLEST_FONT_SZ_PIXELS_BACKEND * 4;

	private final boolean asciiOrPixels;
	/** null when running headless */
	private final /* @Nullable */ IPlatformHandler platform;

	public HPanelBuilder(IPlatformHandler platform, boolean asciiOrPixels, AssetManager assetManager) {
		this(platform, asciiOrPixels, getSmallestCellSize(asciiOrPixels), getLargestCellSize(asciiOrPixels),
				assetManager);
	}

	/**
	 * @param smallestCellSize
	 * @param largestCellSize
	 * @param assetManager
	 */
	private HPanelBuilder(IPlatformHandler platform, boolean asciiOrPixels, int smallestCellSize, int largestCellSize,
			AssetManager assetManager) {
		super(smallestCellSize, largestCellSize, asciiOrPixels ? Global.ASCII_OFFSET : Global.PIXELS_OFFSET,
				assetManager);
		this.asciiOrPixels = asciiOrPixels;
		this.platform = platform;
	}

	@Override
	public boolean acceptsCellOfSize(int cellSize) {
		if (!asciiOrPixels && cellSize % Global.PIXELS_OFFSET != 0)
			/* See (A) too */
			return false;
		return super.acceptsCellOfSize(cellSize);
	}

	/**
	 * @param sz
	 * @return A valid cell size, as close as possible to {@code sz}.
	 */
	@Override
	public int adjustCellSize(int sz) {
		int result = sz % 2 == 0 ? sz : sz - 1;
		if (acceptsCellOfSize(result))
			return result;
		if (!asciiOrPixels && sz % Global.PIXELS_OFFSET != 0) {
			/* (A) */
			/* The size is not a multiple of the pixels offset */
			final int diff = sz % Global.PIXELS_OFFSET;
			final int prev = sz - diff;
			assert prev % Global.PIXELS_OFFSET == 0;
			final int next = sz + (Global.PIXELS_OFFSET - diff);
			assert prev < next;
			assert next % Global.PIXELS_OFFSET == 0;
			if (diff - prev < next - diff)
				/* The previous size is closer to 'sz */
				return adjustCellSize(prev);
			else
				/* The size is closer to 'sz */
				return adjustCellSize(next);
		}
		if (cellSizeTooBig(sz)) {
			/*
			 * Note that we don't want the cell increment (2 on ascii, 12 on pixels) here,
			 * because 'result' may not be valid at all (hence we need to correct it).
			 */
			final int offset = -2;
			while (0 < result) {
				result += offset;
				if (acceptsCellOfSize(result))
					return result;
			}
			throw new IllegalStateException("There's a bug in the computation of the cell size");
		} else if (cellSizeTooSmall(result)) {
			/*
			 * Note that we don't want the cell increment (2 on ascii, 12 on pixels) here,
			 * because 'result' may not be valid at all (hence we need to correct it).
			 */
			final int offset = 2;
			while (/* It's better to stop one day */ result < 512) {
				result += offset;
				if (acceptsCellOfSize(result))
					return result;
			}
			throw new IllegalStateException("There's a bug in the computation of the cell size");
		} else
			throw new IllegalStateException("There's a bug in the computation of the cell size");
	}

	@Override
	public String getSerifFontName() {
		/*
		 * "libertinage" is the font used until version 18-04-30. It isn't a libertinage
		 * font, it is an arial one; but I cannot rename it nor regenerate the files
		 * (which come from an old bmfont I cannot reproduce anymore :-() It has a big
		 * lineheight
		 */
		/*
		 * "libertinage-real" is the font generated with fontbm, which looks classy. It
		 * is a real libertinage font. it has no bug and lineheight is tight
		 */
		/*
		 * "romulus" is the pixely font. it has no bug and is tight.
		 */
		// "inconsolata" "romulus" "vt323" "libertinage"
		final String pixely = "romulus"; // This one misses unicode characters
		final String classy = "libertinage-real";
		final String default_ = supportsPixelyFont() ? pixely : classy;
		if (platform == null)
			return default_;
		final HProperties props = platform.getProperties();
		final boolean pixelyOrClassy = PlatformDependent.getPreferredFont(props);
		return pixelyOrClassy ? pixely : classy;
	}

	public boolean isMouseAvailable() {
		/* Cannot be done statically, Gdx.app may not be available yet */
		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case iOS:
			return false;
		case Desktop:
		case WebGL:
			return true;
		default:
			Global.errLog(Tags.INPUT, "Unknown platform: " + Gdx.app.getType());
			return false;
		}
	}

	public boolean isMouseButtonAvailable(@SuppressWarnings("unused") boolean leftOrRight) {
		/* Cannot be done statically, Gdx.app may not be available yet */
		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case iOS:
			return false;
		case Desktop:
		case WebGL:
			return true;
		default:
			Global.errLog(Tags.INPUT, "Unknown platform: " + Gdx.app.getType());
			return false;
		}
	}

	/**
	 * @param sz
	 * @return The font adequate when cell have sizes {@code sz}.
	 */
	public BitmapFont serifFontForCellSize(int sz) {
		return serifFontOfSize(sz);
	}

	public boolean supportsPixelyFont() {
		/*
		 * Because the pixely font misses unicode character, we should not use in the
		 * ASCII backend
		 */
		return !asciiOrPixels;
	}

	@Override
	protected String fontfile(int sz) {
		return "font-" + sz + ".fnt";
	}

	@Override
	protected BitmapFont serifFontOfSize(int sz) {
		final String fontname = getSerifFontName() + "-" + sz + ".fnt";
		final String fontpath = "fonts/" + fontname;
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontpath, BitmapFont.class);
		assetManager.load(descriptor);
		assetManager.finishLoading();
		Global.infoLog(Tags.LAYOUT, "Using font: " + fontpath);
		return assetManager.get(descriptor);
	}

	public static int getLargestCellSize(boolean asciiOrPixels) {
		return asciiOrPixels ? LARGEST_FONT_SZ_ASCII_BACKEND : LARGEST_FONT_SZ_PIXELS_BACKEND;
	}

	public static int getSmallestCellSize(boolean asciiOrPixels) {
		return asciiOrPixels ? SMALLEST_FONT_SZ_ASCII_BACKEND : SMALLEST_FONT_SZ_PIXELS_BACKEND;
	}
}
