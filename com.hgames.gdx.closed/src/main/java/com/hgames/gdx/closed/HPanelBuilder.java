package com.hgames.gdx.closed;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.Global;
import com.hgames.rhogue.Tags;

import squidpony.IColorCenter;
import squidpony.squidgrid.gui.gdx.SquidPanelBuilder;

/**
 * @author smelC
 */
public class HPanelBuilder extends SquidPanelBuilder {

	private final boolean mouseAvailable;
	private final boolean mouseLeftAvailable;
	private final boolean mouseRightAvailable;

	public static final int SMALLEST_FONT_SZ = 6;
	public static final int LARGEST_FONT_SZ = 50;

	public HPanelBuilder(IColorCenter<Color> icc, AssetManager assetManager) {
		super(SMALLEST_FONT_SZ, LARGEST_FONT_SZ, 0, icc, assetManager);

		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case iOS:
			mouseAvailable = false;
			mouseLeftAvailable = false;
			mouseRightAvailable = false;
			break;
		case Desktop:
		case WebGL:
			mouseAvailable = true;
			mouseLeftAvailable = true;
			mouseRightAvailable = true;
			break;
		default:
			Global.errLog(Tags.INPUT, "Unknown platform: " + Gdx.app.getType());
			mouseAvailable = false;
			mouseLeftAvailable = false;
			mouseRightAvailable = false;
			break;
		}
	}

	public boolean isMouseAvailable() {
		return mouseAvailable;
	}

	public boolean isMouseButtonAvailable(boolean leftOrRight) {
		return leftOrRight ? mouseLeftAvailable : mouseRightAvailable;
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

	protected BitmapFont serifFontOfSize(int sz) {
		final String fontname = "libertinage-" + sz + ".fnt";
		final AssetDescriptor<BitmapFont> descriptor = new AssetDescriptor<BitmapFont>(fontname, BitmapFont.class);
		assetManager.load(descriptor);
		assetManager.finishLoading();
		Global.infoLog(Tags.LAYOUT, "Using font: " + fontname);
		return assetManager.get(descriptor);
	}

}
