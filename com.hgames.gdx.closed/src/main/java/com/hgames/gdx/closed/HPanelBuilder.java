package com.hgames.gdx.closed;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.gdx.closed.screen.AbstractPanelBuilder;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class HPanelBuilder extends AbstractPanelBuilder {

	public static final int SMALLEST_FONT_SZ_ASCII_BACKEND = 6;
	public static final int LARGEST_FONT_SZ_ASCII_BACKEND = 50;
	public static final int SMALLEST_FONT_SZ_PIXELS_BACKEND = 12;
	public static final int LARGEST_FONT_SZ_PIXELS_BACKEND = SMALLEST_FONT_SZ_PIXELS_BACKEND * 4;

	private final boolean asciiOrPixels;

	public HPanelBuilder(boolean asciiOrPixels, AssetManager assetManager) {
		this(asciiOrPixels, getSmallestCellSize(asciiOrPixels), getLargestCellSize(asciiOrPixels), assetManager, 0);
	}

	/**
	 * @param smallestCellSize
	 * @param largestCellSize
	 * @param assetManager
	 * @param offset
	 *            The difference of size between fonts/tiles
	 */
	private HPanelBuilder(boolean asciiOrPixels, int smallestCellSize, int largestCellSize, AssetManager assetManager,
			int offset) {
		super(smallestCellSize, largestCellSize, offset, assetManager);
		this.asciiOrPixels = asciiOrPixels;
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

	@Override
	protected String fontfile(int sz) {
		return "font-" + sz + ".fnt";
	}

	@Override
	protected BitmapFont serifFontOfSize(int sz) {
		final String fontname = getSerifFontName() + "-" + sz + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname, BitmapFont.class);
		assetManager.load(descriptor);
		assetManager.finishLoading();
		Global.infoLog(Tags.LAYOUT, "Using font: " + fontname);
		return assetManager.get(descriptor);
	}

	public static int getLargestCellSize(boolean asciiOrPixels) {
		return asciiOrPixels ? LARGEST_FONT_SZ_ASCII_BACKEND : LARGEST_FONT_SZ_PIXELS_BACKEND;
	}

	public static String getSerifFontName() {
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
		if (Global.PIXELS)
			return "romulus"; // "inconsolata" "romulus" "vt323" "libertinage"
		else
			// Because romulus misses unicode characters
			return "libertinage-real";
	}

	public static int getSmallestCellSize(boolean asciiOrPixels) {
		return asciiOrPixels ? SMALLEST_FONT_SZ_ASCII_BACKEND : SMALLEST_FONT_SZ_PIXELS_BACKEND;
	}
}
