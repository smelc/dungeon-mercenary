package com.hgames.gdx.closed;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.gui.gdx.SquidPanelBuilder;

/**
 * @author smelC
 */
public class HPanelBuilder extends SquidPanelBuilder {

	public static final int SMALLEST_FONT_SZ_ASCII_BACKEND = 6;
	public static final int LARGEST_FONT_SZ_ASCII_BACKEND = 50;
	public static final int SMALLEST_FONT_SZ_PIXELS_BACKEND = 12;
	public static final int LARGEST_FONT_SZ_PIXELS_BACKEND = SMALLEST_FONT_SZ_ASCII_BACKEND * 4;

	private final boolean asciiOrPixels;

	public HPanelBuilder(boolean asciiOrPixels, AssetManager assetManager) {
		this(asciiOrPixels, getSmallestCellSize(asciiOrPixels), getLargestCellSize(asciiOrPixels), assetManager,
				asciiOrPixels ? Global.ASCII_OFFSET : Global.PIXELS_OFFSET);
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
	public boolean acceptsCellOfSize(int cellSize) {
		if (!asciiOrPixels && cellSize % Global.PIXELS_OFFSET != 0)
			return false;
		return super.acceptsCellOfSize(cellSize);
	}

	@Override
	protected String fontfile(int sz) {
		return "font-" + sz + ".fnt";
	}

	protected BitmapFont serifFontOfSize(int sz) {
		final String fontname = "libertinage-" + sz + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname, BitmapFont.class);
		assetManager.load(descriptor);
		assetManager.finishLoading();
		Global.infoLog(Tags.LAYOUT, "Using font: " + fontname);
		return assetManager.get(descriptor);
	}

	public static int getSmallestCellSize(boolean asciiOrPixels) {
		return asciiOrPixels ? SMALLEST_FONT_SZ_ASCII_BACKEND : SMALLEST_FONT_SZ_PIXELS_BACKEND;
	}

	public static int getLargestCellSize(boolean asciiOrPixels) {
		return asciiOrPixels ? LARGEST_FONT_SZ_ASCII_BACKEND : LARGEST_FONT_SZ_PIXELS_BACKEND;
	}
}
