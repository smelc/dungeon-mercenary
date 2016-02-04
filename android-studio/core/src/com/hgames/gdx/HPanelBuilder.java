package com.hgames.gdx;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;

import squidpony.IColorCenter;
import squidpony.squidgrid.gui.gdx.SquidPanelBuilder;

/**
 * @author smelC
 */
public class HPanelBuilder extends SquidPanelBuilder {

	public static final int SMALLEST_FONT_SZ = 6;
	public static final int LARGEST_FONT_SZ = 50;

	public HPanelBuilder(IColorCenter<Color> icc, AssetManager assetManager) {
		super(SMALLEST_FONT_SZ, LARGEST_FONT_SZ, 0, icc, assetManager);
	}

	@Override
	protected String fontfile(int sz) {
		return "font-" + sz + ".fnt";
	}

}
